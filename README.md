<div align="center">

<img src="app/src/main/res/drawable/ic_studio_mark.png" width="104" height="104" alt="AI Studio Minimalist Icon" />

# AI Studio Mobile

**Нативный мобильный клиент Google AI Studio на Kotlin и Jetpack Compose**

[![Kotlin](https://img.shields.io/badge/Kotlin-2.4-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-M3%20Expressive-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![Android API](https://img.shields.io/badge/API-24%2B%20(Target%2036)-3DDC84?style=flat-square&logo=android&logoColor=white)](https://developer.android.com)
[![Firebase AI Logic](https://img.shields.io/badge/Firebase-AI%20Logic%20%26%20Firestore-FFCA28?style=flat-square&logo=firebase&logoColor=black)](https://firebase.google.com)

Полнофункциональное мобильное рабочее пространство Google AI Studio для моделей **Gemini** и **Nano Banana**: потоковый чат с рассуждениями, **AI Studio Build** (создание многофайловых приложений **React**, **Android**, **Node.js**, **Web**), **Live Preview** проектов и HTML/React/SVG, **Сравнение A/B**, инструменты (`Google Search`, `URL Context`, `Python`, `Function Calling`), генерация 1K–4K изображений, конструктор JSON-схем и облачная синхронизация с Google-аккаунтом.

</div>

---

## Возможности

<table>
<tr>
<td width="50%" valign="top">

### Чат, Compare A/B и Лимиты Spark
- Модели **Gemini 4 Hydrogen**, **3.8 Flash** и **3.5 Flash-Lite** (работают на бесплатном тарифе **Firebase Spark** без платной подписки)
- Локальный трекер лимитов **Spark Quota**: наглядный индикатор остатка запросов в день (**RPD**), в минуту (**RPM**) и токенов в шапке и профиле
- Режим **Сравнить A/B**, настройка **System Instructions**, **Temperature**, **Top-P**, **Max Tokens**, **Stop Sequences**, **Safety Presets**, **Thinking Level**, переменные `{{var}}`, **Few-Shot**, ветвление (**Fork**) и **Закладки** ответов

</td>
<td width="50%" valign="top">

### Инструменты, AI Studio Build и Live Preview
- **AI Studio Build (Приложения):** генерация готовых многофайловых проектов на **React**, **Android (Kotlin + Jetpack Compose)**, **Node.js (Express)** и **Web (HTML5/CSS/JS)** с быстрым выбором стека и шаблонами
- **Обозреватель файлов и Live Preview:** вкладка **«Файлы»** для просмотра всех сгенерированных файлов и экспорта проекта, а также изолированный `WebView`-рендер для **HTML / React JSX / SVG** (режимы **Телефон 360dp** и **Полный экран**)
- **Google Search Grounding** с кликабельными источниками, **URL Context**, **выполнение Python-кода** и **Function Calling**
- Одна универсальная кнопка голосовой диктовки речи (`SpeechRecognizer`) с переключателем языка (**AUTO / RU / EN**)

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

### Аккаунты, Стабильность и Облако
- **Мультиаккаунт Google:** сохранение списка аккаунтов и мгновенное переключение/добавление без потери сессии при отмене
- **Самовосстанавливающийся App Check:** автоматическое обновление токена при ошибке `403`, очистка поврежденного кеша токенов и встроенная панель диагностики в Профиле
- Конструктор **JSON-схем**, экспорт кода (**Kotlin / Python / JS / cURL**), озвучка (`TextToSpeech`), поиск по чатам и облачная синхронизация в **Cloud Firestore**

</td>
</tr>
</table>

---

## Поддерживаемые модели и режимы

| Режим | Модели | Назначение |
| :--- | :--- | :--- |
| **Чат** | `gemini-4-hydrogen`, `gemini-3.8-flash`, `gemini-3.5-flash-lite` | Потоковый диалог, Think-шаги, Tools, HTML/SVG-превью и мультимодальные файлы |
| **Приложения** | Любая текстовая модель Gemini | Режим **AI Studio Build**: многофайловая генерация под **React**, **Android**, **Node.js** и **Web** |
| **Сравнить A/B** | Любая пара моделей Gemini | Параллельная генерация и выбор лучшего ответа в историю |
| **JSON** | Любая текстовая модель Gemini | Строгий `application/json` по пользовательской схеме |
| **Фото AI** | `gemini-nano-banana-2.1`, `gemini-3-pro-image`, `gemini-3.1-flash-lite-image` | Генерация 1K–4K изображений и редактирование фото со стилевыми пресетами |

---

## Дизайн и стабильность (v1.6 PixelPlay × Android 17)

- **Уточненная адаптивная иконка:** компактная плавная искра Gemini на глубоком фоне `#08101D`.
- **Чистый экран входа (`AuthScreen`):** переработан в эстетике Android 17 / Material You без лишних обоев и рамок — плавающий значок `ic_studio_mark`, типографика дисплейного уровня, морфящиеся карточки возможностей и стадиум-кнопка Google Sign-In.
- **PixelPlay × Android 17 Expressive UI:**
  - **Главный экран Студии:** верхний бейдж `β v1.6 • Spark`, полка быстрого запуска **AI Studio Build** (`React / Android / Node.js / Web`), живой коллаж геометрических фигур, пастельный баннер квот и капсульные стартовые строки.
  - **Живая физика (`MotionTokens.kt` & `ExpressiveShapes.kt`):** пружинный отклик `jellySpring`, соседний отскок кнопок `neighborBounce`, левитирующие бейджи `floatingDrift`, анимированный голосовой эквалайзер и плавные `AnimatedContent`-переходы.
- **Системные цвета Material You + Aurora Blur:** полная поддержка динамической палитры (`dynamicColorScheme`) из обоев устройства и отключаемый эффект фонового размытия (`Aurora Blur`, API 31+).
- **Надежная работа клавиатуры на планшетах и телефонах:** на Android 11+ (`API 30+`) используется `SOFT_INPUT_ADJUST_NOTHING` с единым отступом `WindowInsets.ime` и отсечением `clipToBounds` — верхняя панель и интерфейс никогда не уезжают за верхнюю границу экрана, а композер ровно прилегает к клавиатуре без черных зазоров.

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

### Сборка тестового Debug APK (GitHub → Settings → Secrets and variables → Actions)

Workflow [`.github/workflows/build-apk.yml`](.github/workflows/build-apk.yml) автоматически собирает **Debug APK** на каждом `push` / `pull_request`. Чтобы вход через Google работал в APK, собранном на серверах GitHub, добавьте секрет:

| Секрет | Обязательность | Описание |
| :--- | :--- | :--- |
| `DEBUG_KEYSTORE_BASE64` | **Рекомендуется** | Содержимое файла `debug.keystore.base64` (в одну строку Base64). Гарантирует подпись APK с зарегистрированным в Firebase SHA-1 (`7D:D1:B7:FF:76:59:6F:39:2E:A7:C4:AC:82:66:BB:A5:99:5D:47:D7`). Без него GitHub сгенерирует временный ключ с другим SHA-1, и Google Sign-In не пройдет. |
| `GOOGLE_SERVICES_JSON` | Опционально | Содержимое `app/google-services.json`. Используется автоматически, если файл `app/google-services.json` не закоммичен в репозиторий. |

> [!NOTE]
> API-ключ `GEMINI_API_KEY` для работы приложения не требуется: доступ к Gemini работает через **Firebase AI Logic** и **App Check**.

### Как выложить финальную подписанную Release-сборку (после завершения тестов)

Когда тестирование Debug-сборки будет полностью завершено, для публикации финального **Release APK / AAB** выполните следующие шаги:

1. **Создайте собственный release-ключ (`my-upload-key.jks`):**
   ```bash
   keytool -genkey -v -keystore my-upload-key.jks -alias upload -keyalg RSA -keysize 2048 -validity 10000
   base64 -w 0 my-upload-key.jks > upload-keystore.base64
   ```
   *(Не коммитьте `.jks` в Git! Сохраните файл и пароли в надежном месте.)*
2. **Узнайте SHA-1 и SHA-256 релизного ключа и добавьте их в Firebase:**
   ```bash
   keytool -list -v -keystore my-upload-key.jks -alias upload
   ```
   В **Firebase Console → Project Settings → Android App (`com.aistudio.client.kmvxqp`)** добавьте новый **SHA-1** и **SHA-256** (иначе в Release APK не заработает Google Sign-In и App Check/reCAPTCHA).
3. **Добавьте Release-секреты в GitHub (`Settings → Secrets and variables → Actions`):**
   - `KEYSTORE_BASE64` — содержимое `upload-keystore.base64` в одну строку;
   - `STORE_PASSWORD` — пароль хранилища (keystore password);
   - `KEY_PASSWORD` — пароль ключа с алиасом `upload`.
4. **Запустите Release-сборку:** добавьте workflow/шаг `assembleRelease` / `bundleRelease` с декодированием `KEYSTORE_BASE64` в `KEYSTORE_PATH` и создайте релизный тег (`git tag v1.5.0 && git push origin v1.5.0`) либо выполните локально `./gradlew assembleRelease`.

### Локальная сборка и тесты

```bash
# Сборка Debug APK
./gradlew assembleDebug

# Модульные тесты бизнес-логики, парсеров и лимитов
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
