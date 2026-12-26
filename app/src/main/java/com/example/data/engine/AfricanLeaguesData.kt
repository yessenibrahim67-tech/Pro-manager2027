package com.example.data.engine

import com.example.data.model.Player
import java.util.UUID
import kotlin.math.abs
import kotlin.random.Random

/**
 * Guaranteed built-in Egyptian Premier League and African leagues catalog.
 * Ensures instant, authentic Arabic clubs & flagship star rosters work 100% reliably
 * whenever live remote APIs return empty, rate-limit, or fail offline.
 */
object AfricanLeaguesData {

    private data class StarSeed(
        val name: String,
        val group: String,
        val posCode: String,
        val rating: Int,
        val age: Int,
        val nation: String,
        val shirt: Int,
        val foot: String = "يمين",
    )

    private data class ClubSeed(
        val idKey: String,
        val name: String,
        val rating: Int,
        val colorHex: Long,
        val logoUrl: String = "",
        val stars: List<StarSeed> = emptyList(),
    )

    private val EGYPT_CLUBS: List<ClubSeed> = listOf(
        ClubSeed(
            idKey = "ahly",
            name = "الأهلي المصري",
            rating = 77,
            colorHex = 0xFFD91E26L,
            logoUrl = "https://tmssl.akamaized.net/images/wappen/head/7.png",
            stars = listOf(
                StarSeed("محمد الشناوي", "حارس", "GK", 78, 36, "مصر", 1),
                StarSeed("مصطفى شوبير", "حارس", "GK", 74, 25, "مصر", 31),
                StarSeed("ياسر إبراهيم", "دفاع", "CB", 74, 31, "مصر", 6),
                StarSeed("رامي ربيعة", "دفاع", "CB", 73, 31, "مصر", 5),
                StarSeed("محمد هاني", "دفاع", "RB", 75, 29, "مصر", 30),
                StarSeed("يحيى عطية الله", "دفاع", "LB", 76, 30, "المغرب", 18, "شمال"),
                StarSeed("علي معلول", "دفاع", "LB", 77, 35, "تونس", 21, "شمال"),
                StarSeed("مروان عطية", "وسط", "DM", 76, 26, "مصر", 13),
                StarSeed("إمام عاشور", "وسط", "CM", 80, 27, "مصر", 22),
                StarSeed("أكرم توفيق", "وسط", "CM", 75, 27, "مصر", 8),
                StarSeed("محمد مجدي أفشة", "وسط", "AM", 76, 29, "مصر", 19),
                StarSeed("أليو ديانج", "وسط", "DM", 77, 27, "مالي", 15),
                StarSeed("حسين الشحات", "هجوم", "RW", 76, 32, "مصر", 14),
                StarSeed("طاهر محمد طاهر", "هجوم", "LW", 74, 28, "مصر", 29),
                StarSeed("وسام أبو علي", "هجوم", "ST", 79, 26, "فلسطين", 9),
                StarSeed("محمود كهربا", "هجوم", "LW", 73, 31, "مصر", 7),
                StarSeed("أشرف بن شرقي", "هجوم", "LW", 78, 30, "المغرب", 34),
            ),
        ),
        ClubSeed(
            idKey = "zamalek",
            name = "الزمالك",
            rating = 75,
            colorHex = 0xFFE8E8E8L,
            logoUrl = "https://tmssl.akamaized.net/images/wappen/head/664.png",
            stars = listOf(
                StarSeed("محمد عواد", "حارس", "GK", 74, 32, "مصر", 1),
                StarSeed("محمد صبحي", "حارس", "GK", 73, 25, "مصر", 16),
                StarSeed("محمود حمدي الونش", "دفاع", "CB", 76, 29, "مصر", 28),
                StarSeed("حسام عبد المجيد", "دفاع", "CB", 74, 23, "مصر", 5),
                StarSeed("عمر جابر", "دفاع", "RB", 73, 33, "مصر", 4),
                StarSeed("أحمد فتوح", "دفاع", "LB", 76, 27, "مصر", 13, "شمال"),
                StarSeed("نبيل عماد دونجا", "وسط", "DM", 74, 29, "مصر", 8),
                StarSeed("عبد الله السعيد", "وسط", "AM", 76, 39, "مصر", 19),
                StarSeed("ناصر ماهر", "وسط", "AM", 75, 28, "مصر", 22),
                StarSeed("محمد شحاتة", "وسط", "CM", 73, 24, "مصر", 17),
                StarSeed("أحمد سيد زيزو", "هجوم", "RW", 80, 29, "مصر", 25),
                StarSeed("مصطفى شلبي", "هجوم", "LW", 73, 30, "مصر", 11),
                StarSeed("سيف الدين الجزيري", "هجوم", "ST", 74, 32, "تونس", 30),
                StarSeed("ناصر منسي", "هجوم", "ST", 73, 27, "مصر", 9),
            ),
        ),
        ClubSeed(
            idKey = "pyramids",
            name = "بيراميدز",
            rating = 75,
            colorHex = 0xFF1D9BF0L,
            logoUrl = "https://tmssl.akamaized.net/images/wappen/head/56275.png",
            stars = listOf(
                StarSeed("أحمد الشناوي", "حارس", "GK", 75, 33, "مصر", 1),
                StarSeed("علي جبر", "دفاع", "CB", 73, 36, "مصر", 5),
                StarSeed("أحمد سامي", "دفاع", "CB", 74, 32, "مصر", 4),
                StarSeed("محمد الشيبي", "دفاع", "RB", 76, 31, "المغرب", 15),
                StarSeed("محمد حمدي", "دفاع", "LB", 74, 30, "مصر", 21, "شمال"),
                StarSeed("بلاتي توريه", "وسط", "DM", 75, 30, "بوركينا فاسو", 18),
                StarSeed("وليد الكرتي", "وسط", "CM", 76, 30, "المغرب", 18),
                StarSeed("مهند لاشين", "وسط", "DM", 74, 29, "مصر", 14),
                StarSeed("مصطفى فتحي", "هجوم", "RW", 77, 30, "مصر", 11, "شمال"),
                StarSeed("رمضان صبحي", "هجوم", "LW", 76, 28, "مصر", 10),
                StarSeed("إبراهيم عادل", "هجوم", "LW", 78, 24, "مصر", 30),
                StarSeed("فيستون ماييلي", "هجوم", "ST", 77, 30, "الكونغو", 9),
            ),
        ),
        ClubSeed(
            idKey = "masry",
            name = "المصري البورسعيدي",
            rating = 70,
            colorHex = 0xFF009A49L,
            logoUrl = "https://tmssl.akamaized.net/images/wappen/head/10964.png",
            stars = listOf(
                StarSeed("محمود جاد", "حارس", "GK", 72, 26, "مصر", 1),
                StarSeed("باهر المحمدي", "دفاع", "CB", 71, 28, "مصر", 4),
                StarSeed("كريم العراقي", "دفاع", "RB", 70, 27, "مصر", 2),
                StarSeed("عمرو السعداوي", "دفاع", "LB", 69, 28, "مصر", 13, "شمال"),
                StarSeed("محمود حمادة", "وسط", "CM", 72, 30, "مصر", 8),
                StarSeed("فخر الدين بن يوسف", "هجوم", "ST", 71, 33, "تونس", 9),
                StarSeed("صلاح محسن", "هجوم", "ST", 71, 26, "مصر", 10),
                StarSeed("ميدو جابر", "هجوم", "RW", 70, 31, "مصر", 17),
            ),
        ),
        ClubSeed(
            idKey = "ceramica",
            name = "سيراميكا كليوباترا",
            rating = 70,
            colorHex = 0xFF7B1E3AL,
            stars = listOf(
                StarSeed("محمد بسام", "حارس", "GK", 72, 34, "مصر", 1),
                StarSeed("أحمد رمضان بيكهام", "دفاع", "CB", 72, 28, "مصر", 4),
                StarSeed("رجب نبيل", "دفاع", "CB", 70, 31, "مصر", 5),
                StarSeed("محمد عادل", "وسط", "CM", 70, 29, "مصر", 8),
                StarSeed("أحمد قندوسي", "وسط", "AM", 74, 25, "الجزائر", 10, "شمال"),
                StarSeed("محمود زلاكة", "هجوم", "LW", 71, 25, "مصر", 11),
                StarSeed("فخري لاكاي", "هجوم", "ST", 72, 27, "جنوب أفريقيا", 9),
            ),
        ),
        ClubSeed(
            idKey = "modern",
            name = "مودرن سبورت",
            rating = 69,
            colorHex = 0xFFE63946L,
            stars = listOf(
                StarSeed("محمود جنش", "حارس", "GK", 71, 37, "مصر", 16),
                StarSeed("علي الفيل", "دفاع", "CB", 69, 32, "مصر", 4),
                StarSeed("جوناثان نجويم", "دفاع", "LB", 71, 33, "الكاميرون", 2, "شمال"),
                StarSeed("غنام محمد", "وسط", "DM", 70, 28, "مصر", 6),
                StarSeed("محمد فاروق", "هجوم", "RW", 70, 35, "مصر", 11),
            ),
        ),
        ClubSeed(
            idKey = "ismaily",
            name = "الإسماعيلي",
            rating = 68,
            colorHex = 0xFFF2C94CL,
            logoUrl = "https://tmssl.akamaized.net/images/wappen/head/4215.png",
            stars = listOf(
                StarSeed("أحمد عادل عبد المنعم", "حارس", "GK", 69, 37, "مصر", 1),
                StarSeed("محمد عمار", "دفاع", "CB", 67, 25, "مصر", 5),
                StarSeed("عماد حمدي", "وسط", "DM", 69, 32, "مصر", 8),
                StarSeed("مروان حمدي", "هجوم", "ST", 68, 25, "مصر", 9),
                StarSeed("نادر فرج", "هجوم", "RW", 67, 24, "مصر", 17),
            ),
        ),
        ClubSeed(
            idKey = "ittihad",
            name = "الاتحاد السكندري",
            rating = 68,
            colorHex = 0xFF15803DL,
            logoUrl = "https://tmssl.akamaized.net/images/wappen/head/6018.png",
            stars = listOf(
                StarSeed("المهدي سليمان", "حارس", "GK", 71, 37, "مصر", 1),
                StarSeed("محمود شبانة", "دفاع", "CB", 69, 29, "مصر", 4),
                StarSeed("كريم الديب", "دفاع", "LB", 68, 30, "مصر", 13, "شمال"),
                StarSeed("مورو ساليفو", "وسط", "DM", 70, 25, "غانا", 6),
                StarSeed("فادي فريد", "هجوم", "ST", 69, 27, "مصر", 9),
            ),
        ),
        ClubSeed(
            idKey = "smouha",
            name = "سموحة",
            rating = 68,
            colorHex = 0xFF0284C7L,
            stars = listOf(
                StarSeed("الهاني سليمان", "حارس", "GK", 70, 40, "مصر", 1),
                StarSeed("محمد ربيعة", "دفاع", "CB", 69, 28, "مصر", 5),
                StarSeed("محمود صابر", "وسط", "CM", 72, 23, "مصر", 14),
                StarSeed("حسام حسن", "هجوم", "ST", 70, 31, "مصر", 9),
            ),
        ),
        ClubSeed(
            idKey = "enppi",
            name = "إنبي",
            rating = 67,
            colorHex = 0xFF1D4ED8L,
            stars = listOf(
                StarSeed("رضا السيد", "حارس", "GK", 68, 34, "مصر", 1),
                StarSeed("أحمد صبيحة", "دفاع", "CB", 67, 25, "مصر", 5),
                StarSeed("زياد كمال", "وسط", "DM", 69, 24, "مصر", 6),
                StarSeed("أحمد أمين أوفا", "هجوم", "ST", 70, 28, "مصر", 9),
            ),
        ),
        ClubSeed(
            idKey = "zed",
            name = "زد إف سي",
            rating = 69,
            colorHex = 0xFF0D9488L,
            stars = listOf(
                StarSeed("علي لطفي", "حارس", "GK", 70, 35, "مصر", 1),
                StarSeed("مصطفى العش", "دفاع", "CB", 72, 24, "مصر", 5, "شمال"),
                StarSeed("أحمد عاطف قطة", "وسط", "AM", 70, 24, "مصر", 10),
                StarSeed("مصطفى زيكو", "هجوم", "LW", 71, 27, "مصر", 11),
                StarSeed("شادي حسين", "هجوم", "ST", 69, 31, "مصر", 9),
            ),
        ),
        ClubSeed(
            idKey = "bank_ahly",
            name = "البنك الأهلي",
            rating = 68,
            colorHex = 0xFFF59E0BL,
            stars = listOf(
                StarSeed("أحمد صبحي", "حارس", "GK", 68, 28, "مصر", 1),
                StarSeed("محمد عبد الغني", "دفاع", "CB", 69, 31, "مصر", 5),
                StarSeed("محمد هلال", "وسط", "AM", 70, 29, "مصر", 10),
                StarSeed("أسامة فيصل", "هجوم", "ST", 71, 24, "مصر", 9),
                StarSeed("ياو أنور", "هجوم", "ST", 70, 27, "غانا", 19),
            ),
        ),
        ClubSeed(idKey = "pharco", name = "فاركو", rating = 66, colorHex = 0xFFEA580CL),
        ClubSeed(idKey = "talaea", name = "طلائع الجيش", rating = 66, colorHex = 0xFF64748BL),
        ClubSeed(idKey = "elgouna", name = "الجونة", rating = 65, colorHex = 0xFF06B6D4L),
        ClubSeed(idKey = "arab_contractors", name = "المقاولون العرب", rating = 65, colorHex = 0xFFFACC15L),
        ClubSeed(idKey = "petrojet", name = "بتروجت", rating = 65, colorHex = 0xFF2563EBL),
        ClubSeed(idKey = "ghazl_mahalla", name = "غزل المحلة", rating = 65, colorHex = 0xFF38BDF8L),
    )

    private val MOROCCO_CLUBS: List<ClubSeed> = listOf(
        ClubSeed(
            idKey = "wydad",
            name = "الوداد الرياضي",
            rating = 74,
            colorHex = 0xFFDC2626L,
            logoUrl = "https://tmssl.akamaized.net/images/wappen/head/5612.png",
            stars = listOf(
                StarSeed("يوسف المطيع", "حارس", "GK", 73, 30, "المغرب", 1),
                StarSeed("جمال حركاس", "دفاع", "CB", 73, 29, "المغرب", 4),
                StarSeed("أيوب بوشتة", "دفاع", "LB", 72, 31, "المغرب", 18, "شمال"),
                StarSeed("أسامة الزمراوي", "وسط", "CM", 72, 23, "المغرب", 8),
                StarSeed("كاسيوس مايلولا", "هجوم", "RW", 73, 23, "جنوب أفريقيا", 11),
            ),
        ),
        ClubSeed(
            idKey = "raja",
            name = "الرجاء الرياضي",
            rating = 74,
            colorHex = 0xFF16A34AL,
            logoUrl = "https://tmssl.akamaized.net/images/wappen/head/5611.png",
            stars = listOf(
                StarSeed("أنس الزنيتي", "حارس", "GK", 74, 36, "المغرب", 1),
                StarSeed("يوسف بلعمري", "دفاع", "LB", 73, 26, "المغرب", 32, "شمال"),
                StarSeed("صابر بوغرين", "وسط", "AM", 74, 28, "المغرب", 19),
                StarSeed("آدم النفاتي", "هجوم", "RW", 73, 30, "المغرب", 77),
            ),
        ),
        ClubSeed(
            idKey = "asfar",
            name = "الجيش الملكي المغربي",
            rating = 74,
            colorHex = 0xFF1F2937L,
            stars = listOf(
                StarSeed("حمياني", "حارس", "GK", 72, 29, "المغرب", 1),
                StarSeed("ربيع حريمات", "وسط", "CM", 75, 30, "المغرب", 6),
                StarSeed("أمين زحزوح", "وسط", "AM", 74, 24, "المغرب", 10),
            ),
        ),
        ClubSeed(
            idKey = "berkane",
            name = "نهضة بركان",
            rating = 73,
            colorHex = 0xFFF97316L,
            stars = listOf(
                StarSeed("منير المحمدي", "حارس", "GK", 74, 35, "المغرب", 1),
                StarSeed("يسوفو دايو", "دفاع", "CB", 73, 33, "بوركينا فاسو", 4),
            ),
        ),
        ClubSeed(idKey = "fus", name = "الفتح الرباطي", rating = 69, colorHex = 0xFFE11D48L),
        ClubSeed(idKey = "ocs", name = "أولمبيك آسفي", rating = 67, colorHex = 0xFF1D4ED8L),
        ClubSeed(idKey = "husa", name = "حسنية أكادير", rating = 66, colorHex = 0xFFDC2626L),
        ClubSeed(idKey = "irt", name = "اتحاد طنجة", rating = 66, colorHex = 0xFF0284C7L),
        ClubSeed(idKey = "mas", name = "المغرب الفاسي", rating = 68, colorHex = 0xFFFACC15L),
        ClubSeed(idKey = "rcaz", name = "نهضة الزمامرة", rating = 66, colorHex = 0xFF0D9488L),
        ClubSeed(idKey = "dhj", name = "الدفاع الحسني الجديدي", rating = 66, colorHex = 0xFF15803DL),
        ClubSeed(idKey = "uts", name = "اتحاد تواركة", rating = 67, colorHex = 0xFFCA8A04L),
    )

    private val TUNISIA_CLUBS: List<ClubSeed> = listOf(
        ClubSeed(
            idKey = "est",
            name = "الترجي التونسي",
            rating = 75,
            colorHex = 0xFFEAB308L,
            logoUrl = "https://tmssl.akamaized.net/images/wappen/head/3342.png",
            stars = listOf(
                StarSeed("أمان الله مميش", "حارس", "GK", 73, 20, "تونس", 1),
                StarSeed("ياسين مرياح", "دفاع", "CB", 75, 31, "تونس", 5),
                StarSeed("محمد أمين بن حميدة", "دفاع", "LB", 72, 29, "تونس", 20, "شمال"),
                StarSeed("يوسف بلايلي", "هجوم", "LW", 77, 32, "الجزائر", 11),
                StarSeed("يان ساسي", "هجوم", "RW", 74, 27, "البرازيل", 10, "شمال"),
            ),
        ),
        ClubSeed(
            idKey = "ess",
            name = "النجم الساحلي",
            rating = 71,
            colorHex = 0xFFDC2626L,
            stars = listOf(
                StarSeed("أسامة عبيد", "وسط", "CM", 70, 22, "تونس", 8),
                StarSeed("فراس شواط", "هجوم", "ST", 71, 28, "تونس", 9),
            ),
        ),
        ClubSeed(
            idKey = "ca",
            name = "النادي الأفريقي",
            rating = 71,
            colorHex = 0xFFE63946L,
            stars = listOf(
                StarSeed("حمدي العبيدي", "هجوم", "ST", 71, 22, "تونس", 9),
                StarSeed("معتز الزمزمي", "وسط", "CM", 70, 25, "تونس", 8),
            ),
        ),
        ClubSeed(idKey = "css", name = "الصفاقسي", rating = 70, colorHex = 0xFFE2E8F0L),
        ClubSeed(idKey = "usm", name = "الاتحاد المنستيري", rating = 70, colorHex = 0xFF2563EBL),
        ClubSeed(idKey = "st", name = "الملعب التونسي", rating = 68, colorHex = 0xFF16A34AL),
        ClubSeed(idKey = "cab", name = "النادي البنزرتي", rating = 67, colorHex = 0xFFFACC15L),
        ClubSeed(idKey = "ob", name = "الأولمبي الباجي", rating = 66, colorHex = 0xFFDC2626L),
        ClubSeed(idKey = "asg", name = "مستقبل قابس", rating = 64, colorHex = 0xFF22C55EL),
        ClubSeed(idKey = "jso", name = "شبيبة العمران", rating = 64, colorHex = 0xFF0EA5E9L),
    )

    private val ALGERIA_CLUBS: List<ClubSeed> = listOf(
        ClubSeed(
            idKey = "mca",
            name = "مولودية الجزائر",
            rating = 73,
            colorHex = 0xFF16A34AL,
            stars = listOf(
                StarSeed("عبد اللطيف رمضان", "حارس", "GK", 71, 24, "الجزائر", 1),
                StarSeed("أيوب عبد اللاوي", "دفاع", "CB", 72, 32, "الجزائر", 5, "شمال"),
                StarSeed("زكريا نعيجي", "هجوم", "ST", 72, 30, "الجزائر", 19),
            ),
        ),
        ClubSeed(
            idKey = "crb",
            name = "شباب بلوزداد",
            rating = 73,
            colorHex = 0xFFDC2626L,
            stars = listOf(
                StarSeed("شعيب كداد", "دفاع", "CB", 72, 30, "الجزائر", 4),
                StarSeed("عبد الرؤوف بن غيث", "وسط", "CM", 72, 28, "الجزائر", 8),
                StarSeed("إسلام سليماني", "هجوم", "ST", 74, 36, "الجزائر", 13),
            ),
        ),
        ClubSeed(
            idKey = "usma",
            name = "اتحاد العاصمة",
            rating = 72,
            colorHex = 0xFFB91C1CL,
            stars = listOf(
                StarSeed("أسامة بن بوط", "حارس", "GK", 73, 30, "الجزائر", 1),
                StarSeed("زين الدين بلعيد", "دفاع", "CB", 73, 25, "الجزائر", 4),
            ),
        ),
        ClubSeed(idKey = "jsk", name = "شبيبة القبائل", rating = 71, colorHex = 0xFFFACC15L),
        ClubSeed(idKey = "ess_dz", name = "وفاق سطيف", rating = 69, colorHex = 0xFFE5E7EBL),
        ClubSeed(idKey = "csc", name = "شباب قسنطينة", rating = 70, colorHex = 0xFF15803DL),
        ClubSeed(idKey = "mco", name = "مولودية وهران", rating = 67, colorHex = 0xFFEF4444L),
        ClubSeed(idKey = "pac", name = "نادي بارادو", rating = 68, colorHex = 0xFF3B82F6L),
        ClubSeed(idKey = "usmk", name = "اتحاد خنشلة", rating = 67, colorHex = 0xFF475569L),
        ClubSeed(idKey = "jss", name = "شبيبة الساورة", rating = 67, colorHex = 0xFF16A34AL),
    )

    private val RSA_CLUBS: List<ClubSeed> = listOf(
        ClubSeed(
            idKey = "sundowns",
            name = "ماميلودي صنداونز",
            rating = 77,
            colorHex = 0xFFFACC15L,
            logoUrl = "https://tmssl.akamaized.net/images/wappen/head/6356.png",
            stars = listOf(
                StarSeed("رونوين ويليامز", "حارس", "GK", 78, 33, "جنوب أفريقيا", 30),
                StarSeed("خووليسو موداو", "دفاع", "RB", 75, 29, "جنوب أفريقيا", 25),
                StarSeed("تيبوهو موكوينا", "وسط", "DM", 78, 28, "جنوب أفريقيا", 4),
                StarSeed("ثيمبا زواني", "وسط", "AM", 76, 35, "جنوب أفريقيا", 18),
                StarSeed("إكرام راينرز", "هجوم", "ST", 76, 29, "جنوب أفريقيا", 13),
                StarSeed("لوكاس ريبيرو", "هجوم", "RW", 77, 26, "البرازيل", 10, "شمال"),
            ),
        ),
        ClubSeed(
            idKey = "pirates",
            name = "أورلاندو بايرتس",
            rating = 73,
            colorHex = 0xFFE2E8F0L,
            stars = listOf(
                StarSeed("ريبلي ماكغوبا", "هجوم", "ST", 72, 24, "جنوب أفريقيا", 17),
                StarSeed("ريلبوهيلي موفوكينج", "هجوم", "LW", 74, 20, "جنوب أفريقيا", 38),
                StarSeed("باتريك ماسوانجاني", "وسط", "AM", 73, 27, "جنوب أفريقيا", 28),
            ),
        ),
        ClubSeed(
            idKey = "chiefs",
            name = "كايزر تشيفز",
            rating = 71,
            colorHex = 0xFFF59E0BL,
            stars = listOf(
                StarSeed("غاستون سيرينو", "وسط", "AM", 73, 33, "أوروغواي", 10),
                StarSeed("يوسف ماارت", "وسط", "CM", 70, 29, "جنوب أفريقيا", 8),
            ),
        ),
        ClubSeed(idKey = "stellenbosch", name = "ستيلينبوش", rating = 70, colorHex = 0xFF881337L),
        ClubSeed(idKey = "supersport", name = "سوبر سبورت يونايتد", rating = 69, colorHex = 0xFF1D4ED8L),
        ClubSeed(idKey = "sekhukhune", name = "سيخوخوني يونايتد", rating = 68, colorHex = 0xFF0F172AL),
        ClubSeed(idKey = "capetowncity", name = "كيب تاون سيتي", rating = 69, colorHex = 0xFF0EA5E9L),
        ClubSeed(idKey = "amazulu", name = "أمازولو", rating = 67, colorHex = 0xFF15803DL),
        ClubSeed(idKey = "polokwane", name = "بولوكوان سيتي", rating = 66, colorHex = 0xFFEA580CL),
        ClubSeed(idKey = "arrows", name = "جولدن أروز", rating = 66, colorHex = 0xFF16A34AL),
    )

    private val EXTRA_AFRICA_GIANTS: List<ClubSeed> = listOf(
        ClubSeed(
            idKey = "mazembe",
            name = "تي بي مازيمبي",
            rating = 72,
            colorHex = 0xFFE2E8F0L,
            stars = listOf(
                StarSeed("فيليبي كينزومبي", "هجوم", "RW", 72, 26, "الكونغو", 11),
            ),
        ),
        ClubSeed(idKey = "simba", name = "سيمبا التنزاني", rating = 71, colorHex = 0xFFDC2626L),
        ClubSeed(idKey = "yanga", name = "يانغ أفريكانز", rating = 72, colorHex = 0xFF16A34AL),
        ClubSeed(idKey = "hilal", name = "الهلال السوداني", rating = 71, colorHex = 0xFF1D4ED8L),
        ClubSeed(idKey = "petro", name = "بيترو أتلتيكو", rating = 71, colorHex = 0xFFCA8A04L),
    )

    private val CAF_CHAMPIONS_CLUBS: List<ClubSeed> = listOf(
        EGYPT_CLUBS[0], EGYPT_CLUBS[1], EGYPT_CLUBS[2],
        RSA_CLUBS[0], RSA_CLUBS[1],
        TUNISIA_CLUBS[0],
        MOROCCO_CLUBS[0], MOROCCO_CLUBS[1], MOROCCO_CLUBS[2], MOROCCO_CLUBS[3],
        ALGERIA_CLUBS[0], ALGERIA_CLUBS[1],
        EXTRA_AFRICA_GIANTS[0], EXTRA_AFRICA_GIANTS[1], EXTRA_AFRICA_GIANTS[2], EXTRA_AFRICA_GIANTS[3],
    )

    private val CATALOG: Map<String, List<ClubSeed>> = mapOf(
        "egy.1" to EGYPT_CLUBS,
        "mar.1" to MOROCCO_CLUBS,
        "tun.1" to TUNISIA_CLUBS,
        "alg.1" to ALGERIA_CLUBS,
        "rsa.1" to RSA_CLUBS,
        "caf.champions" to CAF_CHAMPIONS_CLUBS,
        "caf.confed" to listOf(
            EGYPT_CLUBS[1], EGYPT_CLUBS[3],
            MOROCCO_CLUBS[3], TUNISIA_CLUBS[3],
            ALGERIA_CLUBS[2], RSA_CLUBS[3],
            EXTRA_AFRICA_GIANTS[1], EXTRA_AFRICA_GIANTS[4],
        ),
    )

    fun hasFallback(slug: String): Boolean = CATALOG.containsKey(slug)

    fun getTeams(slug: String): List<RemoteTeamEntry> {
        val list = CATALOG[slug] ?: return emptyList()
        return list.map { club ->
            RemoteTeamEntry(
                id = "af:$slug:${club.idKey}",
                club = club.name,
                logoUrl = club.logoUrl,
            )
        }
    }

    fun getClubRating(slug: String, clubName: String): Int? =
        CATALOG[slug]?.firstOrNull { it.name == clubName }?.rating

    fun getClubColor(slug: String, clubName: String): Long? =
        CATALOG[slug]?.firstOrNull { it.name == clubName }?.colorHex

    fun buildFallbackSquad(slug: String, teamId: String, clubName: String, baseRating: Int): List<Player> {
        val key = teamId.substringAfterLast(":")
        val seedClub = CATALOG[slug]?.firstOrNull { it.idKey == key || it.name == clubName }
        val ratingTarget = seedClub?.rating ?: baseRating
        val rng = Random(abs((slug + clubName).hashCode()))
        val out = mutableListOf<Player>()
        val usedNames = mutableSetOf<String>()
        val usedShirts = mutableSetOf<Int>()

        // 1) Add real flagship stars first
        seedClub?.stars?.forEachIndexed { idx, s ->
            usedNames.add(s.name)
            val shirt = if (s.shirt in 1..99 && s.shirt !in usedShirts) s.shirt else idx + 1
            usedShirts.add(shirt)
            val heightCm = when (s.group) {
                "حارس" -> rng.nextInt(185, 198)
                "دفاع" -> rng.nextInt(176, 192)
                else -> rng.nextInt(170, 187)
            }
            val marketVal = (((s.rating - 44).coerceAtLeast(1).let { it * it } / 14.0) *
                if (s.age <= 24) 1.35 else if (s.age <= 29) 1.1 else 0.72)
            out.add(
                Player(
                    id = UUID.nameUUIDFromBytes("af-$slug-$key-${s.name}-$idx".toByteArray()).toString(),
                    name = s.name,
                    group = s.group,
                    posCode = s.posCode,
                    rating = s.rating,
                    age = s.age,
                    fitness = 100,
                    contractYears = rng.nextInt(1, 5),
                    form = 6.7f,
                    shirtNumber = shirt,
                    preferredFoot = s.foot,
                    heightCm = heightCm,
                    weightKg = (heightCm - 104 + rng.nextInt(-4, 5)).coerceIn(62, 95),
                    trait = GameConstants.TRAITS[abs(s.name.hashCode()) % GameConstants.TRAITS.size],
                    nationality = s.nation,
                    marketValueMillions = ((marketVal * 10.0).toInt() / 10.0).coerceAtLeast(0.4),
                    potential = WorldCatalog.generatePotential(s.rating, s.age, s.name),
                    attributes = WorldCatalog.generateAttributes(s.posCode, s.rating, s.name),
                )
            )
        }

        // 2) Order starting XI positions first, then pad realistically to 28 players
        val targetCount = GameConstants.DEFAULT_POSITIONS.size
        var nextShirt = 2
        val neededGroups = GameConstants.DEFAULT_POSITIONS.toMutableList()
        val ordered = mutableListOf<Player>()
        for (grp in neededGroups.take(11)) {
            val matchIdx = out.indexOfFirst { it.group == grp }
            if (matchIdx >= 0) {
                ordered.add(out.removeAt(matchIdx))
            } else {
                while (nextShirt in usedShirts && nextShirt < 99) nextShirt++
                usedShirts.add(nextShirt)
                val p = GameEngine.makePlayer(
                    group = grp,
                    low = (ratingTarget - 6).coerceAtLeast(52),
                    high = (ratingTarget + 1).coerceAtMost(84),
                    shirtNumber = nextShirt,
                    random = rng,
                    leagueSlug = slug,
                    usedNames = usedNames,
                )
                usedNames.add(p.name)
                ordered.add(p)
            }
        }
        ordered.addAll(out)
        while (ordered.size < targetCount) {
            val grp = GameConstants.DEFAULT_POSITIONS[ordered.size]
            while (nextShirt in usedShirts && nextShirt < 99) nextShirt++
            usedShirts.add(nextShirt)
            val p = GameEngine.makePlayer(
                group = grp,
                low = (ratingTarget - 11).coerceAtLeast(50),
                high = (ratingTarget - 2).coerceAtLeast(55),
                shirtNumber = nextShirt,
                random = rng,
                leagueSlug = slug,
                usedNames = usedNames,
            )
            usedNames.add(p.name)
            ordered.add(p)
        }
        return ordered
    }
}
