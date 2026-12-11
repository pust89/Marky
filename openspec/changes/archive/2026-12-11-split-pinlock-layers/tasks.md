# Tasks

## 1. Модули

- [x] 1.1 Завести `:feature:pinlock:data` (`kmp.library`, зависимость на `core:domain`, Koin, coroutines) и `:feature:pinlock:presentation` (`cmp.feature`, зависимость на `core:domain`, Compose Resources, `compose.ui.backhandler`). Модуль `:feature:pinlock:domain` не создавать. Подключить два модуля в `settings.gradle.kts`. Старый `:feature:pinlock` пока не удалять. Проверка: `./gradlew projects` показывает два новых модуля и не показывает `:feature:pinlock:domain`.

## 2. Контракт в core:domain

- [x] 2.1 Добавить в `core:domain`, пакет `pinlock`, `PinGate` (`locked`, `filledCount`, `lockoutUntilMillis`) и `PinRepository` со `StateFlow<PinGate>`, `onBackground`, `onForeground`, `digit`, `delete`, `enabled`, `save`, `clear`, `waitSeconds`. Новую зависимость в `core:domain` не добавлять. Проверка: `./gradlew :core:domain:compileKotlinIosSimulatorArm64 :core:domain:compileAndroidMain` проходит.

## 3. Data

- [x] 3.1 В `commonMain` объявить `PinLocalDataSource` (чтение байтов с флагом «не читается», запись, очистка) и `expect val pinLocalDataSourceModule`. В `androidMain` дать `actual`: `EncryptedPinLocalDataSource` на EncryptedSharedPreferences, ключ AES256_GCM в Android Keystore, файл `pin_lock`, ключ `record`, `androidContext`. Зависимость `androidx.security:security-crypto` перенести в этот `androidMain`. В `iosMain` дать `actual`: `KeychainPinLocalDataSource` с сервисом `com.pustovit.marky.pinlock`, аккаунтом `record`, доступом после первой разблокировки и без синхронизации iCloud. Проверка: `./gradlew :feature:pinlock:data:compileAndroidMain :feature:pinlock:data:compileKotlinIosSimulatorArm64` проходит.
- [x] 3.2 Реализовать `LocalPinRepository` в `commonMain` и зарегистрировать его в `pinDataModule` через `includes(pinLocalDataSourceModule)` и `singleOf(::LocalPinRepository) { bind<PinRepository>() }`. В реализации — холодный старт в конструкторе, соль, SHA-256, постоянное сравнение, прежний байтовый формат версии 1, четыре цифры, попытки, пауза 30 секунд, порог фона 60 секунд, `save` / `clear` / `enabled`. Время — `Clock.System`. `Result` не вводить. Кодек и хеш наружу модуля не торчат. Проверка: та же пара компиляций из задачи 3.1 проходит.

## 4. Presentation

- [x] 4.1 Перенести экран ввода, `PinEntryState`, строки `pin_wrong` и `pin_wait` и превью в `:feature:pinlock:presentation`. `PinEntryViewModel` собирает `gate`, зовёт `digit`, `delete` и `waitSeconds`, сам держит флаг «неверный PIN» и кладёт тексты ошибки и паузы в состояние как `UiText.Resource`. Экран показывает их через `asString()` и не вызывает `stringResource`. `Event` нет. `pinPresentationModule` регистрирует ViewModel через `viewModelOf` и не создаёт репозиторий. `koinViewModel()` остаётся в `PinEntryRoot`. Каталог `commonTest` не создавать. Проверка: `./gradlew :feature:pinlock:presentation:compileKotlinIosSimulatorArm64 :feature:pinlock:presentation:compileAndroidMain` проходит, в исходниках экрана остаются превью и нет `stringResource`.

## 5. Настройки

- [x] 5.1 Перевести `PinSetupSession` и `SettingsViewModel` на `PinRepository`: старт с `enabled()`, совпадение четырёх цифр вызывает `save`, выключение включённого тумблера вызывает `clear`. Два шага ввода и черновик остаются в сессии. В `feature/settings/build.gradle.kts` зависимость — `projects.core.domain`, зависимости на pinlock нет. Удалить `SettingsViewModelTest` и не заменять его. Проверка: `./gradlew :feature:settings:compileKotlinIosSimulatorArm64 :feature:settings:compileAndroidMain` проходит, файла теста нет.

## 6. Оболочка и старый модуль

- [x] 6.1 В `initKoin` подключить `pinDataModule` и `pinPresentationModule`. Удалить `pinLockModule`, `pinLockPlatformModule` и файлы `PinLockPlatform`. `notifyPinBackground` / `notifyPinForeground` зовут `PinRepository`. `App` берёт `PinEntryRoot` из presentation. Убрать `export` и `api` старого `:feature:pinlock`. На iOS-бинарники `composeApp` добавить `linkerOpts("-framework", "Security")`. `iOSApp` вызывает `InitKoinKt.doInitKoin(config: nil)`, без `bindPinLockStore`. Удалить `KeychainPinLockStore.swift`. Удалить каталог старого модуля `:feature:pinlock` вместе с его `commonTest` и строку `include(":feature:pinlock")`. Проверка: поиск по `feature/`, `composeApp/`, `androidApp/` и `iosApp/` не находит `PinLockStore`, `PinLockRegistry` и `KeychainPinLockStore`, а каталога `feature/pinlock/domain` нет.

## 7. Сборка

- [x] 7.1 Проверить сборку и оставшиеся тесты: `./gradlew :androidApp:assembleDebug`, `./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64`, `xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -destination 'generic/platform=iOS Simulator' build` и `./gradlew allTests`.

## Workflow follow-up

- Реализовывать по `openspec-apply-change`, когда нужно перейти от плана к коду.
- После реализации архивировать change. Дельт спек нет: `skip_specs: true`. Purpose в `openspec/specs/` не менять.
