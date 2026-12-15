package com.callerx.app

/**
 * v1.5.103 — provider catalogue for the Zoiper-style setup flow.
 *
 * The list is CallerX's own: the Bangladeshi entries are the real BTRC-licensed IPTSP
 * operators (with their published 096xx operator code), plus the portals people actually
 * sign up on. Choosing a provider pre-fills everything technical, so the user only types
 * the username and password their provider sent them.
 *
 * The server is prefilled from the provider's own domain. A provider that publishes a
 * different SIP host can still be corrected in the setup screen (the field stays editable)
 * and the transport is found automatically (UDP → TCP → TLS), so a wrong guess never
 * blocks the setup.
 */
data class SipProvider(
    val id: String,
    val name: String,
    val country: String,
    val flag: String,
    val host: String,
    val port: String = "5060",
    val transport: String = "AUTO",
    val portal: String = "",
    val prefix: String = "",
    /** true when the SIP host is derived from the provider's domain rather than published. */
    val hostIsGuess: Boolean = false,
    val noteEn: String = "",
    val noteBn: String = ""
)

object SipProviderCatalog {

    private fun bd(
        id: String, name: String, host: String, portal: String, prefix: String = "",
        port: String = "5060", noteEn: String = "", noteBn: String = "", guess: Boolean = true
    ) = SipProvider(
        id = id, name = name, country = "Bangladesh", flag = "🇧🇩",
        host = host, port = port, transport = "AUTO", portal = portal, prefix = prefix,
        hostIsGuess = guess, noteEn = noteEn, noteBn = noteBn
    )

    /** The Bangladeshi IPTSP operators (BTRC list) that sell SIP accounts to end users. */
    val bangladesh: List<SipProvider> = listOf(
        bd("sarker", "Sarkar Communication", "sip.sarkercommunication.com", "https://sarkercommunication.com", "09649",
            guess = false, noteEn = "IPTSP 09649 · SIP on UDP 5060", noteBn = "IPTSP ০৯৬৪৯ · SIP UDP ৫০৬০"),
        bd("amarip", "AmarIP (Semux)", "amarip.net", "https://amarip.net", "", port = "5060",
            guess = false, noteEn = "Plain SIP gateway · UDP 5060 · live balance in CallerX", noteBn = "সাধারণ SIP গেটওয়ে · UDP ৫০৬০ · CallerX-এ লাইভ ব্যালেন্স"),
        bd("bditzone", "BD iT Zone", "sip.bditzone.com", "https://bditzone.com"),
        bd("neo", "NEO Technologies", "sip.neotechbd.com", "https://www.neotechbd.com", "09678",
            noteEn = "IPTSP & IP telephony · 09678 …", noteBn = "IPTSP ও আইপি টেলিফোনি · ০৯৬৭৮ …"),
        bd("icc", "ICC Communication", "sip.icccommunication.com", "https://icccommunication.com", "09639",
            noteEn = "IPTSP 09639", noteBn = "IPTSP ০৯৬৩৯"),
        bd("amberit", "Amber IT (Dhakacom)", "sip.amberit.com.bd", "https://amberit.com.bd", "09611",
            noteEn = "IPTSP 09611 · hosted IP telephony", noteBn = "IPTSP ০৯৬১১ · হোস্টেড আইপি টেলিফোনি"),
        bd("bdcom", "BDCOM (Kotha)", "sip.bdcom.com", "https://bdcom.com", "09666",
            noteEn = "IPTSP 09666 · Kotha IP phone", noteBn = "IPTSP ০৯৬৬৬ · কথা আইপি ফোন"),
        bd("metronet", "MetroNet (MetroTel)", "sip.metronetbd.net", "https://metronetbd.net", "09612",
            noteEn = "IPTSP 09612", noteBn = "IPTSP ০৯৬১২"),
        bd("link3", "Link3 (Dial)", "sip.link3.net", "https://link3.net", "09678",
            noteEn = "IPTSP 09678", noteBn = "IPTSP ০৯৬৭৮"),
        bd("bracnet", "BRACNet", "sip.bracnet.net", "https://bracnet.net", "09677",
            noteEn = "IPTSP 09677", noteBn = "IPTSP ০৯৬৭৭"),
        bd("agni", "Agni Systems", "sip.agni.com", "https://agni.com", "09606",
            noteEn = "IPTSP 09606", noteBn = "IPTSP ০৯৬০৬"),
        bd("adn", "ADN Telecom", "sip.adnsl.com", "https://adnsl.com", "09610",
            noteEn = "IPTSP 09610", noteBn = "IPTSP ০৯৬১০"),
        bd("fusion", "Fusion Net", "sip.fusion.net.bd", "https://fusion.net.bd", "09604",
            noteEn = "IPTSP 09604", noteBn = "IPTSP ০৯৬০৪"),
        bd("nextonline", "Next Online (NextFone)", "sip.nextfone.net", "https://nextfone.net", "09614",
            noteEn = "IPTSP 09614", noteBn = "IPTSP ০৯৬১৪"),
        bd("race", "Race Online", "sip.race.net.bd", "https://race.net.bd", "09643",
            noteEn = "IPTSP 09643", noteBn = "IPTSP ০৯৬৪৩"),
        bd("btcl", "BTCL Alaap", "sip.btcl.gov.bd", "https://btcl.gov.bd", "09696",
            noteEn = "State IPTSP 09696 / 09697", noteBn = "রাষ্ট্রীয় IPTSP ০৯৬৯৬ / ০৯৬৯৭"),
        bd("ipcallbd", "IP Call BD", "sip.ipcallbd.com", "https://ipcallbd.com"),
        bd("skytelecom", "Skytelecom BD", "sip.skytelecom.com.bd", "https://skytelecom.com.bd"),
        bd("iconsys", "Icon Infotech", "sip.iconinfotech.com", "https://iconinfotech.com", "09644",
            noteEn = "IPTSP 09644", noteBn = "IPTSP ০৯৬৪৪"),
        bd("digicon", "Digicon Telecommunication", "sip.digicontelecom.com", "https://digicontelecom.com", "09645",
            noteEn = "IPTSP 09645", noteBn = "IPTSP ০৯৬৪৫"),
        bd("weblink", "Weblink Communications", "sip.weblink.com.bd", "https://weblink.com.bd", "09647",
            noteEn = "IPTSP 09647", noteBn = "IPTSP ০৯৬৪৭"),
        bd("premium", "Premium Connectivity", "sip.premiumconnectivity.com", "https://premiumconnectivity.com", "09648",
            noteEn = "IPTSP 09648", noteBn = "IPTSP ০৯৬৪৮"),
        bd("reddata", "Red Data", "sip.reddata.com.bd", "https://reddata.com.bd", "09640",
            noteEn = "IPTSP 09640", noteBn = "IPTSP ০৯৬৪০"),
        bd("connectbd", "ConnectBD", "sip.connectbd.net", "https://connectbd.net", "09669",
            noteEn = "IPTSP 09669", noteBn = "IPTSP ০৯৬৬৯"),
        bd("telebangla", "Tele Bangla (E-Bangla)", "sip.telebangla.com", "https://telebangla.com", "09654",
            noteEn = "IPTSP 09654", noteBn = "IPTSP ০৯৬৫৪"),
        bd("royalgreen", "Royal Green Online", "sip.royalgreenbd.com", "https://royalgreenbd.com", "09603",
            noteEn = "IPTSP 09603", noteBn = "IPTSP ০৯৬০৩"),
        bd("isn", "Information Services Network", "sip.isn.com.bd", "https://isn.com.bd", "09602",
            noteEn = "IPTSP 09602", noteBn = "IPTSP ০৯৬০২"),
        bd("bdox", "Bangladesh Online (BEXIMCO)", "sip.bdox.com", "https://bdox.com", "09609",
            noteEn = "IPTSP 09609", noteBn = "IPTSP ০৯৬০৯"),
        bd("alotalk", "Alo Talk (Alo Communications)", "sip.alotalk.com.bd", "https://alotalk.com.bd", "09699",
            noteEn = "IPTSP 09699", noteBn = "IPTSP ০৯৬৯৯"),
        bd("iptspbd", "Other IPTSP / own PBX", "", "", "",
            guess = false, noteEn = "Type the server your provider gave you", noteBn = "প্রোভাইডার যে সার্ভার দিয়েছে সেটি লিখুন")
    )

    private fun intl(
        id: String, name: String, country: String, flag: String, host: String,
        portal: String, port: String = "5060", transport: String = "AUTO"
    ) = SipProvider(id, name, country, flag, host, port, transport, portal)

    val international: List<SipProvider> = listOf(
        intl("twilio", "Twilio Elastic SIP", "United States", "🇺🇸", "sip.twilio.com", "https://www.twilio.com"),
        intl("callcentric", "Callcentric", "United States", "🇺🇸", "callcentric.com", "https://www.callcentric.com"),
        intl("voipms", "VoIP.ms", "Canada", "🇨🇦", "us-east.voip.ms", "https://voip.ms"),
        intl("telnyx", "Telnyx", "United States", "🇺🇸", "sip.telnyx.com", "https://telnyx.com"),
        intl("plivo", "Plivo", "India", "🇮🇳", "phone.plivo.com", "https://www.plivo.com"),
        intl("exotel", "Exotel", "India", "🇮🇳", "sip.exotel.com", "https://exotel.com"),
        intl("sipgate_de", "sipgate", "Germany", "🇩🇪", "sipgate.de", "https://www.sipgate.de"),
        intl("easybell", "easybell", "Germany", "🇩🇪", "sip.easybell.de", "https://www.easybell.de"),
        intl("zadarma", "Zadarma", "Bulgaria", "🇧🇬", "sip.zadarma.com", "https://zadarma.com"),
        intl("voipfone", "Voipfone", "United Kingdom", "🇬🇧", "sip.voipfone.net", "https://www.voipfone.co.uk"),
        intl("aa", "Andrews & Arnold", "United Kingdom", "🇬🇧", "voiceless.aa.net.uk", "https://www.aa.net.uk"),
        intl("maxo", "MaxoTel", "Australia", "🇦🇺", "sip.maxo.com.au", "https://maxo.com.au"),
        intl("crazytel", "Crazytel", "Australia", "🇦🇺", "sip.crazytel.net.au", "https://crazytel.com.au"),
        intl("ovh_be", "OVH Telecom", "Belgium", "🇧🇪", "sip.ovh.be", "https://www.ovh.com"),
        intl("3cx", "3CX Hosted PBX", "United States", "🇺🇸", "pbx.3cx.com", "https://www.3cx.com"),
        intl("sipnet", "SIPNET", "Other", "🌍", "sipnet.net", "https://www.sipnet.net"),
        intl("other", "Other provider / own PBX", "Other", "🌍", "", "")
    )

    /** Countries in the order the wizard shows them: Bangladesh first, then the rest. */
    val countryOrder: List<String> = listOf(
        "Bangladesh", "United States", "United Kingdom", "India", "Canada", "Germany",
        "Australia", "Belgium", "Bulgaria", "Other"
    )

    fun all(): List<SipProvider> = bangladesh + international

    fun byCountry(country: String): List<SipProvider> =
        if (country == "Bangladesh") bangladesh else international.filter { it.country == country }

    fun flagOf(country: String): String = all().firstOrNull { it.country == country }?.flag ?: "🌍"

    fun countOf(country: String): Int = byCountry(country).size

    fun byId(id: String): SipProvider? = all().firstOrNull { it.id == id }

    /** Free-text search over provider name, country, portal and host. */
    fun search(query: String): List<SipProvider> {
        val q = query.trim().lowercase(java.util.Locale.US)
        if (q.isBlank()) return emptyList()
        return all().filter { p ->
            p.name.lowercase(java.util.Locale.US).contains(q) ||
                p.country.lowercase(java.util.Locale.US).contains(q) ||
                p.host.lowercase(java.util.Locale.US).contains(q) ||
                p.portal.lowercase(java.util.Locale.US).contains(q) ||
                (p.prefix.isNotBlank() && p.prefix.contains(q))
        }
    }

    /**
     * v1.5.104 — each provider gets its own permanent brand colour, used by the logo tile in the
     * setup wizard and the account cards. The wizard also looks for a real logo file
     * (`res/drawable/logo_<id>`) first: drop one in and it replaces the tile automatically,
     * nothing else has to change.
     */
    private val brandColors: Map<String, String> = mapOf(
        "sarker" to "#0E7FC0", "amarip" to "#16A34A", "bditzone" to "#1D4ED8", "neo" to "#16A34A",
        "icc" to "#0EA5E9", "amberit" to "#F97316", "bdcom" to "#7C3AED", "metronet" to "#0F766E",
        "link3" to "#2563EB", "bracnet" to "#DC2626", "agni" to "#EA580C", "adn" to "#0891B2",
        "fusion" to "#9333EA", "nextonline" to "#059669", "race" to "#B91C1C", "btcl" to "#1E40AF",
        "ipcallbd" to "#0284C7", "skytelecom" to "#334155", "iconsys" to "#DB2777",
        "digicon" to "#4F46E5", "weblink" to "#0D9488", "premium" to "#C2410C", "reddata" to "#DC2626",
        "connectbd" to "#0369A1", "telebangla" to "#15803D", "royalgreen" to "#15803D",
        "isn" to "#1D4ED8", "bdox" to "#BE123C", "alotalk" to "#7C3AED", "iptspbd" to "#64748B",
        "twilio" to "#F22F46", "telnyx" to "#00C2A8", "plivo" to "#1F8A70", "callcentric" to "#E11D48",
        "voipms" to "#16A34A", "exotel" to "#22C55E", "sipgate_de" to "#F59E0B", "easybell" to "#2563EB",
        "zadarma" to "#0EA5E9", "voipfone" to "#0284C7", "aa" to "#E4002B", "maxo" to "#0EA5E9",
        "crazytel" to "#F59E0B", "ovh_be" to "#123F6D", "3cx" to "#F59E0B", "sipnet" to "#3B82F6",
        "other" to "#64748B"
    )

    fun brandColorHex(id: String): String = brandColors[id] ?: "#546E7A"

    /** The balance portal CallerX should pre-fill for a provider (empty when unknown). */
    fun portalFor(p: SipProvider?): String = p?.portal.orEmpty()

    /** Two characters for the round badge in front of a provider name. */
    fun monogram(name: String): String {
        val words = name.replace("(", " ").replace(")", " ").split(" ").filter { it.isNotBlank() }
        return when {
            words.isEmpty() -> "SIP"
            words.size == 1 -> words[0].take(2).uppercase(java.util.Locale.US)
            else -> (words[0].take(1) + words[1].take(1)).uppercase(java.util.Locale.US)
        }
    }
}
