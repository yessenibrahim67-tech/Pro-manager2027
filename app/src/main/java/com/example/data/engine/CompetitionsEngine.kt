package com.example.data.engine

import com.example.data.model.CompetitionsState
import com.example.data.model.ContinentalGroupRow
import com.example.data.model.ContinentalState
import com.example.data.model.CupFixture
import com.example.data.model.DomesticCupState
import com.example.data.model.GameState
import com.example.data.model.InboxCategory
import com.example.data.model.InboxMessage
import com.example.data.model.NationalTeamState
import com.example.data.model.SuperCupState
import java.util.UUID
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

object CompetitionsEngine {

    private val ROUND_NAMES = listOf("دور الـ16", "ربع النهائي", "نصف النهائي", "النهائي")

    fun tierName(tier: Int): String = when (tier) {
        1 -> "الدرجة الممتازة"
        2 -> "الدرجة الأولى"
        else -> "الدرجة الثانية"
    }

    fun tierBasePrize(tier: Int): Int = when (tier) {
        1 -> 30
        2 -> 18
        else -> 10
    }

    fun tierGoalBonus(tier: Int): Int = when (tier) {
        1 -> 8
        2 -> 5
        else -> 3
    }

    private fun inferRegion(slug: String): String = when {
        slug in WorldCatalog.CLUB_LEAGUES["أوروبا"].orEmpty() || slug.startsWith("uefa.") -> "europe"
        slug in WorldCatalog.CLUB_LEAGUES["آسيا"].orEmpty() || slug.startsWith("afc.") -> "asia"
        slug in WorldCatalog.CLUB_LEAGUES["أمريكا الجنوبية"].orEmpty() || slug.startsWith("conmebol.") -> "sa"
        slug in WorldCatalog.CLUB_LEAGUES["أمريكا الشمالية"].orEmpty() || slug.startsWith("concacaf.") -> "na"
        else -> "africa"
    }

    private fun continentalName(slug: String): String = when (inferRegion(slug)) {
        "europe" -> "دوري أبطال أوروبا"
        "asia" -> "دوري أبطال آسيا للنخبة"
        "sa" -> "كوبا ليبرتادوريس"
        "na" -> "كأس أبطال الكونكاكاف"
        else -> "دوري أبطال أفريقيا"
    }

    private fun domesticCupName(slug: String): String = when {
        slug.startsWith("egy") || slug.isBlank() -> "كأس مصر"
        slug.startsWith("mar") -> "كأس العرش المغربي"
        slug.startsWith("tun") -> "كأس تونس"
        slug.startsWith("alg") -> "كأس الجزائر"
        slug.startsWith("rsa") -> "كأس جنوب أفريقيا"
        slug.startsWith("eng") -> "كأس الاتحاد الإنجليزي"
        slug.startsWith("esp") -> "كأس ملك إسبانيا"
        slug.startsWith("ita") -> "كأس إيطاليا"
        slug.startsWith("ger") -> "كأس ألمانيا"
        slug.startsWith("fra") -> "كأس فرنسا"
        slug.startsWith("ksa") -> "كأس خادم الحرمين"
        else -> "الكأس المحلي"
    }

    private fun inferredNation(slug: String): Pair<String, Int> = when {
        slug.startsWith("egy") || slug.isBlank() -> "مصر" to 33
        slug.startsWith("mar") -> "المغرب" to 12
        slug.startsWith("tun") -> "تونس" to 41
        slug.startsWith("alg") -> "الجزائر" to 38
        slug.startsWith("rsa") -> "جنوب أفريقيا" to 56
        slug.startsWith("nga") -> "نيجيريا" to 36
        slug.startsWith("sen") -> "السنغال" to 17
        slug.startsWith("civ") -> "كوت ديفوار" to 40
        slug.startsWith("gha") -> "غانا" to 64
        slug.startsWith("cmr") -> "الكاميرون" to 49
        slug.startsWith("eng") -> "إنجلترا" to 4
        slug.startsWith("esp") -> "إسبانيا" to 3
        slug.startsWith("fra") -> "فرنسا" to 2
        slug.startsWith("ger") -> "ألمانيا" to 11
        slug.startsWith("ita") -> "إيطاليا" to 9
        slug.startsWith("ksa") -> "السعودية" to 53
        else -> "المنتخب الوطني" to 45
    }

    private fun continentalPartners(slug: String): List<String> = when (inferRegion(slug)) {
        "europe" -> listOf("ريال مدريد", "بايرن ميونخ", "باريس سان جيرمان", "إنتر ميلان", "مانشستر سيتي", "برشلونة", "أرسنال", "ليفربول", "يوفنتوس", "دورتموند", "بنفيكا", "بورتو")
        "asia" -> listOf("الهلال السعودي", "النصر السعودي", "السد القطري", "العين الإماراتي", "أوراوا ريدز", "أولسان هيونداي", "الأهلي السعودي", "الدحيل", "شباب الأهلي", "يوكوهاما")
        "sa" -> listOf("بالميراس", "فلامنغو", "ريفر بليت", "بوكا جونيورز", "فلومينينسي", "بنيارول", "ناسيونال", "ساو باولو", "كولو كولو", "ليغا دي كيتو")
        else -> listOf("الأهلي", "الترجي التونسي", "ماميلودي صنداونز", "الوداد المغربي", "الرجاء المغربي", "تي بي مازيمبي", "نهضة بركان", "اتحاد العاصمة", "سيمبا التنزاني", "يانغ أفريكانز", "الهلال السوداني", "بيترو أتلتيكو", "الزمالك", "بيراميدز", "شباب بلوزداد")
    }

    private fun inferInitialTier(slug: String): Int = when {
        slug.endsWith(".3") || slug.endsWith(".4") -> 3
        slug.endsWith(".2") -> 2
        else -> 1
    }

    fun ensureInitial(state: GameState, random: Random = Random.Default): GameState {
        if (state.competitions != null) return state
        return state.copy(competitions = buildFreshSeasonCompetitions(state, existingTier = inferInitialTier(state.leagueSlug), trophies = emptyList(), random = random))
    }

    fun buildFreshSeasonCompetitions(
        state: GameState,
        existingTier: Int,
        trophies: List<String>,
        lastTierEvent: String = "",
        playoffPending: Boolean = false,
        playoffOpponent: String = "",
        random: Random = Random.Default,
    ): CompetitionsState {
        val myClub = state.myTeam.club
        val allNames = state.teams.map { it.club }.shuffled(random).toMutableList()
        // Ensure myClub is included in cup draw
        if (myClub !in allNames) allNames.add(0, myClub)
        while (allNames.size < 16) allNames.add("فريق منافس ${allNames.size + 1}")
        val cupClubs = (listOf(myClub) + allNames.filter { it != myClub }.take(15)).shuffled(random)
        val round0Fixtures = (0 until 16 step 2).map { idx ->
            val h = cupClubs[idx]
            val a = cupClubs[idx + 1]
            CupFixture(
                id = "cup_r0_$idx",
                homeName = h,
                awayName = a,
                roundName = ROUND_NAMES[0],
                isMyMatch = h == myClub || a == myClub,
            )
        }

        val superOpp = state.teams.filter { it.club != myClub }
            .maxByOrNull { GameEngine.strength(it, state) }?.club ?: "البطل السابق"

        // Continental 4x4 groups
        val partnerPool = continentalPartners(state.leagueSlug).filter { it != myClub }.shuffled(random).toMutableList()
        val extraLeague = state.teams.filter { it.club != myClub }.map { it.club }.shuffled(random)
        val fillPool = (partnerPool + extraLeague).distinct().toMutableList()
        while (fillPool.size < 15) fillPool.add("بطل قاري ${fillPool.size + 1}")

        val myGroupIdx = 0
        val groups = (0 until 4).map { g ->
            val members = if (g == myGroupIdx) {
                listOf(myClub) + fillPool.take(3)
            } else {
                val start = 3 + (g - 1) * 3
                fillPool.subList(start.coerceAtMost(fillPool.lastIndex), (start + 4).coerceAtMost(fillPool.size))
            }
            val safeMembers = members.toMutableList()
            while (safeMembers.size < 4) safeMembers.add("منافس قاري ${g}_${safeMembers.size}")
            safeMembers.map { name ->
                ContinentalGroupRow(clubName = name, isMine = name == myClub)
            }
        }

        val (nationName, fifaRank) = inferredNation(state.leagueSlug)
        val calledUp = state.myTeam.players.sortedByDescending { it.rating }.take(4).map { it.name }

        return CompetitionsState(
            domesticCup = DomesticCupState(
                name = domesticCupName(state.leagueSlug),
                roundIndex = 0,
                fixtures = round0Fixtures,
            ),
            superCup = SuperCupState(
                name = "كأس السوبر",
                homeName = myClub,
                awayName = superOpp,
            ),
            continental = ContinentalState(
                tournamentName = continentalName(state.leagueSlug),
                stage = "دور المجموعات",
                matchday = 0,
                groups = groups,
                myGroupIndex = myGroupIdx,
            ),
            nationalTeam = NationalTeamState(
                nationName = nationName,
                fifaRank = fifaRank,
                stage = "التصفيات القارية",
                calledUpNames = calledUp,
            ),
            leagueTier = existingTier.coerceIn(1, 3),
            lastTierEvent = lastTierEvent,
            playoffPending = playoffPending,
            playoffOpponent = playoffOpponent,
            trophies = trophies,
        )
    }

    private fun simScore(isMyHome: Boolean, isMyAway: Boolean, state: GameState, random: Random): Pair<Int, Int> {
        val myBoost = ((GameEngine.strength(state.myTeam, state) - 65.0) * 0.04).coerceIn(-0.4, 0.7)
        val hBase = 1.45 + if (isMyHome) myBoost else 0.0
        val aBase = 1.15 + if (isMyAway) myBoost else 0.0
        return GameEngine.simulateGoals(hBase.coerceAtLeast(0.5), random) to
            GameEngine.simulateGoals(aBase.coerceAtLeast(0.4), random)
    }

    fun playSuperCup(state: GameState, random: Random = Random.Default): Pair<GameState, String> {
        val ensured = ensureInitial(state, random)
        val comps = ensured.competitions!!
        val sup = comps.superCup
        if (sup.played) return ensured to "مباراة السوبر اتلعبت بالفعل هذا الموسم"

        val (hg, ag) = simScore(isMyHome = true, isMyAway = false, state = ensured, random = random)
        val winner = when {
            hg > ag -> sup.homeName
            ag > hg -> sup.awayName
            else -> if (random.nextDouble() < 0.56) sup.homeName else sup.awayName
        }
        val won = winner == ensured.myTeam.club
        val newMoney = ensured.money + if (won) 4 else 1
        val newTrophies = if (won) listOf("كأس السوبر (م${ensured.season})") + comps.trophies else comps.trophies
        val note = if (won) "🏆 تتويج بكأس السوبر! فزت على ${sup.awayName} ($hg-$ag) +4م" else "خسارة السوبر أمام ${sup.awayName} ($hg-$ag) +1م مشاركة"
        val inboxMsg = InboxMessage(
            id = UUID.randomUUID().toString(),
            sender = "الاتحاد الكروي",
            title = if (won) "ألف مبروك التتويج بكأس السوبر!" else "نتيجة كأس السوبر",
            body = "$note.",
            category = InboxCategory.MATCH,
            day = ensured.currentDay,
            season = ensured.season,
            isRead = false,
            isUrgent = won,
        )
        val updated = ensured.copy(
            money = newMoney,
            morale = (ensured.morale + if (won) 10 else -4).coerceIn(0, 100),
            trust = (ensured.trust + if (won) 8 else -3).coerceIn(0, 100),
            news = (listOf(note) + ensured.news).take(15),
            inbox = (listOf(inboxMsg) + ensured.inbox).take(40),
            competitions = comps.copy(
                superCup = sup.copy(homeGoals = hg, awayGoals = ag, played = true, winnerName = winner),
                trophies = newTrophies,
            ),
        )
        return updated to note
    }

    fun playDomesticCupRound(state: GameState, random: Random = Random.Default): Pair<GameState, String> {
        val ensured = ensureInitial(state, random)
        val comps = ensured.competitions!!
        val cup = comps.domesticCup
        if (cup.roundIndex >= 4) return ensured to "انتهت بطولة ${cup.name} هذا الموسم!"

        val myClub = ensured.myTeam.club
        val roundName = ROUND_NAMES[cup.roundIndex]
        val currentUnplayed = cup.fixtures.filter { it.roundName == roundName && !it.played }
        if (currentUnplayed.isEmpty()) return ensured to "انتهت جولات ${cup.name}"

        val playedNow = currentUnplayed.map { fx ->
            val (hg, ag) = simScore(fx.homeName == myClub, fx.awayName == myClub, ensured, random)
            val winner = when {
                hg > ag -> fx.homeName
                ag > hg -> fx.awayName
                else -> if (fx.homeName == myClub && random.nextDouble() < 0.56) fx.homeName else if (fx.awayName == myClub && random.nextDouble() < 0.56) fx.awayName else if (random.nextBoolean()) fx.homeName else fx.awayName
            }
            fx.copy(homeGoals = hg, awayGoals = ag, played = true, winnerName = winner)
        }

        val otherHistory = cup.fixtures.filterNot { it.roundName == roundName }
        val myFx = playedNow.firstOrNull { it.isMyMatch }
        val myWon = myFx?.winnerName == myClub
        val myLost = myFx != null && !myWon
        var moneyDelta = 0
        var trustDelta = 0
        var moraleDelta = 0
        var trophies = comps.trophies
        var champion = cup.championName
        val nextFixtures = (otherHistory + playedNow).toMutableList()
        var nextRoundIdx = cup.roundIndex + 1

        val message: String
        if (cup.roundIndex < 3) {
            val winners = playedNow.map { it.winnerName }
            val nextName = ROUND_NAMES[nextRoundIdx]
            for (i in 0 until winners.size step 2) {
                if (i + 1 < winners.size) {
                    val h = winners[i]
                    val a = winners[i + 1]
                    nextFixtures.add(
                        CupFixture(
                            id = "cup_r${nextRoundIdx}_$i",
                            homeName = h,
                            awayName = a,
                            roundName = nextName,
                            isMyMatch = h == myClub || a == myClub,
                        )
                    )
                }
            }
            if (myWon) {
                moneyDelta = nextRoundIdx + 1
                moraleDelta = 5
                trustDelta = 3
                message = "🏆 تأهلت إلى $nextName في ${cup.name}! (${myFx!!.homeName} ${myFx.homeGoals}-${myFx.awayGoals} ${myFx.awayName}) +${moneyDelta}م"
            } else if (myLost) {
                moraleDelta = -5
                trustDelta = -4
                message = "خرجت من $roundName في ${cup.name} أمام ${if (myFx!!.homeName == myClub) myFx.awayName else myFx.homeName}"
            } else {
                message = "انتهى $roundName من ${cup.name}"
            }
        } else {
            val finalFx = playedNow.first()
            champion = finalFx.winnerName
            if (champion == myClub) {
                moneyDelta = 6
                moraleDelta = 12
                trustDelta = 12
                trophies = listOf("${cup.name} (م${ensured.season})") + trophies
                message = "🏆🏆 بطل ${cup.name}! فزت في النهائي (${finalFx.homeGoals}-${finalFx.awayGoals}) +6م!"
            } else {
                if (myLost) {
                    moneyDelta = 2
                    message = "وصيف ${cup.name} — خسرنا النهائي أمام $champion (+2م)"
                } else {
                    message = "انتهى نهائي ${cup.name}: $champion هو البطل!"
                }
            }
        }

        val updated = ensured.copy(
            money = ensured.money + moneyDelta,
            morale = (ensured.morale + moraleDelta).coerceIn(0, 100),
            trust = (ensured.trust + trustDelta).coerceIn(0, 100),
            news = (listOf(message) + ensured.news).take(15),
            competitions = comps.copy(
                domesticCup = cup.copy(
                    roundIndex = nextRoundIdx,
                    fixtures = nextFixtures,
                    championName = champion,
                    eliminated = cup.eliminated || myLost,
                ),
                trophies = trophies,
            ),
        )
        return updated to message
    }

    fun playContinentalRound(state: GameState, random: Random = Random.Default): Pair<GameState, String> {
        val ensured = ensureInitial(state, random)
        val comps = ensured.competitions!!
        val cont = comps.continental
        if (cont.championName.isNotEmpty()) return ensured to "انتهت بطولة ${cont.tournamentName} هذا الموسم!"

        val myClub = ensured.myTeam.club
        if (cont.stage == "دور المجموعات") {
            val md = cont.matchday + 1
            var myMsg = "الجولة القارية $md انتهت"
            val updatedGroups = cont.groups.map { group ->
                val rows = group.toMutableList()
                val pairIndices = when (md % 3) {
                    1 -> listOf(0 to 1, 2 to 3)
                    2 -> listOf(0 to 2, 1 to 3)
                    else -> listOf(0 to 3, 1 to 2)
                }
                for ((i, j) in pairIndices) {
                    val h = rows[i]
                    val a = rows[j]
                    val (hg, ag) = simScore(h.isMine, a.isMine, ensured, random)
                    rows[i] = updateRow(h, hg, ag)
                    rows[j] = updateRow(a, ag, hg)
                    if (h.isMine || a.isMine) {
                        myMsg = "🌍 ${cont.tournamentName} ج$md: ${h.clubName} $hg-$ag ${a.clubName}"
                    }
                }
                rows.sortedWith(compareByDescending<ContinentalGroupRow> { it.points }.thenByDescending { it.gd }.thenByDescending { it.gf })
            }

            return if (md >= 6) {
                val qualifiers = updatedGroups.map { listOf(it[0].clubName, it[1].clubName) }
                val qf = listOf(
                    CupFixture("co_qf_0", qualifiers[0][0], qualifiers[1][1], roundName = "ربع النهائي", isMyMatch = qualifiers[0][0] == myClub || qualifiers[1][1] == myClub),
                    CupFixture("co_qf_1", qualifiers[1][0], qualifiers[0][1], roundName = "ربع النهائي", isMyMatch = qualifiers[1][0] == myClub || qualifiers[0][1] == myClub),
                    CupFixture("co_qf_2", qualifiers[2][0], qualifiers[3][1], roundName = "ربع النهائي", isMyMatch = qualifiers[2][0] == myClub || qualifiers[3][1] == myClub),
                    CupFixture("co_qf_3", qualifiers[3][0], qualifiers[2][1], roundName = "ربع النهائي", isMyMatch = qualifiers[3][0] == myClub || qualifiers[2][1] == myClub),
                )
                val myQualified = qualifiers.flatten().contains(myClub)
                val msg = if (myQualified) "🎉 تأهلت لربع نهائي ${cont.tournamentName}! (+3م)" else "انتهى دور المجموعات — لم يتأهل ${myClub} لربع النهائي"
                ensured.copy(
                    money = ensured.money + if (myQualified) 3 else 1,
                    news = (listOf(msg) + ensured.news).take(15),
                    competitions = comps.copy(
                        continental = cont.copy(
                            stage = "ربع النهائي",
                            matchday = 6,
                            groups = updatedGroups,
                            knockouts = qf,
                            eliminated = !myQualified,
                        )
                    ),
                ) to msg
            } else {
                ensured.copy(
                    money = ensured.money + 1,
                    news = (listOf(myMsg) + ensured.news).take(15),
                    competitions = comps.copy(
                        continental = cont.copy(matchday = md, groups = updatedGroups)
                    ),
                ) to "$myMsg (+1م)"
            }
        }

        // Knockouts: QF -> SF -> Final
        val roundName = cont.stage
        val pending = cont.knockouts.filter { it.roundName == roundName && !it.played }
        if (pending.isEmpty()) return ensured to "انتهت الأدوار الإقصائية"
        val played = pending.map { fx ->
            val (hg, ag) = simScore(fx.homeName == myClub, fx.awayName == myClub, ensured, random)
            val winner = when {
                hg > ag -> fx.homeName
                ag > hg -> fx.awayName
                else -> if (fx.isMyMatch && random.nextDouble() < 0.56) myClub else if (random.nextBoolean()) fx.homeName else fx.awayName
            }
            fx.copy(homeGoals = hg, awayGoals = ag, played = true, winnerName = winner)
        }
        val kept = cont.knockouts.filterNot { it.roundName == roundName } + played
        val myFx = played.firstOrNull { it.isMyMatch }
        val myWon = myFx?.winnerName == myClub
        val myLost = myFx != null && !myWon
        val nextList = kept.toMutableList()

        return when (roundName) {
            "ربع النهائي" -> {
                val w = played.map { it.winnerName }
                nextList.add(CupFixture("co_sf_0", w[0], w[2], roundName = "نصف النهائي", isMyMatch = w[0] == myClub || w[2] == myClub))
                nextList.add(CupFixture("co_sf_1", w[1], w[3], roundName = "نصف النهائي", isMyMatch = w[1] == myClub || w[3] == myClub))
                val msg = if (myWon) "🌍 تأهلت لنصف نهائي ${cont.tournamentName}! (+4م)" else "انتهى ربع نهائي ${cont.tournamentName}"
                ensured.copy(
                    money = ensured.money + if (myWon) 4 else 0,
                    news = (listOf(msg) + ensured.news).take(15),
                    competitions = comps.copy(continental = cont.copy(stage = "نصف النهائي", knockouts = nextList, eliminated = cont.eliminated || myLost)),
                ) to msg
            }
            "نصف النهائي" -> {
                val w = played.map { it.winnerName }
                nextList.add(CupFixture("co_f_0", w[0], w[1], roundName = "النهائي", isMyMatch = w[0] == myClub || w[1] == myClub))
                val msg = if (myWon) "🔥🔥 مبروك التأهل لنهائي ${cont.tournamentName}! (+5م)" else "انتهى نصف نهائي ${cont.tournamentName}"
                ensured.copy(
                    money = ensured.money + if (myWon) 5 else 0,
                    news = (listOf(msg) + ensured.news).take(15),
                    competitions = comps.copy(continental = cont.copy(stage = "النهائي", knockouts = nextList, eliminated = cont.eliminated || myLost)),
                ) to msg
            }
            else -> {
                val finalFx = played.first()
                val champ = finalFx.winnerName
                val isMyChamp = champ == myClub
                val trophies = if (isMyChamp) listOf("${cont.tournamentName} (م${ensured.season})") + comps.trophies else comps.trophies
                val msg = if (isMyChamp) "👑👑 بطل ${cont.tournamentName}!! مكافأة +12 مليون!" else "بطل ${cont.tournamentName} هذا الموسم: $champ"
                ensured.copy(
                    money = ensured.money + if (isMyChamp) 12 else if (myLost) 4 else 0,
                    morale = (ensured.morale + if (isMyChamp) 15 else 0).coerceIn(0, 100),
                    trust = (ensured.trust + if (isMyChamp) 15 else 0).coerceIn(0, 100),
                    news = (listOf(msg) + ensured.news).take(15),
                    competitions = comps.copy(
                        continental = cont.copy(stage = "البطل: $champ", knockouts = nextList, championName = champ, eliminated = cont.eliminated || myLost),
                        trophies = trophies,
                    ),
                ) to msg
            }
        }
    }

    private fun updateRow(row: ContinentalGroupRow, gf: Int, ga: Int): ContinentalGroupRow {
        val w = if (gf > ga) 1 else 0
        val d = if (gf == ga) 1 else 0
        val l = if (gf < ga) 1 else 0
        return row.copy(
            played = row.played + 1,
            wins = row.wins + w,
            draws = row.draws + d,
            losses = row.losses + l,
            gf = row.gf + gf,
            ga = row.ga + ga,
            points = row.points + (w * 3 + d),
        )
    }

    fun playNationalMatch(state: GameState, random: Random = Random.Default): Pair<GameState, String> {
        val ensured = ensureInitial(state, random)
        val comps = ensured.competitions!!
        val nat = comps.nationalTeam
        val rivals = listOf("نيجيريا", "السنغال", "الجزائر", "المغرب", "غانا", "تونس", "الكاميرون", "إسبانيا", "فرنسا", "إيطاليا")
            .filter { it != nat.nationName }
        val opp = rivals.random(random)
        val (hg, ag) = GameEngine.simulateGoals(1.55, random) to GameEngine.simulateGoals(1.05, random)
        val pts = if (hg > ag) 3 else if (hg == ag) 1 else 0
        val resWord = if (hg > ag) "فوز" else if (hg == ag) "تعادل" else "خسارة"
        val resLine = "$resWord $hg-$ag أمام $opp"
        val newRank = (nat.fifaRank + if (hg > ag) -1 else if (hg < ag) 1 else 0).coerceIn(1, 100)
        val calledUp = ensured.myTeam.players.sortedByDescending { it.rating }.take(4).map { it.name }

        // Called-up players get a small form & morale boost
        val boostedPlayers = ensured.myTeam.players.map { p ->
            if (p.name in calledUp) p.copy(form = (p.form + if (hg > ag) 0.3f else 0.1f).coerceAtMost(9.5f)) else p
        }
        val updatedTeams = ensured.teams.toMutableList().apply {
            this[ensured.myClubIndex] = ensured.myTeam.copy(players = boostedPlayers)
        }
        val msg = "🌍 ${nat.nationName}: $resLine (تصنيف فيفا #$newRank)"
        return ensured.copy(
            teams = updatedTeams,
            news = (listOf(msg) + ensured.news).take(15),
            competitions = comps.copy(
                nationalTeam = nat.copy(
                    fifaRank = newRank,
                    points = nat.points + pts,
                    played = nat.played + 1,
                    calledUpNames = calledUp,
                    recentResults = (listOf(resLine) + nat.recentResults).take(8),
                )
            ),
        ) to msg
    }

    fun playPromotionPlayoff(state: GameState, random: Random = Random.Default): Pair<GameState, String> {
        val ensured = ensureInitial(state, random)
        val comps = ensured.competitions!!
        if (!comps.playoffPending) return ensured to "مفيش ملحق صعود متاح حالياً"

        val (hg, ag) = simScore(isMyHome = true, isMyAway = false, state = ensured, random = random)
        val won = hg > ag || (hg == ag && random.nextDouble() < 0.58)
        return if (won) {
            val newTier = (comps.leagueTier - 1).coerceAtLeast(1)
            val bonus = if (newTier == 1) 5 else 3
            val msg = "🚀 فزت في ملحق الصعود ($hg-$ag) أمام ${comps.playoffOpponent}! صعدت إلى ${tierName(newTier)} (+${bonus}م)"
            ensured.copy(
                money = ensured.money + bonus,
                trust = min(100, ensured.trust + 10),
                morale = min(100, ensured.morale + 10),
                news = (listOf(msg) + ensured.news).take(15),
                competitions = comps.copy(
                    leagueTier = newTier,
                    playoffPending = false,
                    playoffOpponent = "",
                    lastTierEvent = "صعود عبر الملحق إلى ${tierName(newTier)}",
                ),
            ) to msg
        } else {
            val msg = "خسرت ملحق الصعود ($hg-$ag) أمام ${comps.playoffOpponent} — استمرار في ${tierName(comps.leagueTier)}"
            ensured.copy(
                morale = max(20, ensured.morale - 6),
                news = (listOf(msg) + ensured.news).take(15),
                competitions = comps.copy(
                    playoffPending = false,
                    playoffOpponent = "",
                    lastTierEvent = "خسارة ملحق الصعود",
                ),
            ) to msg
        }
    }

    data class SeasonTransitionResult(
        val nextCompetitions: CompetitionsState,
        val tierBonusMoney: Int,
        val tierNewsLine: String,
        val updatedTrophies: List<String>,
    )

    fun transitionSeason(
        state: GameState,
        myPos: Int,
        teamCount: Int,
        random: Random = Random.Default,
    ): SeasonTransitionResult {
        val current = ensureInitial(state, random).competitions!!
        var nextTier = current.leagueTier
        var tierBonus = 0
        var eventLine = "البقاء في ${tierName(nextTier)}"
        var playoffPending = false
        var playoffOpp = ""
        val trophies = current.trophies.toMutableList()
        if (myPos == 1) {
            trophies.add(0, "بطل الدوري — ${tierName(nextTier)} (م${state.season})")
        }

        val relegStart = max(2, teamCount - 2)
        when (current.leagueTier) {
            1 -> if (myPos >= relegStart && teamCount >= 8) {
                nextTier = 2
                eventLine = "⬇️ هبوط إلى ${tierName(2)}"
            } else if (myPos == 1) {
                tierBonus = 6
                eventLine = "👑 بطل ${tierName(1)} (+6م)"
            }
            2 -> when {
                myPos <= 2 -> {
                    nextTier = 1
                    tierBonus = 5
                    eventLine = "⬆️ صعود مباشر إلى ${tierName(1)} (+5م)"
                }
                myPos in 3..6 -> {
                    playoffPending = true
                    playoffOpp = state.teams.filter { it.id != state.myTeam.id }.randomOrNull(random)?.club ?: "نادي الملحق"
                    eventLine = "⚔️ تأهلت لملحق الصعود أمام $playoffOpp!"
                }
                myPos >= relegStart && teamCount >= 8 -> {
                    nextTier = 3
                    eventLine = "⬇️ هبوط إلى ${tierName(3)}"
                }
            }
            else -> when {
                myPos <= 2 -> {
                    nextTier = 2
                    tierBonus = 3
                    eventLine = "⬆️ صعود مباشر إلى ${tierName(2)} (+3م)"
                }
                myPos in 3..6 -> {
                    playoffPending = true
                    playoffOpp = state.teams.filter { it.id != state.myTeam.id }.randomOrNull(random)?.club ?: "نادي الملحق"
                    eventLine = "⚔️ تأهلت لملحق الصعود أمام $playoffOpp!"
                }
            }
        }

        val fresh = buildFreshSeasonCompetitions(
            state = state.copy(season = state.season + 1),
            existingTier = nextTier,
            trophies = trophies,
            lastTierEvent = eventLine,
            playoffPending = playoffPending,
            playoffOpponent = playoffOpp,
            random = random,
        )
        return SeasonTransitionResult(fresh, tierBonus, eventLine, trophies)
    }
}
