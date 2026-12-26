package com.example.data.storage

import android.content.Context
import com.example.data.engine.WorldCatalog
import com.example.data.model.BoardObjective
import com.example.data.model.CareerSlotMeta
import com.example.data.model.CareerStats
import com.example.data.model.ClubManagementState
import com.example.data.model.CompetitionsState
import com.example.data.model.ContinentalGroupRow
import com.example.data.model.ContinentalState
import com.example.data.model.CupFixture
import com.example.data.model.DomesticCupState
import com.example.data.model.GameState
import com.example.data.model.JobOffer
import com.example.data.model.SeasonAward
import com.example.data.model.SponsorDeal
import com.example.data.model.StaffMember
import com.example.data.model.InboxAction
import com.example.data.model.InboxCategory
import com.example.data.model.InboxMessage
import com.example.data.model.IncomingOffer
import com.example.data.model.LoanedPlayer
import com.example.data.model.NationalTeamState
import com.example.data.model.Player
import com.example.data.model.SeasonHistoryEntry
import com.example.data.model.SuperCupState
import com.example.data.model.TacticPreset
import com.example.data.model.TacticsConfig
import com.example.data.model.Team
import com.example.data.model.TransferRecord
import com.example.data.model.YouthFocus
import com.example.data.model.YouthPlayer
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class SaveRepository(private val context: Context) {

    private val prefs by lazy {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    private val saveFile: File
        get() = File(context.filesDir, SAVE_FILE_NAME)

    private val indexFile: File
        get() = File(context.filesDir, SLOTS_INDEX_FILE)

    private fun slotFile(slotIndex: Int): File =
        File(context.filesDir, "save_slot_${slotIndex.coerceIn(0, MAX_SLOTS - 1)}.json")

    fun getActiveSlotIndex(): Int =
        prefs.getInt(KEY_ACTIVE_SLOT, 0).coerceIn(0, MAX_SLOTS - 1)

    fun setActiveSlotIndex(slotIndex: Int) {
        prefs.edit().putInt(KEY_ACTIVE_SLOT, slotIndex.coerceIn(0, MAX_SLOTS - 1)).apply()
    }

    fun hasSave(): Boolean = listSlots().isNotEmpty() || (saveFile.exists() && saveFile.length() > 0)

    fun saveGame(state: GameState) {
        saveToSlot(state, getActiveSlotIndex())
    }

    fun saveToSlot(state: GameState, slotIndex: Int) {
        val safeSlot = slotIndex.coerceIn(0, MAX_SLOTS - 1)
        runCatching {
            val json = encodeGameState(state).toString()
            writeAtomic(slotFile(safeSlot), json)
            if (safeSlot == 0) {
                writeAtomic(saveFile, json)
            }
            setActiveSlotIndex(safeSlot)
            val meta = buildMeta(safeSlot, state)
            val current = readIndexList().filterNot { it.slotIndex == safeSlot } + meta
            writeIndexList(current.sortedBy { it.slotIndex })
        }
    }

    fun loadGame(): GameState? {
        ensureLegacyMigration()
        val active = getActiveSlotIndex()
        loadSlot(active)?.let { return it }
        val first = listSlots().firstOrNull()
        if (first != null) {
            setActiveSlotIndex(first.slotIndex)
            return loadSlot(first.slotIndex)
        }
        if (saveFile.exists() && saveFile.length() > 0) {
            return runCatching {
                decodeGameState(JSONObject(saveFile.readText(Charsets.UTF_8)))
            }.getOrNull()
        }
        return null
    }

    fun loadSlot(slotIndex: Int): GameState? {
        ensureLegacyMigration()
        val f = slotFile(slotIndex)
        if (!f.exists() || f.length() == 0L) return null
        return runCatching {
            decodeGameState(JSONObject(f.readText(Charsets.UTF_8)))
        }.getOrNull()
    }

    fun deleteSlot(slotIndex: Int) {
        val safeSlot = slotIndex.coerceIn(0, MAX_SLOTS - 1)
        runCatching {
            val f = slotFile(safeSlot)
            if (f.exists()) f.delete()
            if (safeSlot == 0 && saveFile.exists()) saveFile.delete()
            val updated = readIndexList().filterNot { it.slotIndex == safeSlot }
            writeIndexList(updated)
            if (getActiveSlotIndex() == safeSlot) {
                val next = updated.firstOrNull()?.slotIndex ?: 0
                setActiveSlotIndex(next)
            }
        }
    }

    fun listSlots(): List<CareerSlotMeta> {
        ensureLegacyMigration()
        return readIndexList()
            .filter { slotFile(it.slotIndex).exists() && slotFile(it.slotIndex).length() > 0L }
            .sortedBy { it.slotIndex }
    }

    fun findFirstEmptySlot(): Int? {
        val occupied = listSlots().map { it.slotIndex }.toSet()
        return (0 until MAX_SLOTS).firstOrNull { it !in occupied }
    }

    fun clearSave() {
        deleteSlot(getActiveSlotIndex())
    }

    private fun ensureLegacyMigration() {
        val slot0 = slotFile(0)
        if (!slot0.exists() && saveFile.exists() && saveFile.length() > 0L) {
            runCatching {
                val raw = saveFile.readText(Charsets.UTF_8)
                val state = decodeGameState(JSONObject(raw))
                writeAtomic(slot0, raw)
                val meta = buildMeta(0, state)
                val current = readIndexList().filterNot { it.slotIndex == 0 } + meta
                writeIndexList(current.sortedBy { it.slotIndex })
            }
        }
    }

    private fun writeAtomic(target: File, content: String) {
        val temp = File(context.filesDir, "${target.name}.tmp")
        temp.writeText(content, Charsets.UTF_8)
        if (!temp.renameTo(target)) {
            target.writeText(content, Charsets.UTF_8)
            temp.delete()
        }
    }

    private fun buildMeta(slotIndex: Int, s: GameState): CareerSlotMeta = CareerSlotMeta(
        slotIndex = slotIndex,
        clubName = s.myTeam.club,
        colorHex = s.myTeam.colorHex,
        logoUrl = s.myTeam.logoUrl,
        leagueName = s.leagueName,
        leagueTier = s.competitions?.leagueTier ?: 1,
        season = s.season,
        round = s.round,
        totalRounds = s.totalRounds,
        money = s.money,
        trust = s.trust,
        trophiesCount = s.competitions?.trophies?.size ?: 0,
        lastSavedAt = System.currentTimeMillis(),
    )

    private fun readIndexList(): List<CareerSlotMeta> {
        if (!indexFile.exists() || indexFile.length() == 0L) return emptyList()
        return runCatching {
            val arr = JSONArray(indexFile.readText(Charsets.UTF_8))
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    add(
                        CareerSlotMeta(
                            slotIndex = o.optInt("si", i),
                            clubName = o.optString("cn", "نادي"),
                            colorHex = o.optLong("ch", 0xFF10B981L),
                            logoUrl = o.optString("lu", ""),
                            leagueName = o.optString("ln", ""),
                            leagueTier = o.optInt("lt", 1),
                            season = o.optInt("s", 1),
                            round = o.optInt("r", 0),
                            totalRounds = o.optInt("tr", 30),
                            money = o.optInt("m", 25),
                            trust = o.optInt("t", 60),
                            trophiesCount = o.optInt("tc", 0),
                            lastSavedAt = o.optLong("ts", 0L),
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun writeIndexList(list: List<CareerSlotMeta>) {
        val arr = JSONArray()
        list.forEach { m ->
            arr.put(JSONObject().apply {
                put("si", m.slotIndex)
                put("cn", m.clubName)
                put("ch", m.colorHex)
                put("lu", m.logoUrl)
                put("ln", m.leagueName)
                put("lt", m.leagueTier)
                put("s", m.season)
                put("r", m.round)
                put("tr", m.totalRounds)
                put("m", m.money)
                put("t", m.trust)
                put("tc", m.trophiesCount)
                put("ts", m.lastSavedAt)
            })
        }
        writeAtomic(indexFile, arr.toString())
    }

    private fun encodeGameState(s: GameState): JSONObject = JSONObject().apply {
        put("version", 2)
        put("me", s.myClubIndex)
        put("money", s.money)
        put("balance", s.balanceFraction.toDouble())
        put("season", s.season)
        put("round", s.round)
        put("morale", s.morale)
        put("trust", s.trust)
        put("stadium", s.stadiumLevel)
        put("formation", s.formationIndex)
        put("captain", s.captainName)
        put("goal", s.seasonObjective)
        put("goal_season", s.objectiveSeason)
        put("goal_club", s.objectiveClub)
        put("coach_name", s.coachName)
        put("real", s.isRealCareer)
        put("league_slug", s.leagueSlug)
        put("league_name", s.leagueName)
        put("custom_url", s.customDataSourceUrl)
        put("day", s.currentDay)
        put("next_match_day", s.nextMatchDay)
        put("acad_lvl", s.academyLevel)
        put("youth_focus", s.youthFocus.name)
        put("youth_intake_s", s.lastYouthIntakeSeason)
        put("youth", JSONArray().apply {
            s.youthSquad.forEach { yp ->
                put(JSONObject().apply {
                    put("pl", encodePlayer(yp.player))
                    put("tp", yp.trainingProgress)
                    put("ym", yp.youthMatchesPlayed)
                    put("sg", yp.scoutGrade)
                    put("is", yp.intakeSeason)
                })
            }
        })
        put("loans", JSONArray().apply {
            s.loanedOut.forEach { lp ->
                put(JSONObject().apply {
                    put("pl", encodePlayer(lp.player))
                    put("club", lp.destinationClub)
                    put("rem", lp.matchesRemaining)
                    put("tot", lp.totalMatches)
                    put("fee", lp.feeReceived)
                    put("fy", lp.fromYouth)
                    put("sr", lp.startingRating)
                })
            }
        })
        put("scout_lvl", s.scoutLevel)
        put("scouted_ids", JSONArray(s.scoutedPlayerIds.toList()))
        put("shortlist_ids", JSONArray(s.shortlistIds.toList()))
        put("in_offers", JSONArray().apply {
            s.incomingOffers.forEach { o ->
                put(JSONObject().apply {
                    put("id", o.id)
                    put("pid", o.playerId)
                    put("pn", o.playerName)
                    put("pos", o.posCode)
                    put("r", o.rating)
                    put("club", o.buyerClubName)
                    put("fee", o.offeredFee)
                    put("exp", o.expiresRound)
                })
            }
        })
        put("tr_hist", JSONArray().apply {
            s.transferHistory.forEach { tr ->
                put(JSONObject().apply {
                    put("pn", tr.playerName)
                    put("from", tr.fromClub)
                    put("to", tr.toClub)
                    put("fee", tr.fee)
                    put("w", tr.wage.toDouble())
                    put("y", tr.years)
                    put("in", tr.isIncoming)
                    put("s", tr.season)
                    put("rd", tr.round)
                })
            }
        })

        s.competitions?.let { put("comps", encodeCompetitions(it)) }
        s.clubMgmt?.let { put("club_mgmt", encodeClubMgmt(it)) }

        put("fc", encodeTactics(s.tactics))
        put("form", JSONArray(s.recentForm))
        put("news", JSONArray(s.news))
        put("inbox", JSONArray().apply {
            s.inbox.forEach { m ->
                put(JSONObject().apply {
                    put("id", m.id)
                    put("sender", m.sender)
                    put("title", m.title)
                    put("body", m.body)
                    put("cat", m.category.name)
                    put("day", m.day)
                    put("season", m.season)
                    put("read", m.isRead)
                    put("urgent", m.isUrgent)
                    put("req", m.requiresAction)
                    put("res", m.resolvedLabel)
                    put("tp", m.targetPlayerName)
                    put("acts", JSONArray().apply {
                        m.actions.forEach { a ->
                            put(JSONObject().apply {
                                put("id", a.id)
                                put("lbl", a.label)
                                put("pri", a.isPrimary)
                            })
                        }
                    })
                })
            }
        })

        put("presets", JSONObject().apply {
            s.presets.forEach { (k, v) ->
                put(k, JSONObject().apply {
                    put("formation", v.formationIndex)
                    put("fc", encodeTactics(v.tactics))
                })
            }
        })

        put("teams", JSONArray().apply {
            s.teams.forEach { t -> put(encodeTeam(t)) }
        })

        put("history", JSONArray().apply {
            s.history.forEach { h ->
                put(JSONObject().apply {
                    put("s", h.season)
                    put("club", h.club)
                    put("pos", h.position)
                    put("champ", h.champion)
                    put("top", h.topScorer)
                })
            }
        })

        put("x", JSONObject().apply {
            put("wins", s.stats.wins)
            put("clean", s.stats.cleanSheets)
            put("goals", s.stats.goals)
            put("streak", s.stats.streak)
            put("best", s.stats.bestStreak)
            put("xp", s.stats.xp)
            put("log", JSONArray(s.stats.log))
        })
    }

    private fun encodeTactics(t: TacticsConfig): JSONObject = JSONObject().apply {
        put("m", t.mentality)
        put("def", t.defStyle)
        put("build", t.buildUp)
        put("chance", t.chanceCreate)
        put("width", t.defWidth)
        put("depth", t.defDepth)
        put("awidth", t.attWidth)
        put("box", t.boxPlayers)
        put("corners", t.corners)
        put("free", t.freeKicks)
        put("pen_taker", t.penaltyTakerName)
        put("fk_taker", t.freeKickTakerName)
        put("cor_taker", t.cornerTakerName)
        put("cor_r", t.cornerRoutine)
        put("fk_r", t.freeKickRoutine)
        put("roles", JSONObject().apply {
            t.slotRoles.forEach { (slot, role) -> put(slot.toString(), role) }
        })
    }

    private fun encodeTeam(t: Team): JSONObject = JSONObject().apply {
        put("id", t.id)
        put("club", t.club)
        put("color", t.colorHex)
        put("logo", t.logoUrl)
        put("pts", t.points)
        put("played", t.played)
        put("w", t.wins)
        put("d", t.draws)
        put("l", t.losses)
        put("gf", t.goalsFor)
        put("ga", t.goalsAgainst)
        put("players", JSONArray().apply {
            t.players.forEach { p -> put(encodePlayer(p)) }
        })
    }

    private fun encodePlayer(p: Player): JSONObject = JSONObject().apply {
        put("id", p.id)
        put("n", p.name)
        put("p", p.group)
        put("pos", p.posCode)
        put("r", p.rating)
        put("age", p.age)
        put("fit", p.fitness)
        put("out", p.outMatches)
        put("why", p.outReason)
        put("g", p.goals)
        put("yc", p.yellowCards)
        put("con", p.contractYears)
        put("form", p.form.toDouble())
        put("sat", p.satOutCount)
        put("num", p.shirtNumber)
        put("foot", p.preferredFoot)
        put("h", p.heightCm)
        put("w", p.weightKg)
        put("trait", p.trait)
        put("nat", p.nationality)
        put("born", p.birthDate)
        put("img", p.photoUrl)
        put("v", p.marketValueMillions)
        put("pot", p.potential)
        put("fav", p.isFavorite)
        put("min", p.minutesPlayed)
        put("txp", p.trainingXp)
        put("att", JSONObject().apply {
            p.attributes.forEach { (k, v) -> put(k, v) }
        })
    }

    private fun decodePlayer(pj: JSONObject, pIdx: Int): Player {
        val attMap = LinkedHashMap<String, Int>()
        pj.optJSONObject("att")?.let { attObj ->
            val keys = attObj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                attMap[k] = attObj.optInt(k, 65)
            }
        }
        val rawPlayer = Player(
            id = pj.getString("id"),
            name = pj.getString("n"),
            group = pj.getString("p"),
            posCode = pj.optString("pos", "CM"),
            rating = pj.getInt("r"),
            age = pj.getInt("age"),
            fitness = pj.optInt("fit", 100),
            outMatches = pj.optInt("out", 0),
            outReason = pj.optString("why", ""),
            goals = pj.optInt("g", 0),
            yellowCards = pj.optInt("yc", 0),
            contractYears = pj.optInt("con", 2),
            form = pj.optDouble("form", 6.5).toFloat(),
            satOutCount = pj.optInt("sat", 0),
            shirtNumber = pj.optInt("num", pIdx + 1),
            preferredFoot = pj.optString("foot", "يمين"),
            heightCm = pj.optInt("h", 178),
            weightKg = pj.optInt("w", 72),
            trait = pj.optString("trait", ""),
            nationality = pj.optString("nat", "مصر"),
            birthDate = pj.optString("born", ""),
            photoUrl = pj.optString("img", ""),
            marketValueMillions = pj.optDouble("v", 0.0),
            potential = pj.optInt("pot", 0),
            isFavorite = pj.optBoolean("fav", false),
            attributes = attMap,
            minutesPlayed = pj.optInt("min", 0),
            trainingXp = pj.optInt("txp", 0),
        )
        return WorldCatalog.ensurePlayerStats(rawPlayer)
    }

    private fun decodeGameState(j: JSONObject): GameState {
        val teamsArr = j.getJSONArray("teams")
        val teams = (0 until teamsArr.length()).map { idx ->
            val tj = teamsArr.getJSONObject(idx)
            val playersArr = tj.getJSONArray("players")
            val players = (0 until playersArr.length()).map { pIdx ->
                decodePlayer(playersArr.getJSONObject(pIdx), pIdx)
            }
            Team(
                id = tj.optInt("id", idx),
                club = tj.getString("club"),
                colorHex = tj.optLong("color", 0xFF2EE6A6L),
                logoUrl = tj.optString("logo", ""),
                players = players,
                points = tj.optInt("pts", 0),
                played = tj.optInt("played", 0),
                wins = tj.optInt("w", 0),
                draws = tj.optInt("d", 0),
                losses = tj.optInt("l", 0),
                goalsFor = tj.optInt("gf", 0),
                goalsAgainst = tj.optInt("ga", 0),
            )
        }

        val presets = mutableMapOf<String, TacticPreset>()
        j.optJSONObject("presets")?.let { po ->
            val keys = po.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val item = po.getJSONObject(key)
                presets[key] = TacticPreset(
                    formationIndex = item.optInt("formation", 0),
                    tactics = decodeTactics(item.optJSONObject("fc")),
                )
            }
        }

        val history = mutableListOf<SeasonHistoryEntry>()
        j.optJSONArray("history")?.let { ha ->
            for (i in 0 until ha.length()) {
                val h = ha.getJSONObject(i)
                history.add(
                    SeasonHistoryEntry(
                        season = h.optInt("s", 1),
                        club = h.optString("club", ""),
                        position = h.optInt("pos", 1),
                        champion = h.optString("champ", ""),
                        topScorer = h.optString("top", "-"),
                    )
                )
            }
        }

        val statsJson = j.optJSONObject("x")
        val stats = if (statsJson != null) {
            CareerStats(
                wins = statsJson.optInt("wins", 0),
                cleanSheets = statsJson.optInt("clean", 0),
                goals = statsJson.optInt("goals", 0),
                streak = statsJson.optInt("streak", 0),
                bestStreak = statsJson.optInt("best", 0),
                xp = statsJson.optInt("xp", 0),
                log = statsJson.optJSONArray("log").toStringList(),
            )
        } else {
            CareerStats()
        }

        val inboxList = mutableListOf<InboxMessage>()
        j.optJSONArray("inbox")?.let { ia ->
            for (i in 0 until ia.length()) {
                val mj = ia.optJSONObject(i) ?: continue
                val catName = mj.optString("cat", InboxCategory.NEWS.name)
                val cat = runCatching { InboxCategory.valueOf(catName) }.getOrDefault(InboxCategory.NEWS)
                val acts = mutableListOf<InboxAction>()
                mj.optJSONArray("acts")?.let { aa ->
                    for (k in 0 until aa.length()) {
                        val aj = aa.optJSONObject(k) ?: continue
                        acts.add(
                            InboxAction(
                                id = aj.optString("id"),
                                label = aj.optString("lbl"),
                                isPrimary = aj.optBoolean("pri", false),
                            )
                        )
                    }
                }
                inboxList.add(
                    InboxMessage(
                        id = mj.optString("id", "msg_$i"),
                        sender = mj.optString("sender", "الإدارة"),
                        title = mj.optString("title", "رسالة"),
                        body = mj.optString("body", ""),
                        category = cat,
                        day = mj.optInt("day", 1),
                        season = mj.optInt("season", 1),
                        isRead = mj.optBoolean("read", false),
                        isUrgent = mj.optBoolean("urgent", false),
                        requiresAction = mj.optBoolean("req", false),
                        resolvedLabel = mj.optString("res", ""),
                        targetPlayerName = mj.optString("tp", ""),
                        actions = acts,
                    )
                )
            }
        }

        val youthFocusName = j.optString("youth_focus", YouthFocus.BALANCED.name)
        val youthFocus = runCatching { YouthFocus.valueOf(youthFocusName) }.getOrDefault(YouthFocus.BALANCED)
        val youthList = mutableListOf<YouthPlayer>()
        j.optJSONArray("youth")?.let { ya ->
            for (i in 0 until ya.length()) {
                val yo = ya.optJSONObject(i) ?: continue
                val po = yo.optJSONObject("pl") ?: continue
                youthList.add(
                    YouthPlayer(
                        player = decodePlayer(po, i),
                        trainingProgress = yo.optInt("tp", 0),
                        youthMatchesPlayed = yo.optInt("ym", 0),
                        scoutGrade = yo.optString("sg", "B"),
                        intakeSeason = yo.optInt("is", 1),
                    )
                )
            }
        }
        val loanList = mutableListOf<LoanedPlayer>()
        j.optJSONArray("loans")?.let { la ->
            for (i in 0 until la.length()) {
                val lo = la.optJSONObject(i) ?: continue
                val po = lo.optJSONObject("pl") ?: continue
                val decoded = decodePlayer(po, i)
                loanList.add(
                    LoanedPlayer(
                        player = decoded,
                        destinationClub = lo.optString("club", "نادي شريك"),
                        matchesRemaining = lo.optInt("rem", 1),
                        totalMatches = lo.optInt("tot", 6),
                        feeReceived = lo.optInt("fee", 0),
                        fromYouth = lo.optBoolean("fy", true),
                        startingRating = lo.optInt("sr", decoded.rating),
                    )
                )
            }
        }

        val scoutedIds = j.optJSONArray("scouted_ids").toStringList().toSet()
        val shortlistIds = j.optJSONArray("shortlist_ids").toStringList().toSet()
        val inOffers = mutableListOf<IncomingOffer>()
        j.optJSONArray("in_offers")?.let { oa ->
            for (i in 0 until oa.length()) {
                val oo = oa.optJSONObject(i) ?: continue
                inOffers.add(
                    IncomingOffer(
                        id = oo.optString("id", "offer_$i"),
                        playerId = oo.optString("pid"),
                        playerName = oo.optString("pn"),
                        posCode = oo.optString("pos", "CM"),
                        rating = oo.optInt("r", 70),
                        buyerClubName = oo.optString("club", "نادي منافس"),
                        offeredFee = oo.optInt("fee", 2),
                        expiresRound = oo.optInt("exp", 5),
                    )
                )
            }
        }
        val trHist = mutableListOf<TransferRecord>()
        j.optJSONArray("tr_hist")?.let { ta ->
            for (i in 0 until ta.length()) {
                val to = ta.optJSONObject(i) ?: continue
                trHist.add(
                    TransferRecord(
                        playerName = to.optString("pn"),
                        fromClub = to.optString("from"),
                        toClub = to.optString("to"),
                        fee = to.optInt("fee", 0),
                        wage = to.optDouble("w", 0.2).toFloat(),
                        years = to.optInt("y", 3),
                        isIncoming = to.optBoolean("in", true),
                        season = to.optInt("s", 1),
                        round = to.optInt("rd", 1),
                    )
                )
            }
        }

        return GameState(
            myClubIndex = j.getInt("me"),
            teams = teams,
            money = j.optInt("money", 25),
            balanceFraction = j.optDouble("balance", 0.0).toFloat(),
            season = j.optInt("season", 1),
            round = j.optInt("round", 0),
            morale = j.optInt("morale", 60),
            trust = j.optInt("trust", 60),
            stadiumLevel = j.optInt("stadium", 1),
            formationIndex = j.optInt("formation", 0),
            tactics = decodeTactics(j.optJSONObject("fc")),
            presets = presets,
            captainName = j.optString("captain", ""),
            recentForm = j.optJSONArray("form").toStringList(),
            news = j.optJSONArray("news").toStringList(),
            seasonObjective = j.optInt("goal", 4),
            objectiveSeason = j.optInt("goal_season", 1),
            objectiveClub = j.optString("goal_club", ""),
            history = history,
            stats = stats,
            coachName = j.optString("coach_name", "المدرب"),
            isRealCareer = j.optBoolean("real", false),
            leagueSlug = j.optString("league_slug", ""),
            leagueName = j.optString("league_name", "الدوري المصري الممتاز"),
            customDataSourceUrl = j.optString("custom_url", ""),
            inbox = inboxList,
            currentDay = j.optInt("day", 1),
            nextMatchDay = j.optInt("next_match_day", 4),
            academyLevel = j.optInt("acad_lvl", 1),
            youthFocus = youthFocus,
            youthSquad = youthList,
            loanedOut = loanList,
            lastYouthIntakeSeason = j.optInt("youth_intake_s", 0),
            scoutLevel = j.optInt("scout_lvl", 1),
            scoutedPlayerIds = scoutedIds,
            shortlistIds = shortlistIds,
            incomingOffers = inOffers,
            transferHistory = trHist,
            competitions = j.optJSONObject("comps")?.let { decodeCompetitions(it) },
            clubMgmt = j.optJSONObject("club_mgmt")?.let { decodeClubMgmt(it) },
        )
    }

    private fun encodeFixture(f: CupFixture): JSONObject = JSONObject().apply {
        put("id", f.id)
        put("h", f.homeName)
        put("a", f.awayName)
        put("hg", f.homeGoals)
        put("ag", f.awayGoals)
        put("rn", f.roundName)
        put("p", f.played)
        put("w", f.winnerName)
        put("m", f.isMyMatch)
    }

    private fun decodeFixture(j: JSONObject): CupFixture = CupFixture(
        id = j.optString("id"),
        homeName = j.optString("h"),
        awayName = j.optString("a"),
        homeGoals = j.optInt("hg", 0),
        awayGoals = j.optInt("ag", 0),
        roundName = j.optString("rn", "دور الـ16"),
        played = j.optBoolean("p", false),
        winnerName = j.optString("w"),
        isMyMatch = j.optBoolean("m", false),
    )

    private fun encodeCompetitions(c: CompetitionsState): JSONObject = JSONObject().apply {
        put("tier", c.leagueTier)
        put("te", c.lastTierEvent)
        put("pp", c.playoffPending)
        put("po", c.playoffOpponent)
        put("tr", JSONArray(c.trophies))
        put("cup", JSONObject().apply {
            put("n", c.domesticCup.name)
            put("ri", c.domesticCup.roundIndex)
            put("ch", c.domesticCup.championName)
            put("el", c.domesticCup.eliminated)
            put("fx", JSONArray().apply { c.domesticCup.fixtures.forEach { put(encodeFixture(it)) } })
        })
        put("sup", JSONObject().apply {
            put("n", c.superCup.name)
            put("h", c.superCup.homeName)
            put("a", c.superCup.awayName)
            put("hg", c.superCup.homeGoals)
            put("ag", c.superCup.awayGoals)
            put("p", c.superCup.played)
            put("w", c.superCup.winnerName)
        })
        put("cont", JSONObject().apply {
            put("n", c.continental.tournamentName)
            put("st", c.continental.stage)
            put("md", c.continental.matchday)
            put("mg", c.continental.myGroupIndex)
            put("ch", c.continental.championName)
            put("el", c.continental.eliminated)
            put("ko", JSONArray().apply { c.continental.knockouts.forEach { put(encodeFixture(it)) } })
            put("gr", JSONArray().apply {
                c.continental.groups.forEach { group ->
                    put(JSONArray().apply {
                        group.forEach { row ->
                            put(JSONObject().apply {
                                put("c", row.clubName)
                                put("p", row.played)
                                put("w", row.wins)
                                put("d", row.draws)
                                put("l", row.losses)
                                put("gf", row.gf)
                                put("ga", row.ga)
                                put("pts", row.points)
                                put("m", row.isMine)
                            })
                        }
                    })
                }
            })
        })
        put("nat", JSONObject().apply {
            put("n", c.nationalTeam.nationName)
            put("rk", c.nationalTeam.fifaRank)
            put("st", c.nationalTeam.stage)
            put("pts", c.nationalTeam.points)
            put("pl", c.nationalTeam.played)
            put("cu", JSONArray(c.nationalTeam.calledUpNames))
            put("rr", JSONArray(c.nationalTeam.recentResults))
        })
    }

    private fun decodeCompetitions(j: JSONObject): CompetitionsState {
        val cupJ = j.optJSONObject("cup") ?: JSONObject()
        val cupFx = mutableListOf<CupFixture>()
        cupJ.optJSONArray("fx")?.let { arr ->
            for (i in 0 until arr.length()) arr.optJSONObject(i)?.let { cupFx.add(decodeFixture(it)) }
        }
        val supJ = j.optJSONObject("sup") ?: JSONObject()
        val contJ = j.optJSONObject("cont") ?: JSONObject()
        val koFx = mutableListOf<CupFixture>()
        contJ.optJSONArray("ko")?.let { arr ->
            for (i in 0 until arr.length()) arr.optJSONObject(i)?.let { koFx.add(decodeFixture(it)) }
        }
        val groups = mutableListOf<List<ContinentalGroupRow>>()
        contJ.optJSONArray("gr")?.let { gArr ->
            for (i in 0 until gArr.length()) {
                val inner = gArr.optJSONArray(i) ?: continue
                val rows = mutableListOf<ContinentalGroupRow>()
                for (k in 0 until inner.length()) {
                    val rj = inner.optJSONObject(k) ?: continue
                    rows.add(
                        ContinentalGroupRow(
                            clubName = rj.optString("c"),
                            played = rj.optInt("p", 0),
                            wins = rj.optInt("w", 0),
                            draws = rj.optInt("d", 0),
                            losses = rj.optInt("l", 0),
                            gf = rj.optInt("gf", 0),
                            ga = rj.optInt("ga", 0),
                            points = rj.optInt("pts", 0),
                            isMine = rj.optBoolean("m", false),
                        )
                    )
                }
                groups.add(rows)
            }
        }
        val natJ = j.optJSONObject("nat") ?: JSONObject()
        return CompetitionsState(
            domesticCup = DomesticCupState(
                name = cupJ.optString("n", "الكأس المحلي"),
                roundIndex = cupJ.optInt("ri", 0),
                fixtures = cupFx,
                championName = cupJ.optString("ch"),
                eliminated = cupJ.optBoolean("el", false),
            ),
            superCup = SuperCupState(
                name = supJ.optString("n", "كأس السوبر"),
                homeName = supJ.optString("h"),
                awayName = supJ.optString("a"),
                homeGoals = supJ.optInt("hg", 0),
                awayGoals = supJ.optInt("ag", 0),
                played = supJ.optBoolean("p", false),
                winnerName = supJ.optString("w"),
            ),
            continental = ContinentalState(
                tournamentName = contJ.optString("n", "دوري أبطال أفريقيا"),
                stage = contJ.optString("st", "دور المجموعات"),
                matchday = contJ.optInt("md", 0),
                groups = groups,
                knockouts = koFx,
                myGroupIndex = contJ.optInt("mg", 0),
                championName = contJ.optString("ch"),
                eliminated = contJ.optBoolean("el", false),
            ),
            nationalTeam = NationalTeamState(
                nationName = natJ.optString("n", "مصر"),
                fifaRank = natJ.optInt("rk", 33),
                stage = natJ.optString("st", "التصفيات القارية"),
                points = natJ.optInt("pts", 0),
                played = natJ.optInt("pl", 0),
                calledUpNames = natJ.optJSONArray("cu").toStringList(),
                recentResults = natJ.optJSONArray("rr").toStringList(),
            ),
            leagueTier = j.optInt("tier", 1),
            lastTierEvent = j.optString("te"),
            playoffPending = j.optBoolean("pp", false),
            playoffOpponent = j.optString("po"),
            trophies = j.optJSONArray("tr").toStringList(),
        )
    }

    private fun decodeTactics(j: JSONObject?): TacticsConfig {
        if (j == null) return TacticsConfig()
        val rolesMap = LinkedHashMap<Int, String>()
        j.optJSONObject("roles")?.let { ro ->
            val keys = ro.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val slot = k.toIntOrNull() ?: continue
                rolesMap[slot] = ro.optString(k, "")
            }
        }
        return TacticsConfig(
            mentality = j.optInt("m", 2),
            defStyle = j.optInt("def", 0),
            buildUp = j.optInt("build", 0),
            chanceCreate = j.optInt("chance", 0),
            defWidth = j.optInt("width", 5),
            defDepth = j.optInt("depth", 5),
            attWidth = j.optInt("awidth", 5),
            boxPlayers = j.optInt("box", 5),
            corners = j.optInt("corners", 2),
            freeKicks = j.optInt("free", 2),
            slotRoles = rolesMap,
            penaltyTakerName = j.optString("pen_taker", ""),
            freeKickTakerName = j.optString("fk_taker", ""),
            cornerTakerName = j.optString("cor_taker", ""),
            cornerRoutine = j.optInt("cor_r", 0),
            freeKickRoutine = j.optInt("fk_r", 0),
        )
    }

    private fun encodeClubMgmt(cm: ClubManagementState): JSONObject = JSONObject().apply {
        put("tl", cm.trainingLevel)
        put("ml", cm.medicalLevel)
        put("tk", cm.ticketLevel)
        put("sp", JSONArray().apply {
            cm.sponsors.forEach { s ->
                put(JSONObject().apply {
                    put("n", s.name)
                    put("pm", s.perMatchIncome.toDouble())
                    put("bw", s.bonusOnWin)
                    put("rm", s.remainingMatches)
                })
            }
        })
        put("st", JSONArray().apply {
            cm.staff.forEach { m ->
                put(JSONObject().apply {
                    put("id", m.id)
                    put("r", m.role)
                    put("n", m.name)
                    put("l", m.level)
                    put("s", m.salary.toDouble())
                    put("b", m.bonusDesc)
                })
            }
        })
        put("ob", JSONArray().apply {
            cm.objectives.forEach { o ->
                put(JSONObject().apply {
                    put("id", o.id)
                    put("t", o.title)
                    put("d", o.targetDesc)
                    put("dl", o.deadlineRound)
                    put("rm", o.rewardMoney)
                    put("rt", o.rewardTrust)
                    put("p", o.progress)
                    put("tg", o.target)
                    put("c", o.completed)
                    put("cl", o.claimed)
                })
            }
        })
        put("jo", JSONArray().apply {
            cm.jobOffers.forEach { j ->
                put(JSONObject().apply {
                    put("id", j.id)
                    put("cn", j.clubName)
                    put("ln", j.leagueName)
                    put("ch", j.colorHex)
                    put("lu", j.logoUrl)
                    put("b", j.budget)
                    put("td", j.targetDesc)
                    put("sw", j.salaryPerWeek.toDouble())
                })
            }
        })
        put("aw", JSONArray().apply {
            cm.seasonAwards.forEach { a ->
                put(JSONObject().apply {
                    put("t", a.title)
                    put("w", a.winnerName)
                    put("d", a.detail)
                })
            }
        })
    }

    private fun decodeClubMgmt(j: JSONObject): ClubManagementState {
        val sponsors = buildList {
            j.optJSONArray("sp")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    add(
                        SponsorDeal(
                            name = o.optString("n"),
                            perMatchIncome = o.optDouble("pm", 0.3).toFloat(),
                            bonusOnWin = o.optInt("bw", 1),
                            remainingMatches = o.optInt("rm", 10),
                        )
                    )
                }
            }
        }
        val staff = buildList {
            j.optJSONArray("st")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    add(
                        StaffMember(
                            id = o.optString("id", "st_$i"),
                            role = o.optString("r"),
                            name = o.optString("n"),
                            level = o.optInt("l", 1),
                            salary = o.optDouble("s", 0.2).toFloat(),
                            bonusDesc = o.optString("b"),
                        )
                    )
                }
            }
        }
        val objectives = buildList {
            j.optJSONArray("ob")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    add(
                        BoardObjective(
                            id = o.optString("id", "ob_$i"),
                            title = o.optString("t"),
                            targetDesc = o.optString("d"),
                            deadlineRound = o.optInt("dl", 30),
                            rewardMoney = o.optInt("rm", 3),
                            rewardTrust = o.optInt("rt", 8),
                            progress = o.optInt("p", 0),
                            target = o.optInt("tg", 1),
                            completed = o.optBoolean("c", false),
                            claimed = o.optBoolean("cl", false),
                        )
                    )
                }
            }
        }
        val offers = buildList {
            j.optJSONArray("jo")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    add(
                        JobOffer(
                            id = o.optString("id", "jo_$i"),
                            clubName = o.optString("cn"),
                            leagueName = o.optString("ln"),
                            colorHex = o.optLong("ch", 0xFF10B981L),
                            logoUrl = o.optString("lu", ""),
                            budget = o.optInt("b", 20),
                            targetDesc = o.optString("td"),
                            salaryPerWeek = o.optDouble("sw", 0.5).toFloat(),
                        )
                    )
                }
            }
        }
        val awards = buildList {
            j.optJSONArray("aw")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    add(
                        SeasonAward(
                            title = o.optString("t"),
                            winnerName = o.optString("w"),
                            detail = o.optString("d"),
                        )
                    )
                }
            }
        }
        return ClubManagementState(
            trainingLevel = j.optInt("tl", 1),
            medicalLevel = j.optInt("ml", 1),
            ticketLevel = j.optInt("tk", 1),
            sponsors = sponsors,
            staff = staff,
            objectives = objectives,
            jobOffers = offers,
            seasonAwards = awards,
        )
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return (0 until length()).map { optString(it, "") }
    }

    companion object {
        const val MAX_SLOTS = 9
        private const val SAVE_FILE_NAME = "save2.json"
        private const val SLOTS_INDEX_FILE = "slots_index.json"
        private const val PREFS_NAME = "promanager_prefs"
        private const val KEY_ACTIVE_SLOT = "active_slot_index"
    }
}
