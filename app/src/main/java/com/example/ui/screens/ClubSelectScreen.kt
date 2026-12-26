package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.engine.GameConstants
import com.example.data.engine.RemoteTeamEntry
import com.example.data.engine.WorldCatalog
import com.example.data.model.GameState
import com.example.ui.components.AtmosphericBackdrop
import com.example.ui.components.ClubCrestBadge
import com.example.ui.components.ClubCrestOrLogo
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

@Composable
fun ClubSelectScreen(
    selectedIndex: Int,
    savedGame: GameState?,
    pickerMode: Int,
    selectedContinent: String,
    selectedLeagueSlug: String,
    remoteTeams: List<RemoteTeamEntry>,
    remoteSelectedIndex: Int,
    remoteLoading: Boolean,
    remoteError: String?,
    isLoadingRealCareer: Boolean,
    realLoadProgress: Int,
    realLoadTotal: Int,
    realLoadStatus: String,
    onSelectMode: (Int) -> Unit,
    onSelectContinent: (String) -> Unit,
    onSelectLeague: (String) -> Unit,
    onSelectRemoteTeam: (Int) -> Unit,
    onRetryLeague: () -> Unit,
    onConfirmRealStart: (Int) -> Unit,
    onSelectClub: (Int) -> Unit,
    onConfirmStart: (Int) -> Unit,
    onResumeSaved: () -> Unit,
    savedSlotsCount: Int = 0,
    maxSlots: Int = 9,
    pendingSlotIndex: Int? = null,
    onOpenLoadSlots: () -> Unit = {},
    onStartNewClubClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        AtmosphericBackdrop(
            drawableRes = R.drawable.img_stadium_night_1798277259593,
            contentDescription = "خلفية الملعب الليلي",
            scrimAlpha = 0.74f,
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Clean 2-Row Header: Row 1 (Brand + Main Actions), Row 2 (4 Segmented Mode Tabs)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(PitchEmerald.copy(alpha = 0.16f))
                                .border(1.dp, PitchEmerald.copy(alpha = 0.6f), RoundedCornerShape(12.dp)),
                        ) {
                            Icon(
                                imageVector = Icons.Default.SportsSoccer,
                                contentDescription = "شعار مدرب 26",
                                tint = PitchEmerald,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Column {
                            Text(
                                text = "مدرب 26",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary,
                                maxLines = 1,
                            )
                            Text(
                                text = "أندية ومنتخبات وبطولات حول العالم",
                                style = MaterialTheme.typography.bodySmall,
                                color = PitchEmerald,
                                maxLines = 1,
                            )
                        }
                    }

                    // Clean Main Menu Actions
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Button(
                            onClick = onStartNewClubClick,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PitchEmeraldDeep,
                                contentColor = Color.White,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("main_new_club_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddCircleOutline,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (pendingSlotIndex != null) "نادي جديد (مساحة ${pendingSlotIndex + 1})" else "درب نادي جديد",
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                            )
                        }

                        OutlinedButton(
                            onClick = onOpenLoadSlots,
                            border = BorderStroke(1.dp, ChampionGold.copy(alpha = 0.85f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = MidnightPitch.copy(alpha = 0.9f),
                                contentColor = ChampionGold,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("main_load_club_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Default.FolderOpen,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "تحميل النادي ($savedSlotsCount/$maxSlots)",
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                            )
                        }

                        if (savedGame != null) {
                            OutlinedButton(
                                onClick = onResumeSaved,
                                border = BorderStroke(1.dp, PitchEmerald),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = MidnightPitch.copy(alpha = 0.9f),
                                    contentColor = PitchEmerald,
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("resume_career_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "متابعة ${savedGame.myTeam.club.take(12)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }

                // Row 2: 4 Equal-width Segmented Mode Tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MidnightPitch.copy(alpha = 0.78f))
                        .border(1.dp, CardStroke.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ModeTabPill(
                        label = "الأندية",
                        icon = Icons.Default.Shield,
                        selected = pickerMode == 0,
                        onClick = { onSelectMode(0) },
                        testTag = "mode_tab_clubs",
                        modifier = Modifier.weight(1f),
                    )
                    ModeTabPill(
                        label = "المنتخبات",
                        icon = Icons.Default.Flag,
                        selected = pickerMode == 1,
                        onClick = { onSelectMode(1) },
                        testTag = "mode_tab_nations",
                        modifier = Modifier.weight(1f),
                    )
                    ModeTabPill(
                        label = "البطولات",
                        icon = Icons.Default.EmojiEvents,
                        selected = pickerMode == 2,
                        onClick = { onSelectMode(2) },
                        testTag = "mode_tab_cups",
                        modifier = Modifier.weight(1f),
                    )
                    ModeTabPill(
                        label = "دوري سريع",
                        icon = Icons.Default.SportsSoccer,
                        selected = pickerMode == 3,
                        onClick = { onSelectMode(3) },
                        testTag = "mode_tab_quick",
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Content body
            if (pickerMode == 3) {
                QuickLeagueContent(
                    selectedIndex = selectedIndex,
                    savedGame = savedGame,
                    onSelectClub = onSelectClub,
                    onConfirmStart = onConfirmStart,
                    modifier = Modifier.weight(1f),
                )
            } else {
                RealWorldBrowserContent(
                    pickerMode = pickerMode,
                    selectedContinent = selectedContinent,
                    selectedLeagueSlug = selectedLeagueSlug,
                    remoteTeams = remoteTeams,
                    remoteSelectedIndex = remoteSelectedIndex,
                    remoteLoading = remoteLoading,
                    remoteError = remoteError,
                    savedGame = savedGame,
                    onSelectContinent = onSelectContinent,
                    onSelectLeague = onSelectLeague,
                    onSelectRemoteTeam = onSelectRemoteTeam,
                    onRetryLeague = onRetryLeague,
                    onConfirmRealStart = onConfirmRealStart,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Full-screen Loading Overlay for Real Career Download
        if (isLoadingRealCareer) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(VoidNavy.copy(alpha = 0.90f))
                    .clickable(enabled = false) {},
            ) {
                TacticalCard(
                    borderColor = PitchEmerald,
                    borderWidth = 1.5.dp,
                    containerColor = MidnightPitch,
                    modifier = Modifier.width(440.dp),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.padding(24.dp),
                    ) {
                        CircularProgressIndicator(
                            color = PitchEmerald,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(44.dp),
                        )
                        Text(
                            text = "جاري تجهيز قوايم اللاعيبة الحقيقية",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = realLoadStatus.ifBlank { "جاري الاتصال..." },
                            style = MaterialTheme.typography.bodyMedium,
                            color = PitchEmerald,
                            textAlign = TextAlign.Center,
                        )
                        val progress = if (realLoadTotal > 0) {
                            (realLoadProgress.toFloat() / realLoadTotal).coerceIn(0f, 1f)
                        } else 0f
                        LinearProgressIndicator(
                            progress = { progress },
                            color = PitchEmerald,
                            trackColor = CardStroke,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(6.dp)),
                        )
                        Text(
                            text = "$realLoadProgress / $realLoadTotal فريق",
                            fontFamily = ReadexProFontFamily,
                            fontSize = 13.sp,
                            color = ChampionGold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ModeTabPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) PitchEmeraldDeep else Color.Transparent,
        border = BorderStroke(if (selected) 1.dp else 0.dp, if (selected) PitchEmerald else Color.Transparent),
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            modifier = Modifier.padding(horizontal = 12.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) Color.White else TextSecondary,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) Color.White else TextSecondary,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun RealWorldBrowserContent(
    pickerMode: Int,
    selectedContinent: String,
    selectedLeagueSlug: String,
    remoteTeams: List<RemoteTeamEntry>,
    remoteSelectedIndex: Int,
    remoteLoading: Boolean,
    remoteError: String?,
    savedGame: GameState?,
    onSelectContinent: (String) -> Unit,
    onSelectLeague: (String) -> Unit,
    onSelectRemoteTeam: (Int) -> Unit,
    onRetryLeague: () -> Unit,
    onConfirmRealStart: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var leagueSearch by remember { mutableStateOf("") }
    var teamSearch by remember { mutableStateOf("") }
    var page by remember { mutableIntStateOf(0) }

    LaunchedEffect(selectedLeagueSlug, pickerMode) {
        teamSearch = ""
        page = 0
    }

    val continents = remember(pickerMode) {
        when (pickerMode) {
            1 -> WorldCatalog.NATION_LISTS.keys.toList()
            2 -> WorldCatalog.CUPS.keys.toList()
            else -> WorldCatalog.CLUB_LEAGUES.keys.toList()
        }
    }

    val leagueSlugs = remember(pickerMode, selectedContinent, leagueSearch) {
        val base = when (pickerMode) {
            1 -> listOfNotNull(WorldCatalog.NATION_LISTS[selectedContinent])
            2 -> WorldCatalog.CUPS[selectedContinent].orEmpty()
            else -> WorldCatalog.CLUB_LEAGUES[selectedContinent].orEmpty()
        }
        val q = leagueSearch.trim().lowercase()
        if (q.isEmpty()) base else base.filter {
            WorldCatalog.leagueName(it).lowercase().contains(q) || it.lowercase().contains(q)
        }
    }

    val filteredIndexedTeams = remember(remoteTeams, teamSearch) {
        val indexed = remoteTeams.mapIndexed { i, t -> i to t }
        val q = teamSearch.trim().lowercase()
        if (q.isEmpty()) indexed else indexed.filter { (_, t) ->
            t.club.lowercase().contains(q)
        }
    }
    val pageSize = 9
    val totalPages = ((filteredIndexedTeams.size + pageSize - 1) / pageSize).coerceAtLeast(1)
    val safePage = page.coerceIn(0, totalPages - 1)
    val pageItems = filteredIndexedTeams.drop(safePage * pageSize).take(pageSize)
    val chosenEntry = remoteTeams.getOrNull(remoteSelectedIndex)
    val chosenAccent = GameConstants.CLUB_COLORS[remoteSelectedIndex % GameConstants.CLUB_COLORS.size]

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Right Column: Continents + Leagues List
        TacticalCard(
            containerColor = MidnightPitch.copy(alpha = 0.88f),
            modifier = Modifier
                .weight(0.95f)
                .fillMaxHeight(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(Icons.Default.Public, contentDescription = null, tint = PitchEmerald, modifier = Modifier.size(16.dp))
                    Text(
                        text = when (pickerMode) {
                            1 -> "تصفيات القارات"
                            2 -> "البطولات القارية"
                            else -> "الدوريات"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                    )
                }

                // Continent pills
                LazyRow(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    items(continents) { cont ->
                        val active = cont == selectedContinent
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (active) PitchEmeraldDark else CardSurface,
                            border = BorderStroke(1.dp, if (active) PitchEmerald else CardStroke),
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onSelectContinent(cont) }
                                .testTag("continent_$cont"),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 10.dp),
                            ) {
                                Text(
                                    text = cont,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) PitchEmerald else TextSecondary,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }

                // League search
                if (pickerMode != 1) {
                    OutlinedTextField(
                        value = leagueSearch,
                        onValueChange = { leagueSearch = it },
                        placeholder = { Text("ابحث في الدوريات...", fontSize = 11.sp, color = TextSecondary) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp)) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PitchEmerald,
                            unfocusedBorderColor = CardStroke,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedContainerColor = VoidNavy.copy(alpha = 0.7f),
                            unfocusedContainerColor = VoidNavy.copy(alpha = 0.7f),
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    items(leagueSlugs, key = { it }) { slug ->
                        val isSelected = slug == selectedLeagueSlug
                        val logoUrl = WorldCatalog.leagueLogo(slug)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) PitchEmeraldDark else CardSurface.copy(alpha = 0.8f),
                            border = BorderStroke(1.dp, if (isSelected) PitchEmerald else CardStroke.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelectLeague(slug) }
                                .testTag("league_$slug"),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(horizontal = 8.dp),
                            ) {
                                LeagueLogoThumb(logoUrl = logoUrl, name = WorldCatalog.leagueName(slug))
                                Text(
                                    text = WorldCatalog.leagueName(slug),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) Color.White else TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Middle Column: Clubs / Nations Grid (Paginated 3x3)
        TacticalCard(
            containerColor = MidnightPitch.copy(alpha = 0.84f),
            modifier = Modifier
                .weight(1.45f)
                .fillMaxHeight(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = WorldCatalog.leagueName(selectedLeagueSlug),
                        style = MaterialTheme.typography.titleSmall,
                        color = ChampionGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (remoteTeams.isNotEmpty()) {
                        StatPill(text = "${filteredIndexedTeams.size} فريق", accentColor = PitchEmerald)
                    }
                }

                if (remoteTeams.size > 6) {
                    OutlinedTextField(
                        value = teamSearch,
                        onValueChange = {
                            teamSearch = it
                            page = 0
                        },
                        placeholder = { Text("ابحث عن نادي أو منتخب...", fontSize = 11.sp, color = TextSecondary) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp)) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PitchEmerald,
                            unfocusedBorderColor = CardStroke,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedContainerColor = VoidNavy.copy(alpha = 0.7f),
                            unfocusedContainerColor = VoidNavy.copy(alpha = 0.7f),
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    when {
                        remoteLoading -> {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                CircularProgressIndicator(color = PitchEmerald, modifier = Modifier.size(36.dp))
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "جاري تحميل فرق ${WorldCatalog.leagueName(selectedLeagueSlug)}...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                )
                            }
                        }
                        remoteError != null -> {
                            Column(
                                modifier = Modifier.fillMaxSize().padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Text(
                                    text = remoteError,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = AlertCrimson,
                                    textAlign = TextAlign.Center,
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                OutlinedButton(
                                    onClick = onRetryLeague,
                                    border = BorderStroke(1.dp, PitchEmerald),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.height(48.dp).testTag("retry_league_button"),
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, tint = PitchEmerald, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("إعادة المحاولة", color = PitchEmerald)
                                }
                            }
                        }
                        pageItems.isEmpty() -> {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text("مفيش فرق مطابقة للبحث", color = TextSecondary)
                            }
                        }
                        else -> {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                pageItems.chunked(3).forEach { rowEntries ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth().weight(1f),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        rowEntries.forEach { (origIdx, entry) ->
                                            val isSelected = origIdx == remoteSelectedIndex
                                            val colorHex = GameConstants.CLUB_COLORS[origIdx % GameConstants.CLUB_COLORS.size]
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = if (isSelected) Color(colorHex).copy(alpha = 0.24f) else CardSurface.copy(alpha = 0.9f),
                                                border = BorderStroke(
                                                    width = if (isSelected) 2.dp else 1.dp,
                                                    color = if (isSelected) PitchEmerald else CardStroke,
                                                ),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxHeight()
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .clickable { onSelectRemoteTeam(origIdx) }
                                                    .testTag("remote_team_$origIdx"),
                                            ) {
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.Center,
                                                    modifier = Modifier.fillMaxSize().padding(6.dp),
                                                ) {
                                                    ClubCrestOrLogo(
                                                        clubIndex = origIdx % GameConstants.CLUBS.size,
                                                        clubColorHex = colorHex,
                                                        clubName = entry.club,
                                                        logoUrl = entry.logoUrl,
                                                        size = 40.dp,
                                                    )
                                                    Spacer(modifier = Modifier.height(5.dp))
                                                    Text(
                                                        text = entry.club,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                        color = if (isSelected) Color.White else TextPrimary,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis,
                                                        textAlign = TextAlign.Center,
                                                    )
                                                }
                                            }
                                        }
                                        repeat(3 - rowEntries.size) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Pagination row
                if (totalPages > 1) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedButton(
                            onClick = { if (safePage > 0) page = safePage - 1 },
                            enabled = safePage > 0,
                            border = BorderStroke(1.dp, CardStroke),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(48.dp),
                        ) {
                            Text("السابق", fontSize = 12.sp, color = TextPrimary)
                        }
                        Text(
                            text = "صفحة ${safePage + 1} من $totalPages",
                            fontFamily = ReadexProFontFamily,
                            fontSize = 12.sp,
                            color = TextSecondary,
                        )
                        OutlinedButton(
                            onClick = { if (safePage < totalPages - 1) page = safePage + 1 },
                            enabled = safePage < totalPages - 1,
                            border = BorderStroke(1.dp, CardStroke),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(48.dp),
                        ) {
                            Text("التالي", fontSize = 12.sp, color = TextPrimary)
                        }
                    }
                }
            }
        }

        // Left Column: Selected Real Club Showcase
        TacticalCard(
            containerColor = Color.Transparent,
            borderColor = Color(chosenAccent).copy(alpha = 0.65f),
            borderWidth = 1.5.dp,
            modifier = Modifier
                .weight(0.95f)
                .fillMaxHeight(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(chosenAccent).copy(alpha = 0.28f),
                                MidnightPitch.copy(alpha = 0.94f),
                            )
                        )
                    )
                    .padding(14.dp),
            ) {
                if (chosenEntry == null) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        Icon(Icons.Default.Groups, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(44.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "اختار دوري وفريق عشان تبدأ باللاعيبة الحقيقية وإحصائياتهم الكاملة",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            textAlign = TextAlign.Center,
                        )
                    }
                } else {
                    val expectedTeams = WorldCatalog.FORMATS[selectedLeagueSlug]?.first
                        ?: remoteTeams.size.coerceAtMost(20)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            StatPill(
                                text = when (pickerMode) {
                                    1 -> "المنتخب المختار"
                                    2 -> "مشارك في البطولة"
                                    else -> "النادي المختار"
                                },
                                accentColor = ChampionGold,
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            ClubCrestOrLogo(
                                clubIndex = remoteSelectedIndex % GameConstants.CLUBS.size,
                                clubColorHex = chosenAccent,
                                clubName = chosenEntry.club,
                                logoUrl = chosenEntry.logoUrl,
                                size = 76.dp,
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = chosenEntry.club,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = WorldCatalog.leagueName(selectedLeagueSlug),
                                style = MaterialTheme.typography.bodySmall,
                                color = PitchEmerald,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            MiniInfoTile(
                                icon = Icons.Default.Groups,
                                label = "الفرق",
                                value = "$expectedTeams",
                                accent = TextPrimary,
                                modifier = Modifier.weight(1f),
                            )
                            MiniInfoTile(
                                icon = Icons.Default.EmojiEvents,
                                label = "القايمة",
                                value = "24 لاعب",
                                accent = BroadcastCyan,
                                modifier = Modifier.weight(1f),
                            )
                            MiniInfoTile(
                                icon = Icons.Default.Payments,
                                label = "تقييم",
                                value = "حقيقي",
                                accent = ChampionGold,
                                modifier = Modifier.weight(1f),
                            )
                        }

                        Column(modifier = Modifier.fillMaxWidth()) {
                            if (savedGame != null) {
                                Text(
                                    text = "بدء مسيرة جديدة هيستبدل الحفظ الحالي",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ChampionGold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                                )
                            }
                            Button(
                                onClick = { onConfirmRealStart(remoteSelectedIndex) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = PitchEmeraldDeep,
                                    contentColor = Color.White,
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("confirm_real_club_button"),
                            ) {
                                Text(
                                    text = "درّب هذا الفريق",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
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
private fun LeagueLogoThumb(logoUrl: String, name: String) {
    var failed by remember(logoUrl) { mutableStateOf(false) }
    if (logoUrl.isBlank() || failed || LocalInspectionMode.current) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(26.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(VoidNavy),
        ) {
            Icon(
                imageVector = Icons.Default.EmojiEvents,
                contentDescription = name,
                tint = ChampionGold,
                modifier = Modifier.size(15.dp),
            )
        }
    } else {
        val context = LocalContext.current
        val request = remember(logoUrl) {
            ImageRequest.Builder(context).data(logoUrl).crossfade(false).build()
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(26.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color.White.copy(alpha = 0.08f))
                .padding(2.dp),
        ) {
            AsyncImage(
                model = request,
                contentDescription = name,
                contentScale = ContentScale.Fit,
                onError = { failed = true },
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun QuickLeagueContent(
    selectedIndex: Int,
    savedGame: GameState?,
    onSelectClub: (Int) -> Unit,
    onConfirmStart: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val selectedClubName = GameConstants.CLUBS[selectedIndex]
    val selectedColor = GameConstants.CLUB_COLORS[selectedIndex]
    val selectedCity = GameConstants.CLUB_CITIES[selectedIndex]

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        TacticalCard(
            containerColor = MidnightPitch.copy(alpha = 0.82f),
            borderColor = CardStroke,
            modifier = Modifier
                .weight(1.55f)
                .fillMaxHeight(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "الدوري السريع (أوفلاين — 8 أندية)",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                    )
                    Text(
                        text = "دوري من دورين • 14 جولة",
                        style = MaterialTheme.typography.bodySmall,
                        color = PitchEmerald,
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))

                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    listOf(0..3, 4..7).forEach { range ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                        ) {
                            range.forEach { index ->
                                val clubName = GameConstants.CLUBS[index]
                                val isSelected = index == selectedIndex
                                val clubColor = GameConstants.CLUB_COLORS[index]
                                val borderColor by animateColorAsState(
                                    if (isSelected) PitchEmerald else CardStroke,
                                    label = "clubBorder_$index",
                                )
                                val borderWidth by animateDpAsState(
                                    if (isSelected) 2.5.dp else 1.dp,
                                    label = "clubBorderW_$index",
                                )
                                val bgColor by animateColorAsState(
                                    if (isSelected) Color(clubColor).copy(alpha = 0.20f) else CardSurface.copy(alpha = 0.90f),
                                    label = "clubBg_$index",
                                )
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = bgColor,
                                    border = BorderStroke(borderWidth, borderColor),
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { onSelectClub(index) }
                                        .testTag("club_card_$index"),
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 6.dp, vertical = 8.dp),
                                    ) {
                                        ClubCrestBadge(
                                            clubIndex = index,
                                            clubColorHex = clubColor,
                                            clubName = clubName,
                                            size = 48.dp,
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = clubName,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (isSelected) Color.White else TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Center,
                                        )
                                        Text(
                                            text = GameConstants.CLUB_CITIES[index],
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (isSelected) PitchEmerald else TextSecondary,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        TacticalCard(
            containerColor = Color.Transparent,
            borderColor = Color(selectedColor).copy(alpha = 0.65f),
            borderWidth = 1.5.dp,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(selectedColor).copy(alpha = 0.28f),
                                MidnightPitch.copy(alpha = 0.94f),
                            )
                        )
                    )
                    .padding(18.dp),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        StatPill(text = "النادي المختار", accentColor = ChampionGold)
                        Spacer(modifier = Modifier.height(10.dp))
                        ClubCrestBadge(
                            clubIndex = selectedIndex,
                            clubColorHex = selectedColor,
                            clubName = selectedClubName,
                            size = 72.dp,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = selectedClubName,
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = "مدينة $selectedCity • الدوري المصري الممتاز",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        MiniInfoTile(Icons.Default.Payments, "الميزانية", "25 م", PitchEmerald, Modifier.weight(1f))
                        MiniInfoTile(Icons.Default.Groups, "القايمة", "16 لاعب", TextPrimary, Modifier.weight(1f))
                        MiniInfoTile(Icons.Default.EmojiEvents, "المنافسة", "14 جولة", ChampionGold, Modifier.weight(1f))
                    }

                    Column(modifier = Modifier.fillMaxWidth()) {
                        if (savedGame != null) {
                            Text(
                                text = "بدء مسيرة جديدة هيستبدل الحفظ الحالي على الجهاز",
                                style = MaterialTheme.typography.bodySmall,
                                color = ChampionGold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                            )
                        }
                        Button(
                            onClick = { onConfirmStart(selectedIndex) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PitchEmeraldDeep,
                                contentColor = Color.White,
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("confirm_club_button"),
                        ) {
                            Text(
                                text = "درّب $selectedClubName",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniInfoTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(CardSurfaceElevated.copy(alpha = 0.72f))
            .border(1.dp, CardStroke.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
            .padding(vertical = 8.dp, horizontal = 4.dp),
    ) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            fontFamily = ReadexProFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = accent,
            maxLines = 1,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            maxLines = 1,
        )
    }
}
