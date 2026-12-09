# Proposal

## Why

Экран погоды живёт в оболочке `composeApp`, хотя заметки, поиск и дела уже лежат в своих presentation-модулях с ViewModel. Заглушку нужно вынести туда же сейчас, пока у погоды нет своего поведения: следующий релиз не должен начинать экран из оболочки.

## What Changes

- Появляется модуль `:feature:weather:presentation`. Слоёв domain и data нет.
- `WeatherScreen`, граф погоды и строки заголовка и текста переезжают из `composeApp` в этот модуль.
- Появляется `WeatherViewModel`. Состояние `WeatherScreenState` держит заголовок и текст экрана. Экран читает их из состояния.
- Оболочка по-прежнему открывает вкладку погоды и рисует нижнюю панель. Видимое поведение не меняется: заголовок «Погода», текст «Будет в следующем релизе», прогноза нет.
- Новых библиотек нет.

## Capabilities

### New Capabilities

Нет.

### Modified Capabilities

Нет. Требования `weather` и `main-navigation` не меняются. В `.openspec.yaml` стоит `skip_specs: true`.

## Impact

- Новый Gradle-модуль `:feature:weather:presentation`, подключение в `settings.gradle.kts` и зависимость `composeApp`.
- `composeApp`: граф и строки погоды уходят из оболочки. `App` и `InitKoin` подключают модуль фичи. Выбор вкладки и видимость панели остаются в оболочке.
- Koin: один presentation-модуль с `WeatherViewModel`.
- Юнит-тест на начальное состояние ViewModel. Поля состояния — ресурсы строк, не литералы.
