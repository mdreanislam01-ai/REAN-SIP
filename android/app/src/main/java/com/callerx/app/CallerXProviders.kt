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

    /**
     * v1.5.105 — the Bangladeshi IPTSP operators (BTRC licensee list), with the domains that were
     * checked one by one: every website below answers in DNS today, and every SIP host either
     * resolves in DNS or was seen registering a real CallerX account. A host that the operator
     * does not publish (only the website is public) still gets its domain pre-filled so the field
     * is useful, and is marked as a guess — the setup screen says so and the field stays editable.
     * Nothing here is invented any more: dead domains from v1.5.104 (metronetbd.net,
     * nextfone.net, weblink.com.bd, digicontelecom.com, royalgreenbd.com, alotalk.com.bd,
     * fusion.net.bd, connectbd.net, ipcallbd.com, skytelecom.com.bd) are gone.
     */
    val bangladesh: List<SipProvider> = listOf(
        bd("sarker", "Sarkar Communication", "sip.sarkercommunication.com", "https://sarkercommunication.com", "09649",
            guess = false, noteEn = "IPTSP 09649 · SIP server confirmed (UDP 5060)",
            noteBn = "IPTSP ০৯৬৪৯ · SIP সার্ভার নিশ্চিত (UDP ৫০৬০)"),
        bd("amarip", "AmarIP (Semux)", "amarip.net", "https://amarip.net", "",
            guess = false, noteEn = "Plain SIP gateway · UDP 5060 · live balance in CallerX",
            noteBn = "সাধারণ SIP গেটওয়ে · UDP ৫০৬০ · CallerX-এ লাইভ ব্যালেন্স"),
        bd("bditzone", "BD iT Zone", "sip.bditzone.com", "https://bditzone.com", "",
            guess = false, noteEn = "SIP host confirmed on the same platform as AmarIP",
            noteBn = "AmarIP-এর মতো একই প্ল্যাটফর্মে SIP সার্ভার নিশ্চিত"),
        bd("neo", "NEO Technologies", "sip.neotechbd.com", "https://www.neotechbd.com", "",
            guess = false, noteEn = "IP telephony & IPPBX · SIP host confirmed",
            noteBn = "আইপি টেলিফোনি ও IPPBX · SIP সার্ভার নিশ্চিত"),
        bd("icc", "ICC Communication", "icc.com.bd", "https://icc.com.bd", "09639",
            noteEn = "IPTSP 09639 · confirm the SIP server with ICC",
            noteBn = "IPTSP ০৯৬৩৯ · SIP সার্ভার ICC-এর সাথে মিলিয়ে নিন"),
        bd("amberit", "Amber IT (Dhakacom)", "amberit.com.bd", "https://amberit.com.bd", "09611",
            noteEn = "IPTSP 09611 · billing login on billing.amberit.com.bd",
            noteBn = "IPTSP ০৯৬১১ · বিলিং লগইন billing.amberit.com.bd"),
        bd("bdcom", "BDCOM / Kotha", "bdcom.com", "https://bdcom.com", "09666",
            noteEn = "IPTSP 09666 · IP phone portal kotha.com.bd",
            noteBn = "IPTSP ০৯৬৬৬ · আইপি ফোন পোর্টাল kotha.com.bd"),
        bd("metronet", "MetroNet (MetroTel)", "metro.net.bd", "https://metro.net.bd", "09612",
            noteEn = "IPTSP 09612 · MetroTel IP telephony",
            noteBn = "IPTSP ০৯৬১২ · মেট্রোটেল আইপি টেলিফোনি"),
        bd("link3", "Link3 (Dial)", "sip1.link3.net", "https://selfcare.link3.net", "09678",
            guess = false, noteEn = "IPTSP 09678 · SIP host confirmed · selfcare for balance",
            noteBn = "IPTSP ০৯৬৭৮ · SIP সার্ভার নিশ্চিত · ব্যালেন্সে selfcare"),
        bd("bracnet", "BRACNet", "sip.bracnet.net", "https://portal.bracnet.net", "09677",
            guess = false, noteEn = "IPTSP 09677 · SIP host confirmed",
            noteBn = "IPTSP ০৯৬৭৭ · SIP সার্ভার নিশ্চিত"),
        bd("agni", "Agni Systems", "agni.com", "https://agni.com", "09606",
            noteEn = "IPTSP 09606 · confirm the SIP server with Agni",
            noteBn = "IPTSP ০৯৬০৬ · SIP সার্ভার Agni-র সাথে মিলিয়ে নিন"),
        bd("adn", "ADN Telecom", "adnsl.net", "https://portal.adnsl.com", "09610",
            noteEn = "IPTSP 09610 · customer login portal.adnsl.com",
            noteBn = "IPTSP ০৯৬১০ · কাস্টমার লগইন portal.adnsl.com"),
        bd("fusion", "Fusion Net (ApnarPhone)", "sip.fusionbd.net", "https://fusionbd.net", "09604",
            guess = false, noteEn = "IPTSP 09604 · SIP host confirmed",
            noteBn = "IPTSP ০৯৬০৪ · SIP সার্ভার নিশ্চিত"),
        bd("nextonline", "Next Online (NextFone)", "nextonline.com.bd", "https://nextonline.com.bd", "09614",
            noteEn = "IPTSP 09614 · NextFone IP telephony",
            noteBn = "IPTSP ০৯৬১৪ · নেক্সটফোন আইপি টেলিফোনি"),
        bd("race", "Race Online", "sip.race.net.bd", "https://race.net.bd", "09643",
            guess = false, noteEn = "IPTSP 09643 · SIP host confirmed",
            noteBn = "IPTSP ০৯৬৪৩ · SIP সার্ভার নিশ্চিত"),
        bd("btcl", "BTCL Alaap", "btcl.gov.bd", "https://btcl.gov.bd", "09696",
            noteEn = "State IPTSP 09696 / 09697 · Alaap",
            noteBn = "রাষ্ট্রীয় IPTSP ০৯৬৯৬ / ০৯৬৯৭ · আলাপ"),
        bd("iconsys", "Icon Infotech", "iconinfotech.com", "https://iconinfotech.com", "09644",
            noteEn = "IPTSP 09644 · confirm the SIP server with Icon",
            noteBn = "IPTSP ০৯৬৪৪ · SIP সার্ভার আইকনের সাথে মিলিয়ে নিন"),
        bd("digicon", "Digicon Telecommunication", "digicontel.com", "https://digicontel.com", "09645",
            noteEn = "IPTSP 09645 · digicontel.com",
            noteBn = "IPTSP ০৯৬৪৫ · digicontel.com"),
        bd("weblink", "Weblink Communications", "weblinkltd.com", "https://weblinkltd.com", "09647",
            noteEn = "IPTSP 09647 · weblinkltd.com",
            noteBn = "IPTSP ০৯৬৪৭ · weblinkltd.com"),
        bd("premium", "Premium Connectivity", "premiumconnectivity.com", "https://premiumconnectivity.com", "09648",
            noteEn = "IPTSP 09648 · confirm the SIP server with Premium",
            noteBn = "IPTSP ০৯৬৪৮ · SIP সার্ভার প্রিমিয়ামের সাথে মিলিয়ে নিন"),
        bd("reddata", "Red Data", "reddata.com.bd", "https://portal.reddata.com.bd", "09640",
            noteEn = "IPTSP 09640 · customer login portal.reddata.com.bd",
            noteBn = "IPTSP ০৯৬৪০ · কাস্টমার লগইন portal.reddata.com.bd"),
        bd("connectbd", "Connect BD", "", "https://connectbd.com", "09669",
            guess = false, noteEn = "IPTSP 09669 · type the SIP server Connect BD gave you",
            noteBn = "IPTSP ০৯৬৬৯ · কানেক্ট বিডি যে SIP সার্ভার দিয়েছে সেটি লিখুন"),
        bd("telebangla", "Tele Bangla (E-Bangla)", "softswitch.telebangla.com", "https://portal.telebangla.com", "09654",
            guess = false, noteEn = "IPTSP 09654 · softswitch confirmed · portal for balance",
            noteBn = "IPTSP ০৯৬৫৪ · সফটসুইচ নিশ্চিত · ব্যালেন্সে পোর্টাল"),
        /* Royal Green Limited — published SIP host sip.pacevoice.com (on their own login page)
           and a server-rendered balance portal at pacevoice.net/dashboard/index. */
        bd("royalgreen", "Royal Green Online", "sip.pacevoice.com", "https://pacevoice.net/dashboard/index", "09603",
            guess = false, noteEn = "IPTSP 09603 · sip.pacevoice.com · PaceVoice portal for balance",
            noteBn = "IPTSP ০৯৬০৩ · sip.pacevoice.com · ব্যালেন্সে PaceVoice পোর্টাল"),
        bd("isn", "ISN (Bangla.net)", "bangla.net", "https://www.bangla.net", "09602",
            noteEn = "IPTSP 09602 · bangla.net",
            noteBn = "IPTSP ০৯৬০২ · bangla.net"),
        bd("bdox", "Bangladesh Online (BEXIMCO)", "bdox.com", "https://bdox.com", "09609",
            noteEn = "IPTSP 09609 · bdox.com",
            noteBn = "IPTSP ০৯৬০৯ · bdox.com"),
        bd("alotalk", "Alo Talk (Alo Communications)", "alobd.com", "https://alobd.com", "09699",
            noteEn = "IPTSP 09699 · alobd.com",
            noteBn = "IPTSP ০৯৬৯৯ · alobd.com"),
        bd("iptspbd", "Other IPTSP / own PBX", "", "", "",
            guess = false, noteEn = "Type the server your provider gave you",
            noteBn = "প্রোভাইডার যে সার্ভার দিয়েছে সেটি লিখুন")
    )

    private fun intl(
        id: String, name: String, country: String, flag: String, host: String,
        portal: String, port: String = "5060", transport: String = "AUTO",
        noteEn: String = "", noteBn: String = "", guess: Boolean = false
    ) = SipProvider(
        id = id, name = name, country = country, flag = flag, host = host, port = port,
        transport = transport, portal = portal, hostIsGuess = guess, noteEn = noteEn, noteBn = noteBn
    )

    val international: List<SipProvider> = listOf(
        intl("twilio", "Twilio Elastic SIP", "United States", "🇺🇸", "sip.twilio.com", "https://console.twilio.com",
            guess = true, noteEn = "Use your project's own <name>.sip.twilio.com address",
            noteBn = "আপনার প্রজেক্টের নিজস্ব <name>.sip.twilio.com ঠিকানা ব্যবহার করুন"),
        intl("callcentric", "Callcentric", "United States", "🇺🇸", "callcentric.com", "https://my.callcentric.com",
            noteEn = "SIP server confirmed · SRV to bravo*.callcentric.net",
            noteBn = "SIP সার্ভার নিশ্চিত · SRV bravo*.callcentric.net"),
        intl("voipms", "VoIP.ms", "Canada", "🇨🇦", "sip.voip.ms", "https://voip.ms",
            guess = true, noteEn = "Pick the POP nearest you (atlanta/chicago/newyork/… .voip.ms)",
            noteBn = "আপনার নিকটবর্তী POP নিন (atlanta/chicago/newyork/… .voip.ms)"),
        intl("telnyx", "Telnyx", "United States", "🇺🇸", "sip.telnyx.com", "https://portal.telnyx.com",
            noteEn = "SIP host confirmed", noteBn = "SIP হোস্ট নিশ্চিত"),
        intl("plivo", "Plivo", "India", "🇮🇳", "phone.plivo.com", "https://console.plivo.com",
            noteEn = "SIP endpoint confirmed", noteBn = "SIP এন্ডপয়েন্ট নিশ্চিত"),
        intl("exotel", "Exotel", "India", "🇮🇳", "voip.exotel.com", "https://my.exotel.com",
            guess = true, noteEn = "Confirm the SIP domain with Exotel (usually 5070)",
            noteBn = "SIP ডোমেইন এক্সোটেলের সাথে মিলিয়ে নিন (সাধারণত ৫০৭০)"),
        intl("sipgate_de", "sipgate", "Germany", "🇩🇪", "sipgate.de", "https://www.sipgate.de",
            noteEn = "SIP host confirmed", noteBn = "SIP হোস্ট নিশ্চিত"),
        intl("easybell", "easybell", "Germany", "🇩🇪", "sip.easybell.de", "https://www.easybell.de",
            noteEn = "SIP host confirmed", noteBn = "SIP হোস্ট নিশ্চিত"),
        intl("zadarma", "Zadarma", "Bulgaria", "🇧🇬", "sip.zadarma.com", "https://my.zadarma.com",
            noteEn = "SIP host confirmed", noteBn = "SIP হোস্ট নিশ্চিত"),
        intl("voipfone", "Voipfone", "United Kingdom", "🇬🇧", "sip.voipfone.net", "https://my.voipfone.co.uk",
            noteEn = "SIP host confirmed", noteBn = "SIP হোস্ট নিশ্চিত"),
        intl("aa", "Andrews & Arnold", "United Kingdom", "🇬🇧", "voiceless.aa.net.uk", "https://my.aa.net.uk",
            noteEn = "Voiceless SIP host confirmed", noteBn = "Voiceless SIP হোস্ট নিশ্চিত"),
        intl("maxo", "MaxoTel", "Australia", "🇦🇺", "sip.maxo.com.au", "https://my.maxo.com.au",
            noteEn = "SIP host confirmed", noteBn = "SIP হোস্ট নিশ্চিত"),
        intl("crazytel", "Crazytel", "Australia", "🇦🇺", "sip.crazytel.com.au", "https://portal.crazytel.com.au",
            noteEn = "SIP host confirmed", noteBn = "SIP হোস্ট নিশ্চিত"),
        intl("ovh_be", "OVH Telecom", "Belgium", "🇧🇪", "sip.ovh.be", "https://www.ovh.com",
            noteEn = "SIP host confirmed", noteBn = "SIP হোস্ট নিশ্চিত"),
        intl("3cx", "3CX Hosted PBX", "United States", "🇺🇸", "pbx.3cx.com", "https://portal.3cx.com",
            guess = true, noteEn = "Use the PBX address 3CX gave you (yourcompany.3cx.com)",
            noteBn = "3CX যে PBX ঠিকানা দিয়েছে সেটি ব্যবহার করুন (yourcompany.3cx.com)"),
        intl("sipnet", "SIPNET", "Other", "🌍", "sipnet.net", "https://www.sipnet.net",
            guess = true, noteEn = "Confirm the SIP server with SIPNET",
            noteBn = "SIP সার্ভার SIPNET-এর সাথে মিলিয়ে নিন"),
        intl("other", "Other provider / own PBX", "Other", "🌍", "", "",
            noteEn = "Type the server your provider gave you",
            noteBn = "প্রোভাইডার যে সার্ভার দিয়েছে সেটি লিখুন")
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
        "iconsys" to "#DB2777",
        "digicon" to "#4F46E5", "royalgreen" to "#15803D", "weblink" to "#0D9488", "premium" to "#C2410C", "reddata" to "#DC2626",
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
