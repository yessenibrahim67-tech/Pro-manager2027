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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.engine.CompetitionsEngine
import com.example.data.engine.GameEngine
import com.example.data.model.CompetitionsState
import com.example.data.model.ContinentalGroupRow
import com.example.data.model.CupFixture
import com.example.data.model.GameState
import com.example.ui.components.ClubCrestOrLogo
import com.example.ui.components.StatPill
import com.example.ui.components.TacticalCard
import com.example.ui.theme.AlertCrimson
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
fun CompetitionsScreen(
    game: GameState,
    subTab: Int,
    onSelectSubTab: (Int) -> Unit,
    onPlayDomesticCup: () -> Unit,
    onPlaySuperCup: () -> Unit,
    onPlayContinental: () -> Unit,
    onPlayNationalMatch: () -> Unit,
    onPlayPlayoff: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val comps = remember(game.competitions, game.season, game.myClubIndex) {
        game.competitions ?: CompetitionsEngine.ensureInitial(game).competitions!!
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Header Banner: Tier, Trophies, Playoff Alert
        CompetitionsHeaderBanner(
            game = game,
            comps = comps,
            onPlayPlayoff = onPlayPlayoff,
        )

        // 5 Sub-Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CompSubTabChip(
                label = "الكأس المحلي",
                icon = Icons.Default.EmojiEvents,
                selected = subTab == 0,
                badge = if (comps.domesticCup.roundIndex < 4 && !comps.domesticCup.eliminated) "!" else null,
                onClick = { onSelectSubTab(0) },
                testTag = "comp_tab_cup",
            )
            CompSubTabChip(
                label = "كأس السوبر",
                icon = Icons.Default.MilitaryTech,
                selected = subTab == 1,
                badge = if (!comps.superCup.played) "جديد" else null,
                onClick = { onSelectSubTab(1) },
                testTag = "comp_tab_super",
            )
            CompSubTabChip(
                label = "البطولة القارية",
                icon = Icons.Default.Public,
                selected = subTab == 2,
                badge = if (comps.continental.championName.isEmpty() && !comps.continental.eliminated) "ج${comps.continental.matchday + 1}" else null,
                onClick = { onSelectSubTab(2) },
                testTag = "comp_tab_continental",
            )
            CompSubTabChip(
                label = "الصعود والهبوط",
                icon = Icons.Default.TrendingUp,
                selected = subTab == 3,
                badge = if (comps.playoffPending) "ملحق" else null,
                onClick = { onSelectSubTab(3) },
                testTag = "comp_tab_tiers",
            )
            CompSubTabChip(
                label = "المنتخب الوطني",
                icon = Icons.Default.Flag,
                selected = subTab == 4,
                onClick = { onSelectSubTab(4) },
                testTag = "comp_tab_national",
            )
        }

        // Content Body
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            when (subTab) {
                0 -> DomesticCupPane(
                    game = game,
                    comps = comps,
                    onPlayRound = onPlayDomesticCup,
                )
                1 -> SuperCupPane(
                    game = game,
                    comps = comps,
                    onPlaySuperCup = onPlaySuperCup,
                )
                2 -> ContinentalPane(
                    game = game,
                    comps = comps,
                    onPlayContinental = onPlayContinental,
                )
                3 -> TiersAndPlayoffPane(
                    game = game,
                    comps = comps,
                    onPlayPlayoff = onPlayPlayoff,
                )
                else -> NationalTeamPane(
                    game = game,
                    comps = comps,
                    onPlayNational = onPlayNationalMatch,
                )
            }
        }
    }
}

@Composable
private fun CompetitionsHeaderBanner(
    game: GameState,
    comps: CompetitionsState,
    onPlayPlayoff: () -> Unit,
) {
    TacticalCard(
        containerColor = MidnightPitch.copy(alpha = 0.94f),
        borderColor = if (comps.playoffPending) AlertCrimson.copy(alpha = 0.8f) else ChampionGold.copy(alpha = 0.45f),
        cornerRadius = 16.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            ChampionGoldDark.copy(alpha = 0.25f),
                            Color.Transparent,
                            PitchEmeraldDark.copy(alpha = 0.22f),
                        )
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
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(ChampionGold.copy(alpha = 0.16f))
                        .border(1.dp, ChampionGold.copy(alpha = 0.55f), RoundedCornerShape(12.dp)),
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = "البطولات",
                        tint = ChampionGold,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "مركز البطولات والكؤوس",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StatPill(
                            text = CompetitionsEngine.tierName(comps.leagueTier),
                            accentColor = PitchEmerald,
                        )
                        StatPill(
                            text = "جائزة البطولة: ${CompetitionsEngine.tierBasePrize(comps.leagueTier)}م",
                            accentColor = ChampionGold,
                        )
                        StatPill(
                            text = "الألقاب: ${comps.trophies.size}",
                            accentColor = BroadcastCyan,
                        )
                    }
                }
            }

            if (comps.playoffPending) {
                Button(
                    onClick = onPlayPlayoff,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AlertCrimson,
                        contentColor = Color.White,
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("banner_play_playoff_button"),
                ) {
                    Icon(Icons.Default.Warning, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "العب ملحق الصعود أمام ${comps.playoffOpponent}",
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                    )
                }
            } else if (comps.lastTierEvent.isNotBlank()) {
                StatPill(
                    text = comps.lastTierEvent,
                    accentColor = WarnAmber,
                )
            }
        }
    }
}

@Composable
private fun CompSubTabChip(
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
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) PitchEmerald else CardStroke,
        ),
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
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) PitchEmerald else TextSecondary,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) Color.White else TextSecondary,
                maxLines = 1,
            )
            if (badge != null) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (selected) PitchEmerald else ChampionGold.copy(alpha = 0.25f))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = badge,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) VoidNavy else ChampionGold,
                    )
                }
            }
        }
    }
}

// ============================================================
// Sub-Tab 0: Domestic Cup
// ============================================================

@Composable
private fun DomesticCupPane(
    game: GameState,
    comps: CompetitionsState,
    onPlayRound: () -> Unit,
) {
    val cup = comps.domesticCup
    val rounds = listOf("دور الـ16", "ربع النهائي", "نصف النهائي", "النهائي")
    val isFinished = cup.roundIndex >= 4

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Round Progression Strip + Action
        TacticalCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = cup.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                        )
                        if (cup.championName.isNotEmpty()) {
                            StatPill("البطل: ${cup.championName}", accentColor = ChampionGold)
                        } else if (cup.eliminated) {
                            StatPill("ودّع فريقك البطولة", accentColor = AlertCrimson)
                        } else {
                            StatPill("منافسة جارية", accentColor = PitchEmerald)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        rounds.forEachIndexed { idx, rName ->
                            val done = idx < cup.roundIndex
                            val active = idx == cup.roundIndex && !isFinished
                            val bg = when {
                                active -> PitchEmeraldDark
                                done -> ChampionGold.copy(alpha = 0.16f)
                                else -> VoidNavy.copy(alpha = 0.65f)
                            }
                            val stroke = when {
                                active -> PitchEmerald
                                done -> ChampionGold.copy(alpha = 0.55f)
                                else -> CardStroke
                            }
                            val textCol = when {
                                active -> Color.White
                                done -> ChampionGold
                                else -> TextSecondary
                            }
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(bg)
                                    .border(1.dp, stroke, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                            ) {
                                Text(rName, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = textCol)
                            }
                        }
                    }
                }

                if (!isFinished) {
                    Button(
                        onClick = onPlayRound,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PitchEmeraldDeep,
                            contentColor = Color.White,
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("play_domestic_cup_button"),
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("العب ${rounds.getOrElse(cup.roundIndex) { "الجولة" }}", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // Fixtures List grouped by latest round first
        val orderedFixtures = remember(cup.fixtures) {
            val rOrder = mapOf("النهائي" to 3, "نصف النهائي" to 2, "ربع النهائي" to 1, "دور الـ16" to 0)
            cup.fixtures.sortedWith(compareByDescending<CupFixture> { rOrder[it.roundName] ?: -1 }.thenByDescending { it.isMyMatch })
        }
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(orderedFixtures, key = { it.id }) { fx ->
                FixtureRowCard(fx = fx, myClub = game.myTeam.club)
            }
        }
    }
}

@Composable
private fun FixtureRowCard(
    fx: CupFixture,
    myClub: String,
) {
    val highlight = fx.isMyMatch
    TacticalCard(
        containerColor = if (highlight) PitchEmeraldDark.copy(alpha = 0.45f) else CardSurface.copy(alpha = 0.88f),
        borderColor = if (highlight) PitchEmerald.copy(alpha = 0.7f) else CardStroke,
        cornerRadius = 14.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            StatPill(
                text = fx.roundName,
                accentColor = if (fx.roundName == "النهائي") ChampionGold else BroadcastCyan,
                modifier = Modifier.width(100.dp),
            )
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                val hWon = fx.played && fx.winnerName == fx.homeName
                val aWon = fx.played && fx.winnerName == fx.awayName
                Text(
                    text = fx.homeName,
                    style = MaterialTheme.typography.titleSmall,
                    color = when {
                        fx.homeName == myClub -> PitchEmerald
                        hWon -> ChampionGold
                        else -> TextPrimary
                    },
                    fontWeight = if (hWon || fx.homeName == myClub) FontWeight.Bold else FontWeight.Medium,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .padding(horizontal = 12.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(VoidNavy.copy(alpha = 0.9f))
                        .border(1.dp, if (fx.played) CardStroke else PitchEmerald.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 14.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = if (fx.played) "${fx.homeGoals} - ${fx.awayGoals}" else "ضد",
                        fontFamily = ReadexProFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = if (fx.played) Color.White else TextSecondary,
                    )
                }
                Text(
                    text = fx.awayName,
                    style = MaterialTheme.typography.titleSmall,
                    color = when {
                        fx.awayName == myClub -> PitchEmerald
                        aWon -> ChampionGold
                        else -> TextPrimary
                    },
                    fontWeight = if (aWon || fx.awayName == myClub) FontWeight.Bold else FontWeight.Medium,
                    textAlign = TextAlign.Start,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.width(86.dp),
            ) {
                if (fx.played) {
                    Text(
                        text = if (fx.winnerName == myClub) "تأهل ✓" else if (fx.isMyMatch) "خروج" else "منتهية",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (fx.winnerName == myClub) PitchEmerald else if (fx.isMyMatch) AlertCrimson else TextSecondary,
                    )
                } else {
                    Text(
                        text = "قريباً",
                        fontSize = 11.sp,
                        color = BroadcastCyan,
                    )
                }
            }
        }
    }
}

// ============================================================
// Sub-Tab 1: Super Cup
// ============================================================

@Composable
private fun SuperCupPane(
    game: GameState,
    comps: CompetitionsState,
    onPlaySuperCup: () -> Unit,
) {
    val sup = comps.superCup
    val oppTeam = game.teams.firstOrNull { it.club == sup.awayName }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.fillMaxSize(),
    ) {
        TacticalCard(
            containerColor = MidnightPitch.copy(alpha = 0.95f),
            borderColor = ChampionGold.copy(alpha = 0.65f),
            borderWidth = 1.5.dp,
            cornerRadius = 22.dp,
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .verticalScroll(rememberScrollState()),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(ChampionGoldDark.copy(alpha = 0.25f), Color.Transparent)
                        )
                    )
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Default.MilitaryTech, contentDescription = null, tint = ChampionGold, modifier = Modifier.size(26.dp))
                    Text(
                        text = "${sup.name} — موسم ${game.season}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = ChampionGold,
                    )
                }

                Text(
                    text = "مباراة القمة الافتتاحية بين البطل والوصيف • مكافأة الفوز: +4 مليون • مكافأة المشاركة: +1 مليون",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    // Home (My club)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        ClubCrestOrLogo(
                            clubIndex = game.myTeam.id,
                            clubColorHex = game.myTeam.colorHex,
                            clubName = sup.homeName,
                            logoUrl = game.myTeam.logoUrl,
                            size = 64.dp,
                        )
                        Text(
                            text = sup.homeName,
                            style = MaterialTheme.typography.titleMedium,
                            color = PitchEmerald,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                        )
                    }

                    // Score / VS
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(VoidNavy)
                            .border(1.5.dp, ChampionGold.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                            .padding(horizontal = 24.dp, vertical = 14.dp),
                    ) {
                        Text(
                            text = if (sup.played) "${sup.homeGoals} - ${sup.awayGoals}" else "VS",
                            fontFamily = ReadexProFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 28.sp,
                            color = if (sup.played) ChampionGold else Color.White,
                        )
                    }

                    // Away Opponent
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        ClubCrestOrLogo(
                            clubIndex = oppTeam?.id ?: 99,
                            clubColorHex = oppTeam?.colorHex ?: 0xFF334155L,
                            clubName = sup.awayName,
                            logoUrl = oppTeam?.logoUrl.orEmpty(),
                            size = 64.dp,
                        )
                        Text(
                            text = sup.awayName,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                        )
                    }
                }

                if (sup.played) {
                    val iWon = sup.winnerName == game.myTeam.club
                    StatPill(
                        text = if (iWon) "🏆 مبروك! تُوِّج فريقك بكأس السوبر!" else "البطل: ${sup.winnerName}",
                        accentColor = if (iWon) ChampionGold else AlertCrimson,
                        backgroundColor = if (iWon) ChampionGold.copy(alpha = 0.14f) else AlertCrimson.copy(alpha = 0.14f),
                    )
                } else {
                    Button(
                        onClick = onPlaySuperCup,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ChampionGold,
                            contentColor = VoidNavy,
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("play_super_cup_button"),
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("العب مباراة السوبر الآن", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ============================================================
// Sub-Tab 2: Continental Tournament (4x4 groups + knockouts)
// ============================================================

@Composable
private fun ContinentalPane(
    game: GameState,
    comps: CompetitionsState,
    onPlayContinental: () -> Unit,
) {
    val cont = comps.continental
    val isFinished = cont.championName.isNotEmpty()
    val inGroups = cont.stage == "دور المجموعات"

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        TacticalCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = cont.tournamentName,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatPill(
                            text = if (inGroups) "دور المجموعات • الجولة ${cont.matchday}/6" else cont.stage,
                            accentColor = BroadcastCyan,
                        )
                        if (cont.championName.isNotEmpty()) {
                            StatPill("البطل: ${cont.championName}", accentColor = ChampionGold)
                        } else if (cont.eliminated) {
                            StatPill("خارج المنافسة", accentColor = AlertCrimson)
                        } else {
                            StatPill("مكافأة البطل: +12م", accentColor = ChampionGold)
                        }
                    }
                }

                if (!isFinished) {
                    Button(
                        onClick = onPlayContinental,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BroadcastCyan,
                            contentColor = VoidNavy,
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("play_continental_button"),
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (inGroups) "العب الجولة ${cont.matchday + 1}" else "العب ${cont.stage}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (cont.knockouts.isNotEmpty()) {
                item {
                    Text(
                        text = "الأدوار الإقصائية",
                        style = MaterialTheme.typography.titleMedium,
                        color = ChampionGold,
                        modifier = Modifier.padding(horizontal = 4.dp),
                    )
                }
                items(cont.knockouts.reversed(), key = { it.id }) { fx ->
                    FixtureRowCard(fx = fx, myClub = game.myTeam.club)
                }
            }

            item {
                Text(
                    text = "المجموعات (يتأهل الأول والثاني من كل مجموعة)",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                )
            }

            // 2x2 grid for landscape
            val pairs = cont.groups.chunked(2)
            itemsIndexed(pairs) { rowIdx, pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    pair.forEachIndexed { colIdx, groupRows ->
                        val gIndex = rowIdx * 2 + colIdx
                        ContinentalGroupCard(
                            groupLabel = listOf("المجموعة أ", "المجموعة ب", "المجموعة ج", "المجموعة د").getOrElse(gIndex) { "مجموعة ${gIndex + 1}" },
                            rows = groupRows,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ContinentalGroupCard(
    groupLabel: String,
    rows: List<ContinentalGroupRow>,
    modifier: Modifier = Modifier,
) {
    val hasMine = rows.any { it.isMine }
    TacticalCard(
        containerColor = if (hasMine) CardSurfaceAlt.copy(alpha = 0.95f) else CardSurface.copy(alpha = 0.88f),
        borderColor = if (hasMine) PitchEmerald.copy(alpha = 0.6f) else CardStroke,
        cornerRadius = 14.dp,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = groupLabel,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (hasMine) PitchEmerald else BroadcastCyan,
                    fontWeight = FontWeight.Bold,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("ل", "ف", "ت", "خ", "فرق", "ن").forEach { h ->
                        Text(
                            text = h,
                            fontSize = 10.sp,
                            color = TextSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.width(22.dp),
                        )
                    }
                }
            }
            rows.forEachIndexed { idx, row ->
                val qualifies = idx < 2
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            when {
                                row.isMine -> PitchEmeraldDark.copy(alpha = 0.55f)
                                qualifies -> PitchEmerald.copy(alpha = 0.06f)
                                else -> Color.Transparent
                            }
                        )
                        .padding(horizontal = 6.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(if (qualifies) PitchEmerald else AlertCrimson.copy(alpha = 0.6f))
                        )
                        Text(
                            text = row.clubName,
                            fontSize = 12.sp,
                            fontWeight = if (row.isMine) FontWeight.Bold else FontWeight.Normal,
                            color = if (row.isMine) PitchEmerald else TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("${row.played}", fontSize = 11.sp, color = TextSecondary, textAlign = TextAlign.Center, modifier = Modifier.width(22.dp))
                        Text("${row.wins}", fontSize = 11.sp, color = TextSecondary, textAlign = TextAlign.Center, modifier = Modifier.width(22.dp))
                        Text("${row.draws}", fontSize = 11.sp, color = TextSecondary, textAlign = TextAlign.Center, modifier = Modifier.width(22.dp))
                        Text("${row.losses}", fontSize = 11.sp, color = TextSecondary, textAlign = TextAlign.Center, modifier = Modifier.width(22.dp))
                        Text(
                            text = if (row.gd > 0) "+${row.gd}" else "${row.gd}",
                            fontSize = 11.sp,
                            color = if (row.gd >= 0) PitchEmerald else AlertCrimson,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.width(22.dp),
                        )
                        Text(
                            text = "${row.points}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (row.isMine) ChampionGold else TextPrimary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.width(22.dp),
                        )
                    }
                }
            }
        }
    }
}

// ============================================================
// Sub-Tab 3: Multi-tier Promotion, Relegation & Playoff
// ============================================================

@Composable
private fun TiersAndPlayoffPane(
    game: GameState,
    comps: CompetitionsState,
    onPlayPlayoff: () -> Unit,
) {
    val ranked = remember(game.teams) { GameEngine.standings(game) }
    val relegStart = (ranked.size - 2).coerceAtLeast(2)

    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Left/Main: Color-coded Promotion/Playoff/Relegation Table
        TacticalCard(
            modifier = Modifier
                .weight(1.35f)
                .fillMaxHeight(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "خريطة الصعود والهبوط — ${CompetitionsEngine.tierName(comps.leagueTier)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                    )
                    Text("نقاط", fontSize = 11.sp, color = TextSecondary)
                }

                // Legend
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ZoneLegendDot(if (comps.leagueTier == 1) "قاري" else "صعود مباشر", PitchEmerald)
                    if (comps.leagueTier > 1) ZoneLegendDot("ملحق صعود", BroadcastCyan)
                    ZoneLegendDot("هبوط", AlertCrimson)
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    itemsIndexed(ranked) { idx, team ->
                        val pos = idx + 1
                        val zoneColor = when {
                            pos <= 2 -> PitchEmerald
                            comps.leagueTier > 1 && pos in 3..6 -> BroadcastCyan
                            pos >= relegStart && ranked.size >= 8 -> AlertCrimson
                            else -> Color.Transparent
                        }
                        val isMine = team.id == game.myTeam.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    when {
                                        isMine -> PitchEmeraldDark.copy(alpha = 0.5f)
                                        zoneColor != Color.Transparent -> zoneColor.copy(alpha = 0.08f)
                                        else -> VoidNavy.copy(alpha = 0.45f)
                                    }
                                )
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(4.dp)
                                        .height(18.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(if (zoneColor != Color.Transparent) zoneColor else CardStroke)
                                )
                                Text(
                                    text = "$pos",
                                    fontFamily = ReadexProFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = if (isMine) ChampionGold else TextSecondary,
                                    modifier = Modifier.width(20.dp),
                                )
                                Text(
                                    text = team.club,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isMine) PitchEmerald else TextPrimary,
                                    fontWeight = if (isMine) FontWeight.Bold else FontWeight.Normal,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Text(
                                text = "${team.points}",
                                fontFamily = ReadexProFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (isMine) ChampionGold else TextPrimary,
                            )
                        }
                    }
                }
            }
        }

        // Right Column: Tiered Prizes + Playoff CTA + Trophy Cabinet
        Column(
            modifier = Modifier
                .weight(0.95f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (comps.playoffPending) {
                TacticalCard(
                    borderColor = AlertCrimson.copy(alpha = 0.8f),
                    containerColor = AlertCrimson.copy(alpha = 0.14f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "⚔️ ملحق الصعود الحاسم!",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                        )
                        Text(
                            text = "مباراة فاصلة أمام ${comps.playoffOpponent} للصعود إلى ${CompetitionsEngine.tierName((comps.leagueTier - 1).coerceAtLeast(1))}.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                        Button(
                            onClick = onPlayPlayoff,
                            colors = ButtonDefaults.buttonColors(containerColor = AlertCrimson, contentColor = Color.White),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("tiers_play_playoff_button"),
                        ) {
                            Text("العب ملحق الصعود الآن", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }

            TacticalCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "الجوائز المالية حسب الدرجة",
                        style = MaterialTheme.typography.titleMedium,
                        color = ChampionGold,
                    )
                    listOf(1, 2, 3).forEach { tier ->
                        val active = comps.leagueTier == tier
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) PitchEmeraldDark.copy(alpha = 0.55f) else VoidNavy.copy(alpha = 0.65f))
                                .border(1.dp, if (active) PitchEmerald else CardStroke, RoundedCornerShape(10.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = CompetitionsEngine.tierName(tier) + if (active) " (درجتك)" else "",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) PitchEmerald else TextPrimary,
                                )
                                Text(
                                    text = "مكافأة تحقيق الهدف: +${CompetitionsEngine.tierGoalBonus(tier)}م",
                                    fontSize = 11.sp,
                                    color = TextSecondary,
                                )
                            }
                            Text(
                                text = "${CompetitionsEngine.tierBasePrize(tier)} م",
                                fontFamily = ReadexProFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = ChampionGold,
                            )
                        }
                    }
                }
            }

            TacticalCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "خزينة ألقابك (${comps.trophies.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                    )
                    if (comps.trophies.isEmpty()) {
                        Text(
                            text = "لسه مفيش بطولات — نافس على الدوري والكأس والسوبر والقارية!",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    } else {
                        comps.trophies.forEach { t ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = ChampionGold, modifier = Modifier.size(16.dp))
                                Text(t, style = MaterialTheme.typography.bodySmall, color = ChampionGold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ZoneLegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(label, fontSize = 11.sp, color = TextSecondary)
    }
}

// ============================================================
// Sub-Tab 4: National Team
// ============================================================

@Composable
private fun NationalTeamPane(
    game: GameState,
    comps: CompetitionsState,
    onPlayNational: () -> Unit,
) {
    val nat = comps.nationalTeam
    Row(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Nation Info + Action
        TacticalCard(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(PitchEmeraldDark)
                            .border(1.5.dp, PitchEmerald, RoundedCornerShape(14.dp)),
                    ) {
                        Icon(Icons.Default.Flag, contentDescription = nat.nationName, tint = PitchEmerald, modifier = Modifier.size(28.dp))
                    }
                    Column {
                        Text(
                            text = "منتخب ${nat.nationName}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = TextPrimary,
                        )
                        Text(
                            text = nat.stage,
                            style = MaterialTheme.typography.bodySmall,
                            color = BroadcastCyan,
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatPill("تصنيف فيفا: #${nat.fifaRank}", accentColor = ChampionGold)
                    StatPill("النقاط: ${nat.points}", accentColor = PitchEmerald)
                    StatPill("المباريات: ${nat.played}", accentColor = BroadcastCyan)
                }

                Button(
                    onClick = onPlayNational,
                    colors = ButtonDefaults.buttonColors(containerColor = PitchEmeraldDeep, contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("play_national_match_button"),
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("العب مباراة دولية للمنتخب", style = MaterialTheme.typography.labelLarge)
                }

                Text(
                    text = "اللاعبون المستدعون من ناديك",
                    style = MaterialTheme.typography.titleSmall,
                    color = ChampionGold,
                )
                if (nat.calledUpNames.isEmpty()) {
                    Text("لا يوجد لاعبون مستدعون حالياً", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                } else {
                    nat.calledUpNames.forEach { name ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(VoidNavy.copy(alpha = 0.65f))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                        ) {
                            Icon(Icons.Default.Shield, contentDescription = null, tint = PitchEmerald, modifier = Modifier.size(16.dp))
                            Text(name, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        }
                    }
                }
            }
        }

        // Recent Results
        TacticalCard(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "آخر نتائج منتخب ${nat.nationName}",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                )
                if (nat.recentResults.isEmpty()) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                    ) {
                        Text(
                            text = "لسه مفيش مباريات دولية اتلعبت — ابدأ أول مباراة عشان تحسّن تصنيف الفيفا وفورمة لاعبتك الدوليين!",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            textAlign = TextAlign.Center,
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(nat.recentResults) { line ->
                            val col = when {
                                line.startsWith("فوز") -> PitchEmerald
                                line.startsWith("تعادل") -> ChampionGold
                                else -> AlertCrimson
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(VoidNavy.copy(alpha = 0.72f))
                                    .border(1.dp, col.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(col))
                                Text(line, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                            }
                        }
                    }
                }
            }
        }
    }
}
