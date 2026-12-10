package com.pustovit.marky.deeplink

import androidx.navigation.NavController
import androidx.navigation.NavDeepLinkRequest
import androidx.navigation.NavUri
import com.pustovit.marky.core.designsystem.component.MainTab
import com.pustovit.marky.feature.notes.presentation.navigation.NotesGraphRoute
import com.pustovit.marky.feature.tasks.domain.CalendarDay
import com.pustovit.marky.feature.tasks.presentation.navigation.TasksGraphRoute
import com.pustovit.marky.feature.weather.presentation.navigation.WeatherGraphRoute

/**
 * Открывает один экран по сырой ссылке `marky://`.
 *
 * Сначала [normalizeMarkyAddress] сводит строку к каноническому адресу.
 * [handleDeepLink] собирает стек от стартового назначения графа, поэтому на время
 * вызова стартом становится вкладка адреса ([tabOfMarkyAddress]), затем старт
 * возвращается на заметки. `null` и строка, которую нормализация не приняла, не вызывают колбэки.
 *
 * @param setStart подменяет стартовое назначение графа на вкладку.
 * @param handleDeepLink передаёт уже нормализованный адрес в навигацию. `true` — маршрут найден.
 * @param openNotes открывает список заметок, если навигация адрес не приняла.
 */
internal class MarkyDeeplinkHandler(
    private val setStart: (MainTab) -> Unit,
    private val handleDeepLink: (String) -> Boolean,
    private val openNotes: () -> Unit,
) {
    /**
     * Обрабатывает одну сырую ссылку.
     *
     * @param raw строка диплинка. `null` — вход отсутствует.
     * Пробелы по краям, query и fragment снимает [normalizeMarkyAddress].
     * Если адрес не собран, метод выходит и не трогает граф.
     * Иначе ставит вкладку адреса, один раз вызывает [handleDeepLink] и возвращает старт на [MainTab.Notes].
     * Когда навигация вернула `false`, вызывает [openNotes].
     */
    fun open(raw: String?) {
        if (raw == null) return
        val address = normalizeMarkyAddress(raw) ?: return
        // handleDeepLink rebuilds the stack from the graph start, so the link's tab is selected first.
        setStart(tabOfMarkyAddress(address))
        val handled = handleDeepLink(address)
        setStart(MainTab.Notes)
        if (!handled) openNotes()
    }

    /**
     * Выбирает вкладку уже нормализованного адреса. Нужна, чтобы стек диплинка
     * начинался в графе этой вкладки, а не в заметках.
     *
     * @param address адрес после [normalizeMarkyAddress], не сырая строка.
     * @return [MainTab.Weather] для `marky://weather` и путей под ним,
     * [MainTab.Tasks] для `marky://tasks` и путей под ним.
     * Поиск, список заметок и заметка с id дают [MainTab.Notes].
     */
    private fun tabOfMarkyAddress(address: String): MainTab = when {
        address == MARKY_WEATHER || address.startsWith("$MARKY_WEATHER/") -> MainTab.Weather
        address == MARKY_TASKS || address.startsWith("$MARKY_TASKS/") -> MainTab.Tasks
        else -> MainTab.Notes
    }

    /**
     * Сводит сырую строку к одному из семи адресов экрана либо отвергает её.
     * Адрес дальше сравнивается с шаблоном навигации, поэтому id записывается канонически.
     *
     * @param raw сырая ссылка. Крайние пробелы отбрасываются. Всё после `#`, затем после `?`, не читается.
     * @return `marky://notes`, `marky://notes/{id}`, `marky://search`, `marky://weather`,
     * `marky://tasks`, `marky://tasks/{дата}` или `marky://tasks/{дата}/{id}`. Иначе `null`.
     *
     * `null`, если нет `://` или схема не `marky` (регистр схемы не важен),
     * после схемы пусто, в остатке есть `@`, хост пустой или содержит `:`.
     * Хост сравнивается точно: `notes`, `search`, `weather`, `tasks`.
     * У поиска и погоды любой непустой путь — `null`.
     * Пустой id заметки даёт список заметок. Больше одного сегмента у заметки, включая хвостовой `/`, — `null`.
     * Дата остаётся только когда [CalendarDay.parseIso] её принимает. Некалендарная дата даёт список задач, не `null`.
     * Три и больше сегментов у задач — `null`.
     * Битый процент или битый UTF-8 в любом сегменте — `null` на весь адрес.
     */
    private fun normalizeMarkyAddress(raw: String): String? {
        val stripped = raw.trim().substringBefore('#').substringBefore('?')
        val schemeSeparator = stripped.indexOf("://")
        if (schemeSeparator <= 0) return null
        val scheme = stripped.substring(0, schemeSeparator)
        if (!scheme.equals("marky", ignoreCase = true)) return null
        val remainder = stripped.substring(schemeSeparator + 3)
        if (remainder.isEmpty() || remainder.contains('@')) return null
        val slash = remainder.indexOf('/')
        val host = if (slash < 0) remainder else remainder.substring(0, slash)
        val path = if (slash < 0) "" else remainder.substring(slash + 1)
        if (host.isEmpty() || host.contains(':')) return null
        val decoded = pathSegments(path) ?: return null
        return when (host) {
            "notes" -> notesAddress(decoded)
            "search" -> if (decoded.isEmpty()) MARKY_SEARCH else null
            "weather" -> if (decoded.isEmpty()) MARKY_WEATHER else null
            "tasks" -> tasksAddress(decoded)
            else -> null
        }
    }

    /**
     * Режет путь после хоста на сегменты и декодирует каждый.
     * Слэш внутри id должен прийти как `%2F`: разрез идёт до [decodeSegment], поэтому такой слэш сегмент не делит.
     *
     * @param path путь без хоста. У `marky://notes/gone` это `gone`. Пустая строка — пути нет (`marky://notes`, `marky://notes/`).
     * @return список декодированных сегментов. Пустой путь даёт пустой список, это отсутствие id, а не ошибка.
     * `null`, если хотя бы один сегмент не декодировался.
     * Пустой кусок между слэшами сохраняется пустой строкой: `gone/` становится `["gone", ""]`.
     */
    private fun pathSegments(path: String): List<String>? {
        if (path.isEmpty()) return emptyList()
        return path.split('/').map { segment -> decodeSegment(segment) ?: return null }
    }

    /**
     * Собирает адрес заметок из уже декодированных сегментов.
     *
     * @param segments сегменты пути хоста `notes`.
     * @return `marky://notes`, если сегментов нет или единственный сегмент пустой.
     * Один непустой сегмент кодируется через [encodeSegment] и становится id.
     * Два и больше сегментов, в том числе пустой хвост после id, дают `null`: лишний путь не открывает заметку.
     */
    private fun notesAddress(segments: List<String>): String? = when {
        segments.isEmpty() || (segments.size == 1 && segments[0].isEmpty()) -> MARKY_NOTES
        segments.size == 1 -> "$MARKY_NOTES/${encodeSegment(segments[0])}"
        else -> null
    }

    /**
     * Собирает адрес задач из уже декодированных сегментов.
     *
     * @param segments сегменты пути хоста `tasks`: дата, затем необязательный id.
     * @return `marky://tasks`, если сегментов нет.
     * Один сегмент — день ([dayAddress]). Два сегмента — день и id.
     * Пустой id (`дата/`) оставляет только день. Некалендарная дата тоже остаётся списком задач, id при этом отбрасывается.
     * Три и больше сегментов дают `null`.
     */
    private fun tasksAddress(segments: List<String>): String? = when (segments.size) {
        0 -> MARKY_TASKS
        1 -> dayAddress(segments[0])
        2 -> {
            val day = dayAddress(segments[0])
            if (day == MARKY_TASKS || segments[1].isEmpty()) day else "$day/${encodeSegment(segments[1])}"
        }
        else -> null
    }

    /**
     * Проверяет сегмент даты и строит адрес дня.
     * Дата в шаблоне навигации литеральная, поэтому повторно не кодируется.
     *
     * @param date один декодированный сегмент, ожидается `YYYY-MM-DD`.
     * @return `marky://tasks/{date}`, если [CalendarDay.parseIso] дату принял.
     * Иначе `marky://tasks`: некалендарный день открывает список, а не отвергает ссылку.
     */
    private fun dayAddress(date: String): String =
        if (CalendarDay.parseIso(date) == null) MARKY_TASKS else "$MARKY_TASKS/$date"

    /**
     * Percent-decoding одного сегмента пути. Плюс пробелом не считается: `a+b` остаётся `a+b`.
     * Нужен, чтобы понять id до [encodeSegment] и отвергнуть битую ссылку целиком.
     *
     * @param segment кусок пути между слэшами, ещё не декодированный.
     * @return декодированная строка. Без `%` возвращается как есть.
     * `null`, если после `%` нет двух hex-цифр (`%`, `%F`, `%ZZ`),
     * суррогатная пара разорвана или [decodeToString] подставил U+FFFD.
     * `%FF` — байт `0xFF`, он не начинает символ UTF-8, поэтому это `null`, а не символ замены.
     * `%00` декодируется в NUL и остаётся сегментом: это не битый UTF-8.
     */
    private fun decodeSegment(segment: String): String? {
        if ('%' !in segment) return segment
        val bytes = ArrayList<Byte>(segment.length)
        var index = 0
        while (index < segment.length) {
            val character = segment[index]
            when {
                character == '%' -> {
                    if (index + 2 >= segment.length) return null
                    val value = segment.substring(index + 1, index + 3).toIntOrNull(16) ?: return null
                    bytes.add(value.toByte())
                    index += 3
                }
                character.isHighSurrogate() -> {
                    val next = index + 1
                    if (next >= segment.length || !segment[next].isLowSurrogate()) return null
                    segment.substring(index, next + 1).encodeToByteArray().forEach { bytes.add(it) }
                    index += 2
                }
                character.isLowSurrogate() -> return null
                else -> {
                    character.toString().encodeToByteArray().forEach { bytes.add(it) }
                    index += 1
                }
            }
        }
        val decoded = bytes.toByteArray().decodeToString()
        if (decoded.contains('\uFFFD')) return null
        return decoded
    }

    /**
     * Пишет сегмент в percent-encoding для канонического адреса.
     * Набор без кодирования — unreserved из RFC 3986: буквы, цифры, `-`, `.`, `_`, `~`.
     * Так `marky://notes/a%20b` и заметка с пробелом сходятся в один и тот же uri-шаблон.
     *
     * @param value сегмент после [decodeSegment]. Проценты в нём уже разобраны.
     * @return тот же текст, где каждый прочий байт UTF-8 записан как `%HH` в верхнем регистре.
     * Пробел даёт `%20`, плюс — `%2B`, «П» — `%D0%9F`. `null` не возвращает: отбор битых данных делает [decodeSegment].
     */
    private fun encodeSegment(value: String): String = buildString {
        for (byte in value.encodeToByteArray()) {
            val bits = byte.toInt() and 0xFF
            val asChar = bits.toChar()
            if (
                asChar in 'A'..'Z' ||
                asChar in 'a'..'z' ||
                asChar in '0'..'9' ||
                asChar == '-' ||
                asChar == '.' ||
                asChar == '_' ||
                asChar == '~'
            ) {
                append(asChar)
            } else {
                append('%')
                append(HEX[bits ushr 4])
                append(HEX[bits and 0x0F])
            }
        }
    }

    private companion object {
        private const val HEX = "0123456789ABCDEF"
    }
}

internal fun NavController.markyDeeplinkHandler(): MarkyDeeplinkHandler = MarkyDeeplinkHandler(
    setStart = { tab -> setMarkyStart(tab) },
    handleDeepLink = { address ->
        handleDeepLink(NavDeepLinkRequest.Builder.fromUri(NavUri(address)).build())
    },
    openNotes = {
        navigate(NotesGraphRoute) {
            popUpTo(graph.id) { inclusive = true }
            launchSingleTop = true
        }
    },
)

private fun NavController.setMarkyStart(tab: MainTab) {
    when (tab) {
        MainTab.Notes -> graph.setStartDestination(NotesGraphRoute)
        MainTab.Tasks -> graph.setStartDestination(TasksGraphRoute)
        MainTab.Weather -> graph.setStartDestination(WeatherGraphRoute)
    }
}
