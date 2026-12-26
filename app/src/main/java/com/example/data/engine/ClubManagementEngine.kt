package com.example.data.engine

import com.example.data.model.BoardObjective
import com.example.data.model.CalendarItem
import com.example.data.model.ClubManagementState
import com.example.data.model.GameState
import com.example.data.model.InboxCategory
import com.example.data.model.InboxMessage
import com.example.data.model.JobOffer
import com.example.data.model.SeasonAward
import com.example.data.model.SponsorDeal
import com.example.data.model.StaffMember
import java.util.UUID
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

object ClubManagementEngine {

    private val STAFF_NAMES = listOf(
        "أحمد حسن", "خالد يوسف", "طارق سليمان", "كريم فؤاد",
        "سامح عبد الله", "مروان علي", "ياسين ناصر", "عمر الشناوي",
    )

    private val SPONSOR_NAMES = listOf(
        "النيل للطيران", "قمة للاتصالات", "الطاقة الذهبية", "المستقبل للتأمين",
        "أفريقيا سبورتس", "الواحة للسيارات", "السفير للمشروبات", "التطور الرقمي",
    )

    fun ticketLabel(level: Int): String = when (level) {
        0 -> "منخفضة (حضور وجو جماهيري أعلى)"
        2 -> "مرتفعة (عائد أكبر وضغط على الجماهير)"
        else -> "متوازنة (توازن مثالي)"
    }

    fun ticketMultiplier(level: Int): Float = when (level) {
        0 -> 0.78f
        2 -> 1.32f
        else -> 1.0f
    }

    fun estimatedWageBill(state: GameState): Float {
        val playerWages = state.myTeam.players.sumOf { (it.rating * 0.0045).coerceAtLeast(0.05) }.toFloat()
        val staffWages = state.clubMgmt?.staff?.sumOf { it.salary.toDouble() }?.toFloat() ?: 0.8f
        return playerWages + staffWages
    }

    fun estimatedMatchGateIncome(state: GameState): Float {
        val cm = state.clubMgmt
        val ticketMul = ticketMultiplier(cm?.ticketLevel ?: 1)
        val sponsorBase = cm?.sponsors?.sumOf { it.perMatchIncome.toDouble() }?.toFloat() ?: 0.6f
        return (state.stadiumLevel * 0.85f * ticketMul) + sponsorBase
    }

    fun ensureInitial(state: GameState, random: Random = Random.Default): GameState {
        val base = if (state.clubMgmt == null) {
            state.copy(clubMgmt = buildFreshState(state, random))
        } else {
            state
        }
        return refreshObjectives(base)
    }

    fun buildFreshState(state: GameState, random: Random = Random.Default, pastAwards: List<SeasonAward> = emptyList()): ClubManagementState {
        val pickedSponsors = SPONSOR_NAMES.shuffled(random).take(2).mapIndexed { i, name ->
            SponsorDeal(
                name = name,
                perMatchIncome = if (i == 0) 0.55f else 0.30f,
                bonusOnWin = if (i == 0) 1 else 0,
                remainingMatches = state.totalRounds.coerceAtLeast(10),
            )
        }
        val staffRoles = listOf(
            "مساعد المدرب" to "يرفع انسجام التكتيك وجودة التغييرات",
            "مدرب اللياقة" to "يسرّع استشفاء اللاعبين بين المباريات",
            "طبيب الفريق" to "يقلل مدة الإصابات ويحمي النجوم",
            "مدرب الحراس" to "يطوّر تقييم حراس المرمى والشباب",
        )
        val names = STAFF_NAMES.shuffled(random)
        val staff = staffRoles.mapIndexed { idx, (role, desc) ->
            StaffMember(
                id = "staff_$idx",
                role = role,
                name = names[idx % names.size],
                level = 1,
                salary = 0.18f + idx * 0.03f,
                bonusDesc = desc,
            )
        }
        return ClubManagementState(
            trainingLevel = state.clubMgmt?.trainingLevel ?: 1,
            medicalLevel = state.clubMgmt?.medicalLevel ?: 1,
            ticketLevel = state.clubMgmt?.ticketLevel ?: 1,
            sponsors = pickedSponsors,
            staff = state.clubMgmt?.staff?.ifEmpty { staff } ?: staff,
            objectives = buildSeasonObjectives(state),
            jobOffers = buildSampleJobOffers(state, random),
            seasonAwards = pastAwards,
        )
    }

    private fun buildSeasonObjectives(state: GameState): List<BoardObjective> {
        val half = max(4, state.totalRounds / 2)
        val end = max(10, state.totalRounds)
        val winTarget = max(5, (state.totalRounds * 0.45).toInt())
        val goalTarget = max(15, state.totalRounds)
        return listOf(
            BoardObjective(
                id = "obj_pos_s${state.season}",
                title = "تحقيق هدف الدوري",
                targetDesc = "إنهاء الموسم ضمن أول ${state.seasonObjective} مراكز",
                deadlineRound = end,
                rewardMoney = 6,
                rewardTrust = 12,
                target = 1,
            ),
            BoardObjective(
                id = "obj_wins_s${state.season}",
                title = "سلسلة الانتصارات",
                targetDesc = "تحقيق $winTarget انتصار في الدوري",
                deadlineRound = end,
                rewardMoney = 4,
                rewardTrust = 8,
                target = winTarget,
            ),
            BoardObjective(
                id = "obj_goals_s${state.season}",
                title = "قوة هجومية",
                targetDesc = "تسجيل $goalTarget هدف في الموسم",
                deadlineRound = end,
                rewardMoney = 3,
                rewardTrust = 6,
                target = goalTarget,
            ),
            BoardObjective(
                id = "obj_mid_s${state.season}",
                title = "انضباط منتصف الموسم",
                targetDesc = "الحفاظ على ثقة الإدارة فوق 60% بحلول الجولة $half",
                deadlineRound = half,
                rewardMoney = 2,
                rewardTrust = 5,
                target = 60,
            ),
        )
    }

    fun buildSampleJobOffers(state: GameState, random: Random = Random.Default): List<JobOffer> {
        val pool = state.teams.filter { it.id != state.myTeam.id }.shuffled(random).take(3)
        return pool.mapIndexed { idx, team ->
            JobOffer(
                id = "job_${team.id}_${state.season}_$idx",
                clubName = team.club,
                leagueName = state.leagueName,
                colorHex = team.colorHex,
                logoUrl = team.logoUrl,
                budget = (18 + random.nextInt(5, 32)),
                targetDesc = if (idx == 0) "المنافسة على اللقب" else if (idx == 1) "التأهل للبطولة القارية" else "إنهاء الموسم في النصف الأول",
                salaryPerWeek = 0.4f + random.nextFloat() * 0.6f,
            )
        }
    }

    fun refreshObjectives(state: GameState): GameState {
        val cm = state.clubMgmt ?: return state
        val ranked = GameEngine.standings(state)
        val myPos = (ranked.indexOfFirst { it.id == state.myTeam.id } + 1).coerceAtLeast(1)
        val wins = state.myTeam.wins
        val goals = state.myTeam.goalsFor

        val updatedObjs = cm.objectives.map { obj ->
            if (obj.claimed) return@map obj
            when {
                obj.id.startsWith("obj_pos_") -> {
                    val done = myPos <= state.seasonObjective && state.round >= max(5, obj.deadlineRound / 2)
                    obj.copy(progress = if (myPos <= state.seasonObjective) 1 else 0, completed = done)
                }
                obj.id.startsWith("obj_wins_") -> {
                    obj.copy(progress = wins.coerceAtMost(obj.target), completed = wins >= obj.target)
                }
                obj.id.startsWith("obj_goals_") -> {
                    obj.copy(progress = goals.coerceAtMost(obj.target), completed = goals >= obj.target)
                }
                obj.id.startsWith("obj_mid_") -> {
                    val done = state.trust >= obj.target
                    obj.copy(progress = state.trust.coerceAtMost(obj.target), completed = done)
                }
                else -> obj
            }
        }
        return state.copy(clubMgmt = cm.copy(objectives = updatedObjs))
    }

    fun claimObjective(state: GameState, objectiveId: String): Pair<GameState, String> {
        val ensured = ensureInitial(state)
        val cm = ensured.clubMgmt!!
        val target = cm.objectives.firstOrNull { it.id == objectiveId } ?: return ensured to "المهمة غير موجودة"
        if (!target.completed) return ensured to "المهمة لسه ما خلصتش!"
        if (target.claimed) return ensured to "تم استلام مكافأة المهمة بالفعل"

        val updatedObjs = cm.objectives.map {
            if (it.id == objectiveId) it.copy(claimed = true) else it
        }
        val msg = "🎯 مبروك! استلمت مكافأة \"${target.title}\": +${target.rewardMoney}م وثقة +${target.rewardTrust}%"
        return ensured.copy(
            money = ensured.money + target.rewardMoney,
            trust = min(100, ensured.trust + target.rewardTrust),
            news = (listOf(msg) + ensured.news).take(15),
            clubMgmt = cm.copy(objectives = updatedObjs),
        ) to msg
    }

    fun upgradeStadium(state: GameState): Pair<GameState, String> {
        if (state.stadiumLevel >= 5) return state to "الملعب وصل لأقصى مستوى (5/5)"
        val cost = state.stadiumLevel * 8
        if (state.money < cost) return state to "الميزانية غير كافية لتطوير الملعب (محتاج ${cost}م)"
        val next = state.stadiumLevel + 1
        val msg = "🏟️ تم تطوير الملعب إلى مستوى $next/5 (-${cost}م) — دخل التذاكر زاد!"
        return state.copy(
            stadiumLevel = next,
            money = state.money - cost,
            morale = min(100, state.morale + 4),
            news = (listOf(msg) + state.news).take(15),
        ) to msg
    }

    fun upgradeTraining(state: GameState): Pair<GameState, String> {
        val ensured = ensureInitial(state)
        val cm = ensured.clubMgmt!!
        if (cm.trainingLevel >= 5) return ensured to "مرافق التدريب وصلت لأقصى مستوى (5/5)"
        val cost = cm.trainingLevel * 6
        if (ensured.money < cost) return ensured to "الميزانية غير كافية (محتاج ${cost}م)"
        val next = cm.trainingLevel + 1
        val msg = "⚡ تم تطوير مرافق التدريب إلى مستوى $next/5 (-${cost}م)"
        return ensured.copy(
            money = ensured.money - cost,
            news = (listOf(msg) + ensured.news).take(15),
            clubMgmt = cm.copy(trainingLevel = next),
        ) to msg
    }

    fun upgradeMedical(state: GameState): Pair<GameState, String> {
        val ensured = ensureInitial(state)
        val cm = ensured.clubMgmt!!
        if (cm.medicalLevel >= 5) return ensured to "المركز الطبي وصل لأقصى مستوى (5/5)"
        val cost = cm.medicalLevel * 5
        if (ensured.money < cost) return ensured to "الميزانية غير كافية (محتاج ${cost}م)"
        val next = cm.medicalLevel + 1
        val msg = "🏥 تم تطوير المركز الطبي إلى مستوى $next/5 (-${cost}م)"
        return ensured.copy(
            money = ensured.money - cost,
            news = (listOf(msg) + ensured.news).take(15),
            clubMgmt = cm.copy(medicalLevel = next),
        ) to msg
    }

    fun setTicketLevel(state: GameState, level: Int): Pair<GameState, String> {
        val ensured = ensureInitial(state)
        val cm = ensured.clubMgmt!!
        val safe = level.coerceIn(0, 2)
        val moraleShift = when {
            safe < cm.ticketLevel -> 3
            safe > cm.ticketLevel -> -2
            else -> 0
        }
        return ensured.copy(
            morale = (ensured.morale + moraleShift).coerceIn(0, 100),
            clubMgmt = cm.copy(ticketLevel = safe),
        ) to "تم ضبط أسعار التذاكر: ${ticketLabel(safe)}"
    }

    fun upgradeStaff(state: GameState, staffId: String): Pair<GameState, String> {
        val ensured = ensureInitial(state)
        val cm = ensured.clubMgmt!!
        val member = cm.staff.firstOrNull { it.id == staffId } ?: return ensured to "العضو غير موجود"
        if (member.level >= 5) return ensured to "${member.role} وصل لأقصى مستوى (5/5)"
        val cost = member.level * 4
        if (ensured.money < cost) return ensured to "الميزانية غير كافية لترقية ${member.role} (محتاج ${cost}م)"
        val updatedStaff = cm.staff.map {
            if (it.id == staffId) it.copy(level = it.level + 1, salary = it.salary + 0.08f) else it
        }
        val msg = "👔 تم تطوير ${member.role} (${member.name}) للمستوى ${member.level + 1}/5 (-${cost}م)"
        return ensured.copy(
            money = ensured.money - cost,
            news = (listOf(msg) + ensured.news).take(15),
            clubMgmt = cm.copy(staff = updatedStaff),
        ) to msg
    }

    fun refreshJobOffers(state: GameState, random: Random = Random.Default): Pair<GameState, String> {
        val ensured = ensureInitial(state, random)
        val cm = ensured.clubMgmt!!
        val offers = buildSampleJobOffers(ensured, random)
        return ensured.copy(clubMgmt = cm.copy(jobOffers = offers)) to "وصلتك ${offers.size} عروض تدريب جديدة!"
    }

    fun acceptJobOffer(state: GameState, offer: JobOffer, random: Random = Random.Default): GameState {
        val targetIdx = state.teams.indexOfFirst { it.club == offer.clubName }
        return if (targetIdx >= 0) {
            val fresh = state.copy(
                myClubIndex = targetIdx,
                money = offer.budget,
                trust = 70,
                morale = 68,
                seasonObjective = 4,
                inbox = listOf(
                    InboxMessage(
                        id = UUID.randomUUID().toString(),
                        sender = "إدارة ${offer.clubName}",
                        title = "مرحباً بك مدرباً جديداً في ${offer.clubName}!",
                        body = "وافق المجلس على تعيينك بميزانية ${offer.budget}م والهدف: ${offer.targetDesc}.",
                        category = InboxCategory.BOARD,
                        day = state.currentDay,
                        season = state.season,
                        isRead = false,
                        isUrgent = true,
                    )
                ) + state.inbox,
            )
            ensureInitial(fresh, random)
        } else {
            state
        }
    }

    fun computeSeasonAwards(state: GameState, myPos: Int): List<SeasonAward> {
        val topScorer = state.teams.flatMap { it.players }.maxByOrNull { it.goals }
        val bestPlayer = state.myTeam.players.maxByOrNull { it.form * 10 + it.rating }
        val bestYouth = state.myTeam.players.filter { it.age <= 22 }.maxByOrNull { it.rating + it.goals * 2 }
        return listOf(
            SeasonAward(
                title = "مدرب الموسم",
                winnerName = if (myPos <= 2) state.coachName else "مدرب ${GameEngine.standings(state).firstOrNull()?.club ?: "البطل"}",
                detail = "المركز $myPos في موسم ${state.season}",
            ),
            SeasonAward(
                title = "هداف البطولة",
                winnerName = topScorer?.name ?: "-",
                detail = "${topScorer?.goals ?: 0} هدف",
            ),
            SeasonAward(
                title = "أفضل لاعب في فريقك",
                winnerName = bestPlayer?.name ?: "-",
                detail = "تقييم ${bestPlayer?.rating ?: 0} • فورمة ${String.format("%.1f", bestPlayer?.form ?: 6.5f)}",
            ),
            SeasonAward(
                title = "أفضل لاعب شاب",
                winnerName = bestYouth?.name ?: (state.youthSquad.firstOrNull()?.player?.name ?: "-"),
                detail = "موسم ${state.season}",
            ),
        )
    }

    /**
     * Generates a conflict-free upcoming fixtures calendar combining
     * league rounds, domestic cup, super cup, continental, and national breaks.
     */
    fun buildCalendar(state: GameState): List<CalendarItem> {
        val comps = state.competitions
        val items = mutableListOf<CalendarItem>()
        var day = state.currentDay

        if (comps != null && !comps.superCup.played) {
            items.add(CalendarItem(day = day + 1, roundLabel = "السوبر", title = "${comps.superCup.name}: ضد ${comps.superCup.awayName}", type = "SUPER"))
            day += 3
        }

        val startRound = state.round + 1
        val endRound = min(state.totalRounds, startRound + 7)
        for (r in startRound..endRound) {
            day += 4
            val opp = GameEngine.rival(state.copy(round = (r - 1).coerceAtLeast(0))).club
            items.add(CalendarItem(day = day, roundLabel = "جولة $r", title = "الدوري: أمام $opp", type = "LEAGUE"))

            if (r % 3 == 0 && comps != null && comps.domesticCup.roundIndex < 4 && !comps.domesticCup.eliminated) {
                day += 3
                items.add(CalendarItem(day = day, roundLabel = "الكأس", title = comps.domesticCup.name, type = "CUP"))
            }
            if (r % 2 == 0 && comps != null && comps.continental.championName.isEmpty() && !comps.continental.eliminated) {
                day += 3
                items.add(CalendarItem(day = day, roundLabel = "قاري", title = "${comps.continental.tournamentName} (${comps.continental.stage})", type = "CONTINENTAL"))
            }
            if (r % 5 == 0 && comps != null) {
                day += 3
                items.add(CalendarItem(day = day, roundLabel = "دولي", title = "توقف دولي — منتخب ${comps.nationalTeam.nationName}", type = "NATIONAL"))
            }
        }
        return items.sortedBy { it.day }
    }

    fun onSeasonTransition(state: GameState, myPos: Int, random: Random = Random.Default): ClubManagementState {
        val awards = computeSeasonAwards(state, myPos) + (state.clubMgmt?.seasonAwards ?: emptyList())
        return buildFreshState(state, random = random, pastAwards = awards.take(16))
    }
}
