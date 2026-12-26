package com.example.data.engine

import com.example.data.model.Player
import java.text.Normalizer
import kotlin.math.abs
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

data class LeagueItem(
    val slug: String,
    val nameAr: String,
    val logoUrl: String = "",
)

data class RemoteTeamEntry(
    val id: String,
    val club: String,
    val logoUrl: String,
)

object WorldCatalog {

    const val ESPN_BASE = "https://site.api.espn.com/apis/site/v2/sports/soccer/"
    const val ESPN_STANDINGS_BASE = "https://site.api.espn.com/apis/v2/sports/soccer/"
    const val TM_BASE = "https://tmapi-alpha.transfermarkt.technology"

    // Exact 111 leagues, national qualifiers, and tournaments from the Godot reference
    val LEAGUE_NAMES: Map<String, String> = mapOf(
        // Africa — Continental & National Teams
        "caf.nations" to "كأس أمم أفريقيا (المنتخبات)",
        "fifa.worldq.caf" to "تصفيات أفريقيا لكأس العالم",
        "caf.champions" to "دوري أبطال أفريقيا",
        "caf.confed" to "كأس الكونفيدرالية الأفريقية",
        // Africa — North Africa
        "egy.1" to "الدوري المصري الممتاز",
        "egy.2" to "دوري المحترفين المصري (الدرجة الثانية)",
        "mar.1" to "البطولة المغربية الاحترافية 1",
        "mar.2" to "البطولة المغربية الاحترافية 2",
        "tun.1" to "الرابطة التونسية المحترفة الأولى",
        "tun.2" to "الرابطة التونسية المحترفة الثانية",
        "alg.1" to "الرابطة الجزائرية المحترفة الأولى",
        "alg.2" to "الرابطة الجزائرية المحترفة الثانية",
        "lby.1" to "الدوري الليبي الممتاز",
        "sdn.1" to "الدوري السوداني الممتاز",
        "mtn.1" to "الدوري الموريتاني الممتاز",
        // Africa — Southern Africa
        "rsa.1" to "الدوري الجنوب أفريقي الممتاز",
        "rsa.2" to "دوري الدرجة الأولى الجنوب أفريقي",
        "ang.1" to "الدوري الأنغولي الممتاز (جيرابولا)",
        "zam.1" to "الدوري الزامبي الممتاز",
        "zim.1" to "الدوري الزيمبابوي الممتاز",
        "moz.1" to "الدوري الموزمبيقي الممتاز (موكامبولا)",
        "bot.1" to "الدوري البوتسواني الممتاز",
        "nam.1" to "الدوري الناميبي الممتاز",
        "mwi.1" to "الدوري الملاوي الممتاز",
        "esw.1" to "الدوري الإيسواتيني الممتاز",
        "les.1" to "الدوري الليسوتوي الممتاز",
        "mad.1" to "الدوري المدغشقري الممتاز",
        // Africa — West Africa
        "nga.1" to "الدوري النيجيري للمحترفين",
        "gha.1" to "الدوري الغاني الممتاز",
        "sen.1" to "الدوري السنغالي الممتاز",
        "civ.1" to "الدوري الإيفواري الممتاز",
        "mli.1" to "الدوري المالي الممتاز",
        "gui.1" to "الدوري الغيني الممتاز",
        "bfa.1" to "الدوري البوركيني الممتاز",
        "ben.1" to "الدوري البنيني الممتاز",
        "tog.1" to "الدوري التوغولي الممتاز",
        "nig.1" to "دوري النيجر الممتاز",
        "gam.1" to "الدوري الغامبي الممتاز",
        "sle.1" to "الدوري السيراليوني الممتاز",
        "lbr.1" to "الدوري الليبيري الممتاز",
        "cpv.1" to "الدوري الرأس الأخضر الممتاز",
        // Africa — East & Central Africa
        "ken.1" to "الدوري الكيني الممتاز",
        "uga.1" to "الدوري الأوغندي الممتاز",
        "tan.1" to "الدوري التنزاني الممتاز",
        "eth.1" to "الدوري الإثيوبي الممتاز",
        "rwa.1" to "الدوري الرواندي الممتاز",
        "bdi.1" to "الدوري البوروندي الممتاز",
        "cod.1" to "الدوري الكونغولي الديمقراطي (لينافوت)",
        "cgo.1" to "الدوري الكونغولي الممتاز",
        "cmr.1" to "الدوري الكاميروني الممتاز (إليت وان)",
        "gab.1" to "الدوري الغابوني الممتاز",
        "gnq.1" to "دوري غينيا الاستوائية الممتاز",
        // Asia
        "afc.asian.cup" to "كأس أمم آسيا (المنتخبات)",
        "fifa.worldq.afc" to "تصفيات آسيا لكأس العالم",
        "ksa.1" to "دوري روشن السعودي",
        "afc.champions" to "دوري أبطال آسيا للنخبة",
        "afc.cup" to "دوري أبطال آسيا 2",
        "uae.1" to "دوري أدنوك الإماراتي للمحترفين",
        "qat.1" to "دوري نجوم قطر",
        "irq.1" to "دوري نجوم العراق",
        "irn.1" to "دوري المحترفين الإيراني",
        "kor.1" to "الدوري الكوري الجنوبي (K League 1)",
        "jpn.1" to "الدوري الياباني الممتاز (J1)",
        "chn.1" to "الدوري الصيني الممتاز",
        "ind.1" to "الدوري الهندي الممتاز",
        "tha.1" to "الدوري التايلاندي الممتاز",
        "idn.1" to "الدوري الإندونيسي الممتاز",
        "mys.1" to "الدوري الماليزي الممتاز",
        "sgp.1" to "الدوري السنغافوري الممتاز",
        "uzb.1" to "الدوري الأوزبكي الممتاز",
        "jor.1" to "الدوري الأردني للمحترفين",
        "kwt.1" to "الدوري الكويتي الممتاز",
        "vnm.1" to "الدوري الفيتنامي الممتاز (V.League 1)",
        "bhr.1" to "الدوري البحريني الممتاز",
        "omn.1" to "الدوري العُماني للمحترفين",
        // Europe
        "uefa.euro" to "كأس أمم أوروبا (اليورو)",
        "uefa.nations" to "دوري الأمم الأوروبية",
        "fifa.worldq.uefa" to "تصفيات أوروبا لكأس العالم",
        "eng.1" to "الدوري الإنجليزي الممتاز",
        "eng.2" to "دوري البطولة الإنجليزية (تشامبيونشيب)",
        "eng.3" to "دوري الدرجة الأولى الإنجليزي",
        "eng.4" to "دوري الدرجة الثانية الإنجليزي",
        "esp.1" to "الدوري الإسباني (الليغا)",
        "esp.2" to "الدوري الإسباني الدرجة الثانية",
        "ger.1" to "الدوري الألماني (البوندسليغا)",
        "ger.2" to "الدوري الألماني الدرجة الثانية",
        "ita.1" to "الدوري الإيطالي (سيري آ)",
        "ita.2" to "الدوري الإيطالي الدرجة الثانية",
        "fra.1" to "الدوري الفرنسي (ليغ 1)",
        "fra.2" to "الدوري الفرنسي الدرجة الثانية",
        "uefa.champions" to "دوري أبطال أوروبا",
        "uefa.europa" to "الدوري الأوروبي",
        "uefa.europa.conf" to "دوري المؤتمر الأوروبي",
        "por.1" to "الدوري البرتغالي الممتاز",
        "ned.1" to "الدوري الهولندي الممتاز",
        "ned.2" to "الدوري الهولندي الدرجة الثانية",
        "tur.1" to "الدوري التركي الممتاز",
        "bel.1" to "الدوري البلجيكي الممتاز",
        "sco.1" to "الدوري الاسكتلندي الممتاز",
        "gre.1" to "الدوري اليوناني الممتاز",
        "aut.1" to "الدوري النمساوي الممتاز",
        "sui.1" to "الدوري السويسري الممتاز",
        "den.1" to "الدوري الدنماركي الممتاز",
        "nor.1" to "الدوري النرويجي الممتاز",
        "swe.1" to "الدوري السويدي الممتاز",
        "rus.1" to "الدوري الروسي الممتاز",
        "rou.1" to "الدوري الروماني الممتاز",
        "cyp.1" to "الدوري القبرصي الممتاز",
        // North America
        "concacaf.gold" to "الكأس الذهبية للكونكاكاف",
        "concacaf.nations.league" to "دوري أمم الكونكاكاف",
        "fifa.worldq.concacaf" to "تصفيات الكونكاكاف لكأس العالم",
        "usa.1" to "الدوري الأمريكي للمحترفين (MLS)",
        "usa.usl.1" to "دوري USL الأمريكي",
        "mex.1" to "الدوري المكسيكي الممتاز (Liga MX)",
        "mex.2" to "الدوري المكسيكي الدرجة الثانية",
        "concacaf.champions" to "كأس أبطال الكونكاكاف",
        "crc.1" to "الدوري الكوستاريكي الممتاز",
        "hon.1" to "الدوري الهندوراسي الممتاز",
        "gua.1" to "الدوري الغواتيمالي الممتاز",
        "slv.1" to "الدوري السلفادوري الممتاز",
        // South America
        "conmebol.america" to "كوبا أمريكا (المنتخبات)",
        "fifa.worldq.conmebol" to "تصفيات أمريكا الجنوبية لكأس العالم",
        "conmebol.libertadores" to "كوبا ليبرتادوريس",
        "conmebol.sudamericana" to "كوبا سودأمريكانا",
        "bra.1" to "الدوري البرازيلي الممتاز",
        "bra.2" to "الدوري البرازيلي الدرجة الثانية",
        "arg.1" to "الدوري الأرجنتيني الممتاز",
        "arg.2" to "الدوري الأرجنتيني الدرجة الثانية",
        "col.1" to "الدوري الكولومبي الممتاز",
        "chi.1" to "الدوري التشيلي الممتاز",
        "uru.1" to "الدوري الأوروغواياني الممتاز",
        "ecu.1" to "الدوري الإكوادوري الممتاز",
        "per.1" to "الدوري البيروفي الممتاز",
        "par.1" to "الدوري الباراغواياني الممتاز",
        "ven.1" to "الدوري الفنزويلي الممتاز",
        "bol.1" to "الدوري البوليفي الممتاز",
        // Oceania & World
        "ofc.nations" to "كأس أمم أوقيانوسيا (المنتخبات)",
        "fifa.worldq.ofc" to "تصفيات أوقيانوسيا لكأس العالم",
        "aus.1" to "الدوري الأسترالي الممتاز (للرجال)",
        "fifa.world" to "كأس العالم",
    )

    val LEAGUE_LOGOS: Map<String, String> = mapOf(
        "caf.nations" to "https://a.espncdn.com/i/leaguelogos/soccer/500/76.png",
        "fifa.worldq.caf" to "https://a.espncdn.com/i/leaguelogos/soccer/500/63.png",
        "caf.champions" to "https://a.espncdn.com/i/leaguelogos/soccer/500/2391.png",
        "fifa.worldq.afc" to "https://a.espncdn.com/i/leaguelogos/soccer/500/62.png",
        "ksa.1" to "https://a.espncdn.com/i/leaguelogos/soccer/500/2488.png",
        "afc.champions" to "https://a.espncdn.com/i/leaguelogos/soccer/500/2200.png",
        "afc.cup" to "https://a.espncdn.com/i/leaguelogos/soccer/500/2243.png",
        "jpn.1" to "https://a.espncdn.com/i/leaguelogos/soccer/500/2199.png",
        "chn.1" to "https://a.espncdn.com/i/leaguelogos/soccer/500/2350.png",
        "ind.1" to "https://a.espncdn.com/i/leaguelogos/soccer/500/2334.png",
        "tha.1" to "https://a.espncdn.com/i/leaguelogos/soccer/500/2341.png",
        "idn.1" to "https://a.espncdn.com/i/leaguelogos/soccer/500/2336.png",
        "mys.1" to "https://a.espncdn.com/i/leaguelogos/soccer/500/2340.png",
        "sgp.1" to "https://a.espncdn.com/i/leaguelogos/soccer/500/2338.png",
        "uefa.euro" to "https://a.espncdn.com/i/leaguelogos/soccer/500/74.png",
        "uefa.nations" to "https://a.espncdn.com/i/leaguelogos/soccer/500/2395.png",
        "fifa.worldq.uefa" to "https://a.espncdn.com/i/leaguelogos/soccer/500/67.png",
        "uefa.champions" to "https://a.espncdn.com/i/leaguelogos/soccer/500/2.png",
        "uefa.europa" to "https://a.espncdn.com/i/leaguelogos/soccer/500/2310.png",
        "uefa.europa.conf" to "https://a.espncdn.com/i/leaguelogos/soccer/500/20296.png",
        "eng.1" to "https://a.espncdn.com/i/leaguelogos/soccer/500/23.png",
        "eng.2" to "https://a.espncdn.com/i/leaguelogos/soccer/500/24.png",
        "eng.3" to "https://a.espncdn.com/i/leaguelogos/soccer/500/25.png",
        "eng.4" to "https://a.espncdn.com/i/leaguelogos/soccer/500/26.png",
        "esp.1" to "https://a.espncdn.com/i/leaguelogos/soccer/500/15.png",
        "esp.2" to "https://a.espncdn.com/i/leaguelogos/soccer/500/107.png",
        "ger.1" to "https://a.espncdn.com/i/leaguelogos/soccer/500/10.png",
        "ger.2" to "https://a.espncdn.com/i/leaguelogos/soccer/500/97.png",
        "ita.1" to "https://a.espncdn.com/i/leaguelogos/soccer/500/12.png",
        "ita.2" to "https://a.espncdn.com/i/leaguelogos/soccer/500/99.png",
        "fra.1" to "https://a.espncdn.com/i/leaguelogos/soccer/500/9.png",
        "fra.2" to "https://a.espncdn.com/i/leaguelogos/soccer/500/96.png",
        "por.1" to "https://a.espncdn.com/i/leaguelogos/soccer/500/14.png",
        "ned.1" to "https://a.espncdn.com/i/leaguelogos/soccer/500/11.png",
        "ned.2" to "https://a.espncdn.com/i/leaguelogos/soccer/500/105.png",
        "tur.1" to "https://a.espncdn.com/i/leaguelogos/soccer/500/18.png",
        "bel.1" to "https://a.espncdn.com/i/leaguelogos/soccer/500/6.png",
        "sco.1" to "https://a.espncdn.com/i/leaguelogos/soccer/500/45.png",
        "gre.1" to "https://a.espncdn.com/i/leaguelogos/soccer/500/98.png",
        "aut.1" to "https://a.espncdn.com/i/leaguelogos/soccer/500/5.png",
        "sui.1" to "https://a.espncdn.com/i/leaguelogos/soccer/500/17.png",
        "swe.1" to "https://a.espncdn.com/i/leaguelogos/soccer/500/16.png",
        "rus.1" to "https://a.espncdn.com/i/leaguelogos/soccer/500/106.png",
        "concacaf.gold" to "https://a.espncdn.com/i/leaguelogos/soccer/500/59.png",
        "concacaf.nations.league" to "https://a.espncdn.com/i/leaguelogos/soccer/500/2406.png",
        "fifa.worldq.concacaf" to "https://a.espncdn.com/i/leaguelogos/soccer/500/64.png",
        "concacaf.champions" to "https://a.espncdn.com/i/leaguelogos/soccer/500/2298.png",
        "usa.1" to "https://a.espncdn.com/i/leaguelogos/soccer/500/19.png",
        "usa.usl.1" to "https://a.espncdn.com/i/leaguelogos/soccer/500/2292.png",
        "mex.1" to "https://a.espncdn.com/i/leaguelogos/soccer/500/22.png",
        "mex.2" to "https://a.espncdn.com/i/leaguelogos/soccer/500/2306.png",
        "crc.1" to "https://a.espncdn.com/i/leaguelogos/soccer/500/2245.png",
        "hon.1" to "https://a.espncdn.com/i/leaguelogos/soccer/500/2247.png",
        "gua.1" to "https://a.espncdn.com/i/leaguelogos/soccer/500/2248.png",
        "slv.1" to "https://a.espncdn.com/i/leaguelogos/soccer/500/2244.png",
        "conmebol.america" to "https://a.espncdn.com/i/leaguelogos/soccer/500/83.png",
        "fifa.worldq.conmebol" to "https://a.espncdn.com/i/leaguelogos/soccer/500/65.png",
        "conmebol.libertadores" to "https://a.espncdn.com/i/leaguelogos/soccer/500/58.png",
        "conmebol.sudamericana" to "https://a.espncdn.com/i/leaguelogos/soccer/500/1208.png",
        "bra.1" to "https://a.espncdn.com/i/leaguelogos/soccer/500/85.png",
        "bra.2" to "https://a.espncdn.com/i/leaguelogos/soccer/500/2299.png",
        "arg.1" to "https://a.espncdn.com/i/leaguelogos/soccer/500/1.png",
        "arg.2" to "https://a.espncdn.com/i/leaguelogos/soccer/500/2294.png",
        "col.1" to "https://a.espncdn.com/i/leaguelogos/soccer/500/1543.png",
        "chi.1" to "https://a.espncdn.com/i/leaguelogos/soccer/500/86.png",
        "uru.1" to "https://a.espncdn.com/i/leaguelogos/soccer/500/1592.png",
        "ecu.1" to "https://a.espncdn.com/i/leaguelogos/soccer/500/1944.png",
        "per.1" to "https://a.espncdn.com/i/leaguelogos/soccer/500/1813.png",
        "par.1" to "https://a.espncdn.com/i/leaguelogos/soccer/500/1892.png",
        "ven.1" to "https://a.espncdn.com/i/leaguelogos/soccer/500/1947.png",
        "bol.1" to "https://a.espncdn.com/i/leaguelogos/soccer/500/1949.png",
        "fifa.worldq.ofc" to "https://a.espncdn.com/i/leaguelogos/soccer/500/66.png",
        "aus.1" to "https://a.espncdn.com/i/leaguelogos/soccer/500/1308.png",
        "fifa.world" to "https://a.espncdn.com/i/leaguelogos/soccer/500/4.png",
    )

    val CLUB_LEAGUES: LinkedHashMap<String, List<String>> = linkedMapOf(
        "أوروبا" to listOf(
            "eng.1", "esp.1", "ita.1", "ger.1", "fra.1", "por.1", "ned.1", "tur.1",
            "bel.1", "sco.1", "gre.1", "aut.1", "sui.1", "den.1", "nor.1", "swe.1",
            "rus.1", "rou.1", "cyp.1", "eng.2", "eng.3", "eng.4", "esp.2", "ger.2",
            "ita.2", "fra.2", "ned.2"
        ),
        "أفريقيا" to listOf(
            // North Africa
            "egy.1", "egy.2", "mar.1", "mar.2", "tun.1", "tun.2", "alg.1", "alg.2",
            "lby.1", "sdn.1", "mtn.1",
            // Southern Africa
            "rsa.1", "rsa.2", "ang.1", "zam.1", "zim.1", "moz.1", "bot.1", "nam.1",
            "mwi.1", "mad.1", "esw.1", "les.1",
            // West Africa
            "nga.1", "gha.1", "sen.1", "civ.1", "mli.1", "gui.1", "bfa.1", "ben.1",
            "tog.1", "nig.1", "gam.1", "sle.1", "lbr.1", "cpv.1",
            // East & Central Africa
            "tan.1", "ken.1", "uga.1", "eth.1", "rwa.1", "bdi.1", "cod.1", "cgo.1",
            "cmr.1", "gab.1", "gnq.1"
        ),
        "آسيا" to listOf(
            "ksa.1", "uae.1", "qat.1", "irq.1", "irn.1", "kor.1", "jpn.1", "chn.1",
            "ind.1", "tha.1", "idn.1", "mys.1", "sgp.1", "uzb.1", "jor.1", "kwt.1",
            "vnm.1", "bhr.1", "omn.1", "aus.1"
        ),
        "أمريكا الشمالية" to listOf(
            "usa.1", "mex.1", "crc.1", "hon.1", "gua.1", "slv.1", "usa.usl.1", "mex.2"
        ),
        "أمريكا الجنوبية" to listOf(
            "bra.1", "arg.1", "col.1", "chi.1", "uru.1", "ecu.1", "per.1", "par.1",
            "ven.1", "bol.1", "bra.2", "arg.2"
        ),
    )

    val NATION_LISTS: LinkedHashMap<String, String> = linkedMapOf(
        "أوروبا" to "fifa.worldq.uefa",
        "أفريقيا" to "fifa.worldq.caf",
        "آسيا" to "fifa.worldq.afc",
        "أمريكا الشمالية" to "fifa.worldq.concacaf",
        "أمريكا الجنوبية" to "fifa.worldq.conmebol",
        "أوقيانوسيا" to "fifa.worldq.ofc",
    )

    val CUPS: LinkedHashMap<String, List<String>> = linkedMapOf(
        "العالم" to listOf("fifa.world"),
        "أوروبا" to listOf("uefa.champions", "uefa.europa", "uefa.europa.conf", "uefa.euro", "uefa.nations"),
        "أفريقيا" to listOf("caf.champions", "caf.confed", "caf.nations"),
        "آسيا" to listOf("afc.champions", "afc.cup", "afc.asian.cup"),
        "أمريكا الشمالية" to listOf("concacaf.champions", "concacaf.gold", "concacaf.nations.league"),
        "أمريكا الجنوبية" to listOf("conmebol.libertadores", "conmebol.sudamericana", "conmebol.america"),
        "أوقيانوسيا" to listOf("ofc.nations"),
    )

    val FORMATS: Map<String, Pair<Int, Int>> = mapOf(
        "uefa.champions" to (36 to 8),
        "uefa.europa" to (36 to 8),
        "uefa.europa.conf" to (36 to 6),
        "fifa.world" to (48 to 3),
        "uefa.euro" to (24 to 3),
        "caf.nations" to (24 to 3),
        "afc.asian.cup" to (24 to 3),
        "conmebol.america" to (16 to 3),
        "concacaf.gold" to (16 to 3),
        "conmebol.libertadores" to (32 to 6),
        "conmebol.sudamericana" to (32 to 6),
        "caf.champions" to (16 to 6),
        "caf.confed" to (16 to 6),
    )

    val TM_IDS: Map<String, String> = mapOf(
        "eng.1" to "GB1", "eng.2" to "GB2", "eng.3" to "GB3", "eng.4" to "GB4",
        "esp.1" to "ES1", "esp.2" to "ES2", "ger.1" to "L1", "ger.2" to "L2",
        "ita.1" to "IT1", "ita.2" to "IT2", "fra.1" to "FR1", "fra.2" to "FR2",
        "uefa.champions" to "CL", "uefa.europa" to "EL", "por.1" to "PO1",
        "ned.1" to "NL1", "ned.2" to "NL2", "tur.1" to "TR1", "bel.1" to "BE1",
        "sco.1" to "SC1", "gre.1" to "GR1", "aut.1" to "A1", "sui.1" to "C1",
        "den.1" to "DK1", "nor.1" to "NO1", "swe.1" to "SE1", "rus.1" to "RU1",
        "rou.1" to "RO1", "cyp.1" to "ZYP1", "ksa.1" to "SA1",
        // Africa primary Transfermarkt IDs
        "egy.1" to "EGY1", "egy.2" to "EGY2", "mar.1" to "MAR1", "mar.2" to "MAR2",
        "alg.1" to "ALG1", "alg.2" to "ALG2", "tun.1" to "TUN1", "tun.2" to "TUN2",
        "rsa.1" to "SFA1", "rsa.2" to "SFA2", "gha.1" to "GHPL", "nga.1" to "NIG1",
        "lby.1" to "LI1", "sdn.1" to "SU1", "ken.1" to "KEN1", "tan.1" to "TAN1",
        "uga.1" to "UGA1", "zam.1" to "ZAM1", "cod.1" to "COD1", "ang.1" to "ANG1",
        "sen.1" to "SEN1", "civ.1" to "CIV1", "cmr.1" to "CAM1", "mli.1" to "MAL1",
        "eth.1" to "ETH1", "rwa.1" to "RWA1", "zim.1" to "ZIM1", "moz.1" to "MOZ1",
        "gui.1" to "GUI1", "bfa.1" to "BFA1", "mtn.1" to "MTN1", "gab.1" to "GAB1",
        "uae.1" to "UAE1", "qat.1" to "QSL", "irq.1" to "IRQ1",
        "irn.1" to "IRN1", "uzb.1" to "UZ1", "jor.1" to "JO1L", "ind.1" to "IND1",
        "tha.1" to "THA1", "idn.1" to "IN1L", "mys.1" to "MAL1", "sgp.1" to "SIN1",
        "vnm.1" to "VIE1", "bhr.1" to "BH1L", "omn.1" to "OM1L", "bra.1" to "BRA1",
        "bra.2" to "BRA2", "arg.1" to "AR1N", "arg.2" to "ARG2", "usa.1" to "MLS1",
        "usa.usl.1" to "USL", "mex.1" to "MEX1", "mex.2" to "MEX2", "crc.1" to "CRPD",
        "col.1" to "COLP", "chi.1" to "CLPD", "ecu.1" to "EC1N", "uru.1" to "URU1",
        "par.1" to "PR1A", "ven.1" to "VZ1L", "bol.1" to "BO1A", "jpn.1" to "JAP1",
        "chn.1" to "CSL", "kor.1" to "RSK1", "aus.1" to "AUS1",
    )

    // Alternate Transfermarkt competition codes tried automatically when a league uses an alias
    val TM_ID_CANDIDATES: Map<String, List<String>> = mapOf(
        "egy.2" to listOf("EGY2", "EG2A"),
        "mar.2" to listOf("MAR2", "MA2L"),
        "tun.2" to listOf("TUN2", "TU2L"),
        "alg.2" to listOf("ALG2", "AL2L"),
        "rsa.2" to listOf("SFA2", "RSA2", "SA2L"),
        "nga.1" to listOf("NIG1", "NPFL", "NGA1"),
        "lby.1" to listOf("LI1", "LBY1", "LIB1"),
        "sdn.1" to listOf("SU1", "SDN1", "SUD1"),
        "ken.1" to listOf("KEN1", "KPL", "KE1L"),
        "tan.1" to listOf("TAN1", "TPL", "TZ1L"),
        "uga.1" to listOf("UGA1", "UPL", "UG1L"),
        "zam.1" to listOf("ZAM1", "ZSL", "ZA1L"),
        "cod.1" to listOf("COD1", "CD1L", "DRC1"),
        "ang.1" to listOf("ANG1", "AO1L", "GIR"),
        "sen.1" to listOf("SEN1", "SN1L", "SE1L"),
        "civ.1" to listOf("CIV1", "CI1L", "IC1L"),
        "cmr.1" to listOf("CAM1", "CMR1", "CM1L"),
        "mli.1" to listOf("MLI1", "ML1L", "MA1L"),
        "eth.1" to listOf("ETH1", "ET1L", "EPL"),
        "rwa.1" to listOf("RWA1", "RW1L"),
        "zim.1" to listOf("ZIM1", "ZW1L"),
        "moz.1" to listOf("MOZ1", "MZ1L"),
        "bot.1" to listOf("BOT1", "BW1L"),
        "nam.1" to listOf("NAM1", "NA1L"),
        "gui.1" to listOf("GUI1", "GN1L"),
        "bfa.1" to listOf("BFA1", "BF1L"),
        "mtn.1" to listOf("MTN1", "MR1L"),
        "gab.1" to listOf("GAB1", "GA1L"),
        "ben.1" to listOf("BEN1", "BJ1L"),
        "tog.1" to listOf("TOG1", "TG1L"),
        "cgo.1" to listOf("CGO1", "CG1L"),
        "mad.1" to listOf("MAD1", "MG1L"),
        "bdi.1" to listOf("BDI1", "BI1L"),
        "mwi.1" to listOf("MWI1", "MW1L"),
        "gam.1" to listOf("GAM1", "GM1L"),
        "sle.1" to listOf("SLE1", "SL1L"),
        "lbr.1" to listOf("LBR1", "LR1L"),
        "cpv.1" to listOf("CPV1", "CV1L"),
    )

    val LEAGUE_SIZE: Map<String, Int> = mapOf(
        "eng.1" to 20, "eng.2" to 24, "eng.3" to 24, "eng.4" to 24,
        "esp.1" to 20, "esp.2" to 22, "ger.1" to 18, "ger.2" to 18,
        "ita.1" to 20, "ita.2" to 20, "fra.1" to 18, "fra.2" to 18,
        "ned.1" to 18, "ned.2" to 20, "por.1" to 18, "tur.1" to 18,
        "ksa.1" to 18, "bra.1" to 20, "bra.2" to 20,
        // Africa domestic league sizes
        "egy.1" to 18, "egy.2" to 20, "mar.1" to 16, "mar.2" to 16,
        "tun.1" to 16, "alg.1" to 16, "rsa.1" to 16, "rsa.2" to 16,
        "nga.1" to 20, "gha.1" to 18, "ken.1" to 18, "uga.1" to 16,
        "zam.1" to 18, "tan.1" to 16, "ang.1" to 16, "sen.1" to 16,
        "civ.1" to 16, "cmr.1" to 16, "eth.1" to 16, "rwa.1" to 16,
        "zim.1" to 18, "moz.1" to 16,
    )

    val TOP_AFRICAN_LEAGUES = setOf("egy.1", "mar.1", "tun.1", "alg.1", "rsa.1", "caf.champions", "caf.confed")
    val MID_AFRICAN_LEAGUES = setOf("nga.1", "gha.1", "tan.1", "cod.1", "ang.1", "lby.1", "sdn.1", "sen.1", "civ.1", "cmr.1", "zam.1", "ken.1")

    val CLUB_BASE: Map<String, Int> = mapOf(
        "manchester city" to 84, "arsenal" to 84, "liverpool" to 84,
        "real madrid" to 85, "barcelona" to 84, "bayern" to 84, "paris" to 84,
        "chelsea" to 82, "inter" to 82, "tottenham" to 80, "manchester united" to 80,
        "newcastle" to 80, "atletico" to 81, "aston villa" to 80, "napoli" to 80,
        "juventus" to 79, "milan" to 79, "dortmund" to 79, "leverkusen" to 79,
        "brighton" to 77, "roma" to 78, "al hilal" to 78, "al-hilal" to 78,
        "al nassr" to 77, "al-nassr" to 77,
        // African Giants
        "al ahly" to 74, "al-ahly" to 74, "zamalek" to 72, "pyramids" to 72,
        "mamelodi sundowns" to 74, "sundowns" to 74, "orlando pirates" to 71, "kaizer chiefs" to 70,
        "esperance" to 73, "espérance" to 73, "etoile du sahel" to 70, "club africain" to 70, "cs sfaxien" to 69,
        "wydad" to 72, "raja" to 72, "as far" to 71, "far rabat" to 71, "rs berkane" to 71,
        "usm alger" to 71, "cr belouizdad" to 71, "mc alger" to 71, "js kabylie" to 70,
        "tp mazembe" to 72, "as vita" to 69, "petro de luanda" to 70, "petro luanda" to 70,
        "simba" to 70, "young africans" to 70, "yanga" to 70, "azam" to 68,
        "al hilal omdurman" to 69, "al merrikh" to 68, "al ahli tripoli" to 68, "al ittihad tripoli" to 67,
        "asec mimosas" to 69, "enyimba" to 68, "rivers united" to 67, "remo stars" to 67,
        "asante kotoko" to 68, "hearts of oak" to 67, "horoya" to 68, "vipers" to 67,
        "gor mahia" to 67, "zesco united" to 67, "generation foot" to 67, "coton sport" to 67,
        "djoliba" to 66, "stade malien" to 66, "saint george" to 66, "ceramica" to 69, "al masry" to 69,
    )

    private val RAW_STARS: Map<String, Int> = mapOf(
        "Erling Haaland" to 91, "Kylian Mbappé" to 91, "Jude Bellingham" to 90, "Rodri" to 90,
        "Mohamed Salah" to 89, "Harry Kane" to 90, "Vinícius Júnior" to 89, "Lamine Yamal" to 90,
        "Bukayo Saka" to 88, "Pedri" to 89, "Declan Rice" to 87, "William Saliba" to 87,
        "Jamal Musiala" to 87, "Ousmane Dembélé" to 90, "Vitinha" to 88, "Achraf Hakimi" to 87,
        "Florian Wirtz" to 87, "Virgil van Dijk" to 87, "Lautaro Martínez" to 87, "Raphinha" to 88,
        "Thibaut Courtois" to 89, "Alisson" to 88, "Gianluigi Donnarumma" to 89, "Manuel Neuer" to 84,
        "Luka Modrić" to 84, "Kevin De Bruyne" to 86, "Lionel Messi" to 87, "Cristiano Ronaldo" to 83,
        "Robert Lewandowski" to 85, "Antoine Griezmann" to 84, "Son Heung-min" to 83,
        "Joshua Kimmich" to 88, "Rúben Dias" to 87, "Gabriel Magalhães" to 88, "Julián Álvarez" to 88,
        "Cole Palmer" to 87, "Alexander Isak" to 87, "Trent Alexander-Arnold" to 85,
        "Federico Valverde" to 89, "Bruno Fernandes" to 88, "Michael Olise" to 89,
        "Omar Marmoush" to 84, "Neymar" to 82, "Ederson" to 85, "David Raya" to 87,
        "Jordan Pickford" to 85, "Emiliano Martínez" to 86, "Jan Oblak" to 87,
        "Marc-André ter Stegen" to 85, "Mike Maignan" to 87, "Yann Sommer" to 85,
        "Gregor Kobel" to 86, "Diogo Costa" to 85, "Joško Gvardiol" to 85, "John Stones" to 83,
        "Jurriën Timber" to 85, "Ibrahima Konaté" to 85, "Reece James" to 85, "Marc Cucurella" to 85,
        "Micky van de Ven" to 85, "Antonio Rüdiger" to 86, "Éder Militão" to 85, "Jules Koundé" to 87,
        "Pau Cubarsí" to 86, "Alejandro Balde" to 84, "Alphonso Davies" to 84, "Dayot Upamecano" to 85,
        "Alessandro Bastoni" to 87, "Federico Dimarco" to 85, "Marquinhos" to 87, "Nuno Mendes" to 89,
        "Martin Ødegaard" to 87, "Martín Zubimendi" to 86, "Phil Foden" to 86, "Bernardo Silva" to 85,
        "Alexis Mac Allister" to 86, "Ryan Gravenberch" to 86, "Dominik Szoboszlai" to 87,
        "Moisés Caicedo" to 88, "Enzo Fernández" to 86, "Bruno Guimarães" to 86, "Sandro Tonali" to 85,
        "Aurélien Tchouaméni" to 85, "Eduardo Camavinga" to 83, "Arda Güler" to 85,
        "Frenkie de Jong" to 86, "Gavi" to 83, "Dani Olmo" to 85, "João Neves" to 88,
        "Fabián Ruiz" to 86, "Nicolò Barella" to 87, "Viktor Gyökeres" to 86, "Luis Díaz" to 87,
        "Nico Williams" to 85, "Désiré Doué" to 87, "Khvicha Kvaratskhelia" to 89,
        "Victor Osimhen" to 86, "Rafael Leão" to 84, "Marcus Thuram" to 85, "Serhou Guirassy" to 85,
        // African Stars & Legends
        "Ademola Lookman" to 85, "Brahim Díaz" to 84, "Youssef En-Nesyri" to 82, "Sofyan Amrabat" to 81,
        "Bryan Mbeumo" to 83, "André Onana" to 83, "Kalidou Koulibaly" to 82, "Sadio Mané" to 82,
        "Riyad Mahrez" to 82, "Ismaïl Bennacer" to 82, "Mohamed Kudus" to 83, "Thomas Partey" to 82,
        "Sébastien Haller" to 80, "Franck Kessié" to 81, "Nicolas Jackson" to 82, "Pape Matar Sarr" to 81,
        "Azzedine Ounahi" to 80, "Nayef Aguerd" to 81, "Noussair Mazraoui" to 82, "Bilal El Khannouss" to 80,
        "Amad Diallo" to 81, "Antoine Semenyo" to 81, "Yoane Wissa" to 82, "Mohamed El Shenawy" to 76,
        "Emam Ashour" to 77, "Mostafa Mohamed" to 78, "Mahmoud Trezeguet" to 77, "Ahmed Sayed Zizo" to 77,
        "Percy Tau" to 74, "Ronwen Williams" to 77, "Teboho Mokoena" to 76, "Peter Shalulile" to 75,
        "Hussein El Shahat" to 75, "Wessam Abou Ali" to 76, "Mohamed Abdelmonem" to 78,
        "Hamdi Fathy" to 75, "Ramy Rabia" to 74, "Yassine Bounou" to 85,
    )

    val TOP_LEAGUES = setOf("eng.1", "esp.1", "ger.1", "ita.1", "fra.1")

    fun leagueBaseRating(slug: String): Int = when {
        slug in TOP_LEAGUES || slug in setOf("uefa.champions", "uefa.europa") -> 77
        slug in setOf("por.1", "ned.1", "tur.1", "bel.1", "bra.1", "arg.1", "ksa.1") -> 73
        slug in TOP_AFRICAN_LEAGUES -> 69
        slug in MID_AFRICAN_LEAGUES -> 64
        slug in CLUB_LEAGUES["أفريقيا"].orEmpty() -> 61
        else -> 68
    }

    fun tmCandidateIds(slug: String): List<String> {
        val list = mutableListOf<String>()
        TM_ID_CANDIDATES[slug]?.let { list.addAll(it) }
        TM_IDS[slug]?.let { if (it !in list) list.add(0, it) }
        return list
    }

    val OUTFIELD_ATTR_KEYS = listOf("سرعة", "تسديد", "تمرير", "مراوغة", "دفاع", "بدني")
    val GK_ATTR_KEYS = listOf("غطس", "إمساك", "توزيع", "رد فعل", "تمركز")

    private val ROLE_CODES = listOf(
        "keeper" to "GK", "centre back" to "CB", "sweeper" to "CB",
        "right back" to "RB", "left back" to "LB", "defensive mid" to "DM",
        "attacking mid" to "AM", "right mid" to "RM", "left mid" to "LM",
        "central mid" to "CM", "right wing" to "RW", "left wing" to "LW",
        "second striker" to "SS", "centre forward" to "ST",
    )

    private val starIndex: Map<String, Int> by lazy {
        RAW_STARS.mapKeys { plain(it.key) }
    }

    fun plain(text: String): String {
        val norm = Normalizer.normalize(text.lowercase(), Normalizer.Form.NFD)
        return norm.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
            .replace("ø", "o")
            .replace("đ", "d")
    }

    fun starRating(name: String): Int = starIndex[plain(name)] ?: 0

    fun clubBaseRating(clubName: String, fallback: Int): Int {
        val clean = plain(clubName)
        return CLUB_BASE.entries.firstOrNull { clean.contains(plain(it.key)) }?.value ?: fallback
    }

    fun valueRating(valueMillions: Double, age: Int, name: String): Int {
        val star = starRating(name)
        if (star > 0) return star
        val factor = when {
            age <= 19 -> 0.45
            age <= 21 -> 0.65
            age <= 23 -> 0.85
            age <= 28 -> 1.0
            age <= 30 -> 1.25
            age <= 32 -> 1.8
            age <= 34 -> 2.8
            else -> 4.0
        }
        var rating = (67.0 + 11.5 * log10(max(0.05, valueMillions * factor))).roundToInt()
        if (age <= 21 && valueMillions < 80.0) {
            rating = min(rating, if (age <= 19) 79 else 83)
        }
        return rating.coerceIn(50, 93)
    }

    fun roleCodeFromDetail(detail: String): String {
        val text = detail.lowercase().replace("-", " ").replace("_", " ").replace("center", "centre")
        return ROLE_CODES.firstOrNull { text.contains(it.first) }?.second ?: ""
    }

    fun generateAttributes(posCode: String, rating: Int, seedText: String): Map<String, Int> {
        val rng = Random(seedText.hashCode())
        val keys = if (posCode == "GK") GK_ATTR_KEYS else OUTFIELD_ATTR_KEYS
        val out = LinkedHashMap<String, Int>()
        for (key in keys) {
            var extra = rng.nextInt(-6, 5)
            if (posCode in listOf("CB", "RB", "LB", "DM") && key == "تسديد") extra -= 18
            if (posCode in listOf("ST", "CF", "SS", "RW", "LW", "AM") && key == "دفاع") extra -= 30
            if (posCode in listOf("RW", "LW", "RB", "LB") && key == "سرعة") extra += 4
            if (posCode in listOf("CM", "AM", "DM") && key == "تمرير") extra += 4
            out[key] = (rating + extra).coerceIn(20, 99)
        }
        return out
    }

    fun generatePotential(rating: Int, age: Int, seedText: String): Int {
        val rng = Random(abs(seedText.hashCode()) + 77)
        val room = when {
            age <= 19 -> 12
            age <= 22 -> 8
            age <= 26 -> 4
            else -> 1
        }
        val pot = min(95, rating + rng.nextInt(room / 2, room + 1))
        return max(pot, rating)
    }

    fun ensurePlayerStats(p: Player): Player {
        val attrs = if (p.attributes.isNotEmpty()) p.attributes else generateAttributes(p.posCode, p.rating, p.name)
        val pot = if (p.potential > 0) max(p.potential, p.rating) else generatePotential(p.rating, p.age, p.name)
        return if (attrs === p.attributes && pot == p.potential) p else p.copy(attributes = attrs, potential = pot)
    }

    fun leagueName(slug: String): String = LEAGUE_NAMES[slug] ?: slug
    fun leagueLogo(slug: String): String = LEAGUE_LOGOS[slug] ?: ""

    // Built-in popular curated real-world clubs & national teams fallback when offline
    fun leagueItem(slug: String): LeagueItem = LeagueItem(
        slug = slug,
        nameAr = leagueName(slug),
        logoUrl = leagueLogo(slug),
    )
}
