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

    private fun readSource(fileName: String): String {
        val candidates = listOf(
            "src/main/java/com/callerx/app/$fileName",
            "android/app/src/main/java/com/callerx/app/$fileName"
        )
        return candidates.map { java.io.File(it) }.firstOrNull { it.exists() }?.readText().orEmpty()
    }

    private val mainSource: String by lazy { readSource("MainActivity.kt") }
    private val moreSource: String by lazy { readSource("CallerXMore.kt") + "\n" + readSource("CallerXMore2.kt") }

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
    /* -------------------------------------------------------------------------------
       v1.5.119 — settings audit: every row of every Settings page must be reachable by the
       search. The search filters a page row by row (LocalSettingsSearchHits), so a row whose
       title has no matching index entry silently disappears while a query is typed, and an
       index entry without a row makes a group say "1 matching option" and then show nothing.
       These checks parse the real SettingRow / MoreRow calls out of the sources.
       ------------------------------------------------------------------------------- */

    private data class Row(val groupId: String, val titleEn: String, val titleBn: String)

    private fun normalize(raw: String): String =
        raw.lowercase().replace(Regex("[^\\p{L}\\p{N}\\p{M}]+"), " ").trim().replace(Regex("\\s+"), " ")

    /** Same rule as `settingsEntryDescribesRow` in MainActivity.kt. */
    private fun describes(indexTitle: String, rowTitle: String): Boolean {
        val e = normalize(indexTitle)
        val r = normalize(rowTitle)
        if (e.isBlank() || r.isBlank()) return false
        return e == r || e.startsWith("$r ") || r.startsWith("$e ")
    }

    private val rows: List<Row> by lazy {
        val out = mutableListOf<Row>()
        val lines = mainSource.lines()
        val starts = lines.mapIndexedNotNull { i, l ->
            Regex("""\s*"(\w+)" -> if \(!rowVisible\(""").find(l)?.let { it.groupValues[1] to i }
        }.sortedBy { it.second }
        starts.forEachIndexed { idx, (group, start) ->
            val end = starts.getOrNull(idx + 1)?.second ?: (start + 500).coerceAtMost(lines.size)
            val block = lines.subList(start, end).joinToString("\n")
            Regex("""SettingRow\(\s*(?:Icons\.[\w.]+|[\w.()]+)\s*,\s*(?:Palette\[\d+]|[\w.()]+)\s*,\s*lx\("((?:[^"\\]|\\.)*)"\s*,\s*"((?:[^"\\]|\\.)*)"\)""")
                .findAll(block)
                .forEach { m -> out += Row(group, unquote(m.groupValues[1]), unquote(m.groupValues[2])) }
            /* Rows without an lx() pair ("SIM 1", "SIM 2") are searched by their single title. */
            Regex("""SettingRow\(\s*(?:Icons\.[\w.]+|[\w.()]+)\s*,\s*(?:Palette\[\d+]|[\w.()]+)\s*,\s*"((?:[^"\\]|\\.)*)"\s*,""")
                .findAll(block)
                .forEach { m -> out += Row(group, unquote(m.groupValues[1]), "") }
        }
        /* The "More options" page is one long page built from MoreRow calls in two files. */
        Regex("""MoreRow\(\s*Icons\.[\w.]+\s*,\s*(?:\n\s*)?lx\("((?:[^"\\]|\\.)*)"\s*,\s*"((?:[^"\\]|\\.)*)"\)""")
            .findAll(moreSource)
            .forEach { m -> out += Row("more", unquote(m.groupValues[1]), unquote(m.groupValues[2])) }
        out
    }

    @Test
    fun everySettingsRowIsParsed() {
        assertTrue("no SettingRow could be read from the sources", rows.size >= 100)
        val perGroup = rows.groupBy { it.groupId }.mapValues { it.value.size }
        assertTrue("the More options page rows were not found: $perGroup", perGroup["more"] == 35)
    }

    @Test
    fun everyRowCanBeFoundInBothLanguages() {
        if (rows.isEmpty()) return
        val missing = rows.filter { row ->
            val groupEntries = entries.filter { it.groupId == row.groupId }
            val english = groupEntries.any { describes(it.titleEn, row.titleEn) }
            val bangla = row.titleBn.isBlank() || groupEntries.any { describes(it.titleBn, row.titleBn) }
            !english || !bangla
        }
        assertTrue(
            "these rows would vanish from a searched page because no index entry describes them: " +
                missing.take(12).joinToString { "${it.groupId}/${it.titleEn}" },
            missing.isEmpty()
        )
    }

    @Test
    fun everyIndexEntryHasItsRow() {
        if (rows.isEmpty()) return
        val orphans = entries.filter { e ->
            val groupRows = rows.filter { it.groupId == e.groupId }
            groupRows.none { describes(e.titleEn, it.titleEn) || (it.titleBn.isNotBlank() && describes(e.titleBn, it.titleBn)) }
        }
        assertTrue(
            "these index entries make a group promise a result that no row shows: " +
                orphans.take(12).joinToString { "${it.groupId}/${it.titleEn}" },
            orphans.isEmpty()
        )
    }

    @Test
    fun aMatchedQueryAlwaysLeavesAtLeastOneRowOnThePage() {
        if (rows.isEmpty()) return
        /* The exact failure v1.5.119 fixes: the group header counted 3 matches while the page
           listed every row. For a few real queries, the rows that survive the filter must be the
           ones the group counted - never zero while the group says it has matches. */
        listOf("ring", "sip", "backup", "pin", "recording", "রিং", "কল").forEach { query ->
            val hits = match(entries, query)
            hits.groupBy { it.groupId }.forEach { (groupId, groupHits) ->
                val visible = rows.filter { it.groupId == groupId }.filter { row ->
                    groupHits.any { describes(it.titleEn, row.titleEn) || (row.titleBn.isNotBlank() && describes(it.titleBn, row.titleBn)) }
                }
                assertTrue(
                    "query \"$query\" counts ${groupHits.size} row(s) in group $groupId but the page would show none",
                    visible.isNotEmpty()
                )
                assertTrue(
                    "query \"$query\": ${visible.size} row(s) vs ${groupHits.size} counted in $groupId; " +
                        "rows=" + visible.take(8).joinToString { it.titleEn } +
                        " | hits=" + groupHits.take(8).joinToString { it.titleEn },
                    visible.size <= groupHits.size
                )
            }
        }
    }
}
