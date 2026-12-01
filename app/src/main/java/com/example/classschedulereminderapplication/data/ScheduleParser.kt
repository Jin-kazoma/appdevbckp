package com.example.classschedulereminderapplication.data

/** One class found in a schedule. day: 0 = Monday ... 6 = Sunday. Times are minutes after midnight. */
data class FoundClass(
    val name: String,
    val day: Int,
    val start: Int,
    val end: Int,
    val room: String,
    val instructor: String,
    val needsCheck: Boolean
)

/**
 * Turns the text of a schedule into classes. It understands lines like
 * "Math 101 / Monday 8:00-9:30 AM / Room 204 / Dr. Patel", one-line tables,
 * day codes such as MWF or TTh, and day headings. Anything it is unsure about
 * is marked "needsCheck" so the person can fix it on the Review screen.
 */
object ScheduleParser {

    private val dayWords = mapOf(
        "mon" to 0, "monday" to 0,
        "tue" to 1, "tues" to 1, "tuesday" to 1,
        "wed" to 2, "wednesday" to 2,
        "thu" to 3, "thur" to 3, "thurs" to 3, "thursday" to 3,
        "fri" to 4, "friday" to 4,
        "sat" to 5, "saturday" to 5,
        "sun" to 6, "sunday" to 6
    )

    private val compactDay = Regex("^(?:Th|TH|Su|SU|M|T|W|F|S)+$")
    private val wordRegex = Regex("[A-Za-z]+")
    private val separators = Regex("[|•·,;:]")
    private val spaces = Regex("\\s+")
    private val labelRegex = Regex("\\b(?:time|day|days|subject|schedule)\\s*:", RegexOption.IGNORE_CASE)

    private val timeRegex = Regex(
        "(?<![\\d:./-])(\\d{1,2})(?:[:.](\\d{2}))?\\s*(?:([ap]\\.?m\\.?)(?![a-z]))?" +
                "\\s*(?:-|–|—|~|\\bto\\b|\\buntil\\b)\\s*" +
                "(\\d{1,2})(?:[:.](\\d{2}))?\\s*(?:([ap]\\.?m\\.?)(?![a-z]))?(?!\\d|[-/]\\d)",
        RegexOption.IGNORE_CASE
    )

    private val strongRoom = Regex(
        "\\b(?:room|rm\\.?|studio|hall|bldg\\.?|building)\\s*#?\\s*[\\w-]*\\d[\\w-]*",
        RegexOption.IGNORE_CASE
    )
    private val labRoom = Regex(
        "\\b(?:[a-z]{2,4}\\s+)?lab(?:oratory)?(?:\\s+\\d+)?",
        RegexOption.IGNORE_CASE
    )
    private val instructorRegex = Regex(
        "\\b(?:dr|prof|professor|mr|ms|mrs|engr|atty|sir|maam)\\.?\\s+[a-z][a-z.'-]*(?:\\s+[a-z][a-z.'-]*){0,2}",
        RegexOption.IGNORE_CASE
    )

    private fun letters(text: String) = text.count { it.isLetter() }

    private fun isDayToken(word: String) =
        dayWords.containsKey(word.lowercase()) || (word.length in 2..6 && compactDay.matches(word))

    /** The days named in a text: "Monday", "Mon", "MWF", "TTh" ... */
    private fun findDays(text: String): List<Int> {
        val days = mutableListOf<Int>()
        wordRegex.findAll(text).forEach { match ->
            val word = match.value
            val single = dayWords[word.lowercase()]
            if (single != null) {
                if (single !in days) days.add(single)
            } else if (word.length in 2..6 && compactDay.matches(word)) {
                var i = 0
                while (i < word.length) {
                    val two = word.substring(i, minOf(i + 2, word.length)).lowercase()
                    val day = when {
                        two == "th" -> { i += 2; 3 }
                        two == "su" -> { i += 2; 6 }
                        else -> {
                            val c = word[i].uppercaseChar()
                            i += 1
                            when (c) {
                                'M' -> 0
                                'T' -> 1
                                'W' -> 2
                                'F' -> 4
                                else -> 5
                            }
                        }
                    }
                    if (day !in days) days.add(day)
                }
            }
        }
        return days
    }

    /** Removes days, rooms, teachers and symbols so only the subject name is left. */
    private fun cleanTitle(raw: String): String {
        var s = labelRegex.replace(raw, " ")
        s = instructorRegex.replace(s, " ")
        s = strongRoom.replace(s, " ")
        s = wordRegex.replace(s) { if (isDayToken(it.value)) " " else it.value }
        s = separators.replace(s, " ")
        s = spaces.replace(s, " ").trim().trim('-', '–', '—', ' ')
        return s
    }

    private fun isDetailLine(line: String) =
        strongRoom.containsMatchIn(line) || instructorRegex.containsMatchIn(line)

    private fun normalizeSuffix(raw: String): String? =
        if (raw.isEmpty()) null else if (raw.lowercase().startsWith("a")) "am" else "pm"

    private fun hour24(hour: Int, suffix: String) = (hour % 12) + if (suffix == "pm") 12 else 0

    /** Works out start and end (minutes) and whether AM/PM had to be guessed. */
    private fun resolveTimes(m: MatchResult): Triple<Int, Int, Boolean>? {
        val g = m.groupValues
        val sh = g[1].toInt()
        val sm = if (g[2].isEmpty()) 0 else g[2].toInt()
        var ss = normalizeSuffix(g[3])
        val eh = g[4].toInt()
        val em = if (g[5].isEmpty()) 0 else g[5].toInt()
        var es = normalizeSuffix(g[6])

        if (sm >= 60 || em >= 60 || sh > 23 || eh > 23) return null

        // 24-hour times such as 13:00-14:30
        if ((sh >= 13 || eh >= 13 || sh == 0 || eh == 0) && ss == null && es == null) {
            val s = sh * 60 + sm
            val e = eh * 60 + em
            return if (e > s && e - s <= 360) Triple(s, e, false) else null
        }

        var inferred = false
        fun guess(h: Int) = if (h in 7..11) "am" else "pm"
        if (ss == null && es == null) {
            inferred = true
            ss = guess(sh)
            es = guess(eh)
        } else if (ss == null) {
            ss = es
        } else if (es == null) {
            es = ss
        }

        var s = hour24(sh, ss!!) * 60 + sm
        val e = hour24(eh, es!!) * 60 + em
        if (s >= e) {
            // for example 11:00-1:00 PM: the start is really AM
            val flipped = s - 12 * 60
            if (flipped >= 0 && flipped < e) {
                s = flipped
                inferred = true
            } else {
                return null
            }
        }
        if (e - s > 360) return null
        return Triple(s, e, inferred)
    }

    fun parse(text: String): List<FoundClass> {
        val lines = text.lines().map { it.trim() }.filter { it.isNotEmpty() }
        val found = mutableListOf<FoundClass>()
        var lastTitle = ""
        var headerDays: List<Int> = emptyList()

        for (index in lines.indices) {
            val line = lines[index]
            val match = timeRegex.find(line)
            val times = if (match != null) resolveTimes(match) else null

            if (match == null || times == null) {
                // A table header like "Mon Tue Wed Thu Fri" is ignored
                if (wordRegex.findAll(line).count { isDayToken(it.value) } >= 3) continue
                val days = findDays(line)
                val count = letters(cleanTitle(line))
                if (days.size == 1 && count < 2) {
                    headerDays = days                       // a heading like "Monday"
                } else if (count >= 3 && !isDetailLine(line)) {
                    lastTitle = line                        // probably a subject name
                }
                continue
            }

            val (start, end, inferred) = times
            val before = line.substring(0, match.range.first)
            val after = line.substring(match.range.last + 1)
            val lookahead = lines
                .subList(index + 1, minOf(lines.size, index + 3))
                .takeWhile { timeRegex.find(it) == null }

            // Subject name
            var name = cleanTitle(before)
            if (letters(name) < 2) name = cleanTitle(after)
            if (letters(name) < 2) name = cleanTitle(lastTitle)

            // Room and teacher
            val scopes = listOf(line) + lookahead
            var room: String? = scopes.firstNotNullOfOrNull { strongRoom.find(it)?.value }
            if (room == null) room = labRoom.find(after)?.value
            if (room == null) {
                val candidate = lookahead.firstOrNull {
                    it.contains(Regex("[·|•,]")) || instructorRegex.containsMatchIn(it)
                }
                if (candidate != null) room = labRoom.find(candidate)?.value
            }
            val roomText = (room ?: "").trim().trimEnd('.', ',', ';')
            val instructor = (scopes.firstNotNullOfOrNull { instructorRegex.find(it)?.value } ?: "").trim()

            // Days
            var days = findDays(line)
            var guessed = false
            if (days.isEmpty()) days = findDays(lastTitle)
            if (days.isEmpty()) days = headerDays
            if (days.isEmpty()) {
                days = listOf(0)
                guessed = true
            }

            // Skip things like "Units 3-4" that only look like a time
            val hasSuffix = match.groupValues[3].isNotEmpty() || match.groupValues[6].isNotEmpty()
            val hasColon = match.groupValues[2].isNotEmpty() || match.groupValues[5].isNotEmpty()
            if (guessed && inferred && !hasColon && !hasSuffix) continue

            val blank = letters(name) < 2
            val finalName = if (blank) "Untitled class" else name
            for (day in days) {
                found.add(
                    FoundClass(finalName, day, start, end, roomText, instructor, inferred || guessed || blank)
                )
            }
        }
        return found.distinctBy { Triple(it.name.lowercase(), it.day, it.start to it.end) }
    }
}