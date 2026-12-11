# Design

## Context

См. `proposal.md`. Сейчас `:feature:pinlock` — один модуль `cmp.feature`. В нём вместе лежат `PinLock`, соль и SHA-256, байтовый формат записи, `PinLockStore`, экран ввода и Koin.

Android регистрирует `EncryptedPinLockStore` модулем `pinLockAndroidStoreModule`. iOS так не делает: `KeychainPinLockStore.swift` кладёт себя в `PinLockRegistry` до `initKoin`, а `pinLockPlatformModule` в `composeApp` только читает реестр. `composeApp` экспортирует весь `:feature:pinlock`, чтобы Swift увидел `PinLockStore`.

`:feature:settings` зависит от всего этого модуля. `PinSetupSession` сам собирает соль и хеш и пишет байты. `MainActivity.onStart` / `onStop` и `scenePhase` зовут `notifyPinBackground` / `notifyPinForeground`. Экран ввода — слой `PinEntryRoot` в `App()`.

Формат записи, файл `pin_lock` с ключом `record`, сервис Keychain `com.pustovit.marky.pinlock` и аккаунт `record` уже стоят у пользователей. Спеки `pin-lock` и `settings` этот change не меняет.

## Goals / Non-Goals

**Goals:**

- Один публичный вход в фичу: `PinRepository`.
- Платформенный источник байтов виден в репозитории как `PinLocalDataSource` и приходит из Koin-модуля `androidMain` или `iosMain`.
- Настройки зависят от `core:domain` и не знают модулей pinlock.
- Уже сохранённый PIN читается после обновления.

**Non-Goals:**

- Новые требования и дельты спек.
- Юнит-тесты PIN и их замена.
- Порт часов ради будущих тестов.
- Смена байтового формата, файла настроек Android и атрибутов Keychain.
- Биометрия, восстановление и отдельная смена PIN.
- Новые библиотеки и правки Field.

## Decisions

### Два модуля и контракт в core

| Модуль | Плагин | Содержимое |
|---|---|---|
| `core:domain` | уже есть | `PinGate`, `PinRepository` в пакете `pinlock` |
| `:feature:pinlock:data` | `kmp.library` | `LocalPinRepository`, кодек, хеш, `PinLocalDataSource`, платформенные Koin-модули |
| `:feature:pinlock:presentation` | `cmp.feature` | экран, состояние экрана, ViewModel, строки, Koin ViewModel |

`PinRepository` отдаёт `StateFlow`. `core:domain` уже тянет `kotlinx-coroutines-core` через `api`, новую зависимость из-за PIN не добавляем. `data` и `presentation` зависят от `core:domain` и друг друга не знают. `:feature:settings` зависит от `core:domain` и не зависит от pinlock. `composeApp` зависит от `data` и `presentation`.

Модуля `:feature:pinlock:domain` нет: контракт нужен двум фичам, поэтому он лежит в `core`, как `Note` для заметок и поиска. Модуль `:feature:pinlock` удаляется. Каталог `feature/pinlock/` остаётся родителем `data` и `presentation` и сам в `settings.gradle.kts` не входит.

Альтернатива — положить `PinRepository` в `:feature:pinlock:domain` и пустить туда настройки. Она не принимается: фичи не зависят друг от друга.

### Репозиторий — единственный объект с поведением

```text
PinGate
  locked: Boolean
  filledCount: Int
  lockoutUntilMillis: Long?

PinRepository
  gate: StateFlow<PinGate>
  onBackground()
  onForeground()
  digit(value: Int)
  delete()
  enabled(): Boolean
  save(pin: String)
  clear()
  waitSeconds(): Int
```

`LocalPinRepository` в `commonMain` модуля `data` — единственный singleton Koin. Имя без суффикса `Impl`: источник один и локальный. Публичный тип при этом называется репозиторием, потому что снаружи фичи виден именно он, а байты остаются внутри. В конструкторе он читает источник: это холодный старт, отдельного метода нет. В памяти он держит запись, набранные цифры и метку фона. В источник пишется только закодированная запись.

`save` принимает четыре цифры, пишет новую соль и SHA-256, обнуляет счётчик и метку паузы и оставляет ворота открытыми. Строка другой длины не записывается. `clear` удаляет байты, цифры и метку фона и открывает ворота. `enabled` — истина, когда в памяти есть разобранная запись.

`onForeground` заново читает источник. Порог фона применяется только к уже открытым воротам: 60 000 мс оставляют открытыми, больше — закрывают и очищают цифры. Метка фона и черновик настроек в источник не пишутся.

Четвёртая цифра проверяет хеш внутри этой же реализации. Верный PIN открывает ворота и обнуляет счётчик. Неверный увеличивает счётчик, третья ошибка подряд ставит метку на 30 секунд вперёд. Повторное чтение метку не двигает. Нечитаемые байты и байты, которые не разбираются как запись, для репозитория то же, что отсутствие PIN.

Сравнение хешей остаётся постоянным по времени. Соль — 16 байт, хеш — SHA-256 от соли и следом байтов PIN в UTF-8. Сам PIN в запись не кладётся. Раскладка байтов, версия 1, имя файла `pin_lock`, ключ `record`, сервис Keychain `com.pustovit.marky.pinlock`, аккаунт `record`, доступ после первой разблокировки и запрет синхронизации iCloud сохраняются.

Время берётся из `Clock.System` внутри реализации. Отдельный порт часов не вводится.

`Result` и `DataError` не вводим. Нечитаемое хранилище по спеке ведёт себя как отсутствие PIN, а не как отдельная ошибка на экране. Сбой записи по-прежнему прерывает вызов, как сейчас `check` у Android-хранилища.

Альтернатива — оставить сессию ввода в `presentation`, а репозиторию отдать только `save` / `check` / `clear`. Она не принимается: тогда поведение фичи снова разъезжается по двум объектам.

### LocalDataSource — байты, не PIN

Интерфейс живёт в `data`. Его видит только `LocalPinRepository`. В `core:domain` его нет: настройки и экран байты не читают.

```text
PinLocalDataSource
  read(): байты или пусто, и флаг «не читается»
  write(bytes)
  clear()
```

```text
expect val pinLocalDataSourceModule: Module

val pinDataModule = module {
  includes(pinLocalDataSourceModule)
  singleOf(::LocalPinRepository) { bind<PinRepository>() }
}
```

`androidMain` отдаёт `actual` с `EncryptedPinLocalDataSource(androidContext())`: EncryptedSharedPreferences, ключ AES256_GCM в Android Keystore, те же схемы шифрования ключа и значения, что сейчас. `androidContext` по-прежнему ставит `MarkyApplication`. Зависимость `androidx.security:security-crypto` переезжает в `androidMain` модуля `data`.

`iosMain` отдаёт `actual` с `KeychainPinLocalDataSource`. Вызовы те же, что у текущего Swift: `SecItemCopyMatching`, `SecItemUpdate`, `SecItemAdd`, `SecItemDelete`. `PinLockRegistry`, `bindPinLockStore` и `KeychainPinLockStore.swift` удаляются. `iOSApp` вызывает `InitKoinKt.doInitKoin(config: nil)`. Пустую лямбду `config` не оставляем. Каталог `iosApp` подхватывается синхронизированной группой Xcode, отдельная правка `pbxproj` не нужна.

`import Security` исчезнет вместе со Swift-файлом. `composeApp` на iOS-бинарниках добавляет `linkerOpts("-framework", "Security")`, чтобы символы Keychain закрылись при линковке фреймворка `ComposeApp`.

Альтернатива — оставить Keychain в Swift и реестр. Она не принимается: источник должен приходить из Koin-модуля `iosMain`, как Android-источник из `androidMain` и как билдер базы из `databasePlatformModule`.

### Экран только рисует

`PinEntryScreen`, строки `pin_wrong` и `pin_wait`, `PinEntryState` и `PinEntryViewModel` переезжают в `presentation`. Превью остаются на экране. `PinEntryRoot` по-прежнему стоит слоем в `App()`.

ViewModel собирает `gate`, передаёт цифры и удаление в репозиторий и раз в 250 мс перечитывает `waitSeconds()`, пока идёт пауза. Флаг «неверный PIN» остаётся во ViewModel: репозиторий его не хранит. Текст «Неверный PIN-код» и «Повторите через N с» ViewModel кладёт в состояние как `UiText.Resource`. Экран показывает его через `asString()` и сам `stringResource` не вызывает. `Event` нет: одноразового эффекта, о котором знает только ViewModel, нет. `koinViewModel()` остаётся в `PinEntryRoot`. Экран настроек на `UiText` не перекладываем.

`pinPresentationModule` регистрирует только ViewModel через `viewModelOf`. Репозиторий он не создаёт.

### Настройки вызывают репозиторий

`PinSetupSession` оставляет у себя два шага, черновик и надпись несовпадения. Совпавшие четыре цифры уходят в `save`. Выключение включённого тумблера вызывает `clear`. Начальное положение тумблера берётся из `enabled()`. Сессия больше не кодирует запись и не считает хеш.

`SettingsViewModel` получает `PinRepository`. `SettingsViewModelTest` удаляется целиком, вместе с фейковым хранилищем. Новый тест на его место не пишется.

### Сборка Koin и оболочка

`initKoin` подключает `pinDataModule` и `pinPresentationModule`. `pinLockModule` и `pinLockPlatformModule` удаляются вместе с `PinLockPlatform.kt` и обоими `actual`.

`notifyPinBackground` и `notifyPinForeground` остаются в `composeApp` и зовут тот же singleton. `MainActivity` свои вызовы не меняет. `iOSApp` убирает `bindPinLockStore` и передаёт в `doInitKoin` пустой `config: nil`.

`export(projects.feature.pinlock)` и `api` на старый модуль убираются. Swift типы pinlock больше не использует. `composeApp` зависит от новых модулей через `implementation`.

## Risks / Trade-offs

- [Сдвиг байтового формата или атрибутов Keychain забывает сохранённый PIN] → раскладка версии 1, файл `pin_lock`, ключ `record`, сервис и аккаунт Keychain не меняются.
- [Без Swift `Security.framework` может не попасть в линковку] → `linkerOpts("-framework", "Security")` на iOS-бинарниках `composeApp`.
- [Удаление тестов прячет регрессию до следующей задачи] → это принятая граница. Проверка этого change — сборка Android и iOS и оставшиеся тесты `allTests`. Следующая задача с тестами должна подставить часы: `Clock.System` в юнит-тест не годится.
- [Singleton создаётся при первом `get`] → холодный старт совпадает с первым обращением из `PinEntryRoot` или из сигнала фона. Оба идут через тот же Koin.

## Migration Plan

Пользовательских шагов нет. Установленный PIN должен открываться тем же кодом. Откат — вернуть один модуль `:feature:pinlock`, Swift-хранилище и реестр. Формат данных откат не требует.

## Open Questions

Нет.
