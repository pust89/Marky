# Tasks

## 1. Модули

- [ ] 1.1 Завести `:feature:pinlock:domain` (`kmp.library`, `kotlinx-coroutines-core`), `:feature:pinlock:data` (`kmp.library`, зависимость на `domain`, Koin, coroutines) и `:feature:pinlock:presentation` (`cmp.feature`, зависимость на `domain`, Compose Resources, `compose.ui.backhandler`). Подключить три модуля в `settings.gradle.kts`. Старый `:feature:pinlock` пока не удалять. Проверка: `./gradlew projects` показывает три новых модуля.

## 2. Domain

- [ ] 2.1 Добавить `PinGate` (`locked`, `filledCount`, `lockoutUntilMillis`) и `PinRepository` со `StateFlow<PinGate>`, `onBackground`, `onForeground`, `digit`, `delete`, `enabled`, `save`, `clear`, `waitSeconds`. Других типов в модуле нет. Проверка: `./gradlew :feature:pinlock:domain:compileKotlinIosSimulatorArm64 :feature:pinlock:domain:compileAndroidMain` проходит.

## 3. Data

- [ ] 3.1 В `commonMain` объявить `PinLocalDataSource` (чтение байтов с флагом «не читается», запись, очистка) и `expect val pinLocalDataSourceModule`. В `androidMain` дать `actual`: `EncryptedPinLocalDataSource` на EncryptedSharedPreferences, ключ AES256_GCM в Android Keystore, файл `pin_lock`, ключ `record`, `androidContext`. Зависимость `androidx.security:security-crypto` перенести в этот `androidMain`. В `iosMain` дать `actual`: `KeychainPinLocalDataSource` с сервисом `com.pustovit.marky.pinlock`, аккаунтом `record`, доступом после первой разблокировки и без синхронизации iCloud. Проверка: `./gradlew :feature:pinlock:data:compileAndroidMain :feature:pinlock:data:compileKotlinIosSimulatorArm64` проходит.
- [ ] 3.2 Реализовать `PinRepositoryImpl` в `commonMain` и зарегистрировать его в `pinDataModule` через `includes(pinLocalDataSourceModule)`. В реализации — холодный старт в конструкторе, соль, SHA-256, постоянное сравнение, прежний байтовый формат версии 1, четыре цифры, попытки, пауза 30 секунд, порог фона 60 секунд, `save` / `clear` / `enabled`. Время — `Clock.System`. Кодек и хеш наружу модуля не торчат. Проверка: та же пара компиляций из задачи 3.1 проходит, а `pinDataModule` создаёт `single<PinRepository>`.

## 4. Presentation

- [ ] 4.1 Перенести экран ввода, `PinEntryState`, строки `pin_wrong` и `pin_wait` и превью в `:feature:pinlock:presentation`. `PinEntryViewModel` собирает `gate`, зовёт `digit`, `delete` и `waitSeconds` и сам держит только флаг «неверный PIN». `pinPresentationModule` регистрирует ViewModel и не создаёт репозиторий. Каталог `commonTest` не создавать. Проверка: `./gradlew :feature:pinlock:presentation:compileKotlinIosSimulatorArm64 :feature:pinlock:presentation:compileAndroidMain` проходит, в исходниках экрана остаются превью.

## 5. Настройки

- [ ] 5.1 Перевести `PinSetupSession` и `SettingsViewModel` на `PinRepository`: старт с `enabled()`, совпадение четырёх цифр вызывает `save`, выключение включённого тумблера вызывает `clear`. Два шага ввода и черновик остаются в сессии. В `feature/settings/build.gradle.kts` зависимость — `projects.feature.pinlock.domain`. Удалить `SettingsViewModelTest` и не заменять его. Проверка: `./gradlew :feature:settings:compileKotlinIosSimulatorArm64 :feature:settings:compileAndroidMain` проходит, файла теста нет.

## 6. Оболочка и старый модуль

- [ ] 6.1 В `initKoin` подключить `pinDataModule` и `pinPresentationModule`. Удалить `pinLockModule`, `pinLockPlatformModule` и файлы `PinLockPlatform`. `notifyPinBackground` / `notifyPinForeground` зовут `PinRepository`. `App` берёт `PinEntryRoot` из presentation. Убрать `export` и `api` старого `:feature:pinlock`. На iOS-бинарники `composeApp` добавить `linkerOpts("-framework", "Security")`. Из `iOSApp` убрать `bindPinLockStore`, удалить `KeychainPinLockStore.swift`. Удалить каталог старого модуля `:feature:pinlock` вместе с его `commonTest` и строку `include(":feature:pinlock")`. Проверка: поиск по репозиторию не находит `PinLockStore`, `PinLockRegistry` и `KeychainPinLockStore`.

## 7. Сборка

- [ ] 7.1 Проверить сборку и оставшиеся тесты: `./gradlew :androidApp:assembleDebug`, `./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64`, `xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -destination 'generic/platform=iOS Simulator' build` и `./gradlew allTests`.

## Workflow follow-up

- Реализовывать по `openspec-apply-change`, когда нужно перейти от плана к коду.
- После реализации архивировать change. Дельт спек нет: `skip_specs: true`. Purpose в `openspec/specs/` не менять.
