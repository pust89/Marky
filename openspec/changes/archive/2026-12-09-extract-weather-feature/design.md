# Design

## Context

См. `proposal.md`. Экран и граф погоды лежат в `composeApp`: `WeatherScreen` сам читает `weather_title` и `weather_body`, ViewModel нет. `weatherGraph()` — единственное назначение графа. Оболочка в `App` открывает `WeatherGraphRoute` через `openTab` и по `WeatherRoute` решает, что панель видна и выбрана вкладка погоды. Строки заголовка и текста — ресурсы `composeApp`. Подпись вкладки остаётся в `:core:designsystem`.

Плагин `cmp.feature` уже даёт модулю `:core:presentation`, `:core:designsystem`, ViewModel и Navigation Compose. `UiText.Resource` — обычный класс без `equals`. Спеки `weather` и `main-navigation` эту смену не трогают.

## Goals / Non-Goals

**Goals:**

- Экран, граф, строки и ViewModel принадлежат `:feature:weather:presentation`.
- `WeatherScreenState` содержит заголовок и текст. Экран рисует их из состояния.
- Оболочка по-прежнему владеет переключением вкладок и нижней панелью.

**Non-Goals:**

- Модули `:feature:weather:domain` и `:feature:weather:data`.
- Прогноз, место, сеть, хранение.
- `Action` и `Event`: на экране нет нажатий и одноразовых эффектов.
- Перенос панели вкладок из оболочки в фичу.
- Новые библиотеки и правки Field.
- Изменение требований `weather` и `main-navigation`.

## Decisions

### Один модуль presentation

Граф, экран, состояние, ViewModel, Koin-модуль и две строки живут в `:feature:weather:presentation`. Модуль подключается в `settings.gradle.kts`. `composeApp` зависит только от presentation и регистрирует `weatherPresentationModule` в `initKoin`. Сборка модуля — плагин `cmp.feature` плюс KotlinX Serialization, Compose Resources и Koin так же, как у `:feature:tasks:presentation`. Зависимости на domain погоды нет.

Альтернатива — три слоя, как у дел. В domain и data класть нечего: спека запрещает прогноз и хранение, а модуль Koin заводится только там, где есть что предоставить.

### Состояние держит обе строки

```text
WeatherScreenState
  title: UiText
  body: UiText
```

`WeatherViewModel` без зависимостей кладёт в начальное состояние `UiText.Resource` для `weather_title` и `weather_body`. Дальше состояние не меняется. `WeatherRoot` берёт ViewModel через `koinViewModel()`, собирает состояние и передаёт его в `WeatherScreen`. Экран вызывает `asString()` и не читает ресурсы сам. Root и Screen — в одном файле. Превью остаются на `WeatherScreen`: светлая и тёмная тема, в обёртке превью по-прежнему панель с выбранной погодой.

Альтернатива — пустой объект состояния, а строки оставить в composable через `stringResource`. Она не принимается: обе строки должны быть полями `WeatherScreenState`.

Альтернатива — `UiText.DynamicString` с литералами. Она не принимается: пользовательский текст остаётся ресурсом, ViewModel ссылается на `Res.string`.

### Action и Event не вводятся

На экране нет действия пользователя и нет эффекта, о котором знает только ViewModel. `onAction`, `Channel` и `ObserveAsEvents` не появляются. Навигация вкладки остаётся в оболочке.

### Граф переезжает, оболочка остаётся хозяином панели

`WeatherGraphRoute`, `WeatherRoute` и `weatherGraph()` переезжают в presentation. Назначение графа вызывает `WeatherRoot`. `App` импортирует маршруты из фичи. `shellScreenOf`, `selectedTab` и `openTab` остаются в оболочке: фича не знает про панель и про другие вкладки.

Смена пакета меняет serial name маршрута по умолчанию. Установленной версии с прежним именем нет, `@SerialName` не задаём.

### Строки переезжают вместе с экраном

`weather_title` и `weather_body` уходят из ресурсов `composeApp` в `composeResources` модуля presentation. Подпись вкладки «Погода» остаётся в `:core:designsystem`.

### Тест сравнивает идентификаторы ресурсов

`UiText.Resource` не data class, поэтому равенство всего `WeatherScreenState` не отличает два одинаковых ресурса. Тест ViewModel проверяет, что `title` и `body` — `UiText.Resource` с `id`, равным `Res.string.weather_title` и `Res.string.weather_body`. Корутин в ViewModel нет, диспетчер в тесте не нужен.

## Risks / Trade-offs

- [Равенство `UiText.Resource` ссылочное] → тест смотрит на `id`, а не на `equals` состояния целиком.
- [Пакет маршрута меняет serial name] → предыдущего релиза с этим маршрутом нет, имя не закрепляем.
- [Пустой ViewModel выглядит лишним до прогноза] → это принятая граница. Состояние уже несёт обе строки, следующий экран дополняет тот же тип.

## Migration Plan

Пользовательских данных нет. Откат — удалить модуль и вернуть экран, граф и строки в `composeApp`. Заметки и дела не мигрируют.

## Open Questions

Нет.
