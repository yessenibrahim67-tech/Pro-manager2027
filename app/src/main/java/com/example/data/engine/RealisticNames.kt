package com.example.data.engine

import kotlin.random.Random

/**
 * Generates culturally and regionally authentic player names & nationalities
 * so youth academy intakes and squad depth padding match the club's league.
 */
object RealisticNames {

    private val ARAB_FIRST = listOf(
        "أحمد", "محمد", "محمود", "يوسف", "عمر", "كريم", "زياد", "طارق",
        "سيف", "ياسين", "حسام", "رامي", "وليد", "إبراهيم", "خالد", "علي",
        "عبد الله", "مصطفى", "مروان", "أشرف", "بلال", "حمزة", "أمين", "بدر",
        "سفيان", "ريان", "نبيل", "إسماعيل", "أيمن", "فهد", "سالم", "ناصر",
        "هشام", "زياد", "عادل", "ماجد", "جمال", "أنس", "تامر", "باسم",
    )
    private val ARAB_LAST = listOf(
        "منصور", "رضوان", "الجندي", "عزت", "فهمي", "سالم", "الديب", "نصار",
        "حجازي", "الباز", "الشناوي", "صبحي", "غالي", "العربي", "بركات", "عطية",
        "فتحي", "شريف", "السعيد", "بن علي", "الحداد", "المغربي", "الطرابلسي", "بوعلام",
        "مرابط", "زياش", "الشافعي", "الدسوقي", "الخطيب", "مرسي", "جابر", "صادق",
        "خليل", "رزق", "قنديل", "متولي", "حمدي", "الفيومي", "البيلي", "توفيق",
    )

    private val SUB_SAHARAN_FIRST = listOf(
        "صامويل", "فيكتور", "إيمانويل", "أليو", "إدريسا", "ساديو", "جوزيف", "ديفيد",
        "أندريه", "فريد", "فرانك", "ستيفان", "جونيور", "باتريك", "موسى", "شيخو",
        "ثيمبا", "بونغاني", "سيابونغا", "مايكل", "دانييل", "بيتر", "إيزاك", "مارتن",
        "كوفي", "ياو", "أسامواه", "أوسين", "كينيث", "برنارد", "أوسكار", "غابرييل",
    )
    private val SUB_SAHARAN_LAST = listOf(
        "تراوري", "ديالو", "كوليبالي", "سيسوكو", "كيتا", "أوبامي", "ميندي", "سار",
        "نداي", "باه", "كامارا", "فوفانا", "زها", "كونيه", "بامبا", "موسينا",
        "زوان", "نكوسي", "مابينا", "تشاكا", "أوكونكو", "أديبايو", "بالوغن", "إيجو",
        "مينسا", "أبياه", "بواتينغ", "كودوس", "مبومبا", "لومومبا", "كاتونغو", "نيونغو",
    )

    private val EURO_FIRST = listOf(
        "لوكا", "ماركو", "دانييل", "أليكس", "توماس", "جاك", "أوليفر", "ليام",
        "ماتيو", "هوجو", "لويس", "بابلو", "نيكو", "دييغو", "فابيو", "أدريان",
        "يوليان", "فلوريان", "كاي", "تيمو", "فيديريكو", "لورينزو", "أندريا", "رافاييل",
        "تياغو", "جواو", "بيدرو", "برونو", "كاسبر", "إريك", "فيليب", "روبن",
    )
    private val EURO_LAST = listOf(
        "سيلفا", "كوستا", "سانتوس", "مارتينيز", "لوبيز", "غارسيا", "بيريز", "توريس",
        "روسّي", "بيانكي", "كونتي", "مارينو", "موريللي", "مولر", "شميدت", "فيبر",
        "واغنر", "باور", "سميث", "كلارك", "تايلور", "وود", "برون", "غرين",
        "دوبوا", "مورو", "لوران", "مارتان", "دي فريس", "فان ديك", "بيترس", "نوفاك",
    )

    private val SA_FIRST = listOf(
        "غابرييل", "لوكاس", "ماتياس", "نيكولاس", "أغوستين", "جواو", "بيدرو", "رافائيل",
        "برونو", "فيليبي", "غوستافو", "كايو", "فينيسيوس", "رودريغو", "إنزو", "تياغو",
        "خوان", "دييغو", "كارلوس", "سيباستيان", "سانتياغو", "توماس", "إيغناسيو", "أندريس",
    )
    private val SA_LAST = listOf(
        "سيلفا", "سوزا", "أوليفيرا", "بيريرا", "ألميدا", "كاردوزو", "مينديز", "غوميز",
        "فيرنانديز", "رودريغيز", "غونزاليس", "هرنانديز", "فارجاس", "كاسترو", "سواريز", "أكوستا",
        "بنيتيز", "راميريز", "فوينتيس", "أورتيز", "مولينا", "سالا", "فالديز", "كابريرا",
    )

    private val ASIA_FIRST = listOf(
        "سالم", "فهد", "محمد", "عبد الرحمن", "سلطان", "نايف", "خالد", "تركي",
        "هيروكي", "تاكومي", "دايكي", "كينتو", "مين-جاي", "سون-مين", "جي-هو", "علي",
        "مهدي", "رضا", "سردار", "أكرم", "معز", "يوسف", "عمر", "بشار",
    )
    private val ASIA_LAST = listOf(
        "الدوسري", "القحطاني", "الشهراني", "العويس", "الغنام", "السهلاوي", "العبد الله", "المطيري",
        "تاناكا", "ساتو", "سوزوكي", "تاكاهاشي", "كيم", "بارك", "لي", "تشو",
        "الهيدوس", "عفيف", "علي", "مبخوت", "خميس", "عموري", "السومة", "طارمي",
    )

    enum class Region { ARAB, SUB_SAHARAN, EUROPE, SA, ASIA }

    fun regionForLeague(slug: String): Region = when {
        slug.isBlank() ||
            slug.startsWith("egy") || slug.startsWith("mar") || slug.startsWith("tun") ||
            slug.startsWith("alg") || slug.startsWith("lby") || slug.startsWith("sdn") ||
            slug.startsWith("ksa") || slug.startsWith("qat") || slug.startsWith("uae") ||
            slug.startsWith("jor") || slug.startsWith("irq") || slug.startsWith("kwt") -> Region.ARAB

        slug in WorldCatalog.CLUB_LEAGUES["أوروبا"].orEmpty() ||
            slug.startsWith("uefa.") || slug.startsWith("eng") || slug.startsWith("esp") ||
            slug.startsWith("ita") || slug.startsWith("ger") || slug.startsWith("fra") ||
            slug.startsWith("por") || slug.startsWith("ned") || slug.startsWith("bel") ||
            slug.startsWith("tur") || slug.startsWith("sco") -> Region.EUROPE

        slug in WorldCatalog.CLUB_LEAGUES["أمريكا الجنوبية"].orEmpty() ||
            slug.startsWith("conmebol.") || slug.startsWith("bra") || slug.startsWith("arg") ||
            slug.startsWith("col") || slug.startsWith("uru") || slug.startsWith("chi") -> Region.SA

        slug in WorldCatalog.CLUB_LEAGUES["آسيا"].orEmpty() ||
            slug.startsWith("afc.") || slug.startsWith("jpn") || slug.startsWith("kor") ||
            slug.startsWith("chn") || slug.startsWith("aus") -> Region.ASIA

        else -> Region.SUB_SAHARAN
    }

    private fun nationForLeague(slug: String, region: Region, random: Random): String = when {
        slug.startsWith("egy") || slug.isBlank() -> if (random.nextDouble() < 0.85) "مصر" else listOf("المغرب", "تونس", "نيجيريا", "غانا").random(random)
        slug.startsWith("mar") -> if (random.nextDouble() < 0.85) "المغرب" else listOf("السنغال", "كوت ديفوار", "فرنسا").random(random)
        slug.startsWith("tun") -> if (random.nextDouble() < 0.85) "تونس" else listOf("الجزائر", "نيجيريا", "مالي").random(random)
        slug.startsWith("alg") -> if (random.nextDouble() < 0.85) "الجزائر" else listOf("المغرب", "مالي", "فرنسا").random(random)
        slug.startsWith("rsa") -> if (random.nextDouble() < 0.85) "جنوب أفريقيا" else listOf("نيجيريا", "غانا", "ناميبيا").random(random)
        slug.startsWith("nga") -> "نيجيريا"
        slug.startsWith("sen") -> "السنغال"
        slug.startsWith("civ") -> "كوت ديفوار"
        slug.startsWith("gha") -> "غانا"
        slug.startsWith("cmr") -> "الكاميرون"
        slug.startsWith("eng") -> listOf("إنجلترا", "إنجلترا", "إنجلترا", "إسبانيا", "فرنسا", "البرتغال", "البرازيل").random(random)
        slug.startsWith("esp") -> listOf("إسبانيا", "إسبانيا", "إسبانيا", "الأرجنتين", "البرازيل", "المغرب", "فرنسا").random(random)
        slug.startsWith("ita") -> listOf("إيطاليا", "إيطاليا", "إيطاليا", "الأرجنتين", "فرنسا", "نيجيريا", "البرازيل").random(random)
        slug.startsWith("ger") -> listOf("ألمانيا", "ألمانيا", "ألمانيا", "هولندا", "فرنسا", "النمسا", "سويسرا").random(random)
        slug.startsWith("fra") -> listOf("فرنسا", "فرنسا", "فرنسا", "المغرب", "الجزائر", "السنغال", "كوت ديفوار").random(random)
        slug.startsWith("ksa") -> listOf("السعودية", "السعودية", "السعودية", "البرازيل", "مصر", "المغرب", "السنغال").random(random)
        region == Region.ARAB -> listOf("مصر", "المغرب", "تونس", "الجزائر", "السعودية").random(random)
        region == Region.EUROPE -> listOf("إنجلترا", "إسبانيا", "فرنسا", "إيطاليا", "ألمانيا", "البرتغال", "هولندا").random(random)
        region == Region.SA -> listOf("البرازيل", "الأرجنتين", "أوروغواي", "كولومبيا").random(random)
        region == Region.ASIA -> listOf("السعودية", "اليابان", "كوريا الجنوبية", "قطر", "الإمارات").random(random)
        else -> listOf("نيجيريا", "السنغال", "كوت ديفوار", "غانا", "الكاميرون", "جنوب أفريقيا").random(random)
    }

    fun generateNameAndNation(
        leagueSlug: String,
        usedNames: Set<String> = emptySet(),
        random: Random = Random.Default,
    ): Pair<String, String> {
        val region = regionForLeague(leagueSlug)
        val (firsts, lasts) = when (region) {
            Region.ARAB -> ARAB_FIRST to ARAB_LAST
            Region.SUB_SAHARAN -> SUB_SAHARAN_FIRST to SUB_SAHARAN_LAST
            Region.EUROPE -> EURO_FIRST to EURO_LAST
            Region.SA -> SA_FIRST to SA_LAST
            Region.ASIA -> ASIA_FIRST to ASIA_LAST
        }
        var candidate = "${firsts.random(random)} ${lasts.random(random)}"
        var attempts = 0
        while (candidate in usedNames && attempts < 30) {
            candidate = "${firsts.random(random)} ${lasts.random(random)}"
            attempts++
        }
        if (candidate in usedNames) {
            candidate = "$candidate ${random.nextInt(2, 99)}"
        }
        val nation = nationForLeague(leagueSlug, region, random)
        return candidate to nation
    }
}
