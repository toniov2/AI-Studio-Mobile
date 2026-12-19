<div align="center">

<img src="app/src/main/res/drawable/ic_studio_mark.png" width="92" height="92" alt="AI Studio Mobile" />

# AI Studio Mobile

**Техническая документация Android-репозитория (Kotlin · Jetpack Compose · Firebase)**

[![Kotlin](https://img.shields.io/badge/Kotlin-2.4.21-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![AGP](https://img.shields.io/badge/AGP-9.1.1-3DDC84?style=flat-square&logo=android&logoColor=white)](https://developer.android.com)
[![API](https://img.shields.io/badge/API-24%E2%80%9336-6750A4?style=flat-square)](https://developer.android.com)
[![Firebase BOM](https://img.shields.io/badge/Firebase%20BOM-35.1.0-FFCA28?style=flat-square&logo=firebase&logoColor=black)](https://firebase.google.com)

**[🌐 Открыть сайт-презентацию приложения](docs/index.html)** · **[📦 Releases (APK)](../../releases/latest)** · **[⚙️ GitHub Actions](../../actions)**

</div>

> **Примечание:** обзор возможностей, интерактивное превью, палитры Material You, живые фигуры, список библиотек и FAQ вынесены на отдельный сайт в [`docs/index.html`](docs/index.html). Этот файл содержит только инструкции для разработчиков, сборку и архитектуру проекта.

---

## Быстрый старт

### Требования
- Android Studio с JDK **11+**
- Android SDK (`compileSdk 36`, `minSdk 24`, `targetSdk 36`)
- Настроенный проект Firebase (`app/google-services.json`)

### Локальные команды

```bash
# Сборка Debug APK
./gradlew assembleDebug

# Модульные тесты (парсеры, модели, квоты, логика анимаций)
./gradlew :app:testDebugUnitTest --tests "com.example.StudioLogicUnitTest"

# Тестирование правил доступа Cloud Firestore (Firebase Emulator)
firebase emulators:exec --only firestore "node --test firestore.test.js"
```

---

## GitHub Actions и подпись APK

Workflow [`.github/workflows/build-apk.yml`](.github/workflows/build-apk.yml) автоматически собирает APK при каждом `push` / `pull_request`.

| Секрет репозитория | Назначение |
| :--- | :--- |
| `DEBUG_KEYSTORE_BASE64` | Base64-содержимое `debug.keystore.base64` для совпадения SHA-1 (`7D:D1:B7:FF:76:59:6F:39:2E:A7:C4:AC:82:66:BB:A5:99:5D:47:D7`) при входе Google через Credential Manager. |
| `GOOGLE_SERVICES_JSON` | Необязательно: содержимое `app/google-services.json`, если конфиг не хранится в Git. |
| `KEYSTORE_BASE64` / `STORE_PASSWORD` / `KEY_PASSWORD` | Секреты для подписанной релизной сборки (`./gradlew assembleRelease`). |

### Публикация сайта (`docs/`)
Включите **GitHub Pages**: `Settings → Pages → Source: Deploy from a branch → main /docs`. Сайт работает как полностью автономный `docs/index.html` без этапа сборки Node.js.

---

## Структура проекта

```text
.
├── docs/
│   └── index.html                  # Автономный сайт-презентация (Blueprint × M3 Expressive)
├── firestore.rules                 # Zero-trust правила безопасности Firestore
├── firestore.test.js               # Тесты правил Firestore
├── gradle/libs.versions.toml       # Централизованный каталог версий библиотек
└── app/src/main/java/com/example/
    ├── MainActivity.kt             # Edge-to-Edge, App Check, тема и роутинг
    ├── auth/GoogleAuthHelper.kt    # Google Sign-In (Credential Manager) и диагностика SHA-1
    ├── security/AppCheckInitializer.kt
    ├── model/StudioModels.kt
    ├── data/                       # Firebase AI Logic, Firestore, Tools, Export, DataStore
    ├── media/                      # Photo Picker, MediaStore, SpeechRecognizer / TTS
    └── ui/
        ├── theme/                  # Color, Type (Google Sans + JetBrains Mono), ExpressiveShapes, MotionTokens
        ├── i18n/                   # Локализация (AUTO / RU / EN / UK / DE / ES)
        ├── AuthScreen.kt
        ├── StudioWorkspaceScreen.kt
        ├── StudioPreviewSheet.kt
        ├── StudioMessageComponents.kt
        ├── StudioSidebar.kt
        ├── StudioDialogsAndSheets.kt
        ├── StudioPowerSheets.kt
        ├── StudioExtraSheets.kt
        ├── StudioGalleryAndInspectorSheets.kt
        ├── MarkdownRenderer.kt
        └── StudioViewModel.kt
```

---

## Безопасность

- В клиентском коде нет жёстко зашитых API-ключей Gemini — все вызовы идут через **Firebase AI Logic** и защищены **Firebase App Check**.
- `WebView` в Live Preview изолирован (`allowFileAccess = false`, `allowContentAccess = false`, `MIXED_CONTENT_NEVER_ALLOW`).
- Доступ к файлам выполняется через системный **Photo Picker**; разрешение `RECORD_AUDIO` запрашивается только при запуске голосового ввода.
- В `firestore.rules` чтение и запись разрешены исключительно владельцу (`request.auth.uid == userId`).
