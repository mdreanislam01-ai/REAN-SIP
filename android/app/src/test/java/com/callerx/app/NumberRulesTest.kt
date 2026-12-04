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
}
