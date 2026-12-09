# Tasks

## 1. Модуль

- [x] 1.1 Завести `:feature:weather:presentation` на плагине `cmp.feature` с KotlinX Serialization, Compose Resources и Koin (`koin-core`, `koin-compose`, `koin-compose-viewmodel`). Domain-зависимости нет. Подключить модуль в `settings.gradle.kts` и в `composeApp`. Проверка: `./gradlew projects` показывает `:feature:weather:presentation`.

## 2. Состояние и экран

- [x] 2.1 Перенести `weather_title` и `weather_body` в `composeResources` модуля. Добавить `WeatherScreenState` с `title` и `body` типа `UiText` и `WeatherViewModel` без зависимостей: начальное состояние — `UiText.Resource` этих двух строк. Проверка: `./gradlew :feature:weather:presentation:testAndroidHostTest` проходит, тест читает `state.value` и сверяет `id` с `Res.string.weather_title` и `Res.string.weather_body`.
- [x] 2.2 Разделить экран на `WeatherRoot` и `WeatherScreen`. Root берёт ViewModel через `koinViewModel()` и передаёт состояние. Screen рисует заголовок и текст через `asString()`, ресурсы сам не читает. Превью светлой и тёмной темы остаются на `WeatherScreen`, в обёртке превью — панель с выбранной погодой. Проверка: в файле экрана есть оба превью, а `WeatherScreen` принимает `WeatherScreenState`.

## 3. Граф и оболочка

- [x] 3.1 Перенести `WeatherGraphRoute`, `WeatherRoute` и `weatherGraph()` в presentation. Граф открывает `WeatherRoot`. Зарегистрировать `weatherPresentationModule` в `initKoin`. `App` импортирует маршруты из фичи. `shellScreenOf`, `selectedTab` и `openTab` остаются в оболочке. Удалить пакет `com.pustovit.marky.weather` и строки `weather_title` / `weather_body` из `composeApp`. Проверка: `./gradlew :composeApp:testAndroidHostTest --tests com.pustovit.marky.TabBarVisibilityTest` проходит: вкладка погоды выбирается, панель видна только на трёх корнях.

## 4. Сборка

- [x] 4.1 Проверить сборку и тесты целиком: `./gradlew :androidApp:assembleDebug`, `./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64`, `xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -destination 'generic/platform=iOS Simulator' build` и `./gradlew allTests`.

## Workflow follow-up

- Реализовывать по `openspec-apply-change`, когда нужно перейти от плана к коду.
- После реализации архивировать change. Дельт спек нет: `skip_specs: true`. Purpose в `openspec/specs/` не менять.
