package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.engine.GameEngine
import com.example.data.model.GameState
import com.example.data.model.ScorerEntry
import com.example.data.model.Team
import com.example.ui.components.ClubCrestOrLogo
import com.example.ui.components.StatPill
import com.example.ui.components.TacticalCard
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.BroadcastCyan
import com.example.ui.theme.BronzeMedal
import com.example.ui.theme.CardStroke
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceAlt
import com.example.ui.theme.ChampionGold
import com.example.ui.theme.MidnightPitch
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.PitchEmeraldDark
import com.example.ui.theme.PitchEmeraldDeep
import com.example.ui.theme.ReadexProFontFamily
import com.example.ui.theme.SilverMedal
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidNavy

@Composable
fun StandingsScreen(
    game: GameState,
    subTab: Int,
    onSelectSubTab: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val ranked = remember(game.teams) { GameEngine.standings(game) }
    var onlyMineScorers by remember { mutableStateOf(false) }
    val scorers = remember(game.teams, onlyMineScorers) {
        GameEngine.topScorers(game, onlyMine = onlyMineScorers, limit = 20)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Header + Sub-tabs
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = if (subTab == 0) "جدول الترتيب" else "هدافين الدوري",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                )
                Text(
                    text = "${game.leagueName}  •  الموسم ${game.season}  •  الجولة ${game.round}/${game.totalRounds}",
                    style = MaterialTheme.typography.bodySmall,
                    color = PitchEmerald,
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (subTab == 1) {
                    FilterToggleChip(
                        text = if (onlyMineScorers) "هدافين فريقك فقط" else "كل الدوري",
                        active = onlyMineScorers,
                        onClick = { onlyMineScorers = !onlyMineScorers },
                        modifier = Modifier.testTag("toggle_my_scorers"),
                    )
                }
                SubTabButton(
                    text = "الترتيب",
                    selected = subTab == 0,
                    onClick = { onSelectSubTab(0) },
                    modifier = Modifier.testTag("standings_tab_table"),
                )
                SubTabButton(
                    text = "الهدافين",
                    selected = subTab == 1,
                    onClick = { onSelectSubTab(1) },
                    modifier = Modifier.testTag("standings_tab_scorers"),
                )
            }
        }

        if (subTab == 0) {
            LeagueTableView(
                rows = ranked,
                myTeamId = game.myTeam.id,
                modifier = Modifier.weight(1f),
            )
        } else {
            ScorersListView(
                scorers = scorers,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun LeagueTableView(
    rows: List<Team>,
    myTeamId: Int,
    modifier: Modifier = Modifier,
) {
    TacticalCard(
        containerColor = MidnightPitch.copy(alpha = 0.88f),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Table Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PitchEmeraldDeep.copy(alpha = 0.85f))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TableCell("#", Modifier.width(38.dp), Color.White, FontWeight.Bold)
                Spacer(modifier = Modifier.width(40.dp))
                Text(
                    text = "الفريق",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                    modifier = Modifier.weight(1f),
                )
                TableCell("لعب", Modifier.width(48.dp), Color.White, FontWeight.Bold)
                TableCell("ف", Modifier.width(40.dp), Color.White, FontWeight.Bold)
                TableCell("ت", Modifier.width(40.dp), Color.White, FontWeight.Bold)
                TableCell("خ", Modifier.width(40.dp), Color.White, FontWeight.Bold)
                TableCell("له", Modifier.width(44.dp), Color.White, FontWeight.Bold)
                TableCell("عليه", Modifier.width(48.dp), Color.White, FontWeight.Bold)
                TableCell("فرق", Modifier.width(54.dp), Color.White, FontWeight.Bold)
                TableCell("نقاط", Modifier.width(62.dp), ChampionGold, FontWeight.Bold)
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                itemsIndexed(rows, key = { _, t -> t.id }) { index, team ->
                    val isMine = team.id == myTeamId
                    val zoneColor = when {
                        index == 0 -> ChampionGold
                        index < 4 -> BroadcastCyan
                        else -> TextSecondary
                    }
                    val rowBg = when {
                        isMine -> PitchEmeraldDark
                        index % 2 == 0 -> CardSurface.copy(alpha = 0.78f)
                        else -> CardSurfaceAlt.copy(alpha = 0.78f)
                    }
                    val diff = team.goalDiff
                    val diffColor = when {
                        diff > 0 -> PitchEmerald
                        diff < 0 -> AlertCrimson
                        else -> TextSecondary
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(rowBg)
                            .border(
                                width = if (isMine) 1.5.dp else 0.dp,
                                color = if (isMine) PitchEmerald else Color.Transparent,
                                shape = RoundedCornerShape(10.dp),
                            )
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .width(38.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(VoidNavy.copy(alpha = 0.8f))
                                .padding(vertical = 3.dp),
                        ) {
                            Text(
                                text = "${index + 1}",
                                fontFamily = ReadexProFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = zoneColor,
                                fontSize = 13.sp,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        ClubCrestOrLogo(
                            clubIndex = team.id,
                            clubColorHex = team.colorHex,
                            clubName = team.club,
                            logoUrl = team.logoUrl,
                            size = 28.dp,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = team.club,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (isMine) PitchEmerald else TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        TableCell("${team.played}", Modifier.width(48.dp), TextSecondary)
                        TableCell("${team.wins}", Modifier.width(40.dp), TextPrimary)
                        TableCell("${team.draws}", Modifier.width(40.dp), TextSecondary)
                        TableCell("${team.losses}", Modifier.width(40.dp), TextSecondary)
                        TableCell("${team.goalsFor}", Modifier.width(44.dp), TextSecondary)
                        TableCell("${team.goalsAgainst}", Modifier.width(48.dp), TextSecondary)
                        TableCell(if (diff > 0) "+$diff" else "$diff", Modifier.width(54.dp), diffColor, FontWeight.SemiBold)
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .width(62.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(VoidNavy.copy(alpha = 0.85f))
                                .padding(vertical = 3.dp),
                        ) {
                            Text(
                                text = "${team.points}",
                                fontFamily = ReadexProFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = ChampionGold,
                                fontSize = 15.sp,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScorersListView(
    scorers: List<ScorerEntry>,
    modifier: Modifier = Modifier,
) {
    TacticalCard(
        containerColor = MidnightPitch.copy(alpha = 0.88f),
        modifier = modifier.fillMaxWidth(),
    ) {
        if (scorers.isEmpty()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize(),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.SportsSoccer,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(44.dp),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "لسه مفيش أهداف اتسجلت في الموسم ده",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextSecondary,
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                itemsIndexed(scorers) { index, item ->
                    val medalColor = when (index) {
                        0 -> ChampionGold
                        1 -> SilverMedal
                        2 -> BronzeMedal
                        else -> if (item.isMine) PitchEmerald else CardStroke
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (item.isMine) PitchEmeraldDark else CardSurface.copy(alpha = 0.85f))
                            .border(
                                width = if (index < 3 || item.isMine) 1.5.dp else 1.dp,
                                color = medalColor.copy(alpha = if (index < 3) 0.9f else 0.45f),
                                shape = RoundedCornerShape(12.dp),
                            )
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(VoidNavy),
                        ) {
                            if (index == 0) {
                                Icon(
                                    imageVector = Icons.Default.EmojiEvents,
                                    contentDescription = "الأول",
                                    tint = ChampionGold,
                                    modifier = Modifier.size(20.dp),
                                )
                            } else {
                                Text(
                                    text = "${index + 1}",
                                    fontFamily = ReadexProFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = if (index < 3) medalColor else TextSecondary,
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.playerName,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = item.clubName,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (item.isMine) PitchEmerald else TextSecondary,
                                )
                                Text("•", color = TextSecondary, fontSize = 10.sp)
                                Text(
                                    text = item.posCode,
                                    fontFamily = ReadexProFontFamily,
                                    fontSize = 11.sp,
                                    color = BroadcastCyan,
                                )
                            }
                        }

                        StatPill(
                            text = "⚽ ${item.goals}",
                            accentColor = ChampionGold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TableCell(
    text: String,
    modifier: Modifier,
    color: Color,
    fontWeight: FontWeight = FontWeight.Normal,
) {
    Text(
        text = text,
        fontFamily = ReadexProFontFamily,
        fontWeight = fontWeight,
        fontSize = 13.sp,
        color = color,
        textAlign = TextAlign.Center,
        modifier = modifier,
    )
}

@Composable
private fun SubTabButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) PitchEmeraldDeep else CardSurface,
        border = BorderStroke(1.dp, if (selected) PitchEmerald else CardStroke),
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 20.dp),
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) Color.White else TextSecondary,
            )
        }
    }
}

@Composable
private fun FilterToggleChip(
    text: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (active) ChampionGold.copy(alpha = 0.2f) else VoidNavy.copy(alpha = 0.7f),
        border = BorderStroke(1.dp, if (active) ChampionGold else CardStroke),
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 14.dp),
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = if (active) ChampionGold else TextSecondary,
            )
        }
    }
}
