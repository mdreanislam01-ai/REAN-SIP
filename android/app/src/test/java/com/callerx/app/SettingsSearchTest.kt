package com.callerx.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * JVM tests for the Settings search (roadmap 3ক #1).
 *
 * `SettingsIndex` / `matchSettingsEntries` live in MainActivity.kt next to the Settings screen, so
 * they cannot be loaded in a plain JVM test without Android. The same rules are therefore
 * re-implemented here over the real index data, which is parsed out of the source file: this keeps
 * the checks honest (they fail the moment a row is deleted, renamed or a group is left without any
 * search entries) while staying runnable in CI's unit-test step.
 */
class SettingsSearchTest {

    private data class Entry(val groupId: String, val titleEn: String, val titleBn: String, val keys: String) {
        fun haystack() = "$titleEn $titleBn $keys".lowercase()
    }

    private val mainSource: String by lazy {
        val candidates = listOf(
            "src/main/java/com/callerx/app/MainActivity.kt",
            "android/app/src/main/java/com/callerx/app/MainActivity.kt"
        )
        candidates.map { java.io.File(it) }.firstOrNull { it.exists() }?.readText().orEmpty()
    }

    private val entries: List<Entry> by lazy {
        Regex("""SettingsEntry\("([a-z]+)",\s*("(?:[^"\\]|\\.)*")\s*,\s*("(?:[^"\\]|\\.)*")\s*,\s*("(?:[^"\\]|\\.)*")\)""")
            .findAll(mainSource)
            .map { m ->
                Entry(
                    m.groupValues[1],
                    unquote(m.groupValues[2]),
                    unquote(m.groupValues[3]),
                    unquote(m.groupValues[4])
                )
            }
            .toList()
    }

    private fun unquote(raw: String) = raw.removeSurrounding("\"").replace("\\\"", "\"")

    private fun match(list: List<Entry>, query: String): List<Entry> {
        val words = query.trim().lowercase().split(Regex("\\s+")).filter { it.isNotBlank() }
        if (words.isEmpty()) return list
        return list.filter { e -> words.all { w -> e.haystack().contains(w) } }
    }

    @Test
    fun indexIsParsedFromTheRealSource() {
        assertTrue("SettingsIndex could not be read from MainActivity.kt", entries.size >= 50)
    }

    @Test
    fun everySettingsGroupHasSearchEntries() {
        if (mainSource.isBlank()) return
        val codeGroups = Regex("""SettingsGroup\("([a-z]+)"""").findAll(mainSource).map { it.groupValues[1] }.toSet()
        assertTrue("no SettingsGroup ids found", codeGroups.isNotEmpty())
        codeGroups.forEach { id ->
            assertTrue("group $id has no search entries", entries.any { it.groupId == id })
        }
        assertEquals(
            "an index group id does not belong to any Settings group",
            codeGroups.sorted(),
            entries.map { it.groupId }.distinct().sorted()
        )
    }

    @Test
    fun emptyQueryKeepsEveryRow() {
        assertEquals(entries.size, match(entries, "").size)
        assertEquals(entries.size, match(entries, "   ").size)
    }

    @Test
    fun englishWordsFindTheirRow() {
        assertTrue("ring must find the ringtone row", match(entries, "ring").any { it.titleEn.contains("Ringtone") })
        assertTrue("ring must also find the louder ringtone row", match(entries, "ring").any { it.titleEn.contains("Louder") })
        assertTrue("sip must find the SIP account row", match(entries, "sip").any { it.titleEn.startsWith("SIP account") })
        assertTrue("tls must find the encrypted transport row", match(entries, "tls").any { it.titleEn.contains("TLS") })
        assertTrue("block must find a blocked-number row", match(entries, "block").any { it.titleEn.contains("Block") })
    }

    @Test
    fun banglaQueryFindsTheSameRows() {
        assertTrue("রিংটোন must find the ringtone row", match(entries, "রিংটোন").any { it.titleEn == "Ringtone" })
        assertTrue("ডার্ক must find dark mode", match(entries, "ডার্ক").any { it.titleEn == "Dark mode" })
        assertTrue("ভয়েসমেইল must find a voicemail row", match(entries, "ভয়েসমেইল").isNotEmpty())
    }

    @Test
    fun everyWordMustMatch() {
        val both = match(entries, "sip log")
        assertTrue(both.isNotEmpty())
        assertTrue(
            "every hit must mention both words",
            both.all { it.haystack().contains("sip") && it.haystack().contains("log") }
        )
        assertEquals(0, match(entries, "ringtone zzzz").size)
    }

    @Test
    fun matchesStayInsideTheirGroup() {
        val sipOnly = match(entries.filter { it.groupId == "sip" }, "blf")
        assertTrue(sipOnly.isNotEmpty())
        assertTrue(sipOnly.all { it.groupId == "sip" })
        assertEquals(0, match(entries.filter { it.groupId == "audio" }, "blf").size)
    }

    @Test
    fun rowsAreWellFormed() {
        entries.forEach { e ->
            assertTrue("empty title in ${e.groupId}", e.titleEn.isNotBlank())
            assertTrue("title with a double quote breaks the lx() rows: ${e.titleEn}", !e.titleEn.contains('"'))
            assertTrue("keywords must be lowercase: ${e.keys}", e.keys == e.keys.lowercase())
            assertTrue("keywords contain a double quote: ${e.keys}", !e.keys.contains('"'))
        }
        /* Two rows with the same title in one group would make the search result count wrong. */
        val dupes = entries.groupBy { it.groupId to it.titleEn }.filterValues { it.size > 1 }.keys
        assertTrue("duplicate rows in the search index: $dupes", dupes.isEmpty())
    }
}
