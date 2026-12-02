package com.example.classschedulereminderapplication.data

import kotlin.math.abs

/** One word found by the text reader, with where it sits on the page. */
class ScanWord(
    val text: String,
    val left: Float,
    val right: Float,
    val centerY: Float,
    val height: Float
) {
    val centerX: Float get() = (left + right) / 2f

    /** Height on the page after the photo's tilt was corrected. */
    var y: Float = 0f
}

/**
 * Reads school registration forms (COR) that are printed as a table:
 * ClassID | Code | Description | Unit | From | To | Day | Room.
 * It uses where each word sits on the page, so it also works on a tilted photo.
 * A subject can have several lines (for example two meeting times).
 */
object CorParser {
    private val dayRegex = Regex("(?i)(mon|tues?|wed|thu(?:rs?)?|fri|sat|sun)")
    private val timeRegex = Regex("(\\d{1,2})[:.](\\d{2})\\s*([AaPp]\\.?[Mm]\\.?)?")
    private val signatureRegex = Regex("^[A-Z]{1,2}\\.[A-Z]")
    private val idRegex = Regex("[0-9OolI]{7,8}")
    private val unitHeader = Regex("(?i)^units?$")
    private val oneDigit = Regex("[1-9]")
    private val exactTime = Regex("^\\d{1,2}[:.]\\d{2}(?:[AaPp][Mm])?$")
    private val dayNames = listOf("mon", "tue", "wed", "thu", "fri", "sat", "sun")

    private class Row(val words: List<ScanWord>) {
        val y: Float = words.map { it.y }.average().toFloat()
        val starts = IntArray(words.size)
        val text: String
        val times: List<MatchResult>
        var id: ScanWord? = null

        init {
            val sb = StringBuilder()
            words.forEachIndexed { i, w ->
                starts[i] = sb.length
                sb.append(w.text).append(' ')
            }
            text = sb.toString().trim()
            times = timeRegex.findAll(text).toList()
        }

        /** The word that holds the character at this position of the text. */
        fun wordAt(position: Int): ScanWord {
            var index = 0
            for (i in words.indices) if (starts[i] <= position) index = i
            return words[index]
        }
    }

    private class Subject {
        var code = ""
        val description = mutableListOf<Pair<Float, String>>()
    }

    private fun dayOf(text: String): Int = when (text.lowercase().take(3)) {
        "mon" -> 0
        "tue" -> 1
        "wed" -> 2
        "thu" -> 3
        "fri" -> 4
        "sat" -> 5
        else -> 6
    }

    private fun fragmentDay(letters: String): Int? = when (letters.lowercase()) {
        "hu" -> 3
        "ue" -> 1
        "ed" -> 2
        else -> null
    }

    /** A 3-letter word that is almost a day name (the reader may mix up a letter): "Frl" -> Fri. */
    private fun fuzzyDay(token: String): Int? {
        val t = token.lowercase().replace('1', 'i').replace('l', 'i').replace('0', 'o').replace('5', 's')
        if (t.length != 3 || !t.all { it.isLetter() }) return null
        for (i in dayNames.indices) {
            val same = (0..2).count { t[it] == dayNames[i][it] }
            if (same >= 2) return i
        }
        return null
    }

    /** The days in one word: "Wed", "TueThu", "MonWed" ... */
    private fun tokenDays(token: String, next: String?): List<Int> {
        if (dayRegex.containsMatchIn(token)) {
            return dayRegex.findAll(token).map { dayOf(it.value) }.distinct().toList()
        }
        val letters = token.filter { it.isLetter() }
        fragmentDay(letters)?.let { return listOf(it) }
        if (letters == "M" && next != null) {
            val nextLetters = next.filter { it.isLetter() }
            if (dayRegex.containsMatchIn(next) || fragmentDay(nextLetters) != null) return listOf(0)
        }
        val core = token.filter { it.isLetterOrDigit() }
        if (core.length == 3) fuzzyDay(core)?.let { return listOf(it) }
        if (core.length == 6) {
            val a = fuzzyDay(core.substring(0, 3))
            val b = fuzzyDay(core.substring(3))
            if (a != null && b != null) return if (a != b) listOf(a, b) else listOf(a)
        }
        return emptyList()
    }

    private fun median(values: List<Float>): Float {
        val sorted = values.sorted()
        return sorted[sorted.size / 2]
    }

    /** How much the page is tilted: the slope that makes the text lines line up best. */
    private fun findSlope(words: List<ScanWord>): Float {
        var best = 0f
        var bestScore = -1L
        for (k in -75..75) {
            val slope = k * 0.002f
            val histogram = HashMap<Int, Int>()
            for (w in words) {
                val bin = Math.floor(((w.centerY - slope * w.centerX) / 3f).toDouble()).toInt()
                histogram[bin] = (histogram[bin] ?: 0) + 1
            }
            var score = 0L
            for (count in histogram.values) score += count.toLong() * count
            if (score > bestScore || (score == bestScore && abs(slope) < abs(best))) {
                bestScore = score
                best = slope
            }
        }
        return best
    }

    fun parse(allWords: List<ScanWord>): List<FoundClass> {
        val words = allWords.filter { it.text.isNotBlank() && it.height > 0f }
        if (words.size < 10) return emptyList()

        val h = median(words.map { it.height })
        val slope = findSlope(words)
        words.forEach { it.y = it.centerY - slope * it.centerX }

        // 1. group the words into lines of the table.
        // The distance between two lines of the table is measured from the "From" times.
        val timeWords = words.filter { exactTime.matches(it.text) }
        var pitch: Float? = null
        if (timeWords.size >= 2) {
            val threshold = (timeWords.minOf { it.left } + timeWords.maxOf { it.left }) / 2f
            val ys = timeWords.filter { it.left <= threshold }.map { it.y }.sorted()
            val gaps = ys.zipWithNext { a, b -> b - a }.filter { it > 0.3f * h }
            pitch = gaps.minOrNull()
        }
        val tolerance = if (pitch == null) 0.5f * h else (0.45f * pitch).coerceIn(0.25f * h, 0.8f * h)
        val rowPitch = pitch ?: (1.3f * h)

        val rows = ArrayList<Row>()
        var current = ArrayList<ScanWord>()
        var sum = 0f
        for (w in words.sortedBy { it.y }) {
            if (current.isNotEmpty() && abs(w.y - sum / current.size) > tolerance) {
                rows.add(Row(current.sortedBy { it.centerX }))
                current = ArrayList()
                sum = 0f
            }
            current.add(w)
            sum += w.y
        }
        if (current.isNotEmpty()) rows.add(Row(current.sortedBy { it.centerX }))

        // 2. where the "From" column is
        val fromPositions = ArrayList<Float>()
        for (row in rows) {
            if (row.times.size >= 2 && row.words.any { dayRegex.containsMatchIn(it.text) || fragmentDay(it.text) != null }) {
                fromPositions.add(row.wordAt(row.times[0].range.first).left)
            }
        }
        if (fromPositions.isEmpty()) return emptyList()
        val fromX = median(fromPositions)

        // where the "Unit" column is (its number is not part of the subject name)
        val unitX = words.filter { unitHeader.matches(it.text) }.minByOrNull { it.y }?.centerX

        // 3. the lines that start a subject (they begin with a class number)
        val idRows = ArrayList<Row>()
        for (row in rows) {
            val id = row.words.firstOrNull {
                it.left < fromX - 5 && idRegex.matches(it.text) && it.text.count { c -> c.isDigit() } >= 4
            }
            if (id != null) {
                row.id = id
                idRows.add(row)
            }
        }
        if (idRows.isEmpty()) return emptyList()
        idRows.sortBy { it.y }

        // Which subject a line belongs to: the one above it, or (for time lines only) the one below
        // when that one is clearly closer.
        fun ownerOf(y: Float, allowNext: Boolean, limit: Float): Row? {
            val before = idRows.lastOrNull { it.y <= y }
            val after = idRows.firstOrNull { it.y > y }
            var owner = before
            var distance = if (before != null) y - before.y else Float.MAX_VALUE
            if (allowNext && after != null && after.y - y < 0.5f * distance) {
                owner = after
                distance = after.y - y
            }
            return if (distance <= limit) owner else null
        }

        fun segments(list: List<ScanWord>): List<List<ScanWord>> {
            val result = ArrayList<List<ScanWord>>()
            var part = ArrayList<ScanWord>()
            for (w in list) {
                if (part.isNotEmpty() && w.left - part.last().right > 3f * h) {
                    result.add(part)
                    part = ArrayList()
                }
                part.add(w)
            }
            if (part.isNotEmpty()) result.add(part)
            return result
        }

        // 4. subject names, and the lines that hold the days and times
        val subjects = HashMap<Row, Subject>()
        idRows.forEach { subjects[it] = Subject() }
        val meetings = ArrayList<Triple<Row, Row, List<ScanWord>>>()

        for (row in rows) {
            val hasTimes = row.times.size >= 2
            val owner = if (row.id != null) row else ownerOf(row.y, hasTimes, if (hasTimes) 3f * rowPitch else 1.6f * rowPitch)
            if (owner == null) continue

            val left = row.words.filter {
                it.left < fromX - 5 && it.right <= fromX + 2 &&
                        !(unitX != null && oneDigit.matches(it.text) && abs(it.centerX - unitX) <= 2f * h)
            }
            val subject = subjects[owner]!!
            if (left.isNotEmpty()) {
                val id = row.id
                if (id != null) {
                    var parts = segments(left.filter { it.left > id.left + 1f })
                    if (parts.size >= 2) {
                        subject.code = parts[0].joinToString(" ") { it.text }
                        parts = parts.drop(1)
                    }
                    if (parts.isNotEmpty()) {
                        subject.description.add(row.y to parts.joinToString(" ") { p -> p.joinToString(" ") { it.text } })
                    }
                } else {
                    val text = left.joinToString(" ") { it.text }
                    if (text.count { it.isLetter() } >= 2) subject.description.add(row.y to text)
                }
            }
            if (hasTimes) {
                meetings.add(Triple(row, owner, row.words.filter { it.left >= fromX - 5 }))
            }
        }

        // 5. read each meeting: times, days, room
        val found = ArrayList<FoundClass>()
        for ((_, owner, right) in meetings) {
            val sb = StringBuilder()
            val starts = ArrayList<Int>()
            for (w in right) {
                starts.add(sb.length)
                sb.append(w.text).append(' ')
            }
            val text = sb.toString()
            val times = timeRegex.findAll(text).toList()
            if (times.size < 2) continue
            val a = times[0]
            val b = times[1]

            val afterStart = starts.indexOfFirst { it >= b.range.last + 1 }
            val after = if (afterStart >= 0) right.subList(afterStart, right.size) else emptyList()

            // days are in the first words after the "To" time
            val days = ArrayList<Int>()
            var lastDayIndex = -1
            var junk = 0
            var previousRight = if (afterStart >= 1) right[afterStart - 1].right else 0f
            for (i in 0 until minOf(4, after.size)) {
                val w = after[i]
                if (signatureRegex.containsMatchIn(w.text)) break
                if (w.left - previousRight > 6f * h) break
                val ds = tokenDays(w.text, after.getOrNull(i + 1)?.text)
                if (ds.isNotEmpty()) {
                    ds.forEach { if (it !in days) days.add(it) }
                    lastDayIndex = i
                    previousRight = w.right
                } else if (lastDayIndex >= 0) {
                    break
                } else {
                    junk += 1
                    if (junk > 1) break
                    previousRight = w.right
                }
            }
            // never invent a day: a line whose day can't be read is left out
            if (days.isEmpty()) continue

            // room: the words after the days, until the teacher's signature or a big gap
            val room = ArrayList<ScanWord>()
            val previous = if (lastDayIndex >= 0) after[lastDayIndex] else null
            for (w in after.drop(lastDayIndex + 1)) {
                if (signatureRegex.containsMatchIn(w.text)) break
                if (room.isNotEmpty() && w.left - room.last().right > 3.5f * h) break
                if (room.isEmpty() && previous != null && w.left - previous.right > 8f * h) break
                room.add(w)
            }
            val roomText = room.joinToString(" ") { it.text }.trim().trimEnd('.', ',', ';')

            // times
            val sh = a.groupValues[1].toInt()
            val sm = a.groupValues[2].toInt()
            val eh = b.groupValues[1].toInt()
            val em = b.groupValues[2].toInt()
            var ss = a.groupValues[3].lowercase().take(1)
            var es = b.groupValues[3].lowercase().take(1)
            if (sm >= 60 || em >= 60 || sh > 23 || eh > 23) continue
            var inferred = false
            if (ss.isEmpty() && es.isEmpty()) {
                inferred = true
                ss = if (sh in 7..11) "a" else "p"
                es = if (eh in 7..11) "a" else "p"
            } else if (ss.isEmpty()) {
                ss = es
            } else if (es.isEmpty()) {
                es = ss
            }
            var start = (sh % 12 + if (ss == "p") 12 else 0) * 60 + sm
            val end = (eh % 12 + if (es == "p") 12 else 0) * 60 + em
            if (start >= end) {
                val flipped = start - 12 * 60
                if (flipped in 0 until end) {
                    start = flipped
                    inferred = true
                } else {
                    continue
                }
            }
            if (end - start > 360) continue

            val subject = subjects[owner]!!
            val name = subject.code.trim()
                .ifEmpty { subject.description.sortedBy { it.first }.joinToString(" ") { it.second }.trim() }
                .ifEmpty { "Untitled class" }
            for (day in days) {
                found.add(FoundClass(name, day, start, end, roomText, "", inferred))
            }
        }
        return found.distinctBy { Triple(it.name.lowercase(), it.day, it.start to it.end) }
    }
}