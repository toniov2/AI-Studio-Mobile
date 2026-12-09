<div align="center">

<img src="app/src/main/res/drawable/ic_studio_mark.png" width="104" height="104" alt="AI Studio Icon" />

# AI Studio for Android

**Нативный мобильный клиент Google AI Studio на Kotlin и Jetpack Compose**

[![Kotlin](https://img.shields.io/badge/Kotlin-2.4-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![Android API](https://img.shields.io/badge/API-24%2B%20(Target%2036)-3DDC84?style=flat-square&logo=android&logoColor=white)](https://developer.android.com)
[![Firebase AI Logic](https://img.shields.io/badge/Firebase-AI%20Logic%20%26%20Firestore-FFCA28?style=flat-square&logo=firebase&logoColor=black)](https://firebase.google.com)

Полнофункциональное рабочее пространство для работы с моделями **Gemini** и **Nano Banana 2.1**: потоковый чат, мультимодальные вложения, генерация изображений, строгий JSON по схеме, экспорт кода и облачная синхронизация через Google-аккаунт.

</div>

---

## Возможности

<table>
<tr>
<td width="50%" valign="top">

### Чат и студия промптов
- Выбор моделей **Gemini 4 Hydrogen**, **4 Argon**, **3.8 Flash** и **3.5 Flash-Lite**
- Настройка **System Instructions**, **Temperature** (`0.0 – 2.0`) и **Thinking Level** (`MINIMAL` / `LOW` / `MEDIUM` / `HIGH`)
- Потоковая генерация с замером времени ответа и автоматическим фоллбэком на `gemini-3.5-flash-lite`
- Встроенные и пользовательские облачные пресеты

</td>
<td width="50%" valign="top">

### Изображения AI (Nano Banana 2.1)
- Генерация по тексту и редактирование прикрепленных фото (`image-to-image`)
- Выбор соотношения сторон: `1:1`, `16:9`, `9:16`, `4:3`, `3:4`
- Миниатюры в сообщениях и полноэкранный просмотр
- Сохранение в Галерею (`MediaStore`), кнопка «Поделиться» (`FileProvider`) и быстрая повторная правка AI

</td>
</tr>
<tr>
<td width="50%" valign="top">

### Структурированный JSON и код
- Принудительный JSON-вывод (`responseMimeType = "application/json"`) по строгому контракту
- Визуальный конструктор схемы полей (`string`, `integer`, `number`, `boolean`, `array<string>`) и готовые шаблоны
- Экспорт текущей конфигурации промпта в **Kotlin**, **Python** и **cURL** в один клик

</td>
<td width="50%" valign="top">

### Голос, Markdown и облако
- Живая голосовая диктовка (`SpeechRecognizer`) и запись аудиозаметок прямо в чат
- Озвучивание ответов модели (`TextToSpeech`, автоопределение RU / EN)
- Подсветка синтаксиса кода, GFM-таблицы, цитаты и списки
- Вход через Google (`CredentialManager`) и синхронизация истории в **Cloud Firestore**

</td>
</tr>
</table>

---

## Поддерживаемые модели и режимы

| Режим | Модель | Назначение |
| :--- | :--- | :--- |
| **Чат** | `gemini-4-hydrogen` / `3.8-flash` / `4-argon` / `3.5-flash-lite` | Потоковый диалог, код, анализ фото, PDF, текста и аудио |
| **JSON** | Любая текстовая модель Gemini | Гарантированный валидный JSON по пользовательской схеме |
| **Фото AI** | `gemini-nano-banana-2.1` | Генерация изображений и мультимодальная правка фото |

---

## Технологический стек

- **UI и дизайн:** Jetpack Compose, Material Design 3, Edge-to-Edge, адаптивная верстка (`ModalNavigationDrawer` / постоянный сайдбар для планшетов `>= 840dp`), светлая / темная / системная темы, шрифты `Plus Jakarta Sans` и `JetBrains Mono`.
- **AI и бэкенд:** Firebase AI Logic (`Firebase.ai`), Firebase App Check, Cloud Firestore (именованная база), Firebase Auth + Jetpack `CredentialManager` (Google Sign-In).
- **Медиа и система:** Android Photo Picker (`PickVisualMedia`), `MediaRecorder`, `SpeechRecognizer`, `TextToSpeech`, DataStore Preferences, Coil, локальный кеш изображений с `FileProvider` и `MediaStore`.

---

## Архитектура проекта

```text
app/src/main/java/com/example/
├── MainActivity.kt                  # App Check, edge-to-edge, тема и роутинг Auth / Workspace
├── auth/
│   └── GoogleAuthHelper.kt          # Google Sign-In (CredentialManager) и выход с очисткой учетных данных
├── security/
│   └── AppCheckInitializer.kt       # Инициализация Firebase App Check (Debug / Play Integrity / reCAPTCHA)
├── model/
│   └── StudioModels.kt              # Модели данных, конфигурации режимов, JSON-схемы и пресеты
├── data/
│   ├── GeminiStudioRepository.kt    # Потоковый чат, Structured JSON и генерация фото Nano Banana 2.1
│   ├── StudioCloudRepository.kt     # Синхронизация сессий, сообщений и пресетов с Cloud Firestore
│   ├── CodeSnippetGenerator.kt      # Генерация сниппетов Kotlin / Python / cURL
│   ├── ThemePreferencesRepository.kt# Хранение выбранной темы в DataStore
│   └── FirestoreErrorHandler.kt     # Диагностика и обработка ошибок Firestore
├── media/
│   ├── AttachmentLoader.kt          # Чтение фото, документов, аудио и запись голоса
│   ├── LocalMediaCache.kt           # Кеширование картинок, экспорт в Галерею и Share Intent
│   └── SpeechAndTtsHelper.kt        # Диктовка SpeechRecognizer и синтез речи TextToSpeech
└── ui/
    ├── AuthScreen.kt                # Минималистичный экран входа через Google
    ├── StudioWorkspaceScreen.kt     # Основное рабочее пространство, переключатель режимов и композер
    ├── StudioMessageComponents.kt   # Лента сообщений, миниатюры фото, озвучивание и стартовые карточки
    ├── StudioSidebar.kt             # История чатов с поиском, готовые и облачные пресеты
    ├── StudioDialogsAndSheets.kt    # Параметры запуска, профили и диалоги
    ├── StudioExtraSheets.kt         # Экспорт кода, конструктор JSON-схемы и полноэкранный просмотр фото
    ├── MarkdownRenderer.kt          # Подсветка синтаксиса кода, таблицы, цитаты и списки
    └── StudioViewModel.kt           # Состояние рабочего пространства и управление потоками
```

---

## Запуск и сборка

### Требования
- Android Studio (рекомендуется актуальная версия с поддержкой AGP 9.1 / Kotlin 2.4)
- Android SDK 36 (минимальная версия Android 7.0 / API 24)
- Настроенный проект Firebase с включенными **Firebase AI Logic**, **Cloud Firestore** и **Authentication (Google)**

### Шаги установки
1. Клонируйте репозиторий и откройте проект в Android Studio.
2. Поместите актуальный `google-services.json` в каталог `app/` (и убедитесь, что указан SHA-1 сертификата).
3. Соберите debug-версию:
   ```bash
   ./gradlew assembleDebug
   ```
4. Проверьте правила безопасности Firestore (требуется Node.js и Firebase Emulator):
   ```bash
   firebase emulators:exec --only firestore "node --test firestore.test.js"
   ```

### Автоматическая сборка APK на GitHub (Actions)
В репозитории настроен workflow [`.github/workflows/build-apk.yml`](.github/workflows/build-apk.yml):
- При каждом `push` в любую ветку, `pull_request` или ручном запуске во вкладке **Actions → Build Android APK** GitHub автоматически восстанавливает `debug.keystore`, собирает `AI-Studio-Android.apk` и сохраняет его в **Artifacts**.
- При создании тега версии (`git tag v1.0.0 && git push origin v1.0.0`) или запуске вручную с флагом `create_release` готовый `AI-Studio-Android.apk` автоматически публикуется во вкладке **Releases**.

---

## Приватность и безопасность

- **Без API-ключей в клиенте:** доступ к моделям Gemini работает через **Firebase AI Logic** и защищен **App Check**.
- **Минимум разрешений:** выбор фото работает через системный **Photo Picker** без разрешений на чтение всей галереи; `RECORD_AUDIO` запрашивается только по действию пользователя для диктовки или голосовой заметки.
- **Изоляция данных в Firestore:** правила `firestore.rules` реализуют модель zero-trust — чтение и запись сессий, сообщений и пресетов доступны строго владельцу (`request.auth.uid == userId`) с валидацией типов и размеров полей.
