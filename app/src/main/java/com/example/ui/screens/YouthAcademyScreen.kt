package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PersonAddAlt1
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material.icons.filled.Upgrade
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.engine.GameEngine
import com.example.data.model.GameState
import com.example.data.model.LoanedPlayer
import com.example.data.model.Player
import com.example.data.model.YouthFocus
import com.example.data.model.YouthPlayer
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.RatingColor
import com.example.ui.components.StatPill
import com.example.ui.components.TacticalCard
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.AlertCrimsonDark
import com.example.ui.theme.BroadcastCyan
import com.example.ui.theme.CardStroke
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceAlt
import com.example.ui.theme.ChampionGold
import com.example.ui.theme.ChampionGoldDark
import com.example.ui.theme.MidnightPitch
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.PitchEmeraldDark
import com.example.ui.theme.PitchEmeraldDeep
import com.example.ui.theme.ReadexProFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidNavy
import com.example.ui.theme.WarnAmber

@Composable
fun YouthAcademyScreen(
    game: GameState,
    subTab: Int,
    selectedYouthId: String?,
    onSelectSubTab: (Int) -> Unit,
    onSelectYouth: (String) -> Unit,
    onUpgradeAcademy: () -> Unit,
    onSelectFocus: (YouthFocus) -> Unit,
    onPromoteYouth: (String) -> Unit,
    onLoanYouth: (String) -> Unit,
    onReleaseYouth: (String) -> Unit,
    onLoanSenior: (Int) -> Unit,
    onRecallLoan: (String) -> Unit,
    onOpenPlayerProfile: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val youthSquad = game.youthSquad
    val loans = game.loanedOut
    val youngSeniors = remember(game.myTeam.players) {
        game.myTeam.players.mapIndexed { idx, p -> idx to p }.filter { (_, p) -> p.age <= 23 }
            .sortedByDescending { it.second.potential }
    }
    val upgradeCost = GameEngine.academyUpgradeCost(game.academyLevel)
    val selectedProspect = youthSquad.firstOrNull { it.player.id == selectedYouthId } ?: youthSquad.firstOrNull()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Academy Header & Upgrade Card
        TacticalCard(
            containerColor = MidnightPitch.copy(alpha = 0.94f),
            borderColor = PitchEmerald.copy(alpha = 0.4f),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(PitchEmeraldDark.copy(alpha = 0.55f), Color.Transparent)
                        )
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(PitchEmeraldDark)
                            .border(1.dp, PitchEmerald.copy(alpha = 0.7f), RoundedCornerShape(12.dp)),
                    ) {
                        Icon(
                            imageVector = Icons.Default.School,
                            contentDescription = "الأكاديمية",
                            tint = PitchEmerald,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "أكاديمية الناشئين",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                repeat(5) { idx ->
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = null,
                                        tint = if (idx < game.academyLevel) ChampionGold else CardStroke,
                                        modifier = Modifier.size(14.dp),
                                    )
                                }
                            }
                        }
                        Text(
                            text = "مستوى ${game.academyLevel}/5 • دفعة الموسم ${game.lastYouthIntakeSeason.coerceAtLeast(game.season)} • التطور بالتدريب ودقايق اللعب",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    StatPill("الشباب ${youthSquad.size}", PitchEmerald)
                    StatPill("مُعارون ${loans.size}", BroadcastCyan)
                    if (game.academyLevel < 5) {
                        val canAfford = game.money >= upgradeCost
                        Button(
                            onClick = onUpgradeAcademy,
                            enabled = canAfford,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ChampionGold,
                                contentColor = VoidNavy,
                                disabledContainerColor = CardSurfaceAlt,
                                disabledContentColor = TextSecondary,
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("upgrade_academy_btn"),
                        ) {
                            Icon(Icons.Default.Upgrade, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "تطوير ($upgradeCost م)",
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                            )
                        }
                    } else {
                        StatPill("أعلى مستوى", ChampionGold, ChampionGoldDark)
                    }
                }
            }
        }

        // Training Focus + Sub-tabs Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                AcademySubTabButton(
                    label = "فريق الشباب (${youthSquad.size})",
                    selected = subTab == 0,
                    onClick = { onSelectSubTab(0) },
                    testTag = "youth_tab_squad",
                )
                AcademySubTabButton(
                    label = "المُعارون (${loans.size})",
                    selected = subTab == 1,
                    onClick = { onSelectSubTab(1) },
                    testTag = "youth_tab_loans",
                )
                AcademySubTabButton(
                    label = "تطور شباب الفريق (${youngSeniors.size})",
                    selected = subTab == 2,
                    onClick = { onSelectSubTab(2) },
                    testTag = "youth_tab_seniors",
                )
            }
        }

        // Training Focus Chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            item {
                Text(
                    text = "تركيز التدريب:",
                    style = MaterialTheme.typography.labelMedium,
                    color = ChampionGold,
                    modifier = Modifier.padding(end = 4.dp),
                )
            }
            items(YouthFocus.entries) { focus ->
                val active = focus == game.youthFocus
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (active) PitchEmeraldDark else CardSurface,
                    border = BorderStroke(1.dp, if (active) PitchEmerald else CardStroke),
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelectFocus(focus) }
                        .testTag("youth_focus_${focus.name}"),
                ) {
                    Column(
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 12.dp),
                    ) {
                        Text(
                            text = focus.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (active) PitchEmerald else TextPrimary,
                        )
                        if (active) {
                            Text(
                                text = focus.desc,
                                fontSize = 9.sp,
                                color = TextSecondary,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        // Main Content Area
        when (subTab) {
            0 -> YouthSquadTab(
                youthSquad = youthSquad,
                selected = selectedProspect,
                onSelect = onSelectYouth,
                onPromote = onPromoteYouth,
                onLoan = onLoanYouth,
                onRelease = onReleaseYouth,
                modifier = Modifier.weight(1f),
            )
            1 -> LoansTab(
                loans = loans,
                onRecall = onRecallLoan,
                modifier = Modifier.weight(1f),
            )
            else -> SeniorDevelopmentTab(
                youngSeniors = youngSeniors,
                squadSize = game.myTeam.players.size,
                onLoanSenior = onLoanSenior,
                onOpenProfile = onOpenPlayerProfile,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun AcademySubTabButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) PitchEmeraldDeep else CardSurface,
        border = BorderStroke(1.dp, if (selected) PitchEmerald else CardStroke),
        modifier = Modifier
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 14.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) Color.White else TextSecondary,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun YouthSquadTab(
    youthSquad: List<YouthPlayer>,
    selected: YouthPlayer?,
    onSelect: (String) -> Unit,
    onPromote: (String) -> Unit,
    onLoan: (String) -> Unit,
    onRelease: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (youthSquad.isEmpty()) {
        TacticalCard(modifier = modifier.fillMaxWidth()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.School, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(40.dp))
                    Text("مفيش ناشئين في الأكاديمية حالياً", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text("ستصل دفعة ناشئين جديدة تلقائياً في بداية الموسم القادم", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
        }
        return
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Prospects List (Right side in RTL)
        TacticalCard(
            containerColor = MidnightPitch.copy(alpha = 0.90f),
            modifier = Modifier.weight(1.15f).fillMaxHeight(),
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                items(youthSquad, key = { it.player.id }) { yp ->
                    val isSelected = yp.player.id == selected?.player?.id
                    val gradeColor = gradeColor(yp.scoutGrade)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) CardSurfaceAlt else CardSurface.copy(alpha = 0.78f),
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) PitchEmerald else CardStroke.copy(alpha = 0.7f),
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelect(yp.player.id) }
                            .testTag("youth_row_${yp.player.id}"),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                PlayerAvatar(
                                    name = yp.player.name,
                                    photoUrl = yp.player.photoUrl,
                                    size = 38.dp,
                                    accentColor = gradeColor,
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = yp.player.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "${yp.player.posCode} • ${yp.player.age} سنة • ${yp.youthMatchesPlayed} ماتش (${yp.player.minutesPlayed} د)",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontSize = 10.sp,
                                        color = TextSecondary,
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Text(
                                            text = "${yp.player.rating}",
                                            fontFamily = ReadexProFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = RatingColor(yp.player.rating),
                                        )
                                        Text(
                                            text = "↗${yp.player.potential}",
                                            fontFamily = ReadexProFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            color = PitchEmerald,
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(gradeColor.copy(alpha = 0.2f))
                                            .border(1.dp, gradeColor.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                                            .padding(horizontal = 6.dp, vertical = 1.dp),
                                    ) {
                                        Text(
                                            text = "تقييم ${yp.scoutGrade}",
                                            fontFamily = ReadexProFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp,
                                            color = gradeColor,
                                        )
                                    }
                                }
                            }
                            ThinProgressBar(
                                label = "التقدم للمستوى التالي",
                                value = yp.trainingProgress,
                                accentColor = if (yp.trainingProgress >= 75) ChampionGold else PitchEmerald,
                            )
                        }
                    }
                }
            }
        }

        // Scout Inspector Panel (Left side in RTL)
        TacticalCard(
            containerColor = MidnightPitch.copy(alpha = 0.94f),
            borderColor = selected?.let { gradeColor(it.scoutGrade).copy(alpha = 0.55f) } ?: CardStroke,
            modifier = Modifier.weight(1f).fillMaxHeight(),
        ) {
            if (selected == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("اختر ناشئاً لعرض تقرير الكشافة", color = TextSecondary)
                }
            } else {
                val p = selected.player
                val gradeColor = gradeColor(selected.scoutGrade)
                val loanFee = if (p.potential >= 82) 2 else 1
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        PlayerAvatar(
                            name = p.name,
                            photoUrl = p.photoUrl,
                            size = 54.dp,
                            accentColor = gradeColor,
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(p.name, style = MaterialTheme.typography.titleLarge, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                text = "${p.group} (${p.posCode}) • ${p.age} سنة • قدم ${p.preferredFoot}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                            Text(
                                text = "السمة: ${p.trait.ifBlank { "موهبة صاعدة" }} • دفعة موسم ${selected.intakeSeason}",
                                style = MaterialTheme.typography.bodySmall,
                                color = BroadcastCyan,
                            )
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(gradeColor.copy(alpha = 0.2f))
                                .border(2.dp, gradeColor, CircleShape),
                        ) {
                            Text(
                                text = selected.scoutGrade,
                                fontFamily = ReadexProFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = gradeColor,
                            )
                        }
                    }

                    // Key Ratings Strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        MiniStatTile("القوة الحالية", "${p.rating}", RatingColor(p.rating), Modifier.weight(1f))
                        MiniStatTile("الإمكانية القصوى", "${p.potential}", PitchEmerald, Modifier.weight(1f))
                        MiniStatTile("الدقايق", "${p.minutesPlayed}", BroadcastCyan, Modifier.weight(1f))
                        MiniStatTile("القيمة المتوقعة", "${GameEngine.playerPrice(p)}م", ChampionGold, Modifier.weight(1f))
                    }

                    ThinProgressBar(
                        label = "تقدم التدريب نحو القوة ${p.rating + 1}",
                        value = selected.trainingProgress,
                        accentColor = PitchEmerald,
                    )

                    // Top Attributes Preview
                    val attrs = p.attributes.entries.take(6).toList()
                    if (attrs.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("أبرز القدرات", style = MaterialTheme.typography.labelLarge, color = ChampionGold)
                            attrs.chunked(2).forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    pair.forEach { (k, v) ->
                                        ThinProgressBar(
                                            label = k,
                                            value = v,
                                            accentColor = if (v >= 72) PitchEmerald else BroadcastCyan,
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                    if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    // Action Buttons
                    Spacer(modifier = Modifier.weight(1f, fill = true))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onPromote(p.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = PitchEmeraldDeep, contentColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("promote_youth_btn"),
                        ) {
                            Icon(Icons.Default.PersonAddAlt1, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("تصعيد للفريق الأول", style = MaterialTheme.typography.labelLarge)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { onLoan(p.id) },
                                border = BorderStroke(1.dp, BroadcastCyan),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = BroadcastCyan),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("loan_youth_btn"),
                            ) {
                                Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("إعارة (+${loanFee}م)", style = MaterialTheme.typography.labelMedium)
                            }
                            OutlinedButton(
                                onClick = { onRelease(p.id) },
                                border = BorderStroke(1.dp, AlertCrimson.copy(alpha = 0.7f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = AlertCrimson),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.height(48.dp).testTag("release_youth_btn"),
                            ) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "تسريح", modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("تسريح", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LoansTab(
    loans: List<LoanedPlayer>,
    onRecall: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (loans.isEmpty()) {
        TacticalCard(modifier = modifier.fillMaxWidth()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.SwapHoriz, contentDescription = null, tint = BroadcastCyan, modifier = Modifier.size(40.dp))
                    Text("مفيش لاعيبة معارين حالياً", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text("أعِر الناشئين أو شباب الفريق الأول ليكسبوا دقايق لعب ويتطوروا أسرع", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
        }
        return
    }

    TacticalCard(
        containerColor = MidnightPitch.copy(alpha = 0.90f),
        modifier = modifier.fillMaxWidth(),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(loans, key = { it.player.id }) { loan ->
                val p = loan.player
                val growth = p.rating - loan.startingRating
                val donePct = (((loan.totalMatches - loan.matchesRemaining).toFloat() / loan.totalMatches.coerceAtLeast(1)) * 100).toInt()
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, CardStroke),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        PlayerAvatar(name = p.name, photoUrl = p.photoUrl, size = 44.dp, accentColor = BroadcastCyan)
                        Column(modifier = Modifier.weight(1.3f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(p.name, style = MaterialTheme.typography.titleSmall, color = Color.White)
                                StatPill(if (loan.fromYouth) "ناشئ" else "الفريق الأول", if (loan.fromYouth) PitchEmerald else ChampionGold)
                            }
                            Text(
                                text = "مُعار إلى: ${loan.destinationClub} • ${p.posCode} • ${p.age} سنة • مقابل +${loan.feeReceived}م",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "القوة: ${loan.startingRating} → ${p.rating}",
                                    fontFamily = ReadexProFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = if (growth > 0) PitchEmerald else TextPrimary,
                                )
                                if (growth > 0) {
                                    Text("+$growth", color = PitchEmerald, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                            }
                            ThinProgressBar(
                                label = "متبقي ${loan.matchesRemaining} من ${loan.totalMatches} ماتش",
                                value = donePct,
                                accentColor = BroadcastCyan,
                            )
                        }
                        OutlinedButton(
                            onClick = { onRecall(p.id) },
                            border = BorderStroke(1.dp, WarnAmber),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = WarnAmber),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(48.dp).testTag("recall_loan_${p.id}"),
                        ) {
                            Icon(Icons.Default.Undo, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("استرجاع", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SeniorDevelopmentTab(
    youngSeniors: List<Pair<Int, Player>>,
    squadSize: Int,
    onLoanSenior: (Int) -> Unit,
    onOpenProfile: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (youngSeniors.isEmpty()) {
        TacticalCard(modifier = modifier.fillMaxWidth()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("مفيش لاعيبة تحت 23 سنة في الفريق الأول حالياً — صعّد ناشئين من الأكاديمية!", color = TextSecondary)
            }
        }
        return
    }

    TacticalCard(
        containerColor = MidnightPitch.copy(alpha = 0.90f),
        modifier = modifier.fillMaxWidth(),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            items(youngSeniors, key = { (_, p) -> p.id }) { (origIdx, p) ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, CardStroke),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onOpenProfile(origIdx) },
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        PlayerAvatar(name = p.name, photoUrl = p.photoUrl, size = 40.dp, accentColor = PitchEmerald)
                        Column(modifier = Modifier.weight(1.2f)) {
                            Text(p.name, style = MaterialTheme.typography.titleSmall, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                text = "${p.posCode} • ${p.age} سنة • ${p.minutesPlayed} دقيقة مشاركة",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Default.TrendingUp, contentDescription = null, tint = PitchEmerald, modifier = Modifier.size(16.dp))
                            Text(
                                text = "${p.rating} ↗ ${p.potential}",
                                fontFamily = ReadexProFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = PitchEmerald,
                            )
                        }
                        ThinProgressBar(
                            label = "خبرة التطور",
                            value = p.trainingXp,
                            accentColor = ChampionGold,
                            modifier = Modifier.weight(1f),
                        )
                        if (squadSize > 15) {
                            OutlinedButton(
                                onClick = { onLoanSenior(origIdx) },
                                border = BorderStroke(1.dp, BroadcastCyan.copy(alpha = 0.8f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = BroadcastCyan),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.height(48.dp).testTag("loan_senior_$origIdx"),
                            ) {
                                Text("إعارة", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniStatTile(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(VoidNavy.copy(alpha = 0.78f))
            .border(1.dp, CardStroke.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
            .padding(vertical = 6.dp, horizontal = 4.dp),
    ) {
        Text(
            text = value,
            fontFamily = ReadexProFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = color,
        )
        Text(
            text = label,
            fontSize = 9.sp,
            color = TextSecondary,
            maxLines = 1,
        )
    }
}

@Composable
private fun ThinProgressBar(
    label: String,
    value: Int,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val clamped = value.coerceIn(0, 100)
    val animated by animateFloatAsState(
        targetValue = clamped / 100f,
        animationSpec = tween(durationMillis = 360),
        label = "youthBar",
    )
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(label, fontSize = 10.sp, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                text = "$clamped%",
                fontFamily = ReadexProFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                color = accentColor,
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(VoidNavy.copy(alpha = 0.85f)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animated)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(4.dp))
                    .background(accentColor),
            )
        }
    }
}

@Composable
private fun gradeColor(grade: String): Color = when (grade) {
    "A+" -> ChampionGold
    "A" -> PitchEmerald
    "B+" -> BroadcastCyan
    "B" -> WarnAmber
    else -> TextSecondary
}
