package com.example.data.engine

import com.example.data.model.CareerStats
import com.example.data.model.GameState
import com.example.data.model.InboxAction
import com.example.data.model.InboxCategory
import com.example.data.model.InboxMessage
import com.example.data.model.IncomingOffer
import com.example.data.model.LiveMatchSession
import com.example.data.model.LoanedPlayer
import com.example.data.model.MarketListing
import com.example.data.model.MatchEvent
import com.example.data.model.MatchEventKind
import com.example.data.model.MatchPhase
import com.example.data.model.NegotiationResult
import com.example.data.model.Player
import com.example.data.model.PlayerMatchRating
import com.example.data.model.PressAnswer
import com.example.data.model.PressQuestion
import com.example.data.model.RoundFixtureResult
import com.example.data.model.ScorerEntry
import com.example.data.model.SeasonHistoryEntry
import com.example.data.model.TacticEffectSummary
import com.example.data.model.TacticPreset
import com.example.data.model.TacticsConfig
import com.example.data.model.Team
import com.example.data.model.TransferRecord
import com.example.data.model.TransferWindowStatus
import com.example.data.model.YouthFocus
import com.example.data.model.YouthPlayer
import java.util.UUID
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.random.Random

object GameEngine {

    fun makePlayer(
        group: String,
        low: Int,
        high: Int,
        shirtNumber: Int = 0,
        random: Random = Random.Default,
        leagueSlug: String = "egy.1",
        usedNames: Set<String> = emptySet(),
        forcedPosCode: String = "",
    ): Player {
        val (name, nation) = RealisticNames.generateNameAndNation(leagueSlug, usedNames, random)
        val posChoices = GameConstants.GROUP_POS[group] ?: listOf("CM")
        val posCode = forcedPosCode.ifBlank { posChoices[random.nextInt(posChoices.size)] }
        val trait = GameConstants.TRAITS[random.nextInt(GameConstants.TRAITS.size)]
        val rating = random.nextInt(low, high + 1)
        val age = random.nextInt(18, 34)
        val heightCm = when (group) {
            "حارس" -> random.nextInt(184, 200)
            "دفاع" -> random.nextInt(175, 194)
            "هجوم" -> random.nextInt(170, 190)
            else -> random.nextInt(168, 187)
        }
        val weightKg = (heightCm - 105 + random.nextInt(-5, 6)).coerceIn(60, 96)
        val foot = when (random.nextInt(10)) {
            0, 1 -> "شمال"
            2 -> "الاتنين"
            else -> "يمين"
        }
        val valueMillions = (((rating - 44).coerceAtLeast(1).toDouble().pow(2.0) / 14.0) *
            if (age <= 22) 1.35 else if (age <= 27) 1.15 else 0.72)
            .let { (it * 10.0).roundToInt() / 10.0 }
            .coerceAtLeast(0.2)
        return Player(
            id = UUID.randomUUID().toString(),
            name = name,
            group = group,
            posCode = posCode,
            rating = rating,
            age = age,
            fitness = 100,
            outMatches = 0,
            goals = 0,
            contractYears = random.nextInt(1, 5),
            form = 6.5f,
            shirtNumber = shirtNumber,
            preferredFoot = foot,
            heightCm = heightCm,
            weightKg = weightKg,
            trait = trait,
            nationality = nation,
            marketValueMillions = valueMillions,
            potential = WorldCatalog.generatePotential(rating, age, "$name-$rating-$age"),
            attributes = WorldCatalog.generateAttributes(posCode, rating, "$name-$posCode"),
        )
    }

    fun newGame(clubIndex: Int, random: Random = Random.Default): GameState {
        val safeClubIndex = clubIndex.coerceIn(GameConstants.CLUBS.indices)
        val teams = GameConstants.CLUBS.mapIndexed { idx, clubName ->
            val used = mutableSetOf<String>()
            val players = GameConstants.DEFAULT_POSITIONS.mapIndexed { pIdx, pos ->
                // Give starting XI slightly higher rating than deep reserves for realism
                val low = if (pIdx < 11) 66 else if (pIdx < 20) 60 else 55
                val high = if (pIdx < 11) 83 else if (pIdx < 20) 75 else 68
                val pl = makePlayer(pos, low, high, shirtNumber = pIdx + 1, random = random, leagueSlug = "egy.1", usedNames = used)
                used.add(pl.name)
                pl
            }
            Team(
                id = idx,
                club = clubName,
                colorHex = GameConstants.CLUB_COLORS[idx],
                players = players,
            )
        }
        val state = GameState(
            myClubIndex = safeClubIndex,
            teams = teams,
            money = 25,
            season = 1,
            round = 0,
            morale = 60,
            trust = 60,
            stadiumLevel = 1,
            formationIndex = 0,
            tactics = TacticsConfig(),
            leagueSlug = "egy.1",
            news = listOf("الإدارة بترحب بيك. هدفك من الإدارة ظاهر في الصفحة الرئيسية."),
        )
        return ClubManagementEngine.ensureInitial(
            CompetitionsEngine.ensureInitial(
                ensureInitialAcademy(ensureInitialInbox(assignObjective(state)), random),
                random,
            ),
            random,
        )
    }

    fun assignObjective(state: GameState): GameState {
        val ranked = state.teams.sortedByDescending { strength(it, state) }
        val place = ranked.indexOfFirst { it.id == state.myTeam.id }
        val goal = when {
            place == 0 -> 1
            place < 5 -> 4
            place < 11 -> 10
            else -> max(1, ranked.size - 4)
        }
        return state.copy(
            seasonObjective = goal,
            objectiveSeason = state.season,
            objectiveClub = state.myTeam.club,
        )
    }

    fun playerPrice(player: Player): Int {
        if (player.marketValueMillions > 0.0) {
            return max(1, player.marketValueMillions.toInt())
        }
        val base = ((player.rating - 45).toDouble().pow(2.0) / 15.0).toInt()
        return max(1, base + if (player.age < 24) 8 else 2)
    }

    fun squadValue(team: Team): Int = team.players.sumOf { playerPrice(it) }

    fun wages(team: Team): Float {
        val total = team.players.sumOf { playerPrice(it).toDouble() }
        return ((total / 350.0) * 10.0).roundToInt() / 10f
    }

    fun gateReceipts(stadiumLevel: Int): Float = 0.6f + 0.5f * stadiumLevel

    fun shortName(fullName: String): String {
        val parts = fullName.trim().split(" ")
        return if (parts.size > 1) parts.last() else fullName
    }

    fun starsOf(rating: Int): Int = ((rating - 50) / 8 + 1).coerceIn(1, 5)

    fun strength(team: Team, state: GameState? = null): Double {
        val starters = team.players.take(11)
        if (starters.isEmpty()) return 60.0
        var total = 0.0
        for (p in starters) {
            total += p.rating *
                (0.7 + 0.3 * p.fitness / 100.0) *
                (if (p.outMatches > 0) 0.5 else 1.0) *
                (1.0 + (p.form - 6.5) * 0.025)
        }
        if (state != null && team.id == state.myTeam.id) {
            total *= 0.94 + state.morale / 1000.0
            if (starters.any { it.name == state.captainName && state.captainName.isNotEmpty() }) {
                total *= 1.01
            }
        }
        return total / starters.size
    }

    fun currentTactic(state: GameState): TacticEffectSummary {
        val t = state.tactics
        val shape = GameConstants.FORMATIONS[state.formationIndex.coerceIn(GameConstants.FORMATIONS.indices)]
        var scored = shape.scoredFactor
        var conceded = shape.concededFactor

        val mEff = GameConstants.MENTALITY_EFFECTS[t.mentality.coerceIn(GameConstants.MENTALITY_EFFECTS.indices)]
        val dEff = GameConstants.DEF_EFFECTS[t.defStyle.coerceIn(GameConstants.DEF_EFFECTS.indices)]
        val bEff = GameConstants.BUILD_EFFECTS[t.buildUp.coerceIn(GameConstants.BUILD_EFFECTS.indices)]
        val cEff = GameConstants.CHANCE_EFFECTS[t.chanceCreate.coerceIn(GameConstants.CHANCE_EFFECTS.indices)]

        scored *= mEff.first * dEff.first * bEff.first * cEff.first
        conceded *= mEff.second * dEff.second * bEff.second * cEff.second

        scored *= 1.0 + (t.defDepth - 5) * 0.01 + (t.boxPlayers - 5) * 0.015 + (t.corners + t.freeKicks - 4) * 0.008
        conceded *= 1.0 + (t.defDepth - 5) * 0.008 + (t.boxPlayers - 5) * 0.01 + (t.defWidth - 5) * 0.004
        scored *= 1.0 + (t.attWidth - 5) * 0.004

        // Phase 2 FM: Player Role multipliers (clamped nicely so tactics matter without breaking balance)
        t.slotRoles.values.forEach { roleName ->
            val eff = GameConstants.ROLE_EFFECTS[roleName]
            if (eff != null) {
                scored *= eff.first
                conceded *= eff.second
            }
        }
        // Set-piece bonus if dedicated takers are assigned from the starting XI
        val starterNames = state.myTeam.players.take(11).map { it.name }.toSet()
        if (t.penaltyTakerName in starterNames) scored *= 1.015
        if (t.freeKickTakerName in starterNames) scored *= 1.015
        if (t.cornerTakerName in starterNames) scored *= 1.015
        // Routine tweaks
        if (t.cornerRoutine == 1 || t.cornerRoutine == 2) scored *= 1.01
        if (t.freeKickRoutine == 0) scored *= 1.01

        return TacticEffectSummary(
            mentalityName = GameConstants.MENTALITIES[t.mentality.coerceIn(GameConstants.MENTALITIES.indices)],
            scoredFactor = scored,
            concededFactor = conceded,
        )
    }

    fun standings(state: GameState): List<Team> {
        return state.teams.sortedWith(
            compareByDescending<Team> { it.points }
                .thenByDescending { it.goalDiff }
                .thenByDescending { it.goalsFor }
                .thenBy { it.club }
        )
    }

    fun topScorers(state: GameState, onlyMine: Boolean = false, limit: Int = 20): List<ScorerEntry> {
        val myId = state.myTeam.id
        return state.teams
            .filter { !onlyMine || it.id == myId }
            .flatMap { team ->
                team.players.filter { it.goals > 0 }.map { p ->
                    ScorerEntry(
                        playerName = p.name,
                        clubName = team.club,
                        clubColorHex = team.colorHex,
                        posCode = p.posCode,
                        goals = p.goals,
                        isMine = team.id == myId,
                    )
                }
            }
            .sortedByDescending { it.goals }
            .take(limit)
    }

    fun roundOrder(teamCount: Int, round: Int): List<Int> {
        val order = MutableList(1) { 0 }
        for (i in 0 until teamCount - 1) {
            order.add(1 + (i + round) % (teamCount - 1))
        }
        return order
    }

    fun fixturePairsForRound(state: GameState, round: Int = state.round): List<Pair<Team, Team>> {
        val order = roundOrder(state.teams.size, round)
        val pairs = mutableListOf<Pair<Team, Team>>()
        for (k in 0 until order.size / 2) {
            var home = state.teams[order[k]]
            var away = state.teams[order[order.size - 1 - k]]
            if (round >= order.size - 1) {
                val tmp = home
                home = away
                away = tmp
            }
            pairs.add(home to away)
        }
        return pairs
    }

    fun myFixtureForRound(state: GameState, round: Int = state.round): Pair<Team, Team>? {
        if (round >= state.totalRounds) return null
        val myId = state.myTeam.id
        return fixturePairsForRound(state, round).firstOrNull { it.first.id == myId || it.second.id == myId }
    }

    fun rival(state: GameState): Team {
        val pair = myFixtureForRound(state) ?: return state.myTeam
        return if (pair.first.id == state.myTeam.id) pair.second else pair.first
    }

    fun swapPlayers(state: GameState, indexA: Int, indexB: Int): GameState {
        val team = state.myTeam
        if (indexA == indexB || indexA !in team.players.indices || indexB !in team.players.indices) return state
        val mutablePlayers = team.players.toMutableList()
        val temp = mutablePlayers[indexA]
        mutablePlayers[indexA] = mutablePlayers[indexB]
        mutablePlayers[indexB] = temp
        val updatedTeams = state.teams.map { if (it.id == team.id) it.copy(players = mutablePlayers) else it }
        return state.copy(teams = updatedTeams)
    }

    fun autoFixInjured(state: GameState): GameState {
        val team = state.myTeam
        val players = team.players.toMutableList()
        var changed = false
        for (i in 0 until min(11, players.size)) {
            if (players[i].outMatches > 0) {
                val replacement = (11 until players.size).firstOrNull {
                    players[it].outMatches == 0 && players[it].group == players[i].group
                } ?: (11 until players.size).firstOrNull { players[it].outMatches == 0 }
                if (replacement != null) {
                    val tmp = players[i]
                    players[i] = players[replacement]
                    players[replacement] = tmp
                    changed = true
                }
            }
        }
        if (!changed) return state
        val updatedTeams = state.teams.map { if (it.id == team.id) it.copy(players = players) else it }
        return state.copy(teams = updatedTeams)
    }

    fun savePreset(state: GameState, slot: String): GameState {
        val newPresets = state.presets.toMutableMap()
        newPresets[slot] = TacticPreset(state.formationIndex, state.tactics)
        return state.copy(presets = newPresets)
    }

    fun loadPreset(state: GameState, slot: String): GameState {
        val preset = state.presets[slot] ?: return state
        return state.copy(formationIndex = preset.formationIndex, tactics = preset.tactics)
    }

    fun simulateGoals(expected: Double, random: Random = Random.Default): Int {
        var count = 0
        for (i in 0 until 8) {
            if (random.nextDouble() < expected / 8.0) count++
        }
        return count
    }

    fun pickScorer(players: List<Player>, random: Random = Random.Default): Player {
        if (players.size < 11) return players.random(random)
        val roll = random.nextDouble()
        val idx = when {
            roll < 0.60 -> random.nextInt(8, 11)
            roll < 0.90 -> random.nextInt(5, 8)
            else -> random.nextInt(1, 5)
        }
        return players[idx]
    }

    fun prepareLiveMatch(state: GameState, random: Random = Random.Default): Pair<GameState, LiveMatchSession>? {
        val cleanState = autoFixInjured(state)
        val fixture = myFixtureForRound(cleanState) ?: return null
        val home = fixture.first
        val away = fixture.second
        val mine = cleanState.myTeam
        val mySide = if (home.id == mine.id) 0 else 1
        val rivalTeam = if (mySide == 0) away else home

        val sh = strength(home, cleanState)
        val sa = strength(away, cleanState)
        val tactic = currentTactic(cleanState)

        var xh = 1.5 * (sh / sa).pow(4.0)
        var xa = 1.15 * (sa / sh).pow(4.0)
        if (home.id == mine.id) {
            xh *= tactic.scoredFactor
            xa *= tactic.concededFactor
        } else {
            xa *= tactic.scoredFactor
            xh *= tactic.concededFactor
        }

        val possessionHome = (50 + (sh - sa) * 1.5).toInt().coerceIn(30, 70)
        val danger = rivalTeam.players.take(11).sortedByDescending { it.rating }.take(3)
        val advice = if (strength(rivalTeam, cleanState) > strength(mine, cleanState)) {
            "دافع وارتد بالهجمات المرتدة"
        } else {
            "اهجم واضغط عالي من البداية"
        }

        val session = LiveMatchSession(
            roundNumber = cleanState.round + 1,
            homeTeamId = home.id,
            awayTeamId = away.id,
            homeTeamName = home.club,
            awayTeamName = away.club,
            homeColorHex = home.colorHex,
            awayColorHex = away.colorHex,
            homeLogoUrl = home.logoUrl,
            awayLogoUrl = away.logoUrl,
            homeStrength = sh.roundToInt(),
            awayStrength = sa.roundToInt(),
            mySideIndex = mySide,
            startTacticScored = tactic.scoredFactor,
            startTacticConceded = tactic.concededFactor,
            expectedHome = xh,
            expectedAway = xa,
            possessionHome = possessionHome,
            halfMinutes = generateHalfMinutes(0, random),
            phase = MatchPhase.PREVIEW,
            dangerousOpponents = danger,
            assistantAdvice = advice,
            liveMentalityIndex = cleanState.tactics.mentality,
        )
        return cleanState to session
    }

    fun generateHalfMinutes(halfIndex: Int, random: Random = Random.Default): List<Int> {
        return List(8) { halfIndex * 45 + random.nextInt(1, 46) }.sorted()
    }

    fun stepMatchMinute(
        state: GameState,
        session: LiveMatchSession,
        random: Random = Random.Default
    ): LiveMatchSession {
        if (session.phase != MatchPhase.FIRST_HALF && session.phase != MatchPhase.SECOND_HALF) {
            return session
        }
        val idx = session.eventIndex
        if (idx >= session.halfMinutes.size) {
            return if (session.phase == MatchPhase.FIRST_HALF) {
                session.copy(phase = MatchPhase.HALFTIME, currentMinute = 45, lastGoalBanner = null)
            } else {
                session.copy(currentMinute = 90, lastGoalBanner = null)
            }
        }

        val minute = session.halfMinutes[idx]
        val homeTeam = state.teams.first { it.id == session.homeTeamId }
        val awayTeam = state.teams.first { it.id == session.awayTeamId }
        val sides = listOf(homeTeam, awayTeam)
        val expected = listOf(session.expectedHome, session.expectedAway)

        val side = if (random.nextDouble() < session.possessionHome / 100.0) 0 else 1
        val other = 1 - side
        val player = pickScorer(sides[side].players, random)
        val keeper = sides[other].players.firstOrNull()
        val possForSide = if (side == 0) session.possessionHome else 100 - session.possessionHome
        val goalChance = expected[side] / 2.0 / (8.0 * possForSide / 100.0)

        var homeGoals = session.homeGoals
        var awayGoals = session.awayGoals
        var homeShots = session.homeShots
        var awayShots = session.awayShots
        val scorers = session.goalScorersByPlayerId.toMutableMap()
        var goalBanner: String? = null

        val event = when {
            random.nextDouble() < goalChance -> {
                if (side == 0) { homeGoals++; homeShots++ } else { awayGoals++; awayShots++ }
                scorers[player.id] = (scorers[player.id] ?: 0) + 1
                goalBanner = "⚽ جووووول! ${player.name} (${sides[side].club})"
                MatchEvent(
                    minute = minute,
                    sideIndex = side,
                    playerName = player.name,
                    kind = MatchEventKind.GOAL,
                    commentary = "جوووووول! ${player.name} (${sides[side].club})",
                )
            }
            random.nextDouble() < 0.45 -> {
                if (side == 0) homeShots++ else awayShots++
                val pick = random.nextInt(3)
                val (kind, text) = when (pick) {
                    0 -> MatchEventKind.SAVE to "تصدي خرافي من ${keeper?.name ?: "الحارس"}"
                    1 -> MatchEventKind.WOODWORK to "${player.name} في العارضة!"
                    else -> MatchEventKind.MISS to "${player.name} ضيّع انفراد"
                }
                MatchEvent(minute = minute, sideIndex = side, playerName = player.name, kind = kind, commentary = text)
            }
            random.nextDouble() < 0.30 -> {
                MatchEvent(
                    minute = minute,
                    sideIndex = side,
                    playerName = player.name,
                    kind = MatchEventKind.YELLOW_CARD,
                    commentary = "إنذار لـ ${player.name}",
                )
            }
            else -> {
                MatchEvent(
                    minute = minute,
                    sideIndex = side,
                    playerName = player.name,
                    kind = MatchEventKind.BUILD_UP,
                    commentary = "${player.name} بيبني هجمة منظمة",
                )
            }
        }

        val nextIdx = idx + 1
        val nextPhase = if (nextIdx >= session.halfMinutes.size) {
            if (session.phase == MatchPhase.FIRST_HALF) MatchPhase.HALFTIME else MatchPhase.SECOND_HALF
        } else {
            session.phase
        }

        return session.copy(
            homeGoals = homeGoals,
            awayGoals = awayGoals,
            homeShots = homeShots,
            awayShots = awayShots,
            currentMinute = if (nextPhase == MatchPhase.HALFTIME) 45 else minute,
            eventIndex = nextIdx,
            phase = nextPhase,
            feed = listOf(event) + session.feed,
            goalScorersByPlayerId = scorers,
            lastGoalBanner = goalBanner,
        )
    }

    fun subMostTiredStarter(state: GameState): Pair<GameState, String> {
        val team = state.myTeam
        val players = team.players.toMutableList()
        if (players.size <= 11) return state to "مفيش بدلاء متاحين"
        var tiredIdx = 1
        for (i in 1 until min(11, players.size)) {
            if (players[i].fitness < players[tiredIdx].fitness) {
                tiredIdx = i
            }
        }
        val subIdx = (11 until players.size).firstOrNull {
            players[it].group == players[tiredIdx].group && players[it].outMatches == 0
        } ?: (11 until players.size).firstOrNull { players[it].outMatches == 0 }

        if (subIdx == null) return state to "مفيش بديل جاهز في نفس المركز"
        val outPlayer = players[tiredIdx]
        val inPlayer = players[subIdx]
        players[tiredIdx] = inPlayer
        players[subIdx] = outPlayer
        val updatedTeams = state.teams.map { if (it.id == team.id) it.copy(players = players) else it }
        return state.copy(teams = updatedTeams) to "دخل ${inPlayer.name} بدل ${outPlayer.name}"
    }

    fun applyHalftimeTalk(
        state: GameState,
        session: LiveMatchSession,
        talkIndex: Int, // 0: attack, 1: defend, 2: keep going
        random: Random = Random.Default
    ): LiveMatchSession {
        val tactic = currentTactic(state)
        val talkMult = GameConstants.HALFTIME_TALK_MULTIPLIERS[talkIndex.coerceIn(0, 2)]
        val label = when (talkIndex) {
            0 -> "اضغطوا وهاجموا"
            1 -> "اقفلوا ورا"
            else -> "كملوا كده"
        }
        val myMult = (tactic.scoredFactor / session.startTacticScored) * talkMult.first
        val oppMult = (tactic.concededFactor / session.startTacticConceded) * talkMult.second
        val newXh = if (session.mySideIndex == 0) session.expectedHome * myMult else session.expectedHome * oppMult
        val newXa = if (session.mySideIndex == 1) session.expectedAway * myMult else session.expectedAway * oppMult

        return session.copy(
            expectedHome = newXh,
            expectedAway = newXa,
            phase = MatchPhase.SECOND_HALF,
            halfMinutes = generateHalfMinutes(1, random),
            eventIndex = 0,
            halftimeTalkApplied = label,
            lastGoalBanner = null,
        )
    }

    fun finalizeMatch(
        state: GameState,
        session: LiveMatchSession,
        random: Random = Random.Default
    ): Pair<GameState, LiveMatchSession> {
        val mine = state.myTeam
        val myScored = if (session.mySideIndex == 0) session.homeGoals else session.awayGoals
        val myAgainst = if (session.mySideIndex == 0) session.awayGoals else session.homeGoals
        val won = myScored > myAgainst
        val draw = myScored == myAgainst

        val newNews = state.news.toMutableList()
        val teamsMap = state.teams.associateBy { it.id }.toMutableMap()

        // Apply goals scored in my live match
        val applyLiveGoals: (Team) -> Team = { t ->
            t.copy(
                players = t.players.map { p ->
                    val g = session.goalScorersByPlayerId[p.id] ?: 0
                    if (g > 0) p.copy(goals = p.goals + g) else p
                }
            )
        }
        teamsMap[session.homeTeamId] = applyLiveGoals(teamsMap[session.homeTeamId]!!)
        teamsMap[session.awayTeamId] = applyLiveGoals(teamsMap[session.awayTeamId]!!)

        // Simulate other round fixtures
        val otherResults = mutableListOf<RoundFixtureResult>()
        val pairs = fixturePairsForRound(state, state.round)
        for ((origHome, origAway) in pairs) {
            val isMyMatch = origHome.id == session.homeTeamId || origAway.id == session.homeTeamId
            val home = teamsMap[origHome.id]!!
            val away = teamsMap[origAway.id]!!

            val (hg, ag) = if (isMyMatch) {
                session.homeGoals to session.awayGoals
            } else {
                val sh = strength(home, state)
                val sa = strength(away, state)
                val xh = 1.5 * (sh / sa).pow(4.0)
                val xa = 1.15 * (sa / sh).pow(4.0)
                val gH = simulateGoals(xh, random)
                val gA = simulateGoals(xa, random)
                otherResults.add(RoundFixtureResult(home.club, away.club, gH, gA, false))
                gH to gA
            }

            // Record scorers for simulated matches
            val updatedHomePlayers = home.players.toMutableList()
            val updatedAwayPlayers = away.players.toMutableList()
            if (!isMyMatch) {
                repeat(hg) {
                    val scorer = pickScorer(updatedHomePlayers, random)
                    val i = updatedHomePlayers.indexOfFirst { it.id == scorer.id }
                    if (i >= 0) updatedHomePlayers[i] = updatedHomePlayers[i].copy(goals = updatedHomePlayers[i].goals + 1)
                }
                repeat(ag) {
                    val scorer = pickScorer(updatedAwayPlayers, random)
                    val i = updatedAwayPlayers.indexOfFirst { it.id == scorer.id }
                    if (i >= 0) updatedAwayPlayers[i] = updatedAwayPlayers[i].copy(goals = updatedAwayPlayers[i].goals + 1)
                }
            }

            teamsMap[home.id] = home.copy(
                players = updatedHomePlayers,
                played = home.played + 1,
                wins = home.wins + if (hg > ag) 1 else 0,
                draws = home.draws + if (hg == ag) 1 else 0,
                losses = home.losses + if (hg < ag) 1 else 0,
                goalsFor = home.goalsFor + hg,
                goalsAgainst = home.goalsAgainst + ag,
                points = home.points + if (hg > ag) 3 else if (hg == ag) 1 else 0,
            )
            teamsMap[away.id] = away.copy(
                players = updatedAwayPlayers,
                played = away.played + 1,
                wins = away.wins + if (ag > hg) 1 else 0,
                draws = away.draws + if (ag == hg) 1 else 0,
                losses = away.losses + if (ag < hg) 1 else 0,
                goalsFor = away.goalsFor + ag,
                goalsAgainst = away.goalsAgainst + hg,
                points = away.points + if (ag > hg) 3 else if (ag == hg) 1 else 0,
            )
        }

        // Player ratings & form for my starting XI
        val myUpdatedTeam = teamsMap[mine.id]!!
        val ratingsList = mutableListOf<PlayerMatchRating>()
        val ratedPlayers = myUpdatedTeam.players.toMutableList()
        var levelSum = 0.0
        for (i in 0 until min(11, ratedPlayers.size)) levelSum += ratedPlayers[i].rating / 11.0

        for (i in ratedPlayers.indices) {
            var p = ratedPlayers[i]
            val wasOut = p.outMatches
            p = p.copy(outMatches = max(0, p.outMatches - 1))
            if (i < 11) {
                val gNow = session.goalScorersByPlayerId[p.id] ?: 0
                var r = 6.5f + gNow * 1.1f + (if (won) 0.4f else if (!draw) -0.4f else 0f) + (random.nextFloat() * 1.4f - 0.7f)
                if (myAgainst == 0 && i < 5) r += 0.6f
                r = r.coerceIn(4.0f, 10.0f)
                val newForm = (p.form * 0.6f + r * 0.4f).coerceIn(4.0f, 10.0f)
                val newFit = (p.fitness - random.nextInt(9, 17) + 6).coerceIn(40, 100)
                ratingsList.add(PlayerMatchRating(p.id, p.name, p.posCode, r, gNow))
                val updatedMin = p.minutesPlayed + 90
                var updatedXp = p.trainingXp
                var updatedRating = p.rating
                if (p.age <= 23 && p.rating < max(p.potential, p.rating)) {
                    val focusBoost = if (focusMatchesGroup(state.youthFocus, p.group)) 8 else 0
                    val xpGain = (12 + (r - 6f).roundToInt() * 3 + state.academyLevel * 2 + focusBoost).coerceIn(6, 36)
                    updatedXp += xpGain
                    if (updatedXp >= 100 && updatedRating < p.potential) {
                        updatedRating += 1
                        updatedXp -= 100
                        newNews.add(0, "📈 تطور نجم شاب: ${shortName(p.name)} وصل لقوة $updatedRating بفضل مشاركته والتدريب!")
                    }
                }
                p = p.copy(
                    form = newForm,
                    fitness = newFit,
                    satOutCount = 0,
                    minutesPlayed = updatedMin,
                    trainingXp = updatedXp,
                    rating = updatedRating,
                    attributes = if (updatedRating > p.rating) {
                        p.attributes.mapValues { (_, v) -> (v + 1).coerceAtMost(99) }
                    } else p.attributes,
                )

                // Injury or booking check if wasn't already out
                if (wasOut == 0) {
                    val injuryProb = 0.03 + if (newFit < 65) 0.04 else 0.0
                    if (random.nextDouble() < injuryProb) {
                        val roll = random.nextDouble()
                        val kind = GameConstants.INJURIES[
                            when {
                                roll < 0.45 -> 0
                                roll < 0.77 -> 1
                                roll < 0.97 -> 2
                                else -> 3
                            }
                        ]
                        val outLen = random.nextInt(kind.minMatches, kind.maxMatches + 1) + 1
                        p = p.copy(outMatches = outLen, outReason = "مصاب")
                        newNews.add(0, "🚑 ${p.name}: ${kind.name}، هيغيب ${outLen - 1} ماتش")
                    } else if (random.nextDouble() < 0.006) {
                        p = p.copy(outMatches = 2, outReason = "موقوف")
                        newNews.add(0, "🟥 ${p.name} اتطرد وموقوف الماتش الجاي")
                    } else if (random.nextDouble() < 0.14) {
                        val yc = p.yellowCards + 1
                        p = p.copy(yellowCards = yc)
                        if (yc % 5 == 0) {
                            p = p.copy(outMatches = 2, outReason = "موقوف")
                            newNews.add(0, "🟨 ${p.name} موقوف لتراكم 5 إنذارات")
                        }
                    }
                }
            } else {
                val newSat = if (p.outMatches > 0) 0 else p.satOutCount + 1
                p = p.copy(fitness = min(100, p.fitness + 20), satOutCount = newSat)
            }
            ratedPlayers[i] = p
        }
        teamsMap[mine.id] = myUpdatedTeam.copy(players = ratedPlayers)

        val motm = ratingsList.maxByOrNull { it.rating }

        // Finances, morale, trust, form, stats
        val matchReward = if (won) 2 else if (draw) 1 else 0
        val gateInc = gateReceipts(state.stadiumLevel)
        val wagesOut = wages(teamsMap[mine.id]!!)
        val combinedBalance = state.balanceFraction + gateInc - wagesOut
        val wholeDelta = combinedBalance.toInt()
        val newBalanceFraction = combinedBalance - wholeDelta
        val newMoney = max(0, state.money + matchReward + wholeDelta)

        var moraleDelta = if (won) 8 else if (draw) 0 else -8
        var trustDelta = if (won) 8 else if (draw) 0 else -8

        val unhappyPlayer = ratedPlayers.firstOrNull { it.satOutCount == 6 && it.rating >= levelSum }
        if (unhappyPlayer != null) {
            moraleDelta -= 4
            newNews.add(0, "😠 ${unhappyPlayer.name} زعلان من قعدة الدكة")
        }

        val formMark = if (won) "✅" else if (draw) "➖" else "❌"
        val newForm = (state.recentForm + formMark).takeLast(5)
        val word = if (won) "فوز" else if (draw) "تعادل" else "خسارة"
        newNews.add(0, "$word $myScored - $myAgainst في الجولة ${state.round + 1}")

        // Board review every 4 matches
        var boardNote = ""
        val playedCount = state.round + 1
        if (playedCount % 4 == 0) {
            val winsInLast4 = newForm.takeLast(4).count { it == "✅" }.coerceIn(0, 4)
            val bChange = listOf(-8, -4, 2, 5, 8)[winsInLast4]
            val grade = listOf("ضعيف جداً", "ضعيف", "مقبول", "جيد جداً", "ممتاز")[winsInLast4]
            trustDelta += bChange
            boardNote = "تقييم آخر 4 ماتشات: $grade (الثقة ${if (bChange >= 0) "+$bChange" else "$bChange"})"
            newNews.add(0, "🏢 الإدارة: $boardNote")
        }

        val newStats = state.stats.let { s ->
            val nextStreak = if (won) s.streak + 1 else 0
            s.copy(
                wins = s.wins + if (won) 1 else 0,
                cleanSheets = s.cleanSheets + if (myAgainst == 0) 1 else 0,
                goals = s.goals + myScored,
                streak = nextStreak,
                bestStreak = max(s.bestStreak, nextStreak),
                xp = s.xp + if (won) 30 else if (draw) 12 else 5,
                log = (listOf("$formMark $myScored - $myAgainst  •  الموسم ${state.season} جولة ${state.round + 1}") + s.log).take(30),
            )
        }

        val nextInbox = state.inbox.toMutableList()
        val opponentName = if (session.mySideIndex == 0) session.awayTeamName else session.homeTeamName
        nextInbox.add(
            0,
            InboxMessage(
                id = UUID.randomUUID().toString(),
                sender = "مساعد المدرب",
                title = "تقرير مباراة $opponentName ($myScored - $myAgainst)",
                body = "انتهت الجولة ${state.round + 1} بنتيجة $word ($myScored - $myAgainst). " +
                    "رجل المباراة: ${motm?.name ?: "-"}. " +
                    "المعنويات ${if (moraleDelta >= 0) "+$moraleDelta" else "$moraleDelta"} • " +
                    "ثقة الإدارة ${if (trustDelta >= 0) "+$trustDelta" else "$trustDelta"} • " +
                    "المكافأة: +$matchReward مليون." +
                    (if (boardNote.isNotEmpty()) "\n\n$boardNote" else ""),
                category = InboxCategory.MATCH,
                day = state.currentDay,
                season = state.season,
                isRead = false,
                isUrgent = boardNote.isNotEmpty(),
            )
        )
        val injuredNow = teamsMap[state.myTeam.id]?.players?.filter { it.outMatches > 0 }.orEmpty()
        if (injuredNow.isNotEmpty()) {
            nextInbox.add(
                0,
                InboxMessage(
                    id = UUID.randomUUID().toString(),
                    sender = "الجهاز الطبي",
                    title = "تقرير طبي: ${injuredNow.size} لاعب غير جاهز",
                    body = "اللاعيبة الغايبين حالياً:\n" + injuredNow.joinToString("\n") {
                        "• ${it.name} (${it.outReason.ifBlank { "مصاب" }} — ${it.outMatches} ماتش)"
                    },
                    category = InboxCategory.MEDICAL,
                    day = state.currentDay,
                    season = state.season,
                    isRead = false,
                    isUrgent = true,
                )
            )
        }

        // Phase 3: Advance youth team matches/training & loaned-out players
        val (progressedYouth, youthNews, youthInbox) = progressYouthSquadOnMatchday(state, random)
        val (remainingLoans, returnedYouth, returnedSenior, loanNews, loanInbox) = progressLoansOnMatchday(state, random)
        youthNews.forEach { newNews.add(0, it) }
        loanNews.forEach { newNews.add(0, it) }
        youthInbox.forEach { nextInbox.add(0, it) }
        loanInbox.forEach { nextInbox.add(0, it) }

        val myTeamFinal = if (returnedSenior.isNotEmpty()) {
            val existing = teamsMap[mine.id]!!
            existing.copy(players = existing.players + returnedSenior)
        } else {
            teamsMap[mine.id]!!
        }
        teamsMap[mine.id] = myTeamFinal

        // Phase 4: Expire old bids and occasionally generate new incoming offers during transfer windows
        val nextRoundNum = state.round + 1
        val keptOffers = state.incomingOffers.filter { it.expiresRound >= nextRoundNum }.toMutableList()
        val tempForWindow = state.copy(round = nextRoundNum)
        if (tempForWindow.isTransferWindowOpen && keptOffers.size < 3 && random.nextDouble() < 0.42) {
            val newOffer = generateIncomingOffer(state.copy(teams = state.teams.map { teamsMap[it.id]!! }, round = nextRoundNum), keptOffers, random)
            if (newOffer != null) {
                keptOffers.add(0, newOffer)
                newNews.add(0, "💼 عرض رسمي من ${newOffer.buyerClubName} لشراء ${shortName(newOffer.playerName)} (${newOffer.offeredFee}م)")
                nextInbox.add(
                    0,
                    InboxMessage(
                        id = UUID.randomUUID().toString(),
                        sender = "المدير الرياضي",
                        title = "عرض شراء رسمي: ${shortName(newOffer.playerName)}",
                        body = "قدّم نادي ${newOffer.buyerClubName} عرضاً بقيمة ${newOffer.offeredFee} مليون للتعاقد مع ${newOffer.playerName} (${newOffer.posCode} • قوة ${newOffer.rating}). راجع شاشة الانتقالات للقبول أو التفاوض على سعر أعلى.",
                        category = InboxCategory.SQUAD,
                        day = state.currentDay + 1,
                        season = state.season,
                        isRead = false,
                        isUrgent = true,
                    )
                )
            }
        }
        // Alert inbox when winter transfer window opens
        val wasOpen = state.isTransferWindowOpen
        val nowOpen = tempForWindow.isTransferWindowOpen
        if (!wasOpen && nowOpen && tempForWindow.transferWindowStatus == TransferWindowStatus.WINTER) {
            newNews.add(0, "🪟 فُتحت فترة الانتقالات الشتوية!")
            nextInbox.add(
                0,
                InboxMessage(
                    id = UUID.randomUUID().toString(),
                    sender = "رابطة الأندية",
                    title = "انطلاق فترة القيد الشتوي",
                    body = "سوق الانتقالات الشتوي أصبح مفتوحاً الآن! يمكنك التعاقد مع لاعبين جدد أو دراسة عروض البيع.",
                    category = InboxCategory.NEWS,
                    day = state.currentDay + 1,
                    season = state.season,
                    isRead = false,
                    isUrgent = true,
                )
            )
        }

        val nextState = state.copy(
            teams = state.teams.map { teamsMap[it.id]!! },
            money = newMoney,
            balanceFraction = newBalanceFraction,
            round = nextRoundNum,
            currentDay = state.currentDay + 1,
            nextMatchDay = state.currentDay + 4,
            morale = (state.morale + moraleDelta).coerceIn(0, 100),
            trust = (state.trust + trustDelta).coerceIn(0, 100),
            recentForm = newForm,
            news = newNews.take(15),
            stats = newStats,
            inbox = nextInbox.take(40),
            youthSquad = (progressedYouth + returnedYouth).take(22),
            loanedOut = remainingLoans,
            incomingOffers = keptOffers,
        ).let { ClubManagementEngine.refreshObjectives(it) }

        val pressQs = generatePressQuestions(
            won = won,
            draw = draw,
            opponentName = opponentName,
            motmName = motm?.name ?: "الفريق",
            myScored = myScored,
            myAgainst = myAgainst,
        )

        val finishedSession = session.copy(
            phase = MatchPhase.FULL_TIME,
            ratings = ratingsList,
            manOfMatch = motm,
            otherResults = otherResults,
            matchRewardMoney = matchReward,
            gateIncome = gateInc,
            wagesPaid = wagesOut,
            trustDelta = trustDelta,
            moraleDelta = moraleDelta,
            boardReviewNote = boardNote,
            lastGoalBanner = null,
            pressQuestions = pressQs,
        )
        return nextState to finishedSession
    }

    fun startNextSeason(state: GameState, random: Random = Random.Default): GameState {
        val ranked = standings(state)
        val myPos = ranked.indexOfFirst { it.id == state.myTeam.id } + 1
        val bestScorer = state.myTeam.players.maxByOrNull { it.goals }
        val entry = SeasonHistoryEntry(
            season = state.season,
            club = state.myTeam.club,
            position = myPos,
            champion = ranked.first().club,
            topScorer = bestScorer?.let { "${it.name} (${it.goals})" } ?: "-",
        )

        val newNews = state.news.toMutableList()
        var money = state.money
        var trust = state.trust

        val currentTier = state.competitions?.leagueTier ?: 1
        val goalBonus = CompetitionsEngine.tierGoalBonus(currentTier)
        if (myPos <= state.seasonObjective) {
            trust = min(100, trust + 15)
            money += goalBonus
            newNews.add(0, "🏢 الإدارة: حققت الهدف (مركز $myPos)، ومكافأة $goalBonus مليون!")
        } else {
            trust = max(10, trust - 15)
            newNews.add(0, "🏢 الإدارة زعلانة، الهدف (أول ${state.seasonObjective}) ما اتحققش")
        }

        val basePrize = CompetitionsEngine.tierBasePrize(currentTier)
        val prize = max(3, basePrize - (myPos - 1) * (if (currentTier == 1) 3 else 2))
        money += prize
        newNews.add(0, "🏆 جائزة نهاية الموسم (${CompetitionsEngine.tierName(currentTier)}): $prize مليون")

        val compTransition = CompetitionsEngine.transitionSeason(state, myPos, ranked.size, random)
        money += compTransition.tierBonusMoney
        newNews.add(0, compTransition.tierNewsLine)

        val agedTeams = state.teams.map { team ->
            val players = team.players.map { p ->
                var np = p.copy(
                    age = p.age + 1,
                    goals = 0,
                    fitness = 100,
                    outMatches = 0,
                    outReason = "",
                    yellowCards = 0,
                    contractYears = max(1, p.contractYears - 1),
                    satOutCount = 0,
                )
                np = when {
                    np.age < 24 -> np.copy(rating = min(95, np.rating + random.nextInt(1, 5)))
                    np.age > 31 -> np.copy(rating = max(50, np.rating - random.nextInt(1, 5)))
                    else -> np
                }
                if (np.age >= 35 && random.nextDouble() < (np.age - 34) * 0.35) {
                    if (team.id == state.myTeam.id) {
                        newNews.add(0, "👋 ${np.name} اعتزل، وطلع مكانه ناشئ")
                    }
                    makePlayer(np.group, 55, 74, shirtNumber = np.shirtNumber, random = random).copy(
                        age = random.nextInt(17, 21),
                        contractYears = 3,
                    )
                } else {
                    np
                }
            }
            team.copy(
                players = players,
                points = 0,
                played = 0,
                wins = 0,
                draws = 0,
                losses = 0,
                goalsFor = 0,
                goalsAgainst = 0,
            )
        }

        // Phase 3: Age existing youth players & generate seasonal Youth Intake
        val agedYouth = state.youthSquad.mapNotNull { yp ->
            val nextAge = yp.player.age + 1
            if (nextAge >= 21) null
            else yp.copy(player = yp.player.copy(age = nextAge, fitness = 100, outMatches = 0))
        }
        val nextSeasonNum = state.season + 1
        val intakeCount = (6 + state.academyLevel).coerceAtMost(10)
        val used = (state.myTeam.players.map { it.name } + agedYouth.map { it.player.name }).toMutableSet()
        val freshIntake = generateYouthIntakeBatch(
            season = nextSeasonNum,
            academyLevel = state.academyLevel,
            count = intakeCount,
            leagueSlug = state.leagueSlug,
            usedNames = used,
            random = random,
        )
        val topGem = freshIntake.maxByOrNull { it.player.potential }
        val updatedYouthSquad = (freshIntake + agedYouth).take(22)
        newNews.add(0, "🌱 انضمت دفعة ناشئين جديدة (${freshIntake.size} لاعبين) للأكاديمية!")

        val seasonInbox = listOf(
            InboxMessage(
                id = UUID.randomUUID().toString(),
                sender = "مجلس الإدارة",
                title = "بداية الموسم $nextSeasonNum وتقييم الموسم الماضي",
                body = "أنهينا الموسم ${state.season} في المركز $myPos (${ranked.first().club} بطل المسابقة).\n" +
                    "جائزة نهاية الموسم: +$prize مليون.\n" +
                    "الهدف الجديد للموسم $nextSeasonNum محدد في الصفحة الرئيسية.",
                category = InboxCategory.BOARD,
                day = 1,
                season = nextSeasonNum,
                isRead = false,
                isUrgent = true,
                requiresAction = true,
                actions = listOf(
                    InboxAction("ack_board", "متقبل التحدي", isPrimary = true),
                    InboxAction("ask_patience", "نطلب دعم الجماهير"),
                ),
            ),
            InboxMessage(
                id = UUID.randomUUID().toString(),
                sender = "رئيس الأكاديمية",
                title = "دفعة ناشئين جديدة — موسم $nextSeasonNum",
                body = "انضم ${freshIntake.size} مواهب شابة جديدة لأكاديمية النادي (مستوى ${state.academyLevel}/5).\n" +
                    (if (topGem != null) "أبرز موهبة: ${topGem.player.name} (${topGem.player.posCode} • إمكانية ${topGem.player.potential} • تقييم ${topGem.scoutGrade})." else ""),
                category = InboxCategory.SQUAD,
                day = 1,
                season = nextSeasonNum,
                isRead = false,
                isUrgent = false,
            ),
        ) + state.inbox

        val nextClubMgmt = ClubManagementEngine.onSeasonTransition(state, myPos, random)
        return assignObjective(
            state.copy(
                teams = agedTeams,
                money = money,
                trust = trust,
                season = nextSeasonNum,
                round = 0,
                currentDay = 1,
                nextMatchDay = 4,
                history = listOf(entry) + state.history,
                news = newNews.take(15),
                inbox = seasonInbox.take(40),
                youthSquad = updatedYouthSquad,
                lastYouthIntakeSeason = nextSeasonNum,
                competitions = compTransition.nextCompetitions,
                clubMgmt = nextClubMgmt,
            )
        ).let { ClubManagementEngine.refreshObjectives(it) }
    }

    fun ensureInitialInbox(state: GameState): GameState {
        if (state.inbox.isNotEmpty()) return state
        val club = state.myTeam.club
        val welcome = listOf(
            InboxMessage(
                id = "welcome_board_${state.season}_${state.myTeam.id}",
                sender = "مجلس الإدارة",
                title = "أهلاً بيك في $club — خطة الموسم",
                body = "مجلس الإدارة بيرحب بيك مديراً فنياً لنادي $club في ${state.leagueName}.\n" +
                    "الهدف المطلوب منك هذا الموسم: إنهاء المسابقة ضمن أول ${state.seasonObjective}.\n" +
                    "هل توافق على تعهد واضح أمام الإدارة؟",
                category = InboxCategory.BOARD,
                day = state.currentDay,
                season = state.season,
                isRead = false,
                isUrgent = true,
                requiresAction = true,
                actions = listOf(
                    InboxAction("ack_board", "أوافق على الهدف", isPrimary = true),
                    InboxAction("ask_patience", "أطلب وقت للبناء"),
                ),
            ),
            InboxMessage(
                id = "welcome_staff_${state.season}_${state.myTeam.id}",
                sender = "مساعد المدرب",
                title = "تقرير الجاهزية والتكتيك الأولي",
                body = "الفريق جاهز للموسم ${state.season}. استخدم زرار \"استمرار\" للتقدم بالأيام نحو المباراة القادمة، " +
                    "وسيتوقف النظام تلقائياً عند أي قرار مهم أو يوم مباراة.",
                category = InboxCategory.SQUAD,
                day = state.currentDay,
                season = state.season,
                isRead = false,
            ),
        )
        return state.copy(inbox = welcome)
    }

    /**
     * Smart "Continue" button logic: advances one day toward the next match,
     * boosts tiny squad recovery, and stops early if an important inbox decision
     * or match day arrives.
     */
    fun advanceDay(state: GameState, random: Random = Random.Default): Pair<GameState, String> {
        // Block Continue if there is already an unresolved urgent decision
        if (state.pendingActionInboxCount > 0) {
            return state to "عندك رسالة مهمة في البريد محتاجة قرار الأول"
        }
        if (state.isSeasonFinished) {
            return state to "الموسم انتهى — ابدأ الموسم الجديد"
        }
        if (state.isMatchDay) {
            return state to "يوم المباراة!"
        }

        val nextDay = state.currentDay + 1
        // Gentle daily fitness recovery for squad
        val refreshedPlayers = state.myTeam.players.map { p ->
            if (p.outMatches == 0 && p.fitness < 100) p.copy(fitness = min(100, p.fitness + 4)) else p
        }
        val updatedTeams = state.teams.toMutableList().apply {
            this[state.myClubIndex] = state.myTeam.copy(players = refreshedPlayers)
        }
        val nextInbox = state.inbox.toMutableList()
        var stopReason = if (nextDay >= state.nextMatchDay) "يوم المباراة!" else "اليوم $nextDay"

        // Occasionally fire a realistic important event between matches
        if (nextDay < state.nextMatchDay && random.nextDouble() < 0.32) {
            val pickedPlayer = state.myTeam.players.getOrNull(random.nextInt(state.myTeam.players.size))
            if (pickedPlayer != null && random.nextBoolean()) {
                nextInbox.add(
                    0,
                    InboxMessage(
                        id = UUID.randomUUID().toString(),
                        sender = "غرفة الملابس",
                        title = "${shortName(pickedPlayer.name)} يطلب جلسة خاصة",
                        body = "اللاعب ${pickedPlayer.name} عبّر عن رغبته في حديث تحفيزي قبل الجولة القادمة لتحسين تركيزه ومستواه.",
                        category = InboxCategory.SQUAD,
                        day = nextDay,
                        season = state.season,
                        isRead = false,
                        isUrgent = true,
                        requiresAction = true,
                        targetPlayerName = pickedPlayer.name,
                        actions = listOf(
                            InboxAction("praise_player", "ادعمه وشجعه", isPrimary = true),
                            InboxAction("warn_player", "اطلب التزام أكثر"),
                        ),
                    )
                )
                stopReason = "قرار مهم في البريد: ${shortName(pickedPlayer.name)}"
            } else {
                nextInbox.add(
                    0,
                    InboxMessage(
                        id = UUID.randomUUID().toString(),
                        sender = "مدير الكرة",
                        title = "طلب معسكر تدريبي مصغّر",
                        body = "الطاقم الفني يقترح حصة تدريبية إضافية لرفع معنويات الفريق قبل المباراة (التكلفة: 1 مليون).",
                        category = InboxCategory.BOARD,
                        day = nextDay,
                        season = state.season,
                        isRead = false,
                        isUrgent = true,
                        requiresAction = true,
                        actions = listOf(
                            InboxAction("approve_camp", "موافق (-1 م)", isPrimary = true),
                            InboxAction("reject_camp", "اكتفِ بالتدريب العادي"),
                        ),
                    )
                )
                stopReason = "قرار مهم في البريد: معسكر تدريبي"
            }
        }

        // Gentle daily youth training progress
        val dailyYouth = state.youthSquad.map { yp ->
            val maxPot = max(yp.player.potential, yp.player.rating)
            if (yp.player.rating >= maxPot) yp
            else {
                val baseGain = 2 + state.academyLevel + if (focusMatchesGroup(state.youthFocus, yp.player.group)) 3 else 0
                val nextProg = yp.trainingProgress + baseGain
                if (nextProg >= 100 && yp.player.rating < maxPot) {
                    val upgraded = yp.player.rating + 1
                    yp.copy(
                        player = yp.player.copy(
                            rating = upgraded,
                            attributes = yp.player.attributes.mapValues { (_, v) -> (v + 1).coerceAtMost(99) },
                        ),
                        trainingProgress = nextProg - 100,
                    )
                } else {
                    yp.copy(trainingProgress = nextProg.coerceAtMost(99))
                }
            }
        }

        val updatedState = state.copy(
            teams = updatedTeams,
            currentDay = nextDay,
            inbox = nextInbox.take(40),
            youthSquad = dailyYouth,
        )
        return updatedState to stopReason
    }

    fun resolveInboxAction(state: GameState, messageId: String, actionId: String): Pair<GameState, String> {
        val msg = state.inbox.firstOrNull { it.id == messageId } ?: return state to ""
        if (msg.resolvedLabel.isNotEmpty()) return state to ""

        var trust = state.trust
        var morale = state.morale
        var money = state.money
        var teams = state.teams
        var label = "تم التنفيذ"
        var feedback = "تم تسجيل قرارك بنجاح"

        when (actionId) {
            "ack_board" -> {
                trust = min(100, trust + 4)
                label = "تم قبول الهدف (+4 ثقة)"
                feedback = "الإدارة سعيدة بالتزامك (+4 ثقة)"
            }
            "ask_patience" -> {
                trust = max(10, trust - 2)
                morale = min(100, morale + 5)
                label = "تم طلب دعم (+5 معنويات)"
                feedback = "اللاعبين ارتاحوا لتصريحاتك الهادئة (+5 معنويات)"
            }
            "approve_camp" -> {
                if (money >= 1) {
                    money -= 1
                    morale = min(100, morale + 8)
                    val boosted = state.myTeam.players.map {
                        if (it.outMatches == 0) it.copy(fitness = min(100, it.fitness + 6)) else it
                    }
                    teams = state.teams.toMutableList().apply {
                        this[state.myClubIndex] = state.myTeam.copy(players = boosted)
                    }
                    label = "تم تنظيم المعسكر (-1 م)"
                    feedback = "المعسكر رفع المعنويات واللياقة (+8 معنويات)"
                } else {
                    label = "رفض لنقص الميزانية"
                    feedback = "الميزانية لا تكفي حالياً (محتاج 1 مليون)"
                }
            }
            "reject_camp" -> {
                label = "تم رفض المعسكر"
                feedback = "وفرت الميزانية واستمر الفريق في التدريب العادي"
            }
            "praise_player" -> {
                morale = min(100, morale + 3)
                if (msg.targetPlayerName.isNotBlank()) {
                    val updatedPlayers = state.myTeam.players.map {
                        if (it.name == msg.targetPlayerName) it.copy(form = (it.form + 0.4f).coerceAtMost(9.5f)) else it
                    }
                    teams = state.teams.toMutableList().apply {
                        this[state.myClubIndex] = state.myTeam.copy(players = updatedPlayers)
                    }
                }
                label = "تم دعم اللاعب"
                feedback = "دعمت ${shortName(msg.targetPlayerName)} وارتفعت فورمته"
            }
            "warn_player" -> {
                if (msg.targetPlayerName.isNotBlank()) {
                    val updatedPlayers = state.myTeam.players.map {
                        if (it.name == msg.targetPlayerName) it.copy(form = (it.form - 0.1f).coerceAtLeast(4.5f)) else it
                    }
                    teams = state.teams.toMutableList().apply {
                        this[state.myClubIndex] = state.myTeam.copy(players = updatedPlayers)
                    }
                }
                label = "تم توجيه تنبيه"
                feedback = "وجّهت رسالة حازمة للاعب بالتركيز أكثر"
            }
        }

        val updatedInbox = state.inbox.map {
            if (it.id == messageId) it.copy(isRead = true, resolvedLabel = label) else it
        }
        return state.copy(
            teams = teams,
            trust = trust,
            morale = morale,
            money = money,
            inbox = updatedInbox,
        ) to feedback
    }

    // ---- Phase 2 FM: Live In-Match Substitutions, Live Mentality & Press Conference ----

    fun makeLiveSub(
        state: GameState,
        session: LiveMatchSession,
        outStarterIndex: Int,
        inBenchIndex: Int,
    ): Pair<GameState, LiveMatchSession> {
        if (session.subsUsed >= session.maxSubs) return state to session
        val players = state.myTeam.players
        if (outStarterIndex !in 0..10 || inBenchIndex !in 11 until players.size) {
            return state to session
        }
        val outPlayer = players[outStarterIndex]
        val inPlayer = players[inBenchIndex]
        if (inPlayer.outMatches > 0) return state to session

        val updatedState = swapPlayers(state, outStarterIndex, inBenchIndex)
        val freshBonus = ((inPlayer.fitness - outPlayer.fitness).coerceAtLeast(0)) * 0.0012 +
            ((inPlayer.rating - outPlayer.rating) * 0.005)
        val myMult = (1.0 + freshBonus).coerceIn(0.95, 1.10)
        val newXh = if (session.mySideIndex == 0) session.expectedHome * myMult else session.expectedHome
        val newXa = if (session.mySideIndex == 1) session.expectedAway * myMult else session.expectedAway

        val event = MatchEvent(
            minute = max(1, session.currentMinute),
            sideIndex = session.mySideIndex,
            playerName = inPlayer.name,
            kind = MatchEventKind.BUILD_UP,
            commentary = "🔄 تبديل: خروج ${shortName(outPlayer.name)} ودخول ${shortName(inPlayer.name)} (${inPlayer.posCode})",
        )
        val updatedSession = session.copy(
            expectedHome = newXh,
            expectedAway = newXa,
            subsUsed = session.subsUsed + 1,
            feed = listOf(event) + session.feed,
        )
        return updatedState to updatedSession
    }

    fun applyLiveMentality(
        state: GameState,
        session: LiveMatchSession,
        mentalityIndex: Int,
    ): Pair<GameState, LiveMatchSession> {
        val safeIdx = mentalityIndex.coerceIn(GameConstants.MENTALITIES.indices)
        val oldIdx = session.liveMentalityIndex.coerceIn(GameConstants.MENTALITIES.indices)
        if (safeIdx == oldIdx) return state to session

        val oldEff = GameConstants.MENTALITY_EFFECTS[oldIdx]
        val newEff = GameConstants.MENTALITY_EFFECTS[safeIdx]
        val attRatio = newEff.first / oldEff.first
        val defRatio = newEff.second / oldEff.second

        val newXh = if (session.mySideIndex == 0) session.expectedHome * attRatio else session.expectedHome * defRatio
        val newXa = if (session.mySideIndex == 1) session.expectedAway * attRatio else session.expectedAway * defRatio

        val newPoss = ((session.possessionHome) + (if (session.mySideIndex == 0) (safeIdx - oldIdx) * 3 else -(safeIdx - oldIdx) * 3))
            .coerceIn(28, 72)

        val updatedState = state.copy(tactics = state.tactics.copy(mentality = safeIdx))
        val event = MatchEvent(
            minute = max(1, session.currentMinute),
            sideIndex = session.mySideIndex,
            playerName = state.coachName,
            kind = MatchEventKind.BUILD_UP,
            commentary = "🧠 توجيه فني: تغيير العقلية إلى \"${GameConstants.MENTALITIES[safeIdx]}\"",
        )
        val updatedSession = session.copy(
            expectedHome = newXh,
            expectedAway = newXa,
            possessionHome = newPoss,
            liveMentalityIndex = safeIdx,
            feed = listOf(event) + session.feed,
        )
        return updatedState to updatedSession
    }

    private fun generatePressQuestions(
        won: Boolean,
        draw: Boolean,
        opponentName: String,
        motmName: String,
        myScored: Int,
        myAgainst: Int,
    ): List<PressQuestion> {
        val q1 = when {
            won -> PressQuestion(
                id = "pq_res",
                journalist = "محرر الكرة المصرية",
                question = "مبروك الفوز $myScored-$myAgainst أمام $opponentName! هل ده أداء البطل؟",
                answers = listOf(
                    PressAnswer("humble", "اللاعيبة يستاهلوا كل التقدير", "تصريح متوازن رفع الروح داخل غرفة الملابس (+3 معنويات)", moraleDelta = 3, trustDelta = 1),
                    PressAnswer("confident", "إحنا قادمون لحصد البطولة!", "الجماهير اشتعلت والإدارة تترقب (+4 معنويات، +2 ثقة)", moraleDelta = 4, trustDelta = 2),
                    PressAnswer("strict", "لسه عندنا أخطاء لازم تتصلح", "الإدارة أحبّت انضباطك (+3 ثقة، -1 معنويات)", moraleDelta = -1, trustDelta = 3),
                ),
            )
            draw -> PressQuestion(
                id = "pq_res",
                journalist = "مراسل الملعب",
                question = "تعادل $myScored-$myAgainst أمام $opponentName — هل شايفها نقطة عادلة؟",
                answers = listOf(
                    PressAnswer("calm", "مباراة صعبة والنقطة مهمة", "رد هادئ خفف الضغط (+2 معنويات)", moraleDelta = 2, trustDelta = 0),
                    PressAnswer("ambitious", "كنا نستحق الفوز وضيعنا فرص", "حماس واضح للتعويض الجولة القادمة (+1 معنويات، +1 ثقة)", moraleDelta = 1, trustDelta = 1),
                    PressAnswer("honest", "أداءنا ما كانش على المستوى", "صراحة قاسية لكنها حفّزت الإدارة (+2 ثقة، -2 معنويات)", moraleDelta = -2, trustDelta = 2),
                ),
            )
            else -> PressQuestion(
                id = "pq_res",
                journalist = "رئيس القسم الرياضي",
                question = "خسارة صعبة $myScored-$myAgainst من $opponentName — هتتعامل معاها إزاي؟",
                answers = listOf(
                    PressAnswer("shield", "أتحمّل المسؤولية كاملة عن النتيجة", "اللاعيبة احترموا دفاعك عنهم (+3 معنويات، -1 ثقة)", moraleDelta = 3, trustDelta = -1),
                    PressAnswer("focus", "هنصلح الأخطاء فوراً في التدريب", "الإدارة تقدّر الهدوء والعمل (+2 ثقة)", moraleDelta = 0, trustDelta = 2),
                    PressAnswer("fire", "بعض اللاعيبة ما أدّوش المطلوب", "غرفة الملابس توترت قليلاً (-3 معنويات، +1 ثقة)", moraleDelta = -3, trustDelta = 1),
                ),
            )
        }
        val q2 = PressQuestion(
            id = "pq_star",
            journalist = "محلل التكتيك",
            question = "إيه رأيك في أداء $motmName والتغييرات التكتيكية النهارده؟",
            answers = listOf(
                PressAnswer("praise_star", "كان نجم اللقاء ويستحق الإشادة", "إشادة رفعت ثقة نجوم الفريق (+2 معنويات)", moraleDelta = 2, trustDelta = 0),
                PressAnswer("team_effort", "السر دايماً في اللعب الجماعي", "توازن ممتاز بين النجوم والبدلاء (+1 معنويات، +1 ثقة)", moraleDelta = 1, trustDelta = 1),
                PressAnswer("tactical", "الخطة والالتزام هم سبب الفارق", "إدارة النادي راضية عن رؤيتك (+2 ثقة)", moraleDelta = 0, trustDelta = 2),
            ),
        )
        return listOf(q1, q2)
    }

    fun answerPressQuestion(
        state: GameState,
        session: LiveMatchSession,
        questionId: String,
        answerId: String,
    ): Pair<GameState, LiveMatchSession> {
        val question = session.pressQuestions.firstOrNull { it.id == questionId } ?: return state to session
        if (question.chosenAnswerId.isNotEmpty()) return state to session
        val answer = question.answers.firstOrNull { it.id == answerId } ?: return state to session

        val updatedQuestions = session.pressQuestions.map {
            if (it.id == questionId) it.copy(chosenAnswerId = answerId) else it
        }
        val headline = "🎙️ تصريح المدرب: \"${answer.label}\""
        val updatedState = state.copy(
            morale = (state.morale + answer.moraleDelta).coerceIn(0, 100),
            trust = (state.trust + answer.trustDelta).coerceIn(0, 100),
            news = (listOf(headline) + state.news).take(15),
        )
        val updatedSession = session.copy(pressQuestions = updatedQuestions)
        return updatedState to updatedSession
    }

    // ---- Phase 3 FM: Youth Academy, Intake, Promote, Loan & Development ----

    fun academyUpgradeCost(currentLevel: Int): Int = when (currentLevel) {
        1 -> 6
        2 -> 10
        3 -> 16
        4 -> 24
        else -> 0
    }

    private fun focusMatchesGroup(focus: YouthFocus, group: String): Boolean = when (focus) {
        YouthFocus.BALANCED -> false
        YouthFocus.ATTACK -> group == "هجوم"
        YouthFocus.MIDFIELD -> group == "وسط"
        YouthFocus.DEFENSE -> group == "دفاع" || group == "حارس"
        YouthFocus.PHYSICAL -> true
    }

    private fun scoutGradeFor(potential: Int, rating: Int): String = when {
        potential >= 86 -> "A+"
        potential >= 81 -> "A"
        potential >= 76 -> "B+"
        potential >= 71 || rating >= 62 -> "B"
        else -> "C"
    }

    private fun generateYouthProspect(
        group: String,
        forcedPosCode: String,
        season: Int,
        academyLevel: Int,
        leagueSlug: String,
        usedNames: MutableSet<String>,
        random: Random = Random.Default,
    ): YouthPlayer {
        val baseLow = 52 + (academyLevel - 1) * 2
        val baseHigh = 64 + (academyLevel - 1) * 3
        val age = random.nextInt(15, 19)
        val raw = makePlayer(
            group = group,
            low = baseLow,
            high = baseHigh,
            shirtNumber = 0,
            random = random,
            leagueSlug = leagueSlug,
            usedNames = usedNames,
            forcedPosCode = forcedPosCode,
        )
        usedNames.add(raw.name)
        val potFloor = (raw.rating + 11 + academyLevel * 2).coerceAtMost(90)
        val potCeil = (raw.rating + 21 + academyLevel * 3).coerceAtMost(95)
        val isWonderkid = random.nextDouble() < (0.14 + academyLevel * 0.05)
        val potential = if (isWonderkid) random.nextInt(max(85, potFloor), 95) else random.nextInt(potFloor, max(potFloor + 1, potCeil))
        val valueM = (((raw.rating - 40).coerceAtLeast(1).toDouble().pow(1.6) / 14.0) * if (isWonderkid) 1.9 else 1.1)
            .let { (it * 10.0).roundToInt() / 10.0 }
            .coerceIn(0.3, 18.0)
        val prospect = raw.copy(
            age = age,
            contractYears = 3,
            fitness = 100,
            outMatches = 0,
            potential = potential,
            marketValueMillions = valueM,
            minutesPlayed = 0,
            trainingXp = 0,
            attributes = WorldCatalog.generateAttributes(raw.posCode, raw.rating, "${raw.name}-${raw.id}"),
        )
        return YouthPlayer(
            player = prospect,
            trainingProgress = random.nextInt(12, 52),
            youthMatchesPlayed = random.nextInt(0, 6),
            scoutGrade = scoutGradeFor(potential, prospect.rating),
            intakeSeason = season,
        )
    }

    private fun generateYouthIntakeBatch(
        season: Int,
        academyLevel: Int,
        count: Int,
        leagueSlug: String = "egy.1",
        usedNames: MutableSet<String> = mutableSetOf(),
        random: Random = Random.Default,
    ): List<YouthPlayer> {
        val slots = listOf(
            "حارس" to "GK",
            "دفاع" to "CB",
            "دفاع" to "RB",
            "دفاع" to "LB",
            "وسط" to "DM",
            "وسط" to "CM",
            "وسط" to "AM",
            "هجوم" to "RW",
            "هجوم" to "LW",
            "هجوم" to "ST",
            "حارس" to "GK",
            "دفاع" to "CB",
        )
        return (0 until count).map { idx ->
            val (group, posCode) = if (idx < slots.size) slots[idx] else slots.random(random)
            generateYouthProspect(group, posCode, season, academyLevel, leagueSlug, usedNames, random)
        }.sortedByDescending { it.player.potential }
    }

    fun ensureInitialAcademy(state: GameState, random: Random = Random.Default): GameState {
        if (state.youthSquad.isNotEmpty() || state.loanedOut.isNotEmpty() || state.lastYouthIntakeSeason > 0) {
            return repairAcademyIfNeeded(state, random)
        }
        val used = state.myTeam.players.map { it.name }.toMutableSet()
        val initialBatch = generateYouthIntakeBatch(
            season = state.season,
            academyLevel = state.academyLevel,
            count = 12,
            leagueSlug = state.leagueSlug,
            usedNames = used,
            random = random,
        )
        return state.copy(
            youthSquad = initialBatch,
            lastYouthIntakeSeason = state.season,
        )
    }

    /** Repairs legacy youth players that had duplicate names, wrong region, or missing attributes/values. */
    private fun repairAcademyIfNeeded(state: GameState, random: Random = Random.Default): GameState {
        val seen = state.myTeam.players.map { it.name }.toMutableSet()
        var changed = false
        val expectedRegion = RealisticNames.regionForLeague(state.leagueSlug)
        val repaired = state.youthSquad.map { yp ->
            val p = yp.player
            val isDuplicate = p.name in seen
            val needsRegionFix = expectedRegion != RealisticNames.Region.ARAB && p.nationality == "مصر"
            val needsAttrs = p.attributes.isEmpty() || p.marketValueMillions <= 0.0
            if (!isDuplicate && !needsRegionFix && !needsAttrs) {
                seen.add(p.name)
                return@map yp
            }
            changed = true
            val (newName, newNation) = if (isDuplicate || needsRegionFix) {
                RealisticNames.generateNameAndNation(state.leagueSlug, seen, random)
            } else {
                p.name to p.nationality
            }
            seen.add(newName)
            val newVal = if (p.marketValueMillions > 0.0) p.marketValueMillions else {
                (((p.rating - 40).coerceAtLeast(1).toDouble().pow(1.6) / 14.0))
                    .let { (it * 10.0).roundToInt() / 10.0 }
                    .coerceIn(0.3, 15.0)
            }
            yp.copy(
                player = p.copy(
                    name = newName,
                    nationality = newNation,
                    marketValueMillions = newVal,
                    attributes = p.attributes.ifEmpty { WorldCatalog.generateAttributes(p.posCode, p.rating, "$newName-${p.id}") },
                )
            )
        }
        return if (changed) state.copy(youthSquad = repaired) else state
    }

    fun upgradeAcademy(state: GameState): Pair<GameState, String> {
        if (state.academyLevel >= 5) return state to "الأكاديمية وصلت لأعلى مستوى (5/5)"
        val cost = academyUpgradeCost(state.academyLevel)
        if (state.money < cost) return state to "الميزانية مش كفاية (محتاج $cost مليون)"
        val newLevel = state.academyLevel + 1
        val headline = "🏫 تم تطوير أكاديمية الناشئين للمستوى $newLevel/5!"
        val updated = state.copy(
            money = state.money - cost,
            academyLevel = newLevel,
            trust = min(100, state.trust + 4),
            news = (listOf(headline) + state.news).take(15),
        )
        return updated to "الأكاديمية اطورت للمستوى $newLevel/5 (-$cost م)"
    }

    fun setYouthFocus(state: GameState, focus: YouthFocus): GameState {
        return state.copy(youthFocus = focus)
    }

    private fun nextFreeShirtNumber(players: List<Player>): Int {
        val used = players.map { it.shirtNumber }.toSet()
        for (num in 20..99) if (num !in used) return num
        for (num in 1..99) if (num !in used) return num
        return players.size + 1
    }

    fun promoteYouthPlayer(state: GameState, youthPlayerId: String): Pair<GameState, String> {
        val yp = state.youthSquad.firstOrNull { it.player.id == youthPlayerId } ?: return state to "اللاعب غير موجود"
        if (state.myTeam.players.size >= 40) return state to "قايمة الفريق الأول ممتلئة (40 لاعب)"
        val shirt = nextFreeShirtNumber(state.myTeam.players)
        val promoted = yp.player.copy(
            shirtNumber = shirt,
            contractYears = 3,
            fitness = 100,
            outMatches = 0,
            satOutCount = 0,
        )
        val updatedTeams = state.teams.toMutableList().apply {
            this[state.myClubIndex] = state.myTeam.copy(players = state.myTeam.players + promoted)
        }
        val headline = "🌟 تم تصعيد الناشئ ${promoted.name} (${promoted.posCode} • ${promoted.rating}) للفريق الأول"
        val updated = state.copy(
            teams = updatedTeams,
            youthSquad = state.youthSquad.filterNot { it.player.id == youthPlayerId },
            morale = min(100, state.morale + 2),
            news = (listOf(headline) + state.news).take(15),
        )
        return updated to "تم تصعيد ${shortName(promoted.name)} للفريق الأول (#$shirt)"
    }

    fun releaseYouthPlayer(state: GameState, youthPlayerId: String): Pair<GameState, String> {
        val yp = state.youthSquad.firstOrNull { it.player.id == youthPlayerId } ?: return state to "اللاعب غير موجود"
        val updated = state.copy(
            youthSquad = state.youthSquad.filterNot { it.player.id == youthPlayerId },
        )
        return updated to "تم تسريح ${shortName(yp.player.name)} من الأكاديمية"
    }

    private fun pickLoanPartnerClub(state: GameState, random: Random = Random.Default): String {
        val others = state.teams.filter { it.id != state.myTeam.id }.map { it.club }
        val fallback = listOf("نادي الساحل", "شباب التحدي", "نادي المستقبل", "اتحاد الجنوب", "نادي النخبة")
        return if (others.isNotEmpty()) others.random(random) else fallback.random(random)
    }

    fun loanOutYouthPlayer(
        state: GameState,
        youthPlayerId: String,
        matchesLength: Int = 6,
        random: Random = Random.Default,
    ): Pair<GameState, String> {
        val yp = state.youthSquad.firstOrNull { it.player.id == youthPlayerId } ?: return state to "اللاعب غير موجود"
        val destClub = pickLoanPartnerClub(state, random)
        val fee = if (yp.player.potential >= 82) 2 else 1
        val loan = LoanedPlayer(
            player = yp.player,
            destinationClub = destClub,
            matchesRemaining = matchesLength,
            totalMatches = matchesLength,
            feeReceived = fee,
            fromYouth = true,
            startingRating = yp.player.rating,
        )
        val headline = "🔁 إعارة الناشئ ${shortName(yp.player.name)} إلى $destClub ($matchesLength ماتشات • +$fee م)"
        val updated = state.copy(
            youthSquad = state.youthSquad.filterNot { it.player.id == youthPlayerId },
            loanedOut = listOf(loan) + state.loanedOut,
            money = state.money + fee,
            news = (listOf(headline) + state.news).take(15),
        )
        return updated to "تمت إعارة ${shortName(yp.player.name)} لـ $destClub (+$fee م)"
    }

    fun loanOutSeniorPlayer(
        state: GameState,
        playerIndex: Int,
        matchesLength: Int = 8,
        random: Random = Random.Default,
    ): Pair<GameState, String> {
        val players = state.myTeam.players
        if (playerIndex !in players.indices) return state to "اللاعب غير موجود"
        if (players.size <= 15) return state to "لا يمكن الإعارة — الفريق محتاج 15 لاعب على الأقل"
        val p = players[playerIndex]
        if (p.age > 24) return state to "الإعارة متاحة للاعبين الشباب (24 سنة فأقل)"
        val destClub = pickLoanPartnerClub(state, random)
        val fee = max(1, (playerPrice(p) * 0.15).roundToInt().coerceAtMost(4))
        val loan = LoanedPlayer(
            player = p,
            destinationClub = destClub,
            matchesRemaining = matchesLength,
            totalMatches = matchesLength,
            feeReceived = fee,
            fromYouth = false,
            startingRating = p.rating,
        )
        val updatedPlayers = players.toMutableList().apply { removeAt(playerIndex) }
        val updatedTeams = state.teams.toMutableList().apply {
            this[state.myClubIndex] = state.myTeam.copy(players = updatedPlayers)
        }
        val headline = "🔁 إعارة ${shortName(p.name)} إلى $destClub لمدة $matchesLength ماتشات (+$fee م)"
        val updated = state.copy(
            teams = updatedTeams,
            loanedOut = listOf(loan) + state.loanedOut,
            money = state.money + fee,
            news = (listOf(headline) + state.news).take(15),
        )
        return updated to "تمت إعارة ${shortName(p.name)} لـ $destClub (+$fee م)"
    }

    fun recallLoanedPlayer(state: GameState, playerId: String): Pair<GameState, String> {
        val loan = state.loanedOut.firstOrNull { it.player.id == playerId } ?: return state to "اللاعب غير موجود"
        val rest = state.loanedOut.filterNot { it.player.id == playerId }
        return if (loan.fromYouth) {
            val yp = YouthPlayer(
                player = loan.player,
                trainingProgress = 0,
                youthMatchesPlayed = 0,
                scoutGrade = scoutGradeFor(loan.player.potential, loan.player.rating),
                intakeSeason = state.season,
            )
            state.copy(
                loanedOut = rest,
                youthSquad = listOf(yp) + state.youthSquad,
            ) to "رجع ${shortName(loan.player.name)} للأكاديمية من الإعارة"
        } else {
            val updatedTeams = state.teams.toMutableList().apply {
                this[state.myClubIndex] = state.myTeam.copy(players = state.myTeam.players + loan.player)
            }
            state.copy(
                teams = updatedTeams,
                loanedOut = rest,
            ) to "رجع ${shortName(loan.player.name)} للفريق الأول من الإعارة"
        }
    }

    private data class YouthTickResult(
        val squad: List<YouthPlayer>,
        val news: List<String>,
        val inbox: List<InboxMessage>,
    )

    private fun progressYouthSquadOnMatchday(state: GameState, random: Random): YouthTickResult {
        val newsOut = mutableListOf<String>()
        val inboxOut = mutableListOf<InboxMessage>()
        val updated = state.youthSquad.map { yp ->
            val maxPot = max(yp.player.potential, yp.player.rating)
            val playedMinutes = if (random.nextDouble() < 0.78) random.nextInt(45, 91) else 20
            val matchXp = (playedMinutes / 7) + state.academyLevel * 3 + if (focusMatchesGroup(state.youthFocus, yp.player.group)) 8 else 0
            val newMinutes = yp.player.minutesPlayed + playedMinutes
            val newYouthMatches = yp.youthMatchesPlayed + if (playedMinutes >= 45) 1 else 0
            var newProg = yp.trainingProgress + matchXp
            var newRating = yp.player.rating
            var newAttrs = yp.player.attributes
            if (newProg >= 100 && newRating < maxPot) {
                newRating += 1
                newProg -= 100
                newAttrs = newAttrs.mapValues { (_, v) -> (v + 1).coerceAtMost(99) }
                if (newRating >= 65 || yp.scoutGrade == "A+") {
                    newsOut.add("📈 ناشئ يتألق: ${shortName(yp.player.name)} ارتفع لقوة $newRating")
                }
                if (newRating >= 68 && yp.player.rating < 68) {
                    inboxOut.add(
                        InboxMessage(
                            id = UUID.randomUUID().toString(),
                            sender = "رئيس الأكاديمية",
                            title = "${shortName(yp.player.name)} جاهز للفريق الأول!",
                            body = "الموهبة ${yp.player.name} (${yp.player.posCode}) وصل لقوة $newRating مع إمكانية ${yp.player.potential}. فكّر في تصعيده للفريق الأول!",
                            category = InboxCategory.SQUAD,
                            day = state.currentDay + 1,
                            season = state.season,
                            isRead = false,
                        )
                    )
                }
            }
            yp.copy(
                player = yp.player.copy(
                    rating = newRating,
                    minutesPlayed = newMinutes,
                    attributes = newAttrs,
                ),
                trainingProgress = newProg.coerceAtMost(99),
                youthMatchesPlayed = newYouthMatches,
                scoutGrade = scoutGradeFor(yp.player.potential, newRating),
            )
        }
        return YouthTickResult(updated, newsOut, inboxOut)
    }

    private data class LoanTickResult(
        val active: List<LoanedPlayer>,
        val returnedYouth: List<YouthPlayer>,
        val returnedSenior: List<Player>,
        val news: List<String>,
        val inbox: List<InboxMessage>,
    )

    private fun progressLoansOnMatchday(state: GameState, random: Random): LoanTickResult {
        val active = mutableListOf<LoanedPlayer>()
        val retYouth = mutableListOf<YouthPlayer>()
        val retSenior = mutableListOf<Player>()
        val newsOut = mutableListOf<String>()
        val inboxOut = mutableListOf<InboxMessage>()

        for (loan in state.loanedOut) {
            val maxPot = max(loan.player.potential, loan.player.rating)
            val newMin = loan.player.minutesPlayed + random.nextInt(65, 91)
            val xpGain = 32 + state.academyLevel * 3
            var newXp = loan.player.trainingXp + xpGain
            var newRating = loan.player.rating
            var newAttrs = loan.player.attributes
            if (newXp >= 100 && newRating < maxPot) {
                newRating += 1
                newXp -= 100
                newAttrs = newAttrs.mapValues { (_, v) -> (v + 1).coerceAtMost(99) }
            }
            val updatedPlayer = loan.player.copy(
                rating = newRating,
                minutesPlayed = newMin,
                trainingXp = newXp.coerceAtMost(99),
                attributes = newAttrs,
            )
            val rem = loan.matchesRemaining - 1
            if (rem <= 0) {
                val gain = newRating - loan.startingRating
                val gainTxt = if (gain > 0) "تطور +$gain في القوة" else "اكتسب خبرة مباريات"
                newsOut.add("🔙 عودة ${shortName(updatedPlayer.name)} من الإعارة ($gainTxt)")
                inboxOut.add(
                    InboxMessage(
                        id = UUID.randomUUID().toString(),
                        sender = "مدير الإعارات",
                        title = "عودة ${shortName(updatedPlayer.name)} من ${loan.destinationClub}",
                        body = "أنهى ${updatedPlayer.name} فترة إعارته بنجاح ($gainTxt — قوته الآن $newRating).",
                        category = InboxCategory.SQUAD,
                        day = state.currentDay + 1,
                        season = state.season,
                        isRead = false,
                    )
                )
                if (loan.fromYouth) {
                    retYouth.add(
                        YouthPlayer(
                            player = updatedPlayer,
                            trainingProgress = newXp.coerceAtMost(99),
                            youthMatchesPlayed = loan.totalMatches,
                            scoutGrade = scoutGradeFor(updatedPlayer.potential, newRating),
                            intakeSeason = state.season,
                        )
                    )
                } else {
                    retSenior.add(updatedPlayer)
                }
            } else {
                active.add(loan.copy(player = updatedPlayer, matchesRemaining = rem))
            }
        }
        return LoanTickResult(active, retYouth, retSenior, newsOut, inboxOut)
    }

    // ---- Phase 4 FM: Transfers, Scouts, Negotiations & Sale Offers ----

    fun scoutUpgradeCost(currentLevel: Int): Int = when (currentLevel) {
        1 -> 5
        2 -> 9
        3 -> 15
        4 -> 22
        else -> 0
    }

    fun upgradeScouts(state: GameState): Pair<GameState, String> {
        if (state.scoutLevel >= 5) return state to "قسم الكشافة وصل لأعلى مستوى (5/5)"
        val cost = scoutUpgradeCost(state.scoutLevel)
        if (state.money < cost) return state to "الميزانية مش كفاية (محتاج $cost مليون)"
        val next = state.scoutLevel + 1
        return state.copy(
            money = state.money - cost,
            scoutLevel = next,
            news = (listOf("🔭 تم تطوير شبكة الكشافة للمستوى $next/5!") + state.news).take(15),
        ) to "تم تطوير الكشافة للمستوى $next/5 (-$cost م)"
    }

    fun estimatedWage(player: Player): Float {
        val base = playerPrice(player) * 0.035f
        return ((base.coerceIn(0.1f, 3.5f)) * 10f).roundToInt() / 10f
    }

    fun buildTransferMarket(
        state: GameState,
        searchQuery: String = "",
        groupFilter: String = "الكل",
        onlyShortlist: Boolean = false,
    ): List<MarketListing> {
        val myId = state.myTeam.id
        val q = searchQuery.trim().lowercase()
        val out = mutableListOf<MarketListing>()
        for (team in state.teams) {
            if (team.id == myId) continue
            for (p in team.players) {
                if (onlyShortlist && p.id !in state.shortlistIds) continue
                if (groupFilter != "الكل" && p.group != groupFilter) continue
                if (q.isNotEmpty()) {
                    val match = p.name.lowercase().contains(q) ||
                        p.posCode.lowercase().contains(q) ||
                        team.club.lowercase().contains(q) ||
                        p.nationality.lowercase().contains(q)
                    if (!match) continue
                }
                val isScouted = p.id in state.scoutedPlayerIds || state.scoutLevel >= 5
                val asking = max(1, (playerPrice(p) * (1.0 + (p.contractYears - 2) * 0.08)).roundToInt())
                val report = if (isScouted) {
                    "إمكانية مؤكدة ${p.potential} • السمة: ${p.trait.ifBlank { "متوازن" }} • السعر العادل ~${(asking * 0.92).roundToInt()}م"
                } else {
                    val low = (p.rating - 1).coerceAtLeast(50)
                    val high = (p.potential + 3).coerceAtMost(95)
                    "غير مُستكشف بالكامل — الإمكانية المتوقعة ($low-$high). أرسل كشاف لتأكيد التقرير."
                }
                out.add(
                    MarketListing(
                        player = p,
                        sellerClubId = team.id,
                        sellerClubName = team.club,
                        sellerLogoUrl = team.logoUrl,
                        askingPrice = asking,
                        estimatedWage = estimatedWage(p),
                        isScouted = isScouted,
                        scoutReport = report,
                    )
                )
            }
        }
        return out.sortedByDescending { it.player.rating }
    }

    fun scoutPlayer(state: GameState, playerId: String): Pair<GameState, String> {
        if (playerId in state.scoutedPlayerIds) return state to "اللاعب مستكشف بالفعل"
        val cost = if (state.scoutLevel >= 4) 0 else 1
        if (state.money < cost) return state to "الميزانية مش كفاية لإرسال كشاف (محتاج 1م)"
        return state.copy(
            money = state.money - cost,
            scoutedPlayerIds = state.scoutedPlayerIds + playerId,
        ) to if (cost == 0) "تم استكشاف اللاعب مجاناً!" else "تم إرسال كشاف وإعداد التقرير (-1م)"
    }

    fun toggleShortlist(state: GameState, playerId: String): Pair<GameState, String> {
        val next = state.shortlistIds.toMutableSet()
        val added = if (playerId in next) {
            next.remove(playerId)
            false
        } else {
            next.add(playerId)
            true
        }
        return state.copy(shortlistIds = next) to (if (added) "أُضيف للقائمة المختصرة ⭐" else "أُزيل من القائمة المختصرة")
    }

    fun negotiateTransfer(
        state: GameState,
        sellerClubId: Int,
        playerId: String,
        offerFee: Int,
        offerWage: Float,
        offerYears: Int,
    ): Pair<GameState, NegotiationResult> {
        if (!state.isTransferWindowOpen) {
            return state to NegotiationResult(
                success = false,
                title = "فترة القيد مغلقة",
                clubFeedback = "لا يمكن إتمام صفقات الآن. انتظر فترة القيد القادمة.",
                playerFeedback = "يمكنك إضافة اللاعب للقائمة المختصرة وإرسال كشاف حالياً.",
            )
        }
        if (state.myTeam.players.size >= 30) {
            return state to NegotiationResult(
                success = false,
                title = "القائمة ممتلئة",
                clubFeedback = "لديك 30 لاعباً بالفعل في الفريق الأول.",
                playerFeedback = "بع أو أعِر لاعباً أولاً لإتاحة مكان في القائمة.",
            )
        }
        if (offerFee > state.money) {
            return state to NegotiationResult(
                success = false,
                title = "الميزانية غير كافية",
                clubFeedback = "العرض المقدم ($offerFee م) يتجاوز ميزانيتك الحالية (${state.money} م).",
                playerFeedback = "قلّل العرض أو بع لاعباً لتوفير السيولة.",
            )
        }
        val seller = state.teams.firstOrNull { it.id == sellerClubId }
            ?: return state to NegotiationResult(false, "خطأ", "النادي غير موجود", "")
        val player = seller.players.firstOrNull { it.id == playerId }
            ?: return state to NegotiationResult(false, "خطأ", "اللاعب غير متاح", "")
        if (seller.players.size <= 12) {
            return state to NegotiationResult(
                success = false,
                title = "النادي يرفض البيع",
                clubFeedback = "${seller.club} يرفض التفريط في اللاعب بسبب نقص العدد لديهم.",
                playerFeedback = "اللاعب مستمر مع ناديه حالياً.",
            )
        }

        val asking = max(1, (playerPrice(player) * (1.0 + (player.contractYears - 2) * 0.08)).roundToInt())
        val feeRatio = offerFee.toDouble() / asking.toDouble()
        val clubThreshold = (0.92 - state.scoutLevel * 0.025).coerceAtLeast(0.80)
        val clubAccepted = feeRatio >= clubThreshold

        val demandWage = estimatedWage(player)
        val wageOk = offerWage >= demandWage * 0.90f
        val yearsBonus = if (offerYears in 3..4) 0.1f else 0f
        val playerAccepted = offerWage >= (demandWage * (0.92f - yearsBonus)) && offerYears >= 1

        if (!clubAccepted) {
            val minExpected = (asking * clubThreshold).roundToInt().coerceAtLeast(1)
            return state to NegotiationResult(
                success = false,
                title = "رفض من نادي ${seller.club}",
                clubFeedback = "عرضك ($offerFee م) أقل من تقييم النادي. يطلبون ما لا يقل عن $minExpected مليون.",
                playerFeedback = "لم نصل لمرحلة توقيع اللاعب بعد.",
            )
        }
        if (!playerAccepted) {
            return state to NegotiationResult(
                success = false,
                title = "اللاعب رفض الشروط الشخصية",
                clubFeedback = "${seller.club} وافق على عرض الـ $offerFee مليون.",
                playerFeedback = "وكيل ${shortName(player.name)} يطلب مرتباً لا يقل عن ${String.format("%.1f", demandWage)}م ومدة عقد مناسبة.",
            )
        }

        // Complete the transfer!
        val signedPlayer = player.copy(
            shirtNumber = nextFreeShirtNumber(state.myTeam.players),
            contractYears = offerYears.coerceIn(1, 5),
            fitness = 100,
            outMatches = 0,
            satOutCount = 0,
        )
        val updatedTeams = state.teams.map { t ->
            when (t.id) {
                seller.id -> t.copy(players = t.players.filterNot { it.id == player.id })
                state.myTeam.id -> t.copy(players = t.players + signedPlayer)
                else -> t
            }
        }
        val rec = TransferRecord(
            playerName = player.name,
            fromClub = seller.club,
            toClub = state.myTeam.club,
            fee = offerFee,
            wage = offerWage,
            years = offerYears,
            isIncoming = true,
            season = state.season,
            round = state.round + 1,
        )
        val headline = "✍️ صفقة رسمية: ${player.name} ينضم من ${seller.club} مقابل $offerFee م!"
        val nextInbox = listOf(
            InboxMessage(
                id = UUID.randomUUID().toString(),
                sender = "المدير الرياضي",
                title = "تم التعاقد مع ${shortName(player.name)}",
                body = "وقّع ${player.name} (${player.posCode} • قوة ${player.rating}) عقداً لمدة $offerYears سنين بمرتب ${String.format("%.1f", offerWage)}م مقابل صفقة بقيمة $offerFee مليون.",
                category = InboxCategory.SQUAD,
                day = state.currentDay,
                season = state.season,
                isRead = false,
            )
        ) + state.inbox

        val updated = state.copy(
            teams = updatedTeams,
            money = state.money - offerFee,
            morale = min(100, state.morale + 3),
            news = (listOf(headline) + state.news).take(15),
            inbox = nextInbox.take(40),
            transferHistory = (listOf(rec) + state.transferHistory).take(40),
            shortlistIds = state.shortlistIds - player.id,
        )
        return updated to NegotiationResult(
            success = true,
            title = "تمت الصفقة بنجاح! 🎉",
            clubFeedback = "وافق ${seller.club} على انتقال اللاعب مقابل $offerFee مليون.",
            playerFeedback = "وقّع ${shortName(player.name)} عقداً لمدة $offerYears سنين (#${signedPlayer.shirtNumber}).",
        )
    }

    fun generateIncomingOffer(
        state: GameState,
        existing: List<IncomingOffer> = state.incomingOffers,
        random: Random = Random.Default,
    ): IncomingOffer? {
        if (state.myTeam.players.size <= 15) return null
        val alreadyBidIds = existing.map { it.playerId }.toSet()
        val candidates = state.myTeam.players.filter { it.id !in alreadyBidIds && it.name != state.captainName }
        if (candidates.isEmpty()) return null
        val target = candidates.random(random)
        val others = state.teams.filter { it.id != state.myTeam.id }
        val buyerName = if (others.isNotEmpty()) others.random(random).club else "نادي خليجي"
        val basePrice = playerPrice(target)
        val offered = max(1, (basePrice * (0.88 + random.nextDouble() * 0.28)).roundToInt())
        return IncomingOffer(
            id = UUID.randomUUID().toString(),
            playerId = target.id,
            playerName = target.name,
            posCode = target.posCode,
            rating = target.rating,
            buyerClubName = buyerName,
            offeredFee = offered,
            expiresRound = state.round + 3,
        )
    }

    fun ensureSampleOfferIfWindowOpen(state: GameState): GameState {
        if (!state.isTransferWindowOpen || state.incomingOffers.isNotEmpty()) return state
        val offer = generateIncomingOffer(state) ?: return state
        return state.copy(incomingOffers = listOf(offer))
    }

    fun acceptIncomingOffer(state: GameState, offerId: String): Pair<GameState, String> {
        val offer = state.incomingOffers.firstOrNull { it.id == offerId } ?: return state to "العرض غير موجود"
        if (state.myTeam.players.size <= 14) {
            return state to "لا يمكن البيع — الفريق محتاج 14 لاعب على الأقل"
        }
        val player = state.myTeam.players.firstOrNull { it.id == offer.playerId }
            ?: return state.copy(incomingOffers = state.incomingOffers.filterNot { it.id == offerId }) to "اللاعب لم يعد في الفريق"
        val updatedTeams = state.teams.map { t ->
            if (t.id == state.myTeam.id) t.copy(players = t.players.filterNot { it.id == player.id }) else t
        }
        val rec = TransferRecord(
            playerName = player.name,
            fromClub = state.myTeam.club,
            toClub = offer.buyerClubName,
            fee = offer.offeredFee,
            wage = estimatedWage(player),
            years = 3,
            isIncoming = false,
            season = state.season,
            round = state.round + 1,
        )
        val headline = "💰 بيع رسمي: ${shortName(player.name)} إلى ${offer.buyerClubName} (+${offer.offeredFee}م)"
        return state.copy(
            teams = updatedTeams,
            money = state.money + offer.offeredFee,
            incomingOffers = state.incomingOffers.filterNot { it.id == offerId },
            transferHistory = (listOf(rec) + state.transferHistory).take(40),
            news = (listOf(headline) + state.news).take(15),
        ) to "تم بيع ${shortName(player.name)} إلى ${offer.buyerClubName} (+${offer.offeredFee}م)"
    }

    fun counterIncomingOffer(state: GameState, offerId: String, extraFee: Int = 2, random: Random = Random.Default): Pair<GameState, String> {
        val offer = state.incomingOffers.firstOrNull { it.id == offerId } ?: return state to "العرض غير موجود"
        val player = state.myTeam.players.firstOrNull { it.id == offer.playerId }
            ?: return state.copy(incomingOffers = state.incomingOffers.filterNot { it.id == offerId }) to "اللاعب غير موجود"
        val maxWilling = (playerPrice(player) * 1.25).roundToInt().coerceAtLeast(offer.offeredFee)
        val newTarget = offer.offeredFee + extraFee
        return if (newTarget <= maxWilling || random.nextDouble() < 0.35) {
            val updatedOffers = state.incomingOffers.map {
                if (it.id == offerId) it.copy(offeredFee = newTarget) else it
            }
            state.copy(incomingOffers = updatedOffers) to "وافق ${offer.buyerClubName} على رفع العرض إلى ${newTarget}م!"
        } else {
            state.copy(incomingOffers = state.incomingOffers.filterNot { it.id == offerId }) to "رفض ${offer.buyerClubName} طلب الزيادة وسحب العرض."
        }
    }

    fun rejectIncomingOffer(state: GameState, offerId: String): Pair<GameState, String> {
        val offer = state.incomingOffers.firstOrNull { it.id == offerId } ?: return state to ""
        return state.copy(
            incomingOffers = state.incomingOffers.filterNot { it.id == offerId }
        ) to "تم رفض عرض ${offer.buyerClubName}"
    }
}


