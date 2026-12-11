# Proposal

## Why

`:feature:pinlock` держит в одном модуле хранилище, соль, хеш, правила ввода и экран. Настройки зависят от этого модуля целиком, хотя им нужен только секрет, а iOS-хранилище попадает в Koin через Swift и глобальный реестр. Фичу нужно разложить по слоям, чтобы исполнение читалось как один репозиторий и платформенный источник данных.

## What Changes

- `:feature:pinlock` заменяется двумя модулями: `data` и `presentation`. Отдельного `:feature:pinlock:domain` нет.
- `PinGate` и `PinRepository` лежат в `core:domain`. Соль, хеш, четыре цифры, попытки, пауза и порог фона живут в реализации репозитория.
- В `data` источник `PinLocalDataSource` читает и пишет байты. `androidMain` и `iosMain` каждый отдаёт его своим Koin-модулем. Репозиторий в `commonMain` зависит от этого источника.
- Keychain переезжает из Swift в `iosMain`. Реестр `PinLockStore` и `pinLockPlatformModule` в `composeApp` удаляются.
- Экран ввода остаётся в `presentation`. Настройки по-прежнему ведут два шага ввода и вызывают репозиторий. Видимое поведение не меняется.
- Юнит-тесты PIN удаляются и в этом change не пишутся.
- Новых библиотек нет.

## Capabilities

### New Capabilities

Нет.

### Modified Capabilities

Нет. Требования `pin-lock` и `settings` не меняются. В `.openspec.yaml` стоит `skip_specs: true`.

## Impact

- Новые Gradle-модули `:feature:pinlock:data` и `:feature:pinlock:presentation`. Модуль `:feature:pinlock` удаляется. В `core:domain` добавляются `PinGate` и `PinRepository`.
- `:feature:settings` зависит от `core:domain` и вызывает `enabled`, `save` и `clear`. От pinlock настройки не зависят.
- `composeApp` подключает Koin-модуль `data`, рисует экран из `presentation` и по-прежнему сообщает уход в фон. Экспорт pinlock во фреймворк iOS убирается.
- `androidApp` по-прежнему вызывает сигналы фона из `onStart` и `onStop`. EncryptedSharedPreferences остаются, зависимость `androidx.security:security-crypto` переезжает в `data`.
- `iosApp`: удаляется `KeychainPinLockStore.swift`. Сигналы `scenePhase` остаются.
- Юнит-тесты `:feature:pinlock` и `SettingsViewModelTest` удаляются.
