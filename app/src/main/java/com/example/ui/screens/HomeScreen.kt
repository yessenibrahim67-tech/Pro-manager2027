package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.engine.GameConstants
import com.example.data.engine.GameEngine
import com.example.data.model.GameState
import com.example.ui.components.AnimatedMetricBar
import com.example.ui.components.ClubCrestOrLogo
import com.example.ui.components.FormBadgesRow
import com.example.ui.components.StatPill
import com.example.ui.components.TacticalCard
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.BroadcastCyan
import com.example.ui.theme.CardStroke
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceElevated
import com.example.ui.theme.ChampionGold
import com.example.ui.theme.MidnightPitch
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.PitchEmeraldDark
import com.example.ui.theme.PitchEmeraldDeep
import com.example.ui.theme.ReadexProFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidNavy
import com.example.ui.theme.WarnAmber
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    game: GameState,
    onContinue: () -> Unit,
    onPlayMatch: () -> Unit,
    onOpenInbox: () -> Unit,
    onOpenSquad: () -> Unit,
    onOpenStandings: () -> Unit,
    onNextSeason: () -> Unit,
    onNewCareer: () -> Unit,
    slotsCount: Int = 1,
    onOpenLoadSlots: () -> Unit = {},
    onOpenClubHub: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    if (game.isFired) {
        FiredCard(onNewCareer = onNewCareer, modifier = modifier)
        return
    }

    val mine = game.myTeam
    val table = GameEngine.standings(game)
    val myRank = table.indexOfFirst { it.id == mine.id } + 1
    val rivalTeam = GameEngine.rival(game)
    val myStrength = GameEngine.strength(mine, game).roundToInt()
    val rivalStrength = GameEngine.strength(rivalTeam, game).roundToInt()
    val squadVal = GameEngine.squadValue(mine)
    val formationName = GameConstants.FORMATIONS[game.formationIndex].name
    val tacticSummary = GameEngine.currentTactic(game)
    val injuredCount = mine.players.count { it.outMatches > 0 }
    val tiredStarters = mine.players.take(11).count { it.fitness < 75 }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Hero Club Banner
        TacticalCard(
            containerColor = Color.Transparent,
            borderColor = Color(mine.colorHex).copy(alpha = 0.6f),
            borderWidth = 1.5.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(mine.colorHex).copy(alpha = 0.30f),
                                MidnightPitch.copy(alpha = 0.92f),
                                CardSurface.copy(alpha = 0.92f),
                            )
                        )
                    )
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    ClubCrestOrLogo(
                        clubIndex = mine.id,
                        clubColorHex = mine.colorHex,
                        clubName = mine.club,
                        logoUrl = mine.logoUrl,
                        size = 64.dp,
                    )
                    Column {
                        Text(
                            text = mine.club,
                            style = MaterialTheme.typography.headlineLarge,
                            color = Color.White,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            StatPill(
                                text = "الموسم ${game.season}",
                                accentColor = BroadcastCyan,
                            )
                            StatPill(
                                text = "المركز $myRank",
                                accentColor = ChampionGold,
                            )
                            StatPill(
                                text = "$formationName • ${tacticSummary.mentalityName}",
                                accentColor = PitchEmerald,
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    HeroStatChip(title = "قوة الفريق", value = "$myStrength", color = PitchEmerald)
                    HeroStatChip(title = "قيمة الفريق", value = "$squadVal م", color = ChampionGold)
                    HeroStatChip(title = "الميزانية", value = "${game.money} م", color = BroadcastCyan)
                }
            }
        }

        // Quick Main Actions: درب نادي جديد + تحميل النادي (9 مساحات) + النادي والمهام
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Button(
                onClick = onNewCareer,
                colors = ButtonDefaults.buttonColors(containerColor = PitchEmeraldDeep, contentColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("home_new_club_button"),
            ) {
                Icon(Icons.Default.AddCircleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("درب نادي جديد", style = MaterialTheme.typography.labelLarge, maxLines = 1)
            }
            OutlinedButton(
                onClick = onOpenLoadSlots,
                border = androidx.compose.foundation.BorderStroke(1.dp, ChampionGold.copy(alpha = 0.8f)),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = CardSurface.copy(alpha = 0.9f), contentColor = ChampionGold),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("home_load_club_button"),
            ) {
                Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("تحميل النادي ($slotsCount/9)", style = MaterialTheme.typography.labelLarge, maxLines = 1)
            }
            OutlinedButton(
                onClick = onOpenClubHub,
                border = androidx.compose.foundation.BorderStroke(1.dp, BroadcastCyan.copy(alpha = 0.7f)),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = CardSurface.copy(alpha = 0.9f), contentColor = BroadcastCyan),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("home_club_hub_button"),
            ) {
                Icon(Icons.Default.AccountBalance, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("النادي والمهام", style = MaterialTheme.typography.labelLarge, maxLines = 1)
            }
        }

        // Main Dashboard Grid: 2 Columns in Landscape
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Column 1 (Right in RTL): Next Match / Season End + Quick Alerts
            Column(
                modifier = Modifier.weight(1.3f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (!game.isSeasonFinished) {
                    // Versus Card
                    TacticalCard(
                        borderColor = PitchEmerald.copy(alpha = 0.65f),
                        borderWidth = 1.5.dp,
                        containerColor = CardSurface.copy(alpha = 0.94f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "الماتش الجاي",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PitchEmerald,
                                )
                                StatPill(
                                    text = "الجولة ${game.round + 1} من ${game.totalRounds}",
                                    accentColor = ChampionGold,
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceEvenly,
                            ) {
                                VersusClubSide(
                                    clubId = mine.id,
                                    clubName = mine.club,
                                    colorHex = mine.colorHex,
                                    logoUrl = mine.logoUrl,
                                    strength = myStrength,
                                    isMine = true,
                                    modifier = Modifier.weight(1f),
                                )
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(horizontal = 8.dp),
                                ) {
                                    Text(
                                        text = "VS",
                                        fontFamily = ReadexProFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 28.sp,
                                        color = ChampionGold,
                                    )
                                    Text(
                                        text = game.leagueName.take(18),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary,
                                        maxLines = 1,
                                    )
                                }
                                VersusClubSide(
                                    clubId = rivalTeam.id,
                                    clubName = rivalTeam.club,
                                    colorHex = rivalTeam.colorHex,
                                    logoUrl = rivalTeam.logoUrl,
                                    strength = rivalStrength,
                                    isMine = false,
                                    modifier = Modifier.weight(1f),
                                )
                            }

                            val daysLeft = (game.nextMatchDay - game.currentDay).coerceAtLeast(0)
                            val hasPendingDecision = game.pendingActionInboxCount > 0
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Button(
                                    onClick = onContinue,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = when {
                                            hasPendingDecision -> AlertCrimson
                                            game.isMatchDay -> PitchEmeraldDeep
                                            else -> BroadcastCyan
                                        },
                                        contentColor = if (hasPendingDecision || game.isMatchDay) Color.White else VoidNavy,
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1.3f)
                                        .height(52.dp)
                                        .testTag("home_continue_button"),
                                ) {
                                    Icon(
                                        imageVector = when {
                                            hasPendingDecision -> Icons.Default.PriorityHigh
                                            game.isMatchDay -> Icons.Default.SportsSoccer
                                            else -> Icons.Default.FastForward
                                        },
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = when {
                                            hasPendingDecision -> "قرار مطلوب (${game.pendingActionInboxCount})"
                                            game.isMatchDay -> "العب الجولة ${game.round + 1}"
                                            else -> "استمرار (باقي $daysLeft يوم)"
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                    )
                                }

                                if (!game.isMatchDay) {
                                    OutlinedButton(
                                        onClick = onPlayMatch,
                                        border = androidx.compose.foundation.BorderStroke(1.dp, PitchEmerald),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .weight(0.75f)
                                            .height(52.dp)
                                            .testTag("play_match_button"),
                                    ) {
                                        Text(
                                            text = "العب الآن",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = PitchEmerald,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // Season Finished Celebration Card
                    val champion = table.first()
                    val isChampion = champion.id == mine.id
                    TacticalCard(
                        borderColor = ChampionGold,
                        borderWidth = 2.dp,
                        containerColor = if (isChampion) Color(0xFF2B2410) else CardSurface,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = "البطل",
                                tint = ChampionGold,
                                modifier = Modifier.size(48.dp),
                            )
                            Text(
                                text = if (isChampion) "🏆 مبروك! إنت بطل الدوري!" else "انتهى الموسم ${game.season}",
                                style = MaterialTheme.typography.headlineMedium,
                                color = ChampionGold,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = "البطل: ${champion.club}  •  مركزك: $myRank (${mine.points} نقطة)",
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextPrimary,
                            )
                            Button(
                                onClick = onNextSeason,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ChampionGold,
                                    contentColor = VoidNavy,
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("next_season_button"),
                            ) {
                                Icon(Icons.Default.Replay, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "ابدأ الموسم ${game.season + 1}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }

                // Quick Touch Row & Alerts
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    TacticalCard(
                        onClick = onOpenSquad,
                        containerColor = CardSurfaceElevated.copy(alpha = 0.88f),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_squad_shortcut"),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(Icons.Default.Groups, contentDescription = null, tint = PitchEmerald)
                            Column {
                                Text("التشكيلة والتكتيك", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Text(
                                    text = "خطة $formationName • تبديل اللاعيبة",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                )
                            }
                        }
                    }

                    TacticalCard(
                        onClick = onOpenStandings,
                        containerColor = CardSurfaceElevated.copy(alpha = 0.88f),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_table_shortcut"),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(Icons.Default.Leaderboard, contentDescription = null, tint = ChampionGold)
                            Column {
                                Text("الترتيب والهدافين", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Text(
                                    text = "المركز $myRank • ${mine.points} نقطة",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                )
                            }
                        }
                    }
                }

                if (injuredCount > 0 || tiredStarters > 0) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (injuredCount > 0) {
                            AlertBanner(
                                icon = Icons.Default.LocalHospital,
                                text = "$injuredCount مصاب/موقوف",
                                color = AlertCrimson,
                                onClick = onOpenSquad,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (tiredStarters > 0) {
                            AlertBanner(
                                icon = Icons.Default.Warning,
                                text = "$tiredStarters أساسيين مرهقين",
                                color = WarnAmber,
                                onClick = onOpenSquad,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                // Interactive Inbox Preview Card
                TacticalCard(
                    onClick = onOpenInbox,
                    borderColor = if (game.pendingActionInboxCount > 0) AlertCrimson.copy(alpha = 0.7f) else CardStroke,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_inbox_card"),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(Icons.Default.Email, contentDescription = null, tint = BroadcastCyan, modifier = Modifier.size(18.dp))
                                Text("البريد الوارد", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (game.pendingActionInboxCount > 0) {
                                    StatPill("${game.pendingActionInboxCount} قرار", accentColor = AlertCrimson)
                                } else if (game.unreadInboxCount > 0) {
                                    StatPill("${game.unreadInboxCount} جديدة", accentColor = PitchEmerald)
                                }
                                Text("فتح ‹", style = MaterialTheme.typography.bodySmall, color = PitchEmerald)
                            }
                        }
                        if (game.inbox.isEmpty()) {
                            Text("لا توجد رسايل جديدة", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        } else {
                            game.inbox.take(2).forEach { msg ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(VoidNavy.copy(alpha = 0.65f))
                                        .padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = msg.title,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = if (!msg.isRead) FontWeight.Bold else FontWeight.Normal,
                                        color = if (msg.requiresAction && msg.resolvedLabel.isEmpty()) ChampionGold else TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Text(
                                        text = msg.sender,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontSize = 10.sp,
                                        color = TextSecondary,
                                    )
                                }
                            }
                        }
                    }
                }

                // Latest News Strip
                TacticalCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(Icons.Default.Newspaper, contentDescription = null, tint = BroadcastCyan)
                        Text(
                            text = game.news.firstOrNull() ?: "لا توجد أخبار جديدة",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            // Column 2 (Left in RTL): Board Trust, Morale, Form & Mini League Table
            Column(
                modifier = Modifier.weight(0.95f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                TacticalCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("حالة النادي", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            StatPill(
                                text = "الهدف: أول ${game.seasonObjective}",
                                accentColor = ChampionGold,
                            )
                        }
                        AnimatedMetricBar(label = "ثقة الإدارة", value = game.trust)
                        AnimatedMetricBar(label = "معنويات الفريق", value = game.morale)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("آخر 5 ماتشات", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            FormBadgesRow(form = game.recentForm)
                        }
                        // Season progress bar
                        val pct = ((game.round.toFloat() / game.totalRounds.coerceAtLeast(1)) * 100).roundToInt()
                        AnimatedMetricBar(label = "تقدم الموسم (${game.round}/${game.totalRounds})", value = pct)
                    }
                }

                // Mini Standings around player club
                TacticalCard(
                    onClick = onOpenStandings,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("موقعك في الجدول", style = MaterialTheme.typography.titleMedium, color = ChampionGold)
                            Text("عرض الكل ‹", style = MaterialTheme.typography.bodySmall, color = PitchEmerald)
                        }
                        val myIdx = myRank - 1
                        val startIdx = max(0, min(myIdx - 1, table.size - 3))
                        val endIdx = min(table.size, startIdx + 3)
                        for (k in startIdx until endIdx) {
                            val rowTeam = table[k]
                            val isMine = rowTeam.id == mine.id
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isMine) PitchEmeraldDark else VoidNavy.copy(alpha = 0.55f))
                                    .border(
                                        width = if (isMine) 1.dp else 0.dp,
                                        color = if (isMine) PitchEmerald else Color.Transparent,
                                        shape = RoundedCornerShape(10.dp),
                                    )
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = "${k + 1}",
                                        fontFamily = ReadexProFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = if (k == 0) ChampionGold else TextSecondary,
                                        modifier = Modifier.width(18.dp),
                                    )
                                    ClubCrestOrLogo(
                                        clubIndex = rowTeam.id,
                                        clubColorHex = rowTeam.colorHex,
                                        clubName = rowTeam.club,
                                        logoUrl = rowTeam.logoUrl,
                                        size = 24.dp,
                                    )
                                    Text(
                                        text = rowTeam.club,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isMine) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isMine) PitchEmerald else TextPrimary,
                                        maxLines = 1,
                                    )
                                }
                                Text(
                                    text = "${rowTeam.points} ن",
                                    fontFamily = ReadexProFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = ChampionGold,
                                    fontSize = 13.sp,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroStatChip(title: String, value: String, color: Color) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(VoidNavy.copy(alpha = 0.78f))
            .border(1.dp, color.copy(alpha = 0.38f), RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
        Text(
            text = value,
            fontFamily = ReadexProFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp,
            color = color,
        )
        Text(
            text = title,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
        )
    }
}

@Composable
private fun VersusClubSide(
    clubId: Int,
    clubName: String,
    colorHex: Long,
    logoUrl: String,
    strength: Int,
    isMine: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier,
    ) {
        ClubCrestOrLogo(
            clubIndex = clubId,
            clubColorHex = colorHex,
            clubName = clubName,
            logoUrl = logoUrl,
            size = 62.dp,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = clubName,
            style = MaterialTheme.typography.titleMedium,
            color = if (isMine) PitchEmerald else TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(2.dp))
        StatPill(
            text = "قوة $strength",
            accentColor = if (isMine) PitchEmerald else BroadcastCyan,
        )
    }
}

@Composable
private fun AlertBanner(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TacticalCard(
        onClick = onClick,
        containerColor = color.copy(alpha = 0.14f),
        borderColor = color.copy(alpha = 0.6f),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
            Text(text = text, style = MaterialTheme.typography.labelMedium, color = color, maxLines = 1)
        }
    }
}

@Composable
private fun FiredCard(onNewCareer: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
    ) {
        TacticalCard(
            borderColor = AlertCrimson,
            borderWidth = 2.dp,
            modifier = Modifier.fillMaxWidth(0.6f),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(28.dp),
            ) {
                Text(
                    text = "تمت إقالتك",
                    style = MaterialTheme.typography.displayMedium,
                    color = AlertCrimson,
                )
                Text(
                    text = "مجلس الإدارة فقد الثقة فيك بسبب النتائج. ابدأ مسيرة جديدة وحقق اللقب!",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                )
                Button(
                    onClick = onNewCareer,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PitchEmeraldDeep,
                        contentColor = Color.White,
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.height(50.dp),
                ) {
                    Text("ابدأ مسيرة جديدة", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}
