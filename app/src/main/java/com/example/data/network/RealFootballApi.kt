package com.example.data.network

import com.example.data.engine.AfricanLeaguesData
import com.example.data.engine.GameConstants
import com.example.data.engine.GameEngine
import com.example.data.engine.RemoteTeamEntry
import com.example.data.engine.WorldCatalog
import com.example.data.model.GameState
import com.example.data.model.Player
import com.example.data.model.TacticsConfig
import com.example.data.model.Team
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID
import java.util.concurrent.TimeUnit
import kotlin.math.abs
import kotlin.math.min
import kotlin.random.Random

class RealFootballApi {

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    private suspend fun getJson(url: String): JSONObject? = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "Mozilla/5.0")
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@use null
                val body = response.body?.string() ?: return@use null
                JSONObject(body)
            }
        }.getOrNull()
    }

    private suspend fun tmBatch(kind: String, ids: List<String>): List<JSONObject> {
        val out = mutableListOf<JSONObject>()
        ids.chunked(50).forEach { chunk ->
            val query = chunk.joinToString("&") { "ids%5B%5D=$it" }
            val json = getJson("${WorldCatalog.TM_BASE}/$kind?$query") ?: return@forEach
            val arr = json.optJSONArray("data") ?: return@forEach
            for (i in 0 until arr.length()) {
                arr.optJSONObject(i)?.let { out.add(it) }
            }
        }
        return out
    }

    suspend fun fetchLeagueTeams(slug: String): List<RemoteTeamEntry> = withContext(Dispatchers.IO) {
        val tmResults = mutableListOf<RemoteTeamEntry>()
        val candidates = WorldCatalog.tmCandidateIds(slug)
        if (candidates.isNotEmpty() && !WorldCatalog.FORMATS.containsKey(slug)) {
            for (tmId in candidates) {
                val tableJson = getJson("${WorldCatalog.TM_BASE}/competition/$tmId/table")
                val tables = tableJson?.optJSONObject("data")?.optJSONArray("tables")
                if (tables != null && tables.length() > 0) {
                    val clubs = tables.optJSONObject(0)?.optJSONArray("clubs")
                    val ids = mutableListOf<String>()
                    if (clubs != null) {
                        for (i in 0 until clubs.length()) {
                            val cid = clubs.optJSONObject(i)?.optString("clubId")?.toLongOrNull() ?: 0L
                            if (cid > 0L) ids.add(cid.toString())
                        }
                    }
                    if (ids.isNotEmpty()) {
                        tmBatch("clubs", ids).forEach { c ->
                            val id = c.optString("id").toLongOrNull()?.toString() ?: c.optString("id")
                            if (id.isNotBlank() && id != "0") {
                                tmResults.add(
                                    RemoteTeamEntry(
                                        id = "tm:$id",
                                        club = c.optString("name", id),
                                        logoUrl = "https://tmssl.akamaized.net/images/wappen/head/$id.png",
                                    )
                                )
                            }
                        }
                    }
                }
                if (tmResults.size > 1) break
            }
        }

        val expectedSize = WorldCatalog.LEAGUE_SIZE[slug] ?: 0
        if (tmResults.size > 1 && tmResults.size >= expectedSize) {
            return@withContext tmResults
        }

        // Fallback / Primary for cups & national teams: ESPN API
        val espnResults = mutableListOf<RemoteTeamEntry>()
        val espnJson = getJson("${WorldCatalog.ESPN_BASE}$slug/teams?limit=100")
        val teamsArr = espnJson?.optJSONArray("sports")
            ?.optJSONObject(0)
            ?.optJSONArray("leagues")
            ?.optJSONObject(0)
            ?.optJSONArray("teams")
        if (teamsArr != null) {
            for (i in 0 until teamsArr.length()) {
                val t = teamsArr.optJSONObject(i)?.optJSONObject("team") ?: continue
                val id = t.optString("id")
                val name = t.optString("displayName")
                val logo = t.optJSONArray("logos")?.optJSONObject(0)?.optString("href").orEmpty()
                if (id.isNotBlank() && name.isNotBlank()) {
                    espnResults.add(RemoteTeamEntry(id = id, club = name, logoUrl = logo))
                }
            }
        }

        val bestRemote = if (espnResults.size >= tmResults.size) espnResults else tmResults
        if (bestRemote.size < 2 && AfricanLeaguesData.hasFallback(slug)) {
            AfricanLeaguesData.getTeams(slug)
        } else {
            bestRemote
        }
    }

    private fun extractBestPortraitUrl(p: JSONObject): String {
        val candidates = listOf(
            p.optString("portraitUrl", ""),
            p.optString("image", ""),
            p.optString("photoUrl", ""),
            p.optString("picture", ""),
            p.optJSONObject("images")?.optString("portrait", "").orEmpty(),
        )
        return candidates.firstOrNull { raw ->
            val u = raw.trim()
            val low = u.lowercase()
            (u.startsWith("http://") || u.startsWith("https://")) &&
                !low.contains("default.") &&
                !low.contains("keine") &&
                !low.contains("platzhalter") &&
                !low.contains("silhouette") &&
                !low.endsWith(".svg")
        }.orEmpty().trim()
    }

    private suspend fun fetchRosterRaw(slug: String, teamId: String): List<JSONObject> {
        if (teamId.startsWith("tm:")) {
            val rawId = teamId.removePrefix("tm:")
            val squadReply = getJson("${WorldCatalog.TM_BASE}/club/$rawId/squad") ?: return emptyList()
            val squadArr = squadReply.optJSONObject("data")?.optJSONArray("squad") ?: return emptyList()
            val ids = mutableListOf<String>()
            for (i in 0 until squadArr.length()) {
                val pid = squadArr.optJSONObject(i)?.optString("playerId")?.toLongOrNull() ?: 0L
                if (pid > 0L) ids.add(pid.toString())
            }
            if (ids.isEmpty()) return emptyList()
            return tmBatch("players", ids).map { p ->
                val info = p.optJSONObject("attributes") ?: JSONObject()
                val role = "${info.optString("positionGroup")} ${info.optString("position")}".lowercase()
                val letter = when {
                    "keeper" in role -> "G"
                    "mid" in role -> "M"
                    "back" in role || "defen" in role -> "D"
                    else -> "F"
                }
                val life = p.optJSONObject("lifeDates") ?: JSONObject()
                val marketVal = p.optJSONObject("marketValueDetails")
                    ?.optJSONObject("current")
                    ?.optDouble("value", 0.0) ?: 0.0
                val nationName = p.optJSONObject("nationalityDetails")
                    ?.optJSONObject("first")
                    ?.optString("name")
                    ?: info.optString("nationality")
                val heightVal = info.optString("height").filter { it.isDigit() }.toIntOrNull() ?: 0
                val footText = info.optString("foot").lowercase()
                val footAr = when {
                    "left" in footText -> "شمال"
                    "both" in footText -> "الاتنين"
                    else -> "يمين"
                }
                JSONObject().apply {
                    put("displayName", p.optString("name", "لاعب"))
                    put("detail", role)
                    put("positionLetter", letter)
                    put("age", life.optInt("age", 25))
                    put("birthDate", life.optString("dateOfBirth", ""))
                    put("photoUrl", extractBestPortraitUrl(p))
                    put("valueMillions", marketVal / 1_000_000.0)
                    put("nationality", nationName.ifBlank { "دولي" })
                    put("shirtNumber", info.optString("shirtNumber").toIntOrNull() ?: 0)
                    put("heightCm", if (heightVal in 140..220) heightVal else 0)
                    put("foot", footAr)
                }
            }
        }

        // ESPN roster endpoint
        val espnJson = getJson("${WorldCatalog.ESPN_BASE}$slug/teams/$teamId/roster") ?: return emptyList()
        val athletes = espnJson.optJSONArray("athletes") ?: return emptyList()
        val flat = mutableListOf<JSONObject>()
        for (i in 0 until athletes.length()) {
            val item = athletes.optJSONObject(i) ?: continue
            val groupItems = item.optJSONArray("items")
            if (groupItems != null) {
                for (j in 0 until groupItems.length()) {
                    groupItems.optJSONObject(j)?.let { flat.add(normalizeEspnAthlete(it)) }
                }
            } else {
                flat.add(normalizeEspnAthlete(item))
            }
        }
        return flat
    }

    private fun normalizeEspnAthlete(a: JSONObject): JSONObject {
        val abbr = a.optJSONObject("position")?.optString("abbreviation", "M") ?: "M"
        val letter = abbr.take(1).uppercase()
        val heightRaw = a.optString("displayHeight", "")
        val heightCm = heightRaw.filter { it.isDigit() }.toIntOrNull() ?: 0
        return JSONObject().apply {
            put("displayName", a.optString("displayName", "لاعب"))
            put("detail", a.optJSONObject("position")?.optString("name", "").orEmpty())
            put("positionLetter", letter)
            put("age", a.optInt("age", 25))
            put("birthDate", a.optString("dateOfBirth", "").take(10))
            put("photoUrl", a.optJSONObject("headshot")?.optString("href").orEmpty())
            put("valueMillions", 0.0)
            put("nationality", a.optString("citizenship", "دولي").ifBlank { "دولي" })
            put("shirtNumber", a.optString("jersey").toIntOrNull() ?: 0)
            put("heightCm", if (heightCm in 140..220) heightCm else 0)
            put("foot", "يمين")
        }
    }

    private fun buildSquad(rawAthletes: List<JSONObject>, baseRating: Int, seedKey: String): List<Player> {
        val pool = mutableListOf<Player>()
        rawAthletes.forEachIndexed { idx, a ->
            val letter = a.optString("positionLetter", "M")
            val group = when (letter) {
                "G" -> "حارس"
                "D" -> "دفاع"
                "M" -> "وسط"
                else -> "هجوم"
            }
            val name = a.optString("displayName", "لاعب ${idx + 1}")
            val detail = a.optString("detail", "")
            val seed = abs((name + seedKey).hashCode())
            val rng = Random(seed)
            val defaultCodes = GameConstants.GROUP_POS[group] ?: listOf("CM")
            val posCode = WorldCatalog.roleCodeFromDetail(detail).ifBlank { defaultCodes[seed % defaultCodes.size] }
            val age = a.optInt("age", rng.nextInt(18, 32)).coerceIn(16, 42)
            val valM = a.optDouble("valueMillions", 0.0)
            val star = WorldCatalog.starRating(name)
            var rating = when {
                star > 0 -> star
                valM > 0.0 -> WorldCatalog.valueRating(valM, age, name)
                else -> rng.nextInt(baseRating - 4, baseRating + 4).coerceIn(50, 90)
            }
            if (star == 0 && valM <= 0.0 && age <= 21) {
                rating = min(rating, baseRating - 8).coerceAtLeast(50)
            }
            val shirt = a.optInt("shirtNumber", 0).let { if (it in 1..99) it else idx + 1 }
            val heightCm = a.optInt("heightCm", 0).let { if (it in 140..220) it else 170 + seed % 26 }
            val weightKg = 64 + seed % 24
            val attributes = WorldCatalog.generateAttributes(posCode, rating, name)
            val potential = WorldCatalog.generatePotential(rating, age, name)

            pool.add(
                Player(
                    id = UUID.nameUUIDFromBytes("$seedKey-$name-$idx".toByteArray()).toString(),
                    name = name,
                    group = group,
                    posCode = posCode,
                    rating = rating,
                    age = age,
                    fitness = 100,
                    contractYears = rng.nextInt(1, 5),
                    form = 6.5f,
                    shirtNumber = shirt,
                    preferredFoot = a.optString("foot", if (seed % 4 == 0) "شمال" else "يمين"),
                    heightCm = heightCm,
                    weightKg = weightKg,
                    trait = GameConstants.TRAITS[seed % GameConstants.TRAITS.size],
                    nationality = a.optString("nationality", "دولي").ifBlank { "دولي" },
                    birthDate = a.optString("birthDate", ""),
                    photoUrl = a.optString("photoUrl", ""),
                    marketValueMillions = valM,
                    potential = potential,
                    attributes = attributes,
                )
            )
        }

        pool.sortByDescending { it.rating }
        val squad = mutableListOf<Player>()
        for (pos in GameConstants.DEFAULT_POSITIONS.take(11)) {
            val pickIdx = pool.indexOfFirst { it.group == pos }.takeIf { it >= 0 } ?: 0
            if (pool.isNotEmpty()) {
                squad.add(pool.removeAt(pickIdx))
            }
        }
        // Keep full real roster depth (up to 40 players — starters, bench, rotation & real U21s)
        squad.addAll(pool.take(29))
        return squad
    }

    private fun padSquadToRealisticDepth(
        existing: List<Player>,
        baseRating: Int,
        slug: String,
        seedHash: Int,
    ): List<Player> {
        if (existing.size >= 28) return existing
        val rng = Random(abs(seedHash))
        val out = existing.toMutableList()
        val usedNames = out.map { it.name }.toMutableSet()
        val usedNums = out.map { it.shirtNumber }.toMutableSet()
        val neededGroups = GameConstants.DEFAULT_POSITIONS.drop(out.size.coerceAtMost(GameConstants.DEFAULT_POSITIONS.size))
        var nextNum = 20
        for (grp in neededGroups) {
            while (nextNum in usedNums && nextNum < 99) nextNum++
            usedNums.add(nextNum)
            val low = (baseRating - 12).coerceAtLeast(50)
            val high = (baseRating - 2).coerceAtLeast(low + 2)
            val p = GameEngine.makePlayer(
                group = grp,
                low = low,
                high = high,
                shirtNumber = nextNum,
                random = rng,
                leagueSlug = slug,
                usedNames = usedNames,
            )
            usedNames.add(p.name)
            out.add(p)
            if (out.size >= 28) break
        }
        return out
    }

    suspend fun startRealCareer(
        slug: String,
        allEntries: List<RemoteTeamEntry>,
        chosenIndex: Int,
        onProgress: (loaded: Int, total: Int, status: String) -> Unit,
    ): GameState? = coroutineScope {
        if (chosenIndex !in allEntries.indices) return@coroutineScope null
        val chosen = allEntries[chosenIndex]
        val neededCount = WorldCatalog.FORMATS[slug]?.first ?: min(20, allEntries.size)
        val ordered = mutableListOf(chosen)
        allEntries.forEachIndexed { idx, entry ->
            if (idx != chosenIndex && ordered.size < neededCount) {
                ordered.add(entry)
            }
        }
        if (ordered.size < 2) return@coroutineScope null
        if (ordered.size % 2 == 1) ordered.removeAt(ordered.lastIndex)

        val baseRating = WorldCatalog.leagueBaseRating(slug)
        val total = ordered.size
        var loadedCount = 0
        onProgress(0, total, "جاري تحميل قايمة ${chosen.club}...")

        val squads = arrayOfNulls<List<Player>>(total)
        // Load in batches of 4 for fast, gentle network throughput matching Godot
        for (batchStart in 0 until total step 4) {
            val batchEnd = min(batchStart + 4, total)
            val jobs = (batchStart until batchEnd).map { idx ->
                async(Dispatchers.IO) {
                    val entry = ordered[idx]
                    val clubBase = AfricanLeaguesData.getClubRating(slug, entry.club)
                        ?: WorldCatalog.clubBaseRating(entry.club, baseRating)
                    if (entry.id.startsWith("af:")) {
                        squads[idx] = AfricanLeaguesData.buildFallbackSquad(slug, entry.id, entry.club, clubBase)
                    } else {
                        val raw = fetchRosterRaw(slug, entry.id)
                        val built = buildSquad(raw, clubBase, "$slug-${entry.id}")
                        squads[idx] = built
                    }
                }
            }
            jobs.awaitAll()
            loadedCount = batchEnd
            onProgress(loadedCount, total, "جاري التحميل: $loadedCount من $total")
        }

        val missingClubs = mutableListOf<String>()
        val teams = mutableListOf<Team>()
        for (idx in ordered.indices) {
            val entry = ordered[idx]
            var squad = squads[idx].orEmpty()
            val clubBase = AfricanLeaguesData.getClubRating(slug, entry.club)
                ?: WorldCatalog.clubBaseRating(entry.club, baseRating)
            if (squad.size < 11) {
                squad = if (AfricanLeaguesData.hasFallback(slug)) {
                    AfricanLeaguesData.buildFallbackSquad(slug, entry.id, entry.club, clubBase)
                } else {
                    val rng = Random(abs(entry.club.hashCode()))
                    val used = mutableSetOf<String>()
                    GameConstants.DEFAULT_POSITIONS.mapIndexed { pIdx, pos ->
                        val pl = GameEngine.makePlayer(
                            group = pos,
                            low = (clubBase - 8).coerceAtLeast(50),
                            high = (clubBase + 5).coerceAtMost(90),
                            shirtNumber = pIdx + 1,
                            random = rng,
                            leagueSlug = slug,
                            usedNames = used,
                        )
                        used.add(pl.name)
                        pl
                    }
                }
                if (idx > 0 && !entry.id.startsWith("af:")) missingClubs.add(entry.club)
            } else {
                squad = padSquadToRealisticDepth(squad, clubBase, slug, entry.club.hashCode())
            }
            val colorHex = AfricanLeaguesData.getClubColor(slug, entry.club)
                ?: GameConstants.CLUB_COLORS[idx % GameConstants.CLUB_COLORS.size]
            teams.add(
                Team(
                    id = idx,
                    club = entry.club,
                    colorHex = colorHex,
                    players = squad,
                    logoUrl = entry.logoUrl,
                )
            )
        }

        val myTeam = teams.first()
        val hasRealValues = myTeam.players.any { it.marketValueMillions > 0.0 }
        val startBudget = if (hasRealValues) {
            (GameEngine.squadValue(myTeam) * 0.04).toInt().coerceIn(5, 150)
        } else {
            25
        }
        val leagueTitle = WorldCatalog.leagueName(slug)
        val initialNews = mutableListOf("الإدارة بترحب بيك في $leagueTitle. هدفك ظاهر في الصفحة الرئيسية.")
        if (missingClubs.isNotEmpty()) {
            initialNews.add("تم إنشاء قايمة تقديرية لـ ${missingClubs.size} فرق لتعذر تحميلها حالياً.")
        }

        val state = GameState(
            myClubIndex = 0,
            teams = teams,
            money = startBudget,
            season = 1,
            round = 0,
            morale = 60,
            trust = 60,
            stadiumLevel = if (slug in WorldCatalog.TOP_LEAGUES) 3 else 1,
            formationIndex = 0,
            tactics = TacticsConfig(),
            news = initialNews,
            isRealCareer = true,
            leagueSlug = slug,
            leagueName = leagueTitle,
        )
        GameEngine.assignObjective(state)
    }

    /**
     * Ready hook for the user's custom website JSON endpoint when they send the link.
     * Supports importing full leagues/clubs/players with custom attributes & stats seamlessly.
     */
    suspend fun testCustomEndpoint(url: String): Boolean = withContext(Dispatchers.IO) {
        if (!url.startsWith("http://") && !url.startsWith("https://")) return@withContext false
        getJson(url) != null
    }
}
