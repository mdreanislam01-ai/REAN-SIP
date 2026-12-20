package com.callerx.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** JVM tests for pure number, routing, QR parsing, and analytics helpers. */
class NumberRulesTest {

    @Test
    fun canonicalDigits_treatsLocalAndInternationalFormsAsEqual() {
        assertEquals("1712345678", canonicalDigits("+8801712345678"))
        assertEquals("1712345678", canonicalDigits("008801712345678"))
        assertEquals("1712345678", canonicalDigits("01712345678"))
        assertEquals("1712345678", canonicalDigits("8801712345678"))
        assertEquals(canonicalDigits("01712345678"), canonicalDigits("+8801712345678"))
    }

    @Test
    fun canonicalDigits_ignoresSpacesAndDashes() {
        assertEquals("1712345678", canonicalDigits("017-1234 5678"))
        assertEquals("", digitsOnly("(  ) - +"))
        assertEquals("1712", digitsOnly("+1 7-1 2"))
    }

    @Test
    fun blockedEntryMatches_exactSuffixAndWildcard() {
        assertTrue(blockedEntryMatches("01712345678", "01712345678"))
        assertTrue(blockedEntryMatches("01712345678", "+8801712345678"))
        assertTrue(blockedEntryMatches("+88017*", "01799999999"))
        assertFalse(blockedEntryMatches("01712345678", "01712345679"))
        assertFalse(blockedEntryMatches("", "01712345678"))
    }

    @Test
    fun blockedWildcards_internationalAndLocalHeads() {
        // "+88017*", "88017*" and "017*" are the same prefix in every written form of the number
        assertTrue(blockedEntryMatches("+88017*", "+8801799999999"))
        assertTrue(blockedEntryMatches("88017*", "01799999999"))
        assertTrue(blockedEntryMatches("017*", "+8801799999999"))
        assertFalse(blockedEntryMatches("017*", "01812345678"))
        // a foreign "+1*" rule must not swallow every Bangladeshi 01… number
        assertFalse(blockedEntryMatches("+1*", "01712345678"))
        assertTrue(blockedEntryMatches("+1*", "+12025550123"))
        // suffix rule
        assertTrue(blockedEntryMatches("*5678", "01712345678"))
        assertFalse(blockedEntryMatches("*5679", "01712345678"))
    }

    @Test
    fun resolveSmartRoute_matchesPrefixesRangesAndSip() {
        val rules = listOf(
            RoutingRule("1", "100-199", "SIP"),
            RoutingRule("2", "+880*", "SIM 1"),
            RoutingRule("3", "sip:", "SIP")
        )
        assertEquals("SIP", resolveSmartRoute("105", rules))
        assertEquals("SIM 1", resolveSmartRoute("+8801712345678", rules))
        assertEquals("SIP", resolveSmartRoute("sip:alice@pbx.local", rules))
        assertNull(resolveSmartRoute("+447911123456", rules))
    }

    @Test
    fun qrTools_parsesSipUriAndVCardAndTel() {
        val sip = QrTools.parsePayload("callerx://sip?user=1001&pass=sec&domain=pbx.example.com&port=5061&transport=tls")
        assertTrue(sip is QrParseResult.SipProvision)
        val acc = (sip as QrParseResult.SipProvision).account
        assertEquals("1001", acc.user)
        assertEquals("pbx.example.com", acc.domain)
        assertEquals("5061", acc.port)
        assertEquals("tls", acc.transport)

        val vcard = QrTools.parsePayload("BEGIN:VCARD\nVERSION:3.0\nFN:Rean\nTEL:+8801700000000\nEND:VCARD")
        assertTrue(vcard is QrParseResult.ContactOrNumber)
        assertEquals("Rean", (vcard as QrParseResult.ContactOrNumber).name)
        assertEquals("+8801700000000", vcard.number)

        val tel = QrTools.parsePayload("tel:+8801811111111")
        assertTrue(tel is QrParseResult.ContactOrNumber)
        assertEquals("+8801811111111", (tel as QrParseResult.ContactOrNumber).number)
    }

    @Test
    fun computeCallAnalytics_countsSipSimAndMissedCorrectly() {
        val now = 1_733_097_600_000L
        val calls = listOf(
            Person("Alice", "101", "A", ts = now - 1000L, dur = 120L, source = "SIP", callType = 2),
            Person("Bob", "+88017", "B", ts = now - 2000L, dur = 60L, source = "SIM 1", callType = 3),
            Person("Carol", "102", "C", ts = now - 3000L, dur = 60L, source = "SIP", callType = 1)
        )
        val stats = computeCallAnalytics(calls, now)
        assertEquals(3, stats.totalCalls)
        assertEquals(2, stats.sipCalls)
        assertEquals(1, stats.simCalls)
        assertEquals(1, stats.missedCalls)
        assertEquals(3, stats.sipMinutes)
        assertEquals(1, stats.simMinutes)
        assertEquals(7, stats.days.size)
    }

    @Test
    fun computeBudgetSummary_calculatesMonthlyMinutesAndCosts() {
        val now = 1_733_097_600_000L
        val lastMonth = now - 40L * 24L * 3600_000L
        val calls = listOf(
            Person("A", "101", "A", ts = now - 60_000L, dur = 180L, source = "SIP"),
            Person("B", "017", "B", ts = now - 120_000L, dur = 120L, source = "SIM 1"),
            Person("Old", "102", "O", ts = lastMonth, dur = 600L, source = "SIP")
        )
        val cfg = BudgetConfig(sipLimitMin = 10, simLimitMin = 4, sipRatePerMin = 0.5, simRatePerMin = 1.2, currency = "৳")
        val sum = computeBudgetSummary(calls, cfg, now)
        assertEquals(3, sum.sipUsedMin)
        assertEquals(2, sum.simUsedMin)
        assertEquals(1.5, sum.sipCost, 0.001)
        assertEquals(2.4, sum.simCost, 0.001)
        assertEquals(0.3f, sum.sipRatio, 0.001f)
        assertEquals(0.5f, sum.simRatio, 0.001f)
    }

    @Test
    fun sipMessageStore_normalizesPeerAddress() {
        assertEquals("1001", SipMessageStore.normalizePeer("sip:1001@pbx.local;transport=tls"))
        assertEquals("1002", SipMessageStore.normalizePeer("  sips:1002  "))
    }

    @Test
    fun portalBalanceParsers_extractJsonAndDashboardText() {
        assertEquals("https://amarip.net/", normalizePortalUrl("amarip.net/"))
        assertEquals("https://panel.voip.com", normalizePortalUrl("https://panel.voip.com"))
        assertEquals("", normalizePortalUrl("   "))

        assertEquals("142.50 BDT", extractBalanceFromJson("""{"status":"ok","data":{"balance":142.5,"currency":"BDT"}}"""))
        assertEquals("$18.25", extractBalanceFromJson("""{"credit":"18.25"}""", "$"))
        assertEquals("৳500.00", extractBalanceFromJson("""{"wallet":500,"currency":"৳"}"""))

        assertEquals("৳142.50", extractBalanceFromText("Dashboard\nAvailable Balance\n৳ 142.50\nLast Call 2026-12-02"))
        assertEquals("$12.40", extractBalanceFromText("Account Balance: $12.40"))
        assertEquals("250 TK", extractBalanceFromText("Available Credit: 250 TK"))
        assertNull(extractBalanceFromText("Payments\n04/12/2026\nCREDIT\n৳10.00\nOnline recharge via SSLCommerz"))
        assertNull(extractBalanceFromJson("""[{"type":"CREDIT","amount":10.00,"description":"Online recharge via SSLCommerz"}]""", "৳"))
        assertEquals("৳3.45", extractBalanceFromText("Balance: ৳3.45\nPayments\n04/12/2026\nCREDIT\n৳10.00\nOnline recharge via SSLCommerz"))
    }

    @Test
    fun buildSipLogSourceLabel_identifiesSpecificSipAccountAndPreservesSipFilterCompatibility() {
        assertEquals("SIP · Brilliant", buildSipLogSourceLabel("Brilliant", "09638123456", "09638123456@sip.brilliant.com.bd"))
        assertEquals("SIP · Amber IT", buildSipLogSourceLabel("", "Amber IT", "09611123456@amberit.com.bd"))
        assertEquals("SIP · 09638123456", buildSipLogSourceLabel("", "", "09638123456@sip.brilliant.com.bd"))
        assertEquals("SIP", buildSipLogSourceLabel("", "", ""))

        val now = 1_733_097_600_000L
        val calls = listOf(
            Person("Rahim", "01711111111", "R", ts = now - 1000L, dur = 0L, source = "SIP · Brilliant", callType = 3),
            Person("Karim", "01822222222", "K", ts = now - 2000L, dur = 60L, source = "SIP · Amber IT", callType = 1)
        )
        val stats = computeCallAnalytics(calls, now)
        assertEquals(2, stats.sipCalls)
        assertEquals(0, stats.simCalls)
        assertEquals(1, stats.missedCalls)
    }
}
