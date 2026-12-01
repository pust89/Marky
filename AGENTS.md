# Marky

## Что мы делаем

Marky — локальное приложение заметок в Markdown для Android и iOS. Человек пишет заметку в Markdown, читает её уже оформленной и быстро находит любую заметку через поиск. Приложение работает полностью офлайн: без аккаунта, без сервера, без синхронизации. Одну заметку можно импортировать или экспортировать как обычный файл `.md`.

**Спецификация (источник правды о поведении):** https://markdown-editor.notion.site/

Области фич:

- **Заметки** — создание, автосохранение, список по времени последнего изменения, закрепление, удаление с подтверждением.
- **Запись в Markdown** — текстовый редактор, панель форматирования над клавиатурой, переключение правка/просмотр, интерактивный просмотр (отметки в чеклистах, открытие ссылок).
- **Поиск** — полнотекст по заголовкам и тексту, совпадения в заголовке выше, фрагменты с подсветкой.
- **Импорт и экспорт** — один файл `.md` за раз.
- **Общее** — примеры заметок при первом запуске, светлая и тёмная тема по системе, понятные пустые состояния.

Экраны: список заметок (главный), заметка, поиск и диалог подтверждения удаления.

Всё из раздела спецификации «Out of scope» не делаем: аккаунты, синхронизация, ссылки между заметками, массовый импорт и экспорт, вложения, шаблоны, история версий, теги, папки, шифрование.

## Никогда не додумывай

- Не выдумывай поведение продукта, UI и требования, которых нет в спецификации или в дизайнах.
- Если что-то неясно или отсутствует, остановись и спроси, прежде чем это строить.
- Если без маленького допущения нельзя продолжить, сделай его и в конце ответа выпиши под заголовком **«Сделанные допущения»**: что принято, зачем и какая была альтернатива. Решает пользователь.

## Дизайн — единственный источник правды для UI

Дизайн-система называется Field и лежит в `design/field/` (открой HTML в браузере или прочитай исходник):

- `design/field/index.html` — дизайн-система Field: цветовые токены (светлая и тёмная тема), типографика (Figtree для интерфейса и текста, IBM Plex Mono только для кода), отступы, иконки, компоненты и стили узлов Markdown. Экраны собраны только из того, что есть на этой странице.
- `design/field/styles.css` — сырые значения токенов.
- `design/field/list.html`, `design/field/note.html`, `design/field/search.html` — экраны: список заметок, просмотр заметки, поиск.
- `design/directions.html` — старые черновики трёх направлений. Это не образец.

Правила:

- UI не выдумывать. Экран, компонент, состояние, цвет, размер и шрифт берутся из этих дизайнов.
- Код фич не использует стоковые компоненты Material или Compose и их оформление по умолчанию. Только компоненты из `:core:designsystem`, собранные по этим дизайнам.
- Material 3 допустим только как внутренняя основа компонентов `:core:designsystem`, переоформленных точно под дизайн.
- Если нужного экрана, состояния, компонента, иконки или токена в дизайнах нет, сообщи об этом и спроси, как поступить.

## Целевая структура модулей

Репозиторий пока остаётся шаблоном KMP (`:shared`, `:androidApp`, `iosApp/`). Целевая раскладка — по скиллу `kmp-module-structure`: `:shared` становится `:composeApp`, настройка Gradle переезжает в convention plugins в `build-logic`. Перед добавлением модуля прочитай этот скилл.

| Модуль | Содержимое |
|---|---|
| `:composeApp` | Оболочка приложения: nav host, старт Koin, подключение темы, iOS `MainViewController` |
| `:androidApp` | Тонкая Android-оболочка: Activity, манифест |
| `iosApp/` | Только точка входа Xcode |
| `:core:domain` | Модель `Note`, интерфейсы репозиториев, `Result` / `DataError` |
| `:core:database` | Room: база, сущности, DAO |
| `:core:data` | Реализации репозиториев, мапперы |
| `:core:files` | Свой выбор и сохранение файла `.md` для импорта и экспорта (`expect`/`actual`: Storage Access Framework на Android, `UIDocumentPickerViewController` на iOS) |
| `:core:presentation` | `UiText`, `ObserveAsEvents`, общие помощники UI |
| `:core:designsystem` | Тема, токены, шрифты, объект иконок, все переиспользуемые компоненты, компоненты отрисовки Markdown |
| `:feature:notes:{domain,data,presentation}` | Список заметок, экран заметки (правка/просмотр, панель), закрепление, удаление, импорт и экспорт |
| `:feature:search:{domain,data,presentation}` | Экран поиска |

`:core:files` — отдельный модуль намеренно: это переиспользуемая логика, которую могла бы дать библиотека, но мы хотим полный контроль. Фичи ходят в него только через интерфейс.

Правила:

- `presentation` → `domain` ← `data`. Domain не зависит ни от чего, кроме `:core:domain`.
- Фичи не зависят друг от друга. Код, нужный двум и более фичам, уходит в модуль `core`.
- Строки, картинки и шрифты — ресурсы Compose Multiplatform в `composeResources/` модуля-владельца. Пользовательский текст в коде не хардкодить.

## Модули сейчас: shared, androidApp, iosApp

Gradle-модуля с именем `app` в репозитории нет. В [`settings.gradle.kts`](settings.gradle.kts) подключены только `:androidApp` и `:shared`. `iosApp/` — проект Xcode, не модуль Gradle. Пока общий UI не разложен по `:composeApp` и фичам, роль общего приложения выполняет `:shared`.

Связи:

- `:shared` — библиотека Kotlin Multiplatform с Compose UI в `commonMain`. Таргеты: Android, `iosArm64`, `iosSimulatorArm64`. Для iOS собирает статический фреймворк `Shared`. Точка входа UI для iOS — `MainViewController`.
- `:androidApp` зависит только от `:shared` (`implementation(project(":shared"))`). Это тонкое Android-приложение: Activity, манифест, `applicationId` `com.pustovit.marky`. Общий интерфейс здесь не пишется.
- `iosApp/` не зависит от `:androidApp`. SwiftUI-оболочка (`iOSApp` → `ContentView`) встраивает `MainViewController` из фреймворка `Shared` и на этом заканчивается.
- `:androidApp` и `iosApp/` друг друга не знают. Общий код и общий UI идут только через `:shared`.

```
iosApp (Xcode)  --фреймворк Shared-->  :shared  <--implementation--  :androidApp
```

Когда раскладка дойдёт до целевой, `:shared` переименовывается в `:composeApp`. `:androidApp` и `iosApp/` остаются оболочками и начинают зависеть от `:composeApp` так же, как сейчас зависят от `:shared`.

## Соглашения

Версии из [`gradle/libs.versions.toml`](gradle/libs.versions.toml):

- Kotlin `2.4.21`
- Android Gradle Plugin `9.1.1`
- Compose Multiplatform `1.12.2` (`org.jetbrains.compose`)
- Material 3 `1.12.0-alpha03`
- `compileSdk` и `targetSdk` — 37, `minSdk` — 24
- JVM target — 11

Новую библиотеку, которой нет в разделе «Стек», сначала согласовать с пользователем. Номер версии не выдумывать: если артефакта нет в каталоге, остановись и спроси.

### Compose BOM

AndroidX Compose BOM (`androidx.compose:compose-bom`) в каталоге нет. Версии общего UI задаёт Compose Multiplatform `1.12.2`: runtime, foundation, ui, resources и tooling берутся с `version.ref = composeMultiplatform`. Material 3 закреплён отдельно.

BOM из скилла `kmp-module-structure` относится только к чистому Android-модулю оболочки, когда появится convention plugin `android.application.compose`. Пока этого плагина нет, BOM в проект не добавлять.

### Навигация

- Типобезопасные маршруты: `@Serializable` object или data class, KotlinX Serialization.
- Один граф навигации на фичу, в её модуле `presentation`.
- Графы собираются в общем модуле (`:shared`, после переименования — `:composeApp`), внутри общего `App()`.
- Внутри фичи граф получает `NavController`. Между фичами — только колбэки, чтобы фичи не зависели друг от друга.
- В общем коде артефакт `org.jetbrains.androidx.navigation:navigation-compose`. Координату `androidx.navigation:navigation-compose` в `commonMain` не подключать. Импорты остаются `androidx.navigation.*`.
- Подробности — в скилле `kmp-navigation`.

### Внедрение зависимостей

Подход — Koin.

- Один модуль Koin на слой фичи, и только если в слое есть что предоставлять.
- Модули собираются в общем модуле (`:shared` / `:composeApp`), не внутри фичи.
- Общие определения — в `commonMain`. То, что есть только на платформе (путь к файлу, билдер Room, `Context`), — модуль `expect`/`actual`.
- ViewModel в корневом composable берётся через `koinViewModel()`.
- Старт Koin — из Android `Application` и из точки входа iOS.
- Koin входит в стек ниже, но в каталоге версий его ещё нет. Версию не придумывать: открыть скилл `kmp-di-koin` и согласовать координаты, если их всё ещё нет в `libs.versions.toml`.

## Скиллы

Скиллы проекта лежат в `.agents/skills/<имя>/SKILL.md`. Перед кодом, который скилл покрывает, прочитай его. Каталога `.claude/skills/` и `.cursor/skills/` в репозитории нет.

В скиллах есть темы, которых в Marky нет: сеть, хранение настроек, секреты, интеграционные и UI-тесты, покрытие. Эти части пропускай.

### kmp-module-structure

Раскладка модулей, правила зависимостей, convention plugins Gradle 9 и настройка Compose Multiplatform.

Когда: добавляешь модуль, меняешь Gradle, convention plugins, каталог версий или решаешь, куда класть код.

Путь: `.agents/skills/kmp-module-structure/SKILL.md`

### kmp-compose-components

Отдельные UI-компоненты Compose Multiplatform, не Root и не Screen: параметры, превью, тема, дизайн-система.

Когда: пишешь любой composable кроме Root/Screen, включая компоненты дизайн-системы.

Путь: `.agents/skills/kmp-compose-components/SKILL.md`

### kmp-compose-architecture

Архитектура экрана: владение состоянием, побочные эффекты, рекомпозиция, ленивые списки, поля ввода.

Когда: собираешь структуру экрана.

Путь: `.agents/skills/kmp-compose-architecture/SKILL.md`

### kmp-presentation-mvi

Слой представления MVI: State, Action, Event, ViewModel, разделение Root и Screen, строки ошибок через `UiText`.

Когда: создаёшь ViewModel, State/Action/Event или composable Root/Screen.

Путь: `.agents/skills/kmp-presentation-mvi/SKILL.md`

### kmp-navigation

Типобезопасная навигация Compose: маршруты, графы фич, колбэки между фичами, сборка в общем модуле.

Когда: добавляешь маршруты или переход между экранами.

Путь: `.agents/skills/kmp-navigation/SKILL.md`

### kmp-data-layer

Слой данных: источники, репозитории, сущности Room, DAO, мапперы. Скилл также описывает Ktor и offline-first; в Marky сети нет, эти части не применять.

Когда: пишешь репозиторий, сущность Room, DAO или маппер.

Путь: `.agents/skills/kmp-data-layer/SKILL.md`

### kmp-error-handling

Типизированный `Result`, `DataError` и хелперы обработки успеха и ошибки.

Когда: задаёшь типы ошибок или используешь `Result`.

Путь: `.agents/skills/kmp-error-handling/SKILL.md`

### kmp-di-koin

Koin: модули по слоям, внедрение ViewModel, сборка в общем модуле, платформенные модули Android и iOS.

Когда: добавляешь модуль Koin или внедряешь зависимость.

Путь: `.agents/skills/kmp-di-koin/SKILL.md`

### kmp-unit-testing

Юнит-тесты в `commonTest`: kotlin.test, AssertK, Turbine, фейки вместо моков и методика «как это сломать».

Когда: пишешь или разбираешь юнит-тесты.

Путь: `.agents/skills/kmp-unit-testing/SKILL.md`

## Стек

- Kotlin Multiplatform, только Android и iOS. Gradle 9 с плагином AGP для KMP-библиотек, каталог версий (`gradle/libs.versions.toml`), convention plugins в `build-logic`.
- Весь UI — Compose Multiplatform. Строки, картинки и шрифты — ресурсы Compose Multiplatform. Material 3 только внутри `:core:designsystem`.
- JetBrains Lifecycle (`ViewModel`, `SavedStateHandle`, `collectAsStateWithLifecycle`) и JetBrains Navigation Compose с типобезопасными маршрутами.
- KotlinX Serialization для маршрутов навигации.
- Kotlin Coroutines и Flow.
- Koin для внедрения зависимостей.
- Room KMP со встроенным драйвером SQLite и KSP для хранения и поиска заметок.
- Разбор Markdown — JetBrains Markdown (`org.jetbrains:markdown`). Отрисовка своя: обход AST и компоненты дизайн-системы.
- Логи — Kermit.
- Импорт и экспорт файлов — свой `expect`/`actual` в `:core:files`. Библиотеку выбора файлов не подключать.
- Тесты: `kotlin.test`, AssertK, Turbine, `kotlinx-coroutines-test`, всё в `commonTest`.

## Объём тестирования

- Только локальные юнит-тесты в `commonTest` по скиллу `kmp-unit-testing`. Они гоняются на JVM хоста Android и на симуляторе iOS.
- UI-тесты, инструментальные, интеграционные и сквозные тесты не входят в задачу. Не писать их и не поднимать для них инфраструктуру.

## Определение готовности

Единица работы готова, только когда выполнено всё:

1. У каждого composable (компоненты и экраны) есть `@Preview` на каждое различимое состояние (например пусто, заполнено, закреплено, светлая тема, тёмная тема). UI пользователь проверяет по этим превью. Автоматической сверки с дизайном нет.
2. Android собирается: `./gradlew :androidApp:assembleDebug`
3. iOS собирается: `./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64` (пока модуль не переименован — `:shared:`) и `xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -destination 'generic/platform=iOS Simulator' build`
4. Юнит-тесты проходят на обеих платформах: `./gradlew allTests` (или по модулю `testAndroidHostTest` и `iosSimulatorArm64Test`). Новая логика (ViewModel, разбор, маппинг, ранжирование поиска и так далее) покрыта юнит-тестами.
5. Допущения выписаны под заголовком «Сделанные допущения».
6. Работа закоммичена.

## Коммиты

- Когда единица работы закрывает определение готовности, коммить сразу, не спрашивая.
- Один логический шаг — один коммит. Conventional Commits, как в истории: `feat(notes): …`, `fix(search): …`, `build: …`, `docs: …`, `test: …`.
- Не коммитить сломанную сборку и красные тесты. Не пушить.
