const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user cannot read or write sessions, messages, or presets", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("sessions").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("sessions").doc("sess_1").set({
      userId: ALICE_UID,
      title: "Hack",
      modelName: "gemini-4-hydrogen",
      systemInstruction: "",
      temperature: 1.0,
      thinkingLevel: "LOW",
      messageCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("presets").get());
});

test("Owner can create, list, partially update, and delete sessions and messages", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const sessRef = aliceDb.collection("users").doc(ALICE_UID).collection("sessions").doc("sess_1");

  await assertSucceeds(
    sessRef.set({
      userId: ALICE_UID,
      title: "Kotlin Coroutines",
      modelName: "gemini-4-hydrogen",
      systemInstruction: "Be concise.",
      temperature: 0.7,
      thinkingLevel: "LOW",
      messageCount: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // List matching Kotlin repository query
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("sessions").orderBy("updatedAt", "desc").get()
  );

  // Partial update preserving createdAt
  await assertSucceeds(
    sessRef.update({
      title: "Kotlin Flow Guide",
      messageCount: 2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Create message with attachment metadata under existing session
  const msgRef = sessRef.collection("messages").doc("msg_1");
  await assertSucceeds(
    msgRef.set({
      userId: ALICE_UID,
      sessionId: "sess_1",
      role: "user",
      text: "Analyze this screenshot",
      modelUsed: "",
      attachments: [
        {
          kind: "IMAGE",
          name: "screen.jpg",
          mimeType: "image/jpeg",
          sizeBytes: 120400,
        },
      ],
      createdAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(
    sessRef.collection("messages").doc("msg_image").set({
      userId: ALICE_UID,
      sessionId: "sess_1",
      role: "model",
      text: "Сгенерировано моделью Nano Banana 2.1 (1:1)",
      modelUsed: "gemini-nano-banana-2.1",
      attachments: [
        {
          kind: "IMAGE",
          name: "ai_studio_1.jpg",
          mimeType: "image/jpeg",
          sizeBytes: 98304,
        },
      ],
      createdAt: new Date(Date.now() - 400),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("sessions").doc("sess_helium").set({
      userId: ALICE_UID,
      title: "Gemini Helium Test",
      modelName: "gemini-helium",
      systemInstruction: "",
      temperature: 1.0,
      thinkingLevel: "LOW",
      messageCount: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    sessRef.collection("messages").orderBy("createdAt", "asc").get()
  );

  // Reject message update (immutable messages)
  await assertFails(msgRef.update({ text: "Tampered" }));

  // Reject ghost field or @DocumentId 'id' field on create
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("sessions").doc("sess_2").set({
      id: "sess_2",
      userId: ALICE_UID,
      title: "Invalid ID field",
      modelName: "gemini-4-hydrogen",
      systemInstruction: "",
      temperature: 1.0,
      thinkingLevel: "LOW",
      messageCount: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("sessions").doc("sess_future").set({
      userId: ALICE_UID,
      title: "Future",
      modelName: "gemini-4-hydrogen",
      systemInstruction: "",
      temperature: 1.0,
      thinkingLevel: "LOW",
      messageCount: 0,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Reject changing createdAt on update
  await assertFails(
    sessRef.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(msgRef.delete());
  await assertSucceeds(sessRef.delete());
});

test("Cross-user isolation blocks Bob from reading or modifying Alice's sessions, messages, or presets", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    const now = new Date(Date.now() - 5000);
    await db.collection("users").doc(ALICE_UID).collection("sessions").doc("alice_sess").set({
      userId: ALICE_UID,
      title: "Private",
      modelName: "gemini-4-hydrogen",
      systemInstruction: "",
      temperature: 1.0,
      thinkingLevel: "LOW",
      messageCount: 1,
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("users").doc(ALICE_UID).collection("presets").doc("alice_preset").set({
      userId: ALICE_UID,
      title: "Code Reviewer",
      description: "Strict review",
      systemInstruction: "Review Kotlin code.",
      starterPrompt: "Check this:",
      modelName: "gemini-4-hydrogen",
      temperature: 0.4,
      createdAt: now,
      updatedAt: now,
    });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("sessions").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("sessions").doc("alice_sess").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("sessions").doc("alice_sess").update({ title: "Stolen" }));
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("presets").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("presets").doc("alice_preset").delete());
});

test("Owner can create, update, list, and delete presets with valid bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 3000);
  const presetRef = aliceDb.collection("users").doc(ALICE_UID).collection("presets").doc("preset_1");

  await assertSucceeds(
    presetRef.set({
      userId: ALICE_UID,
      title: "Аналитик документов",
      description: "Краткое резюме и ключевые факты из PDF",
      systemInstruction: "Отвечай структурированно на русском языке.",
      starterPrompt: "Сделай выжимку этого документа.",
      modelName: "gemini-4-hydrogen",
      temperature: 0.3,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    presetRef.update({
      temperature: 0.5,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject out-of-range temperature
  await assertFails(
    presetRef.update({
      temperature: 3.5,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("presets").orderBy("updatedAt", "desc").get()
  );

  await assertSucceeds(presetRef.delete());
});
