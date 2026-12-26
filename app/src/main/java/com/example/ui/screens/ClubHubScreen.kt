package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stadium
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.engine.ClubManagementEngine
import com.example.data.engine.GameEngine
import com.example.data.model.BoardObjective
import com.example.data.model.ClubManagementState
import com.example.data.model.GameState
import com.example.data.model.JobOffer
import com.example.data.model.StaffMember
import com.example.ui.components.ClubCrestOrLogo
import com.example.ui.components.StatPill
import com.example.ui.components.TacticalCard
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.BroadcastCyan
import com.example.ui.theme.CardStroke
import com.example.ui.theme.CardSurface
import com.example.ui.theme.ChampionGold
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.PitchEmeraldDark
import com.example.ui.theme.PitchEmeraldDeep
import com.example.ui.theme.ReadexProFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidNavy
import com.example.ui.theme.WarnAmber

@Composable
fun ClubHubScreen(
    game: GameState,
    subTab: Int,
    onSelectSubTab: (Int) -> Unit,
    onUpgradeStadium: () -> Unit,
    onUpgradeTraining: () -> Unit,
    onUpgradeMedical: () -> Unit,
    onSetTicketLevel: (Int) -> Unit,
    onUpgradeStaff: (String) -> Unit,
    onClaimObjective: (String) -> Unit,
    onRefreshJobOffers: () -> Unit,
    onAcceptJobOffer: (JobOffer) -> Unit,
    modifier: Modifier = Modifier,
) {
    val cm = remember(game.clubMgmt, game.season, game.round, game.myClubIndex) {
        game.clubMgmt ?: ClubManagementEngine.ensureInitial(game).clubMgmt!!
    }
    val claimableCount = cm.objectives.count { it.completed && !it.claimed }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Sub-tabs row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ClubTabChip("المالية والمنشآت", Icons.Default.AccountBalance, subTab == 0, onClick = { onSelectSubTab(0) }, testTag = "club_tab_finances")
            ClubTabChip("الطاقم الفني", Icons.Default.Badge, subTab == 1, onClick = { onSelectSubTab(1) }, testTag = "club_tab_staff")
            ClubTabChip(
                label = "المهام والعروض",
                icon = Icons.Default.TaskAlt,
                selected = subTab == 2,
                badge = if (claimableCount > 0) "$claimableCount" else null,
                onClick = { onSelectSubTab(2) },
                testTag = "club_tab_objectives",
            )
            ClubTabChip("التقويم والأرشيف", Icons.Default.CalendarMonth, subTab == 3, onClick = { onSelectSubTab(3) }, testTag = "club_tab_calendar")
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            when (subTab) {
                0 -> FinancesAndFacilitiesPane(
                    game = game,
                    cm = cm,
                    onUpgradeStadium = onUpgradeStadium,
                    onUpgradeTraining = onUpgradeTraining,
                    onUpgradeMedical = onUpgradeMedical,
                    onSetTicketLevel = onSetTicketLevel,
                )
                1 -> StaffPane(
                    money = game.money,
                    cm = cm,
                    onUpgradeStaff = onUpgradeStaff,
                )
                2 -> ObjectivesAndOffersPane(
                    game = game,
                    cm = cm,
                    onClaimObjective = onClaimObjective,
                    onRefreshJobOffers = onRefreshJobOffers,
                    onAcceptJobOffer = onAcceptJobOffer,
                )
                else -> CalendarAndArchivePane(game = game, cm = cm)
            }
        }
    }
}

@Composable
private fun ClubTabChip(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    badge: String? = null,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) PitchEmeraldDark else CardSurface.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, if (selected) PitchEmerald else CardStroke),
        modifier = Modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(icon, contentDescription = label, tint = if (selected) PitchEmerald else TextSecondary, modifier = Modifier.size(18.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, color = if (selected) Color.White else TextSecondary, maxLines = 1)
            if (badge != null) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(ChampionGold)
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                ) {
                    Text(badge, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = VoidNavy)
                }
            }
        }
    }
}

@Composable
private fun FinancesAndFacilitiesPane(
    game: GameState,
    cm: ClubManagementState,
    onUpgradeStadium: () -> Unit,
    onUpgradeTraining: () -> Unit,
    onUpgradeMedical: () -> Unit,
    onSetTicketLevel: (Int) -> Unit,
) {
    val wages = remember(game.myTeam.players, cm.staff) { ClubManagementEngine.estimatedWageBill(game) }
    val gateInc = remember(game.stadiumLevel, cm.ticketLevel, cm.sponsors) { ClubManagementEngine.estimatedMatchGateIncome(game) }

    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Left: Budget + Tickets + Sponsors
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            TacticalCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("الوضع المالي للنادي", style = MaterialTheme.typography.titleMedium, color = ChampionGold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        StatBox("الميزانية", "${game.money} م", ChampionGold, Modifier.weight(1f))
                        StatBox("رواتب/مباراة", String.format("%.1f م", wages), AlertCrimson, Modifier.weight(1f))
                        StatBox("دخل متوقع", String.format("+%.1f م", gateInc), PitchEmerald, Modifier.weight(1f))
                    }
                }
            }

            SquadAnalyticsCard(game = game)

            TacticalCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("تسعيرة التذاكر", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text(ClubManagementEngine.ticketLabel(cm.ticketLevel), style = MaterialTheme.typography.bodySmall, color = BroadcastCyan)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf("منخفضة", "متوازنة", "مرتفعة").forEachIndexed { idx, lbl ->
                            val sel = cm.ticketLevel == idx
                            Button(
                                onClick = { onSetTicketLevel(idx) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (sel) PitchEmerald else VoidNavy,
                                    contentColor = if (sel) VoidNavy else TextSecondary,
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("ticket_level_$idx"),
                            ) {
                                Text(lbl, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            TacticalCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("عقود الرعاية النشطة", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    cm.sponsors.forEach { sp ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(VoidNavy.copy(alpha = 0.65f))
                                .border(1.dp, CardStroke, RoundedCornerShape(10.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(sp.name, style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                                Text("متبقي ${sp.remainingMatches} مباراة • مكافأة فوز: +${sp.bonusOnWin}م", fontSize = 11.sp, color = TextSecondary)
                            }
                            StatPill(String.format("+%.2fم/ماتش", sp.perMatchIncome), accentColor = PitchEmerald)
                        }
                    }
                }
            }
        }

        // Right: Facilities Upgrades
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            FacilityUpgradeCard(
                title = "الملعب الرئيسي",
                desc = "يرفع دخل التذاكر وسعة الجماهير كل مباراة",
                level = game.stadiumLevel,
                cost = game.stadiumLevel * 8,
                money = game.money,
                icon = Icons.Default.Stadium,
                onUpgrade = onUpgradeStadium,
                testTag = "upgrade_stadium_button",
            )
            FacilityUpgradeCard(
                title = "مرافق التدريب",
                desc = "تسرّع تطور اللاعبين وترفع الجاهزية التكتيكية",
                level = cm.trainingLevel,
                cost = cm.trainingLevel * 6,
                money = game.money,
                icon = Icons.Default.FitnessCenter,
                onUpgrade = onUpgradeTraining,
                testTag = "upgrade_training_button",
            )
            FacilityUpgradeCard(
                title = "المركز الطبي",
                desc = "يقلل فرص الإصابات ويسرّع عودة المصابين",
                level = cm.medicalLevel,
                cost = cm.medicalLevel * 5,
                money = game.money,
                icon = Icons.Default.LocalHospital,
                onUpgrade = onUpgradeMedical,
                testTag = "upgrade_medical_button",
            )
        }
    }
}

@Composable
private fun StatBox(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(VoidNavy.copy(alpha = 0.72f))
            .border(1.dp, color.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(label, fontSize = 11.sp, color = TextSecondary)
        Text(value, fontFamily = ReadexProFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = color)
    }
}

@Composable
private fun SquadAnalyticsCard(game: GameState) {
    val players = game.myTeam.players
    val avgAge = remember(players) {
        if (players.isEmpty()) 0.0 else players.map { it.age }.average()
    }
    val totalVal = remember(game.myTeam) { GameEngine.squadValue(game.myTeam) }
    val expiringCount = remember(players) { players.count { it.contractYears <= 1 } }
    val lineAverages = remember(players) {
        listOf(
            "الحراسة" to (players.filter { it.group == "حارس" }.map { it.rating }.takeIf { it.isNotEmpty() }?.average()?.toInt() ?: 0),
            "الدفاع" to (players.filter { it.group == "دفاع" }.map { it.rating }.takeIf { it.isNotEmpty() }?.average()?.toInt() ?: 0),
            "الوسط" to (players.filter { it.group == "وسط" }.map { it.rating }.takeIf { it.isNotEmpty() }?.average()?.toInt() ?: 0),
            "الهجوم" to (players.filter { it.group == "هجوم" }.map { it.rating }.takeIf { it.isNotEmpty() }?.average()?.toInt() ?: 0),
        )
    }

    TacticalCard(modifier = Modifier.fillMaxWidth().testTag("squad_analytics_card")) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("تحليل خطوط الفريق", style = MaterialTheme.typography.titleMedium, color = BroadcastCyan)
                StatPill("${players.size} لاعب", accentColor = PitchEmerald)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                StatBox("متوسط العمر", String.format("%.1f سنة", avgAge), BroadcastCyan, Modifier.weight(1f))
                StatBox("قيمة الفريق", "${totalVal} م", ChampionGold, Modifier.weight(1f))
                StatBox("عقود بتنتهي", "$expiringCount لاعب", if (expiringCount > 0) WarnAmber else PitchEmerald, Modifier.weight(1f))
            }
            lineAverages.forEach { (lineName, avg) ->
                val col = when {
                    avg >= 78 -> ChampionGold
                    avg >= 70 -> PitchEmerald
                    avg >= 62 -> BroadcastCyan
                    else -> WarnAmber
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(lineName, fontSize = 11.sp, color = TextSecondary, modifier = Modifier.width(54.dp))
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(VoidNavy)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth((avg.coerceIn(0, 99) / 99f))
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(4.dp))
                                .background(col)
                        )
                    }
                    Text(
                        text = "$avg",
                        fontFamily = ReadexProFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = col,
                        modifier = Modifier.width(26.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun FacilityUpgradeCard(
    title: String,
    desc: String,
    level: Int,
    cost: Int,
    money: Int,
    icon: ImageVector,
    onUpgrade: () -> Unit,
    testTag: String,
) {
    val isMax = level >= 5
    TacticalCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(PitchEmeraldDark)
                            .border(1.dp, PitchEmerald.copy(alpha = 0.6f), RoundedCornerShape(10.dp)),
                    ) {
                        Icon(icon, contentDescription = null, tint = PitchEmerald, modifier = Modifier.size(22.dp))
                    }
                    Column {
                        Text(title, style = MaterialTheme.typography.titleSmall, color = TextPrimary, fontWeight = FontWeight.Bold)
                        Text(desc, fontSize = 11.sp, color = TextSecondary)
                    }
                }
                StatPill("مستوى $level/5", accentColor = ChampionGold)
            }

            // Level dots bar
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                for (i in 1..5) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (i <= level) PitchEmerald else VoidNavy)
                    )
                }
            }

            Button(
                onClick = onUpgrade,
                enabled = !isMax && money >= cost,
                colors = ButtonDefaults.buttonColors(containerColor = PitchEmeraldDeep, contentColor = Color.White),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag(testTag),
            ) {
                Text(if (isMax) "أقصى مستوى ✓" else "تطوير مقابل $cost مليون", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun StaffPane(
    money: Int,
    cm: ClubManagementState,
    onUpgradeStaff: (String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(cm.staff, key = { it.id }) { member ->
            StaffRowCard(member = member, money = money, onUpgrade = { onUpgradeStaff(member.id) })
        }
    }
}

@Composable
private fun StaffRowCard(
    member: StaffMember,
    money: Int,
    onUpgrade: () -> Unit,
) {
    val cost = member.level * 4
    val isMax = member.level >= 5
    TacticalCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(BroadcastCyan.copy(alpha = 0.16f))
                        .border(1.5.dp, BroadcastCyan.copy(alpha = 0.6f), CircleShape),
                ) {
                    Icon(Icons.Default.Badge, contentDescription = null, tint = BroadcastCyan, modifier = Modifier.size(22.dp))
                }
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("${member.role} — ${member.name}", style = MaterialTheme.typography.titleSmall, color = TextPrimary, fontWeight = FontWeight.Bold)
                    Text(member.bonusDesc, fontSize = 11.sp, color = TextSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatPill("مستوى ${member.level}/5", accentColor = ChampionGold)
                        StatPill(String.format("راتب %.2fم", member.salary), accentColor = BroadcastCyan)
                    }
                }
            }
            Button(
                onClick = onUpgrade,
                enabled = !isMax && money >= cost,
                colors = ButtonDefaults.buttonColors(containerColor = PitchEmeraldDeep, contentColor = Color.White),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("upgrade_${member.id}"),
            ) {
                Text(if (isMax) "أقصى مستوى" else "ترقية (${cost}م)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ObjectivesAndOffersPane(
    game: GameState,
    cm: ClubManagementState,
    onClaimObjective: (String) -> Unit,
    onRefreshJobOffers: () -> Unit,
    onAcceptJobOffer: (JobOffer) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Board Objectives
        Column(
            modifier = Modifier
                .weight(1.1f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("أهداف ومهام الإدارة (موسم ${game.season})", style = MaterialTheme.typography.titleMedium, color = ChampionGold)
            cm.objectives.forEach { obj ->
                ObjectiveCard(obj = obj, onClaim = { onClaimObjective(obj.id) })
            }
        }

        // Job Offers
        Column(
            modifier = Modifier
                .weight(0.95f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("عروض التدريب المتاحة", style = MaterialTheme.typography.titleMedium, color = BroadcastCyan)
                OutlinedButton(
                    onClick = onRefreshJobOffers,
                    border = BorderStroke(1.dp, BroadcastCyan.copy(alpha = 0.6f)),
                    modifier = Modifier.height(48.dp).testTag("refresh_job_offers_button"),
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, tint = BroadcastCyan, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("تحديث", fontSize = 12.sp, color = BroadcastCyan)
                }
            }

            cm.jobOffers.forEach { offer ->
                TacticalCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            ClubCrestOrLogo(
                                clubIndex = 0,
                                clubColorHex = offer.colorHex,
                                clubName = offer.clubName,
                                logoUrl = offer.logoUrl,
                                size = 38.dp,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(offer.clubName, style = MaterialTheme.typography.titleSmall, color = TextPrimary, fontWeight = FontWeight.Bold)
                                Text("${offer.leagueName} • ${offer.targetDesc}", fontSize = 11.sp, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            StatPill("${offer.budget}م", accentColor = ChampionGold)
                        }
                        Button(
                            onClick = { onAcceptJobOffer(offer) },
                            colors = ButtonDefaults.buttonColors(containerColor = BroadcastCyan, contentColor = VoidNavy),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("accept_job_${offer.id}"),
                        ) {
                            Icon(Icons.Default.WorkOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("قبول العرض وتدريب ${offer.clubName}", fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ObjectiveCard(obj: BoardObjective, onClaim: () -> Unit) {
    val pct = (obj.progress.toFloat() / obj.target.coerceAtLeast(1)).coerceIn(0f, 1f)
    TacticalCard(
        borderColor = when {
            obj.claimed -> CardStroke
            obj.completed -> PitchEmerald
            else -> CardStroke
        },
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(obj.title, style = MaterialTheme.typography.titleSmall, color = if (obj.completed) PitchEmerald else TextPrimary, fontWeight = FontWeight.Bold)
                    Text("${obj.targetDesc} • موعد: جولة ${obj.deadlineRound}", fontSize = 11.sp, color = TextSecondary)
                }
                StatPill("+${obj.rewardMoney}م / +${obj.rewardTrust}%", accentColor = ChampionGold)
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(VoidNavy)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(pct)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (obj.completed) PitchEmerald else BroadcastCyan)
                )
            }
            if (obj.completed && !obj.claimed) {
                Button(
                    onClick = onClaim,
                    colors = ButtonDefaults.buttonColors(containerColor = ChampionGold, contentColor = VoidNavy),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("claim_obj_${obj.id}"),
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("استلام المكافأة", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            } else if (obj.claimed) {
                Text("✓ تم استلام المكافأة", fontSize = 11.sp, color = PitchEmerald, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun CalendarAndArchivePane(game: GameState, cm: ClubManagementState) {
    val calendar = remember(game.currentDay, game.round, game.competitions) {
        ClubManagementEngine.buildCalendar(game)
    }

    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Conflict-free Calendar
        TacticalCard(modifier = Modifier.weight(1.1f).fillMaxHeight()) {
            Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("التقويم الموحّد (بدون تعارض)", style = MaterialTheme.typography.titleMedium, color = PitchEmerald)
                LazyColumn(modifier = Modifier.fillMaxWidth().weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(calendar) { item ->
                        val col = when (item.type) {
                            "SUPER" -> ChampionGold
                            "CUP" -> WarnAmber
                            "CONTINENTAL" -> BroadcastCyan
                            "NATIONAL" -> PitchEmerald
                            else -> TextPrimary
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(VoidNavy.copy(alpha = 0.7f))
                                .border(1.dp, col.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                                StatPill("يوم ${item.day}", accentColor = col)
                                Text(item.title, style = MaterialTheme.typography.bodyMedium, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Text(item.roundLabel, fontSize = 11.sp, color = col, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Awards & Season Archive
        Column(
            modifier = Modifier
                .weight(0.95f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            TacticalCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("جوائز المواسم", style = MaterialTheme.typography.titleMedium, color = ChampionGold)
                    if (cm.seasonAwards.isEmpty()) {
                        Text("تُحسم جوائز مدرب الموسم والهداف وأفضل لاعب شاب عند نهاية كل موسم.", fontSize = 12.sp, color = TextSecondary)
                    } else {
                        cm.seasonAwards.take(8).forEach { aw ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(VoidNavy.copy(alpha = 0.6f))
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(aw.title, fontSize = 12.sp, color = ChampionGold, fontWeight = FontWeight.Bold)
                                Text("${aw.winnerName} (${aw.detail})", fontSize = 11.sp, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }

            TacticalCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("أرشيف المواسم (${game.history.size})", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    if (game.history.isEmpty()) {
                        Text("لسه أول موسم — كمّل الموسم عشان يتحفظ في السجل التاريخي!", fontSize = 12.sp, color = TextSecondary)
                    } else {
                        game.history.forEach { h ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(VoidNavy.copy(alpha = 0.6f))
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("موسم ${h.season} • ${h.club}", style = MaterialTheme.typography.labelLarge, color = PitchEmerald)
                                    Text("البطل: ${h.champion} • الهداف: ${h.topScorer}", fontSize = 11.sp, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                StatPill("مركز #${h.position}", accentColor = if (h.position == 1) ChampionGold else BroadcastCyan)
                            }
                        }
                    }
                }
            }
        }
    }
}
