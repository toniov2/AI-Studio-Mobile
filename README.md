<div align="center">

<img src="app/src/main/res/drawable/ic_studio_mark.png" width="108" height="108" alt="AI Studio Mobile Icon" />

# AI Studio Mobile

**Нативный мобильный клиент Google AI Studio на Kotlin и Jetpack Compose (Material 3 Expressive × Android 17)**

[![Kotlin](https://img.shields.io/badge/Kotlin-2.4-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-M3%20Expressive-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![Android API](https://img.shields.io/badge/API-24%2B%20(Target%2036)-3DDC84?style=flat-square&logo=android&logoColor=white)](https://developer.android.com)
[![Version](https://img.shields.io/badge/Release-v1.8%20Beta-A8C7FA?style=flat-square)](../../releases/latest)
[![Firebase AI Logic](https://img.shields.io/badge/Firebase-AI%20Logic%20%26%20Firestore-FFCA28?style=flat-square&logo=firebase&logoColor=black)](https://firebase.google.com)

<br />

**[🌐 Открыть сайт-презентацию](docs/index.html)** · **[📦 Скачать APK (Releases)](../../releases/latest)** · **[⚙️ Сборки GitHub Actions](../../actions)**

<br />

Полнофункциональное мобильное рабочее пространство Google AI Studio для моделей **Gemini** и **Nano Banana**: потоковый чат с рассуждениями, **AI Studio Build** (многофайловые проекты **React**, **Android**, **Node.js**, **Web**), изолированный **Live Preview**, **Compare A/B**, инструменты (`Google Search`, `URL Context`, `Python`, `Function Calling`), генерация 1K–4K изображений, конструктор JSON-схем и облачная синхронизация с Google-аккаунтом.

</div>

---

## Возможности и ключевые режимы

<table>
<tr>
<td width="50%" valign="top">

### Чат, Compare A/B и Квоты Spark
- Модели **Gemini 4 Hydrogen**, **Gemini Helium**, **3.8 Flash** и **3.5 Flash-Lite** на бесплатном тарифе **Firebase Spark** без платных подписок.
- Живой трекер **Spark Quota**: наглядный индикатор остатка запросов в день (**RPD**), в минуту (**RPM**) и токенов в верхней панели и Профиле.
- Параллельный режим **Сравнить A/B**, настройка **System Instructions**, **Temperature**, **Top-P**, **Max Tokens**, **Stop Sequences**, **Safety Presets**, **Thinking Level**, переменные `{{var}}`, **Few-Shot**, ветвление (**Fork**) и **Закладки**.

</td>
<td width="50%" valign="top">

### Инструменты, AI Studio Build и Live Preview
- **AI Studio Build:** генерация готовых многофайловых проектов под **React**, **Android (Kotlin + Jetpack Compose)**, **Node.js (Express)** и **Web (HTML5/CSS/JS)** с быстрыми шаблонами.
- **Файловый обозреватель и Live Preview:** вкладка **«Файлы»** с экспортом проекта и изолированный `WebView`-рендер для **HTML / React JSX / SVG** (режимы **Телефон 360dp** и **Полный экран**).
- **Google Search Grounding** с кликабельными источниками, **URL Context**, **Python Sandbox** и **Function Calling**.
- Голосовая диктовка (`SpeechRecognizer`) с переключателем **AUTO / RU / EN** и озвучка ответов (`TextToSpeech`).

</td>
</tr>
<tr>
<td width="50%" valign="top">

### Изображения AI (Nano Banana 2.1 / Pro / Lite)
- Генерация по тексту и мультимодальная правка изображений (`image-to-image`) через **Photo Picker** и камеру.
- Настройка соотношения сторон (`1:1`, `16:9`, `9:16`, `4:3`, `3:4`), разрешения (**1K / 2K / 4K**) и стилевых пресетов.
- Встроенная **Галерея медиафайлов** с полноэкранным просмотром, сохранением (`MediaStore`) и отправкой.

</td>
<td width="50%" valign="top">

### Дизайн M3 Expressive × Android 17 (v1.8)
- **Zero-Blur Performance Engine (120 FPS):** отказались от тяжелых `RenderEffect`-блюров в пользу легких тональных слоев на OLED-черном фоне **Obsidian Black** (`#050609`) и динамических палитр **Material You (Monet)**.
- **Премиальная типографика:** нативный **Google Sans** (400–700, кириллица и латиница) для всего интерфейса и **JetBrains Mono** для кода и метрик.
- **Единая пружинная физика (`MotionTokens.kt`):** плавный morphing скругления кнопок и пилюль (`Squircle ↔ Pill`), горизонтальная волна соседних элементов и GPU-трансформации (`graphicsLayer`).
- **Каноничная адаптация под планшеты:** боковая панель `NavigationRail` на экранах `840dp+`, двухпанельный стартовый экран (`780dp+`) и двухколоночная сетка карточек.

</td>
</tr>
</table>

---

## Модели Firebase Spark и режимы работы

| Режим | Модели | Назначение |
| :--- | :--- | :--- |
| **Чат** | `gemini-4-hydrogen`, `gemini-helium`, `gemini-3.8-flash`, `gemini-3.5-flash-lite` | Потоковый диалог, шаги рассуждений (*Thinking*), Tools, HTML/SVG-превью и мультимодальные файлы |
| **Приложения** | Любая текстовая модель Gemini | Режим **AI Studio Build**: многофайловая генерация под **React**, **Android**, **Node.js** и **Web** |
| **Сравнить A/B** | Любая пара моделей Gemini | Параллельная генерация двух ответов и сохранение лучшего кандидата в историю |
| **JSON** | Любая текстовая модель Gemini | Строгий `application/json` по визуально настроенной пользовательской схеме |
| **Фото AI** | `gemini-nano-banana-2.1`, `gemini-3-pro-image`, `gemini-3.1-flash-lite-image` | Генерация 1K–4K изображений и редактирование фото со стилевыми пресетами |

---

## Сайт-презентация (`/docs`)

Статический одностраничный лендинг проекта находится в [`docs/index.html`](docs/index.html) и готов для публикации через **GitHub Pages** (`Settings → Pages → Deploy from a branch → main /docs`):
- Живой переключатель палитр **Material You Monet** (`Sapphire`, `Plum`, `Emerald`, `Coral`) + **Dark / Light** тема.
- Переключатель языка интерфейса **RU / EN**.
- Интерактивное превью Android-смартфона с переключением режимов (`Chat`, `App Builder`, `Compare A/B`, `Photo AI 4K`), Bento-сетка возможностей, таблица квот, раскрывающийся FAQ и хаб скачивания APK.

---

## База знаний и FAQ

<details>
<summary><strong>Нужен ли собственный GEMINI_API_KEY для работы приложения?</strong></summary>
<br />
Нет. Все запросы к Gemini и Nano Banana выполняются через <strong>Firebase AI Logic</strong> под защитой <strong>Firebase App Check</strong>. Хранить API-ключ на устройстве не требуется.
</details>

<details>
<summary><strong>Почему на некоторых сборках не работает вход через Google?</strong></summary>
<br />
Google Sign-In (<code>CredentialManager</code>) и App Check проверяют цифровой отпечаток <strong>SHA-1</strong> подписи APK. Для сборок через GitHub Actions необходимо добавить секрет <code>DEBUG_KEYSTORE_BASE64</code>, чтобы APK подписывался ключом с зарегистрированным отпечатком <code>7D:D1:B7:FF:76:59:6F:39:2E:A7:C4:AC:82:66:BB:A5:99:5D:47:D7</code>. Внутри экрана входа и Профиля доступна встроенная панель диагностики SHA-1 и App Check.
</details>

<details>
<summary><strong>Как работает оптимизация 120 FPS без эффекта размытия?</strong></summary>
<br />
В версии <strong>v1.8</strong> тяжелые размытия поверх ленты заменены на высококонтрастные тональные поверхности Material 3 и чисто-черный OLED-фон, а вся кинетика (изменение радиуса углов, горизонтальная волна соседних кнопок и индикаторы) выполняется в GPU-фазе отрисовки (<code>graphicsLayer</code>) без лишних перерисовок.
</details>

<details>
<summary><strong>Как безопасно устроен Live Preview для HTML, React и SVG?</strong></summary>
<br />
Встроенный просмотрщик <code>WebView</code> работает в изолированной песочнице с отключенным доступом к локальным файлам (<code>allowFileAccess = false</code>, <code>allowContentAccess = false</code>) и блокировкой смешанного контента, поддерживая превью в формате <strong>Телефон 360dp</strong> и <strong>Полный экран</strong>.
</details>

---

## Архитектура проекта

```text
app/src/main/java/com/example/
├── MainActivity.kt                         # App Check, Edge-to-Edge, тема и роутинг Auth / Workspace
├── auth/
│   └── GoogleAuthHelper.kt                 # Google Sign-In (CredentialManager), диагностика SHA-1 и выход
├── security/
│   └── AppCheckInitializer.kt              # Инициализация и самовосстановление Firebase App Check
├── model/
│   └── StudioModels.kt                     # Модели, конфигурации, JSON-схемы, Tools, переменные и пресеты
├── data/
│   ├── GeminiStudioRepository.kt           # Streaming Gemini, Structured JSON, Tools, Token Counter и Imagen
│   ├── StudioCloudRepository.kt            # Атомарная синхронизация сессий и сообщений в Cloud Firestore
│   ├── StudioToolsEngine.kt                # Движок встроенных и пользовательских Function Calling инструментов
│   ├── CodeSnippetGenerator.kt             # Экспорт кода: Kotlin, Python, JS (@google/genai), cURL
│   ├── ThemePreferencesRepository.kt       # DataStore настроек интерфейса, языка, TTS и пресетов
│   └── FirestoreErrorHandler.kt            # Диагностика и перевод ошибок Firestore
├── media/
│   ├── AttachmentLoader.kt                 # Фото, документы (PDF/TXT/CSV/JSON), аудио и запись голоса
│   ├── LocalMediaCache.kt                  # Локальный кеш изображений, экспорт в Галерею и Share
│   └── SpeechAndTtsHelper.kt               # Распознавание речи (SpeechRecognizer) и синтез речи (TextToSpeech)
└── ui/
    ├── i18n/
    │   └── StudioStrings.kt                # Локализация интерфейса (RU, EN, UK, DE, ES + System)
    ├── theme/
    │   ├── Color.kt                        # Палитры Material You, OLED Obsidian и акценты M3
    │   ├── ExpressiveShapes.kt             # Органические формы (Clover, ScallopFlower, Cookie7, Starburst, Squircle)
    │   ├── Type.kt                         # Локальная типографика Google Sans + JetBrains Mono
    │   └── MotionTokens.kt                 # Пружинная физика, morphing-компоненты и wave-модификаторы
    ├── AuthScreen.kt                       # Экран входа Google с диагностикой SHA-1 и адаптацией под планшеты
    ├── StudioWorkspaceScreen.kt            # Основное рабочее пространство, NavigationRail и композер
    ├── StudioPreviewSheet.kt               # AI Studio Live Preview (Обзор проекта, WebView HTML/SVG, Код)
    ├── StudioMessageComponents.kt          # Лента сообщений, Compare A/B, Think-шаги, Tools и стартовые карточки
    ├── StudioSidebar.kt                    # Сайдбар истории чатов, закрепление, поиск и пресеты
    ├── StudioDialogsAndSheets.kt           # Панель параметров запуска, профиль, квоты и настройки
    ├── StudioPowerSheets.kt                # Few-Shot примеры и конструктор Function Calling
    ├── StudioExtraSheets.kt                # Экспорт кода API, JSON Schema Builder и просмотр фото
    ├── StudioGalleryAndInspectorSheets.kt  # Медиагалерея и Raw-инспектор ответа модели
    ├── MarkdownRenderer.kt                 # Подсветка кода с кнопкой Live Preview, таблицы GFM и цитаты
    └── StudioViewModel.kt                  # Состояние студии, очереди генерации и синхронизации
```

---

## Сборка и настройка GitHub Actions

### Автоматическая сборка Debug APK (`Settings → Secrets and variables → Actions`)

Workflow [`.github/workflows/build-apk.yml`](.github/workflows/build-apk.yml) автоматически собирает **Debug APK** на каждом `push` / `pull_request` и прикрепляет его к артефактам сборки. Для работы Google Sign-In добавьте секреты:

| Секрет | Обязательность | Описание |
| :--- | :--- | :--- |
| `DEBUG_KEYSTORE_BASE64` | **Рекомендуется** | Содержимое файла `debug.keystore.base64` в одну строку Base64. Обеспечивает подпись APK с зарегистрированным в Firebase SHA-1 (`7D:D1:B7:FF:76:59:6F:39:2E:A7:C4:AC:82:66:BB:A5:99:5D:47:D7`). |
| `GOOGLE_SERVICES_JSON` | Опционально | Содержимое `app/google-services.json`, если файл конфигурации не хранится в репозитории. |

### Подписанная Release-сборка

1. **Создайте release-ключ (`my-upload-key.jks`):**
   ```bash
   keytool -genkey -v -keystore my-upload-key.jks -alias upload -keyalg RSA -keysize 2048 -validity 10000
   base64 -w 0 my-upload-key.jks > upload-keystore.base64
   ```
   *(Не добавляйте `.jks` в Git! Сохраните ключ и пароли отдельно.)*
2. **Добавьте SHA-1 и SHA-256 релизного ключа в Firebase Console** для пакета `com.aistudio.client.kmvxqp`:
   ```bash
   keytool -list -v -keystore my-upload-key.jks -alias upload
   ```
3. **Укажите Release-секреты в GitHub Actions:** `KEYSTORE_BASE64`, `STORE_PASSWORD`, `KEY_PASSWORD`.
4. **Запустите сборку:** соберите `./gradlew assembleRelease` или создайте релизный тег (`git tag v1.8.0 && git push origin v1.8.0`).

### Локальная сборка и тесты

```bash
# Сборка Debug APK
./gradlew assembleDebug

# Модульные тесты бизнес-логики, парсеров, wave-физики и лимитов
./gradlew :app:testDebugUnitTest --tests "com.example.StudioLogicUnitTest"

# Тесты правил безопасности Cloud Firestore (требуется Firebase Emulator)
firebase emulators:exec --only firestore "node --test firestore.test.js"
```

---

## Приватность и безопасность

- **Без API-ключей Gemini в клиенте:** все запросы к ИИ проходят через **Firebase AI Logic** под защитой **Firebase App Check**.
- **Безопасный Live Preview:** `WebView` работает в изолированном режиме без доступа к локальным файлам (`allowFileAccess = false`, `allowContentAccess = false`, блокировка mixed-content).
- **Минимум разрешений:** выбор изображений реализован через системный **Photo Picker**, а `RECORD_AUDIO` запрашивается только при диктовке или голосовой записи.
- **Zero-trust в Firestore:** правила `firestore.rules` ограничивают чтение и запись строго владельцем (`request.auth.uid == userId`).
