# Tasks

## 1. Разбор адреса

- [x] 1.1 Добавить в `composeApp` чистую функцию, которая приводит строку к одному адресу: `marky://notes`, `marky://notes/{id}`, `marky://search`, `marky://tasks`, `marky://tasks/{date}`, `marky://tasks/{date}/{id}`, `marky://weather`. Пустой id становится адресом без id. Дату принимать только через `CalendarDay.parseIso`, иначе оставлять `marky://tasks`. Query и fragment отбрасывать. Чужой путь, включая другой host, становится `marky://notes`. Проверка: юнит-тест в `composeApp` `commonTest` на каждую ветку, в том числе `marky://notes/gone`, `marky://tasks/2026-12-09`, `marky://tasks/2026-12-09/buy-milk`, `marky://tasks/2026-13-40`, `marky://tasks/2026-13-40/buy-milk` и `marky://other`.

## 2. Граф дня

- [x] 2.1 Сделать день вложенным графом: маршрут графа несёт `date`, старт — экран дня с тем же аргументом, дело объявлено внутри и добавляет `taskId`. Список дней открывает граф, а не экран дня напрямую. Пустой `taskId` остаётся переходом с экрана дня. Проверка: юнит-тесты дня и дела проходят, а в графе дел дело зарегистрировано только внутри графа дня.

## 3. Приём ссылки

- [x] 3.1 Повесить на листья `navDeepLink` с `basePath` из одной схемы в оболочке: список заметок, заметка, поиск, список дней, день, дело, погода. Проверка: у каждого из семи листьев шаблон совпадает с адресом из разбора, схема не повторена строковым литералом внутри фичи.
- [x] 3.2 После установки графа вызывать `handleDeepLink` один раз на каждый уже разобранный адрес, в том же кадре. Пока ссылки нет, старт остаётся списком заметок. Если `handleDeepLink` вернул false, открывать список заметок. Перед `setContent` убирать data у intent, чтобы холодный старт не обрабатывался вторым путём. Проверка: повторный адрес заменяет стек одним вызовом, запуск без адреса не вызывает `handleDeepLink`.

## 4. Android

- [x] 4.1 На `MainActivity` поставить `launchMode="singleTask"` и один `intent-filter` `VIEW`/`DEFAULT`/`BROWSABLE` со схемой `marky` без host. `onNewIntent` записывает intent и отдаёт адрес в оболочку. Проверка: манифест содержит эту схему и `singleTask`, а `adb shell am start -a android.intent.action.VIEW -d "marky://weather"` при уже открытом приложении не создаёт вторую Activity.

## 5. Сборка

- [x] 5.1 Проверить сборку и тесты: `./gradlew :androidApp:assembleDebug`, `./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64` и `./gradlew allTests`.

## 6. Общий обработчик и iOS

- [x] 6.1 Перенести разбор сырой строки и единственный вызов `handleDeepLink` в класс `MarkyDeeplinkHandler` в `composeApp`. Оболочки Android и iOS строку не разбирают и `handleDeepLink` не вызывают: они передают сырую строку в класс. Пока строки нет, класс не вызывается. Если `handleDeepLink` вернул false, класс открывает список заметок. Перед вызовом класс ставит стартом графа вкладку адреса и после вызова возвращает старт на заметки. Проверка: юнит-тест класса на каждую ветку разбора, включая `marky://notes/gone`, `marky://tasks/2026-12-09`, `marky://tasks/2026-12-09/buy-milk`, `marky://tasks/2026-13-40`, `marky://tasks/2026-13-40/buy-milk` и `marky://other`; повторный адрес даёт один вызов `handleDeepLink`, отсутствие адреса вызова не даёт.
- [x] 6.2 В `Info.plist` зарегистрировать схему `marky` без ограничения host. Swift передаёт сырую строку URL в общий код при холодном старте и при повторном открытии и не разбирает её. Проверка: в `Info.plist` есть схема `marky`, в Swift нет разбора адреса, вторая ссылка проходит через `MarkyDeeplinkHandler` один раз, запуск без ссылки класс не вызывает.
- [x] 6.3 Проверить сборку и тесты: `./gradlew :androidApp:assembleDebug`, `./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64`, `xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -destination 'generic/platform=iOS Simulator' build` и `./gradlew allTests`.

## Workflow follow-up

- Реализовывать по `openspec-apply-change`, когда нужно перейти от плана к коду.
- После реализации сверить поведение со specs и архивировать change.
