<div align="center">

<img src="app/src/main/res/drawable/ic_studio_mark.png" width="104" height="104" alt="AI Studio Minimalist Icon" />

# AI Studio Mobile

**Нативный мобильный клиент Google AI Studio на Kotlin и Jetpack Compose**

[![Kotlin](https://img.shields.io/badge/Kotlin-2.4-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-M3%20Expressive-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![Android API](https://img.shields.io/badge/API-24%2B%20(Target%2036)-3DDC84?style=flat-square&logo=android&logoColor=white)](https://developer.android.com)
[![Firebase AI Logic](https://img.shields.io/badge/Firebase-AI%20Logic%20%26%20Firestore-FFCA28?style=flat-square&logo=firebase&logoColor=black)](https://firebase.google.com)

Полнофункциональное мобильное рабочее пространство Google AI Studio для моделей **Gemini** и **Nano Banana**: потоковый чат с рассуждениями, **Live Preview** проектов и HTML/SVG, **Сравнение A/B**, инструменты (`Google Search`, `URL Context`, `Python`, `Function Calling`), генерация 1K–4K изображений, конструктор JSON-схем, экспорт кода и облачная синхронизация с Google-аккаунтом.

</div>

---

## Возможности

<table>
<tr>
<td width="50%" valign="top">

### Чат, Compare A/B и Reasoning
- Модели **Gemini 4 Hydrogen**, **4 Argon**, **3.8 Flash** и **3.5 Flash-Lite**
- Режим **Сравнить A/B**: одновременный запуск и сравнение двух моделей бок о бок
- Настройка **System Instructions**, **Temperature**, **Top-P**, **Max Tokens**, **Stop Sequences**, **Safety Presets** и **Thinking Level** (с раскрывающимся ходом мыслей)
- Динамические **переменные промпта** (`{{var}}`), **Few-Shot** примеры, **AI-улучшение промпта** с отменой, живой подсчет токенов и ветвление чата (**Fork**)

</td>
<td width="50%" valign="top">

### Инструменты и AI Studio Live Preview
- **Live Preview проекта**: встроенный просмотр активной конфигурации и безопасный `WebView`-рендер для **HTML / CSS / JS / SVG** прямо из чата (режимы **Телефон 360dp** и **Полный экран**)
- **Google Search Grounding** с кликабельными источниками, **URL Context** и встроенное **выполнение Python-кода**
- **Function Calling**: встроенные и пользовательские функции (JSON-схема аргументов + трассировка вызовов в ответах)
- Инспектор каждого сообщения (**Raw**, телеметрия, токены, латентность)

</td>
</tr>
<tr>
<td width="50%" valign="top">

### Изображения AI (Nano Banana 2.1 / Pro / Lite)
- Генерация по тексту и мультимодальная правка фото (`image-to-image`)
- Настройка соотношения сторон (`1:1`, `16:9`, `9:16`, `4:3`, `3:4`), разрешения (**1K / 2K / 4K**) и пресетов стиля
- Встроенная **Галерея медиафайлов**, полноэкранный просмотр, сохранение (`MediaStore`) и отправка

</td>
<td width="50%" valign="top">

### Структурированный JSON, голос и облако
- Принудительный JSON-вывод по визуальному **Конструктору схем** (`string`, `integer`, `number`, `boolean`, `array`) и готовым шаблонам
- Экспорт конфигурации в **Kotlin**, **Python**, **JavaScript (`@google/genai`)** и **cURL**
- Голосовая диктовка (`SpeechRecognizer`), аудиозаметки, озвучка (`TextToSpeech`), поиск по чатам и синхронизация с **Cloud Firestore**

</td>
</tr>
</table>

---

## Поддерживаемые модели и режимы

| Режим | Модели | Назначение |
| :--- | :--- | :--- |
| **Чат** | `gemini-4-hydrogen`, `gemini-4-argon`, `gemini-3.8-flash`, `gemini-3.5-flash-lite` | Потоковый диалог, Think-шаги, Tools, HTML/SVG-превью и мультимодальные файлы |
| **Сравнить A/B** | Любая пара моделей Gemini | Параллельная генерация и выбор лучшего ответа в историю |
| **JSON** | Любая текстовая модель Gemini | Строгий `application/json` по пользовательской схеме |
| **Фото AI** | `gemini-nano-banana-2.1`, `gemini-3-pro-image`, `gemini-3.1-flash-lite-image` | Генерация 1K–4K изображений и редактирование фото со стилевыми пресетами |

---

## Дизайн и анимации

- **Минималистичная адаптивная иконка** с чистой геометрической искрой на глубоком фоне `#090D18`.
- **Android 17 / Material 3 Expressive Motion (`MotionTokens.kt`)**: физические пружины (`spring`), тактильный отклик кнопок (`expressivePress`), поочередное появление карточек, морфинг кнопок и экранов, вращающиеся шевроны, анимированные градиентные рамки **Gemini Aurora** и пульсирующие индикаторы генерации.
- **Адаптивность:** телефоны, складные устройства и планшеты (постоянный сайдбар от `840dp` и инспектор параметров от `1120dp`, светлая / темная / системная темы, шрифты `Plus Jakarta Sans` и `JetBrains Mono`).

---

## Архитектура проекта

```text
app/src/main/java/com/example/
├── MainActivity.kt                         # App Check, Edge-to-Edge, тема и роутинг Auth / Workspace
├── auth/
│   └── GoogleAuthHelper.kt                 # Google Sign-In (CredentialManager), диагностика SHA-1 и выход
├── security/
│   └── AppCheckInitializer.kt              # Инициализация Firebase App Check
├── model/
│   └── StudioModels.kt                     # Модели, конфигурации, JSON-схемы, Tools, переменные и пресеты
├── data/
│   ├── GeminiStudioRepository.kt           # Streaming Gemini, Structured JSON, Tools, Token Counter и Imagen
│   ├── StudioCloudRepository.kt            # Синхронизация сессий, сообщений, настроек и пресетов в Firestore
│   ├── StudioToolsEngine.kt                # Движок встроенных и пользовательских Function Calling инструментов
│   ├── CodeSnippetGenerator.kt             # Экспорт кода: Kotlin, Python, JS (@google/genai), cURL
│   ├── ThemePreferencesRepository.kt       # DataStore настроек интерфейса, TTS и пресетов
│   └── FirestoreErrorHandler.kt            # Диагностика и перевод ошибок Firestore
├── media/
│   ├── AttachmentLoader.kt                 # Фото, документы (PDF/TXT/CSV/JSON), аудио и запись голоса
│   ├── LocalMediaCache.kt                  # Локальный кеш изображений, экспорт в Галерею и Share
│   └── SpeechAndTtsHelper.kt               # Распознавание речи (SpeechRecognizer) и синтез речи (TextToSpeech)
└── ui/
    ├── theme/                              # Color.kt, Theme.kt, Type.kt и MotionTokens.kt
    ├── AuthScreen.kt                       # Экран входа Google с диагностикой SHA-1 и живой анимацией
    ├── StudioWorkspaceScreen.kt            # Основное рабочее пространство, режимы и композер
    ├── StudioPreviewSheet.kt               # AI Studio Live Preview (Обзор проекта, WebView HTML/SVG, Код)
    ├── StudioMessageComponents.kt          # Лента сообщений, Compare A/B, Think-шаги, Tools и стартовые карточки
    ├── StudioSidebar.kt                    # Сайдбар истории чатов, закрепление, поиск и пресеты
    ├── StudioDialogsAndSheets.kt           # Панель параметров запуска, аккаунт, переименование и диалоги
    ├── StudioPowerSheets.kt                # Few-Shot примеры и конструктор Function Calling
    ├── StudioExtraSheets.kt                # Экспорт кода API, JSON Schema Builder и просмотр фото
    ├── StudioGalleryAndInspectorSheets.kt  # Медиагалерея и Raw-инспектор ответа модели
    ├── MarkdownRenderer.kt                 # Подсветка кода с кнопкой Live Preview, таблицы GFM и цитаты
    └── StudioViewModel.kt                  # Состояние студии, очереди генерации и синхронизации
```

---

## Сборка и настройка GitHub Actions

### Секреты репозитория (GitHub → Settings → Secrets and variables → Actions)

Workflow [`.github/workflows/build-apk.yml`](.github/workflows/build-apk.yml) автоматически собирает **Debug APK** на каждом `push` / `pull_request`. Чтобы вход через Google работал в APK, собранном на серверах GitHub, добавьте секрет:

| Секрет | Обязательность | Описание |
| :--- | :--- | :--- |
| `DEBUG_KEYSTORE_BASE64` | **Рекомендуется** | Содержимое файла `debug.keystore.base64` (в одну строку Base64). Гарантирует подпись APK с зарегистрированным в Firebase SHA-1 (`7D:D1:B7:FF:76:59:6F:39:2E:A7:C4:AC:82:66:BB:A5:99:5D:47:D7`). Без него GitHub сгенерирует временный ключ с другим SHA-1, и Google Sign-In не пройдет. |
| `GOOGLE_SERVICES_JSON` | Опционально | Содержимое `app/google-services.json`. Используется автоматически, если файл `app/google-services.json` не закоммичен в репозиторий. |

> [!NOTE]
> API-ключ `GEMINI_API_KEY` и пароли release-хранилища (`STORE_PASSWORD`, `KEY_PASSWORD`) для сборки Debug APK не требуются: доступ к Gemini работает через **Firebase AI Logic** и **App Check**.

### Локальная сборка и тесты

```bash
# Сборка Debug APK
./gradlew assembleDebug

# Модульные тесты бизнес-логики, парсеров и превью
./gradlew :app:testDebugUnitTest --tests com.example.StudioLogicUnitTest --tests com.example.ExampleUnitTest

# Тесты правил безопасности Cloud Firestore (требуется Firebase Emulator)
firebase emulators:exec --only firestore "node --test firestore.test.js"
```

---

## Приватность и безопасность

- **Без API-ключей Gemini в клиенте:** все запросы к ИИ проходят через **Firebase AI Logic** под защитой **Firebase App Check**.
- **Безопасный Live Preview:** встроенный `WebView` работает в изолированном режиме без доступа к локальным файлам (`allowFileAccess = false`, `allowContentAccess = false`, блокировка mixed-content).
- **Минимум разрешений:** выбор фото работает через системный **Photo Picker**; разрешение `RECORD_AUDIO` запрашивается только при диктовке или записи голоса.
- **Zero-trust в Firestore:** правила `firestore.rules` ограничивают чтение и запись строго владельцем (`request.auth.uid == userId`).
