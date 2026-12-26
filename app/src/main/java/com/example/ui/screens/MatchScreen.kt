package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.R
import com.example.data.model.LiveMatchSession
import com.example.data.model.MatchEvent
import com.example.data.model.MatchEventKind
import com.example.data.model.MatchPhase
import com.example.data.model.Player
import com.example.data.engine.GameConstants
import com.example.data.engine.GameEngine
import com.example.ui.components.AtmosphericBackdrop
import com.example.ui.components.ClubCrestOrLogo
import com.example.ui.components.FitnessColor
import com.example.ui.components.RatingColor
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
import com.example.ui.theme.PitchEmeraldDeep
import com.example.ui.theme.ReadexProFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidNavy
import com.example.ui.theme.WarnAmber

@Composable
fun MatchScreen(
    session: LiveMatchSession,
    myPlayers: List<Player>,
    onKickoff: () -> Unit,
    onOpenSquad: () -> Unit,
    onCycleSpeed: () -> Unit,
    onSkipPhase: () -> Unit,
    onPauseLoop: () -> Unit,
    onResumeLoop: () -> Unit,
    onMakeLiveSub: (outStarterIdx: Int, inBenchIdx: Int) -> Unit,
    onChangeLiveMentality: (Int) -> Unit,
    onSubTired: () -> Unit,
    onHalftimeTalk: (Int) -> Unit,
    onAnswerPress: (questionId: String, answerId: String) -> Unit,
    onFinishHome: () -> Unit,
    onFinishTable: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        AtmosphericBackdrop(
            drawableRes = R.drawable.img_stadium_night_1798277259593,
            contentDescription = "أرضية الملعب",
            scrimAlpha = 0.80f,
        )

        when (session.phase) {
            MatchPhase.PREVIEW -> MatchPreviewView(session, onKickoff, onOpenSquad, onFinishHome)
            MatchPhase.FIRST_HALF, MatchPhase.SECOND_HALF -> LiveMatchFeedView(
                session = session,
                myPlayers = myPlayers,
                onCycleSpeed = onCycleSpeed,
                onSkipPhase = onSkipPhase,
                onPauseLoop = onPauseLoop,
                onResumeLoop = onResumeLoop,
                onMakeLiveSub = onMakeLiveSub,
                onChangeLiveMentality = onChangeLiveMentality,
            )
            MatchPhase.HALFTIME -> HalftimeView(
                session = session,
                onSubTired = onSubTired,
                onHalftimeTalk = onHalftimeTalk,
            )
            MatchPhase.FULL_TIME -> FullTimeView(
                session = session,
                onAnswerPress = onAnswerPress,
                onFinishHome = onFinishHome,
                onFinishTable = onFinishTable,
            )
        }
    }
}

@Composable
private fun MatchPreviewView(
    session: LiveMatchSession,
    onKickoff: () -> Unit,
    onOpenSquad: () -> Unit,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = "يوم الماتش",
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color.White,
                )
                Text(
                    text = "الجولة ${session.roundNumber} من الدوري",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PitchEmerald,
                )
            }
            OutlinedButton(
                onClick = onBack,
                border = BorderStroke(1.dp, CardStroke),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(48.dp),
            ) {
                Text("رجوع", color = TextSecondary)
            }
        }

        // Big Matchup Broadcast Card
        TacticalCard(
            borderColor = PitchEmerald.copy(alpha = 0.7f),
            borderWidth = 1.5.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(session.homeColorHex).copy(alpha = 0.25f),
                                MidnightPitch.copy(alpha = 0.94f),
                                Color(session.awayColorHex).copy(alpha = 0.25f),
                            )
                        )
                    )
                    .padding(vertical = 20.dp, horizontal = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    ClubCrestOrLogo(session.homeTeamId, session.homeColorHex, session.homeTeamName, session.homeLogoUrl, size = 72.dp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(session.homeTeamName, style = MaterialTheme.typography.headlineMedium, color = Color.White)
                    StatPill(text = "قوة ${session.homeStrength}", accentColor = PitchEmerald)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "VS",
                        fontFamily = ReadexProFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 36.sp,
                        color = ChampionGold,
                    )
                    Text(
                        text = "استحواذ متوقع ${session.possessionHome}% - ${100 - session.possessionHome}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    ClubCrestOrLogo(session.awayTeamId, session.awayColorHex, session.awayTeamName, session.awayLogoUrl, size = 72.dp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(session.awayTeamName, style = MaterialTheme.typography.headlineMedium, color = Color.White)
                    StatPill(text = "قوة ${session.awayStrength}", accentColor = BroadcastCyan)
                }
            }
        }

        // Advice & Dangerous Opponents Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            TacticalCard(modifier = Modifier.weight(1f)) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text("نصيحة المساعد", style = MaterialTheme.typography.titleMedium, color = PitchEmerald)
                    Text(
                        text = session.assistantAdvice,
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextPrimary,
                    )
                }
            }

            TacticalCard(modifier = Modifier.weight(1.3f)) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = ChampionGold, modifier = Modifier.size(18.dp))
                        Text("أخطر لاعيبة المنافس", style = MaterialTheme.typography.titleMedium, color = ChampionGold)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        session.dangerousOpponents.forEach { p ->
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(VoidNavy.copy(alpha = 0.75f))
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = p.name,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = "${p.rating}",
                                    fontFamily = ReadexProFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = ChampionGold,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Button(
                onClick = onKickoff,
                colors = ButtonDefaults.buttonColors(containerColor = PitchEmeraldDeep, contentColor = Color.White),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1.5f)
                    .height(56.dp)
                    .testTag("kickoff_button"),
            ) {
                Icon(Icons.Default.SportsSoccer, contentDescription = null, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("ابدأ الماتش", style = MaterialTheme.typography.titleLarge)
            }

            OutlinedButton(
                onClick = onOpenSquad,
                border = BorderStroke(1.dp, BroadcastCyan),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = BroadcastCyan),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),
            ) {
                Text("عدّل التكتيك والتشكيلة", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun LiveMatchFeedView(
    session: LiveMatchSession,
    myPlayers: List<Player>,
    onCycleSpeed: () -> Unit,
    onSkipPhase: () -> Unit,
    onPauseLoop: () -> Unit,
    onResumeLoop: () -> Unit,
    onMakeLiveSub: (Int, Int) -> Unit,
    onChangeLiveMentality: (Int) -> Unit,
) {
    var showSubDialog by remember { mutableStateOf(false) }
    var outIdx by remember { mutableIntStateOf(1) }
    var inIdx by remember { mutableIntStateOf(11) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Live Scoreboard Header
        TacticalCard(
            borderColor = PitchEmerald.copy(alpha = 0.7f),
            borderWidth = 1.5.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MidnightPitch.copy(alpha = 0.94f))
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    // Home
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        ClubCrestOrLogo(session.homeTeamId, session.homeColorHex, session.homeTeamName, session.homeLogoUrl, size = 48.dp)
                        Text(
                            text = session.homeTeamName,
                            style = MaterialTheme.typography.titleLarge,
                            color = if (session.mySideIndex == 0) PitchEmerald else Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    // Score + Clock
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Text(
                                text = "${session.homeGoals}",
                                fontFamily = ReadexProFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 38.sp,
                                color = Color.White,
                            )
                            Text(
                                text = "-",
                                fontFamily = ReadexProFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 30.sp,
                                color = TextSecondary,
                            )
                            Text(
                                text = "${session.awayGoals}",
                                fontFamily = ReadexProFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 38.sp,
                                color = Color.White,
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(AlertCrimson.copy(alpha = 0.2f))
                                .padding(horizontal = 10.dp, vertical = 2.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(AlertCrimson)
                            )
                            Text(
                                text = "${if (session.phase == MatchPhase.FIRST_HALF) "الشوط الأول" else "الشوط الثاني"}  •  د ${session.currentMinute}'",
                                fontFamily = ReadexProFontFamily,
                                fontSize = 12.sp,
                                color = AlertCrimson,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }

                    // Away
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = session.awayTeamName,
                            style = MaterialTheme.typography.titleLarge,
                            color = if (session.mySideIndex == 1) PitchEmerald else Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.End,
                        )
                        ClubCrestOrLogo(session.awayTeamId, session.awayColorHex, session.awayTeamName, session.awayLogoUrl, size = 48.dp)
                    }
                }

                // Live Stats Bars
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Text(
                        text = "تسديدات: ${session.homeShots}",
                        fontFamily = ReadexProFontFamily,
                        fontSize = 12.sp,
                        color = TextSecondary,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("استحواذ ${session.possessionHome}%", fontSize = 11.sp, color = PitchEmerald)
                            Text("${100 - session.possessionHome}%", fontSize = 11.sp, color = BroadcastCyan)
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(4.dp)),
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(session.possessionHome.toFloat())
                                    .fillMaxHeight()
                                    .background(PitchEmerald)
                            )
                            Box(
                                modifier = Modifier
                                    .weight((100 - session.possessionHome).toFloat())
                                    .fillMaxHeight()
                                    .background(BroadcastCyan)
                            )
                        }
                    }
                    Text(
                        text = "تسديدات: ${session.awayShots}",
                        fontFamily = ReadexProFontFamily,
                        fontSize = 12.sp,
                        color = TextSecondary,
                    )
                }
            }
        }

        // Goal Celebration Flash Banner
        AnimatedVisibility(
            visible = session.lastGoalBanner != null,
            enter = fadeIn() + scaleIn(),
            exit = fadeOut(),
        ) {
            session.lastGoalBanner?.let { bannerText ->
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.horizontalGradient(listOf(PitchEmeraldDeep, ChampionGold.copy(alpha = 0.85f), PitchEmeraldDeep)))
                        .padding(vertical = 10.dp),
                ) {
                    Text(
                        text = bannerText,
                        style = MaterialTheme.typography.titleLarge,
                        color = VoidNavy,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }

        // Commentary Feed + Speed Controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            TacticalCard(
                containerColor = MidnightPitch.copy(alpha = 0.90f),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                ) {
                    Text(
                        text = "التعليق المباشر",
                        style = MaterialTheme.typography.titleMedium,
                        color = ChampionGold,
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    if (session.feed.isEmpty()) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            Text("صافرة البداية... الهجمة الأولى في الطريق", color = TextSecondary)
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            items(session.feed) { event ->
                                MatchEventRow(event = event, isMySide = event.sideIndex == session.mySideIndex)
                            }
                        }
                    }
                }
            }

            // Right control bar for speed, skip, live subs & live tactical shifts
            Column(
                modifier = Modifier
                    .width(196.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CardSurfaceElevated,
                    border = BorderStroke(1.dp, BroadcastCyan),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onCycleSpeed)
                        .testTag("match_speed_button"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(Icons.Default.FastForward, contentDescription = null, tint = BroadcastCyan, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "السرعة: ${session.speedMultiplier}x",
                            fontFamily = ReadexProFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = BroadcastCyan,
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ChampionGold.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, ChampionGold),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onSkipPhase)
                        .testTag("match_skip_button"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(Icons.Default.SkipNext, contentDescription = null, tint = ChampionGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (session.phase == MatchPhase.FIRST_HALF) "نهاية الشوط" else "صافرة النهاية",
                            style = MaterialTheme.typography.labelLarge,
                            color = ChampionGold,
                        )
                    }
                }

                val subsLeft = (session.maxSubs - session.subsUsed).coerceAtLeast(0)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (subsLeft > 0) PitchEmeraldDeep else CardSurface,
                    border = BorderStroke(1.dp, if (subsLeft > 0) PitchEmerald else CardStroke),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(enabled = subsLeft > 0 && myPlayers.size > 11) {
                            onPauseLoop()
                            outIdx = (1 until minOf(11, myPlayers.size)).minByOrNull { myPlayers[it].fitness } ?: 1
                            inIdx = (11 until myPlayers.size).firstOrNull { myPlayers[it].outMatches == 0 } ?: 11
                            showSubDialog = true
                        }
                        .testTag("match_live_sub_button"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(Icons.Default.SwapHoriz, contentDescription = null, tint = if (subsLeft > 0) Color.White else TextSecondary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "تبديل مباشر ($subsLeft/${session.maxSubs})",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (subsLeft > 0) Color.White else TextSecondary,
                        )
                    }
                }

                // FM+ Quick Live Tactics Presets (all 5 mentality tiers)
                TacticalCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Text("تكتيك مباشر سريع", style = MaterialTheme.typography.labelSmall, color = ChampionGold, fontWeight = FontWeight.Bold)
                        val quickRows = listOf(
                            listOf(0 to "تقفيل دفاعي", 1 to "مرتدات سريعة"),
                            listOf(3 to "ضغط عالي", 4 to "كل الهجوم"),
                        )
                        quickRows.forEach { pair ->
                            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
                                pair.forEach { (mIdx, label) ->
                                    val active = session.liveMentalityIndex == mIdx
                                    val accent = when (mIdx) {
                                        0, 1 -> BroadcastCyan
                                        3 -> WarnAmber
                                        else -> AlertCrimson
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (active) accent.copy(alpha = 0.24f) else VoidNavy.copy(alpha = 0.7f),
                                        border = BorderStroke(1.dp, if (active) accent else CardStroke),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { onChangeLiveMentality(mIdx) }
                                            .testTag("live_mentality_$mIdx"),
                                    ) {
                                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                                            Text(
                                                text = label,
                                                fontSize = 10.sp,
                                                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                                color = if (active) accent else TextSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        val balActive = session.liveMentalityIndex == 2
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (balActive) PitchEmerald.copy(alpha = 0.24f) else VoidNavy.copy(alpha = 0.7f),
                            border = BorderStroke(1.dp, if (balActive) PitchEmerald else CardStroke),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onChangeLiveMentality(2) }
                                .testTag("live_mentality_2"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "توازن وتحكم بالكرة",
                                    fontSize = 11.sp,
                                    fontWeight = if (balActive) FontWeight.Bold else FontWeight.Normal,
                                    color = if (balActive) PitchEmerald else TextSecondary,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }

                if (session.halftimeTalkApplied.isNotEmpty()) {
                    TacticalCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("توجيه الشوط الثاني", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Text(session.halftimeTalkApplied, style = MaterialTheme.typography.labelLarge, color = PitchEmerald)
                        }
                    }
                }
            }
        }
    }

    if (showSubDialog) {
        AlertDialog(
            onDismissRequest = {
                showSubDialog = false
                onResumeLoop()
            },
            containerColor = MidnightPitch,
            title = { Text("تبديل مباشر أثناء الماتش", color = PitchEmerald) },
            text = {
                Row(
                    modifier = Modifier.fillMaxWidth().height(260.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("خروج (الأساسيين)", style = MaterialTheme.typography.labelMedium, color = AlertCrimson)
                        Spacer(modifier = Modifier.height(4.dp))
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            items((0 until minOf(11, myPlayers.size)).toList()) { idx ->
                                val p = myPlayers[idx]
                                val active = idx == outIdx
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (active) AlertCrimson.copy(alpha = 0.25f) else CardSurface)
                                        .border(1.dp, if (active) AlertCrimson else CardStroke, RoundedCornerShape(8.dp))
                                        .clickable { outIdx = idx }
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(GameEngine.shortName(p.name), fontSize = 11.sp, color = TextPrimary, maxLines = 1, modifier = Modifier.weight(1f))
                                    Text("${p.fitness}%", fontSize = 10.sp, color = FitnessColor(p.fitness, false))
                                }
                            }
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("دخول (البدلاء)", style = MaterialTheme.typography.labelMedium, color = PitchEmerald)
                        Spacer(modifier = Modifier.height(4.dp))
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            items((11 until myPlayers.size).toList()) { idx ->
                                val p = myPlayers[idx]
                                val disabled = p.outMatches > 0
                                val active = idx == inIdx
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (active) PitchEmerald.copy(alpha = 0.25f) else CardSurface)
                                        .border(1.dp, if (active) PitchEmerald else CardStroke, RoundedCornerShape(8.dp))
                                        .clickable(enabled = !disabled) { inIdx = idx }
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(GameEngine.shortName(p.name), fontSize = 11.sp, color = if (disabled) TextSecondary else TextPrimary, maxLines = 1, modifier = Modifier.weight(1f))
                                    Text("${p.rating}", fontSize = 10.sp, color = RatingColor(p.rating))
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onMakeLiveSub(outIdx, inIdx)
                        showSubDialog = false
                        onResumeLoop()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PitchEmeraldDeep, contentColor = Color.White),
                ) {
                    Text("نفّذ التبديل")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showSubDialog = false
                    onResumeLoop()
                }) {
                    Text("إلغاء", color = TextSecondary)
                }
            },
        )
    }
}

@Composable
private fun MatchEventRow(event: MatchEvent, isMySide: Boolean) {
    val (accent, badge) = when (event.kind) {
        MatchEventKind.GOAL -> PitchEmerald to "⚽"
        MatchEventKind.SAVE -> BroadcastCyan to "🧤"
        MatchEventKind.WOODWORK -> WarnAmber to "💥"
        MatchEventKind.MISS -> TextSecondary to "😱"
        MatchEventKind.YELLOW_CARD -> ChampionGold to "🟨"
        MatchEventKind.BUILD_UP -> CardStroke to "▸"
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (event.kind == MatchEventKind.GOAL) PitchEmerald.copy(alpha = 0.16f)
                else CardSurface.copy(alpha = 0.85f)
            )
            .border(
                width = if (event.kind == MatchEventKind.GOAL) 1.5.dp else 0.dp,
                color = if (event.kind == MatchEventKind.GOAL) PitchEmerald else Color.Transparent,
                shape = RoundedCornerShape(10.dp),
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = "د ${event.minute}",
            fontFamily = ReadexProFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = accent,
            modifier = Modifier.width(42.dp),
        )
        Text(badge, fontSize = 16.sp)
        Text(
            text = event.commentary,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (event.kind == MatchEventKind.GOAL) FontWeight.Bold else FontWeight.Normal,
            color = if (event.kind == MatchEventKind.GOAL) Color.White else if (isMySide) TextPrimary else TextSecondary,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun HalftimeView(
    session: LiveMatchSession,
    onSubTired: () -> Unit,
    onHalftimeTalk: (Int) -> Unit,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
    ) {
        TacticalCard(
            borderColor = ChampionGold,
            borderWidth = 2.dp,
            modifier = Modifier.fillMaxWidth(0.82f),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.padding(24.dp),
            ) {
                StatPill(text = "استراحة الشوطين", accentColor = ChampionGold)
                Text(
                    text = "${session.homeTeamName}  ${session.homeGoals} - ${session.awayGoals}  ${session.awayTeamName}",
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color.White,
                )
                Text(
                    text = "هتقول إيه للاعيبة قبل الشوط الثاني؟",
                    style = MaterialTheme.typography.titleMedium,
                    color = PitchEmerald,
                )

                if (session.halftimeSubNote.isNotEmpty()) {
                    StatPill(text = session.halftimeSubNote, accentColor = PitchEmerald)
                }

                // Exact Godot 4 halftime choices
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onSubTired,
                        enabled = !session.halftimeSubUsed,
                        border = BorderStroke(1.dp, if (session.halftimeSubUsed) CardStroke else BroadcastCyan),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("halftime_sub_button"),
                    ) {
                        Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (session.halftimeSubUsed) "تم التبديل" else "بدّل أكتر لاعب تعبان",
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                        )
                    }

                    Button(
                        onClick = { onHalftimeTalk(0) },
                        colors = ButtonDefaults.buttonColors(containerColor = AlertCrimson, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("halftime_attack_button"),
                    ) {
                        Icon(Icons.Default.LocalFireDepartment, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("اضغطوا وهاجموا", style = MaterialTheme.typography.labelLarge)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = { onHalftimeTalk(1) },
                        colors = ButtonDefaults.buttonColors(containerColor = BroadcastCyan, contentColor = VoidNavy),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("halftime_defend_button"),
                    ) {
                        Icon(Icons.Default.Shield, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("اقفلوا ورا", style = MaterialTheme.typography.labelLarge)
                    }

                    Button(
                        onClick = { onHalftimeTalk(2) },
                        colors = ButtonDefaults.buttonColors(containerColor = PitchEmeraldDeep, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("halftime_continue_button"),
                    ) {
                        Icon(Icons.Default.ThumbUp, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("كملوا كده", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun FullTimeView(
    session: LiveMatchSession,
    onAnswerPress: (questionId: String, answerId: String) -> Unit,
    onFinishHome: () -> Unit,
    onFinishTable: () -> Unit,
) {
    val myGoals = if (session.mySideIndex == 0) session.homeGoals else session.awayGoals
    val oppGoals = if (session.mySideIndex == 0) session.awayGoals else session.homeGoals
    val resultColor = when {
        myGoals > oppGoals -> PitchEmerald
        myGoals == oppGoals -> ChampionGold
        else -> AlertCrimson
    }
    val resultLabel = when {
        myGoals > oppGoals -> "فوز مستحق!"
        myGoals == oppGoals -> "تعادل"
        else -> "خسارة"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Final Score Banner
        TacticalCard(
            borderColor = resultColor,
            borderWidth = 2.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MidnightPitch.copy(alpha = 0.94f))
                    .padding(horizontal = 22.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    StatPill(text = "صافرة النهاية • $resultLabel", accentColor = resultColor)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${session.homeTeamName}  ${session.homeGoals} - ${session.awayGoals}  ${session.awayTeamName}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatPill(
                        text = "المعنويات ${if (session.moraleDelta >= 0) "+${session.moraleDelta}" else "${session.moraleDelta}"}",
                        accentColor = if (session.moraleDelta >= 0) PitchEmerald else AlertCrimson,
                    )
                    StatPill(
                        text = "الثقة ${if (session.trustDelta >= 0) "+${session.trustDelta}" else "${session.trustDelta}"}",
                        accentColor = if (session.trustDelta >= 0) BroadcastCyan else AlertCrimson,
                    )
                    StatPill(
                        text = "+${session.matchRewardMoney} م",
                        accentColor = ChampionGold,
                    )
                }
            }
        }

        if (session.boardReviewNote.isNotEmpty()) {
            TacticalCard(
                borderColor = ChampionGold.copy(alpha = 0.7f),
                containerColor = ChampionGold.copy(alpha = 0.12f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "🏢 مجلس الإدارة: ${session.boardReviewNote}",
                    style = MaterialTheme.typography.titleSmall,
                    color = ChampionGold,
                    modifier = Modifier.padding(12.dp),
                )
            }
        }

        // MOTM + Other Results + Player Ratings
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(
                modifier = Modifier.weight(1.25f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                session.manOfMatch?.let { motm ->
                    TacticalCard(
                        borderColor = ChampionGold,
                        containerColor = ChampionGold.copy(alpha = 0.12f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = ChampionGold)
                                Column {
                                    Text("رجل الماتش", style = MaterialTheme.typography.bodySmall, color = ChampionGold)
                                    Text(motm.name, style = MaterialTheme.typography.titleMedium, color = Color.White)
                                }
                            }
                            StatPill(
                                text = String.format("%.1f", motm.rating),
                                accentColor = ChampionGold,
                            )
                        }
                    }
                }

                // Ratings grid
                TacticalCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("تقييمات فريقك", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        val rows = session.ratings.chunked(2)
                        rows.forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                pair.forEach { r ->
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(VoidNavy.copy(alpha = 0.7f))
                                            .padding(horizontal = 8.dp, vertical = 5.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = r.name + if (r.goalsScored > 0) " ⚽${r.goalsScored}" else "",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f),
                                        )
                                        Text(
                                            text = String.format("%.1f", r.rating),
                                            fontFamily = ReadexProFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = if (r.rating >= 7.5f) PitchEmerald else ChampionGold,
                                        )
                                    }
                                }
                                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.weight(0.85f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                TacticalCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("باقي نتايج الجولة", style = MaterialTheme.typography.titleMedium, color = BroadcastCyan)
                        session.otherResults.forEach { res ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(VoidNavy.copy(alpha = 0.7f))
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(res.homeName, style = MaterialTheme.typography.bodySmall, color = TextPrimary, modifier = Modifier.weight(1f), maxLines = 1)
                                Text(
                                    text = "${res.homeGoals} - ${res.awayGoals}",
                                    fontFamily = ReadexProFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = ChampionGold,
                                    modifier = Modifier.padding(horizontal = 8.dp),
                                )
                                Text(res.awayName, style = MaterialTheme.typography.bodySmall, color = TextPrimary, modifier = Modifier.weight(1f), maxLines = 1, textAlign = TextAlign.End)
                            }
                        }
                    }
                }

                TacticalCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text("دخل التذاكر", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Text("+${String.format("%.1f", session.gateIncome)} م", color = PitchEmerald, fontFamily = ReadexProFontFamily, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("المرتبات", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Text("-${String.format("%.1f", session.wagesPaid)} م", color = WarnAmber, fontFamily = ReadexProFontFamily, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Button(
                    onClick = onFinishHome,
                    colors = ButtonDefaults.buttonColors(containerColor = PitchEmeraldDeep, contentColor = Color.White),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("match_done_home_button"),
                ) {
                    Icon(Icons.Default.Home, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("متابعة للرئيسية", style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = onFinishTable,
                    border = BorderStroke(1.dp, ChampionGold),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ChampionGold),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("match_done_table_button"),
                ) {
                    Icon(Icons.Default.Leaderboard, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("شوف جدول الترتيب", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        // Phase 2 FM: Post-Match Press Conference
        if (session.pressQuestions.isNotEmpty()) {
            TacticalCard(
                borderColor = BroadcastCyan.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Default.RecordVoiceOver, contentDescription = null, tint = BroadcastCyan)
                        Text("المؤتمر الصحفي بعد المباراة", style = MaterialTheme.typography.titleMedium, color = BroadcastCyan)
                    }
                    session.pressQuestions.forEach { pq ->
                        val chosen = pq.answers.firstOrNull { it.id == pq.chosenAnswerId }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(VoidNavy.copy(alpha = 0.72f))
                                .border(1.dp, CardStroke.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(pq.journalist, style = MaterialTheme.typography.labelSmall, color = ChampionGold)
                            Text(pq.question, style = MaterialTheme.typography.titleSmall, color = Color.White)
                            if (chosen != null) {
                                Text(
                                    text = "تصريحك: \"${chosen.label}\" — ${chosen.reaction}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PitchEmerald,
                                )
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    pq.answers.forEach { ans ->
                                        OutlinedButton(
                                            onClick = { onAnswerPress(pq.id, ans.id) },
                                            border = BorderStroke(1.dp, CardStroke),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .testTag("press_ans_${pq.id}_${ans.id}"),
                                        ) {
                                            Text(
                                                text = ans.label,
                                                fontSize = 11.sp,
                                                color = TextPrimary,
                                                maxLines = 2,
                                                textAlign = TextAlign.Center,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
