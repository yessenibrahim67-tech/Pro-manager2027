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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import com.example.ui.components.FitnessColor
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.RatingColor
import com.example.ui.components.StatPill
import com.example.ui.components.TacticalCard
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.BroadcastCyan
import com.example.ui.theme.CardStroke
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceAlt
import com.example.ui.theme.ChampionGold
import com.example.ui.theme.MidnightPitch
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.PitchEmeraldDark
import com.example.ui.theme.PitchEmeraldDeep
import com.example.ui.theme.ReadexProFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidNavy
import com.example.ui.viewmodel.PlayersFilter
import com.example.ui.viewmodel.PlayersSortBy

@Composable
fun PlayersListScreen(
    game: GameState,
    sortBy: PlayersSortBy,
    sortAsc: Boolean,
    searchQuery: String,
    filter: PlayersFilter,
    onSelectSort: (PlayersSortBy) -> Unit,
    onSearchChange: (String) -> Unit,
    onSelectFilter: (PlayersFilter) -> Unit,
    onOpenPlayer: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val myTeam = game.myTeam
    val indexedFiltered = remember(myTeam.players, sortBy, sortAsc, searchQuery, filter) {
        val q = searchQuery.trim().lowercase()
        val base = myTeam.players.mapIndexed { idx, p -> idx to p }.filter { (_, p) ->
            val matchesFilter = when (filter) {
                PlayersFilter.ALL -> true
                PlayersFilter.U21 -> p.age <= 21
                PlayersFilter.INJURED -> p.outMatches > 0
                PlayersFilter.FAVORITES -> p.isFavorite
                PlayersFilter.EXPIRING -> p.contractYears <= 1
            }
            val matchesSearch = q.isEmpty() ||
                p.name.lowercase().contains(q) ||
                p.posCode.lowercase().contains(q) ||
                p.nationality.lowercase().contains(q) ||
                p.group.lowercase().contains(q)
            matchesFilter && matchesSearch
        }
        val sorted = when (sortBy) {
            PlayersSortBy.NAME -> base.sortedBy { it.second.name }
            PlayersSortBy.POS -> base.sortedBy { it.second.posCode }
            PlayersSortBy.AGE -> base.sortedBy { it.second.age }
            PlayersSortBy.RATING -> base.sortedBy { it.second.rating }
            PlayersSortBy.FITNESS -> base.sortedBy { it.second.fitness }
            PlayersSortBy.FORM -> base.sortedBy { it.second.form }
            PlayersSortBy.GOALS -> base.sortedBy { it.second.goals }
            PlayersSortBy.VALUE -> base.sortedBy { GameEngine.playerPrice(it.second) }
        }
        if (sortAsc) sorted else sorted.reversed()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Header + Search + Value pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "قايمة لاعيبة ${myTeam.club}",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                )
                Text(
                    text = "اضغط على عنوان أي عمود للترتيب • ${indexedFiltered.size} من ${myTeam.players.size} لاعب",
                    style = MaterialTheme.typography.bodySmall,
                    color = PitchEmerald,
                )
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("ابحث بالاسم أو المركز أو الجنسية...", fontSize = 11.sp, color = TextSecondary) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp)) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Default.Close, contentDescription = "مسح البحث", tint = TextSecondary, modifier = Modifier.size(18.dp))
                        }
                    }
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PitchEmerald,
                    unfocusedBorderColor = CardStroke,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedContainerColor = VoidNavy.copy(alpha = 0.8f),
                    unfocusedContainerColor = VoidNavy.copy(alpha = 0.8f),
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .width(260.dp)
                    .testTag("players_search_input"),
            )

            Spacer(modifier = Modifier.width(8.dp))

            StatPill(
                text = "قيمة الفريق ${GameEngine.squadValue(myTeam)} م",
                accentColor = ChampionGold,
            )
        }

        // Filter Chips row
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            items(PlayersFilter.entries) { f ->
                val active = f == filter
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (active) PitchEmeraldDark else CardSurface,
                    border = BorderStroke(1.dp, if (active) PitchEmerald else CardStroke),
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelectFilter(f) }
                        .testTag("players_filter_${f.name}"),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 14.dp),
                    ) {
                        Text(
                            text = f.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (active) PitchEmerald else TextSecondary,
                        )
                    }
                }
            }
        }

        // FM-style Column-Sortable Squad Data Table
        TacticalCard(
            containerColor = MidnightPitch.copy(alpha = 0.90f),
            modifier = Modifier.fillMaxWidth().weight(1f),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Clickable Sortable Column Header Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(PitchEmeraldDeep.copy(alpha = 0.88f))
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SortableHeaderCell(
                        label = "اللاعب",
                        sortKey = PlayersSortBy.NAME,
                        currentSort = sortBy,
                        sortAsc = sortAsc,
                        onClick = { onSelectSort(PlayersSortBy.NAME) },
                        modifier = Modifier.weight(1.9f),
                        alignStart = true,
                    )
                    SortableHeaderCell("المركز", PlayersSortBy.POS, sortBy, sortAsc, { onSelectSort(PlayersSortBy.POS) }, Modifier.width(62.dp))
                    Text(
                        text = "الجنسية",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.width(80.dp),
                    )
                    SortableHeaderCell("السن", PlayersSortBy.AGE, sortBy, sortAsc, { onSelectSort(PlayersSortBy.AGE) }, Modifier.width(52.dp))
                    SortableHeaderCell("القوة", PlayersSortBy.RATING, sortBy, sortAsc, { onSelectSort(PlayersSortBy.RATING) }, Modifier.width(68.dp))
                    SortableHeaderCell("اللياقة", PlayersSortBy.FITNESS, sortBy, sortAsc, { onSelectSort(PlayersSortBy.FITNESS) }, Modifier.width(62.dp))
                    SortableHeaderCell("الفورمة", PlayersSortBy.FORM, sortBy, sortAsc, { onSelectSort(PlayersSortBy.FORM) }, Modifier.width(62.dp))
                    SortableHeaderCell("أهداف", PlayersSortBy.GOALS, sortBy, sortAsc, { onSelectSort(PlayersSortBy.GOALS) }, Modifier.width(54.dp))
                    SortableHeaderCell("القيمة", PlayersSortBy.VALUE, sortBy, sortAsc, { onSelectSort(PlayersSortBy.VALUE) }, Modifier.width(68.dp))
                }

                if (indexedFiltered.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("مفيش لاعيبة مطابقين للبحث أو الفلتر", color = TextSecondary)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        items(indexedFiltered, key = { (_, p) -> p.id }) { (origIdx, player) ->
                            val isStarter = origIdx < 11
                            val isCaptain = game.captainName == player.name && player.name.isNotBlank()
                            val price = GameEngine.playerPrice(player)
                            val fitColor = FitnessColor(player.fitness, player.outMatches > 0)
                            val rowBg = when {
                                isStarter -> CardSurface.copy(alpha = 0.86f)
                                else -> CardSurfaceAlt.copy(alpha = 0.68f)
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 6.dp, vertical = 1.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(rowBg)
                                    .border(
                                        width = if (isCaptain) 1.5.dp else 0.dp,
                                        color = if (isCaptain) ChampionGold else Color.Transparent,
                                        shape = RoundedCornerShape(10.dp),
                                    )
                                    .clickable { onOpenPlayer(origIdx) }
                                    .padding(horizontal = 10.dp, vertical = 7.dp)
                                    .testTag("player_row_$origIdx"),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1.9f),
                                ) {
                                    PlayerAvatar(
                                        name = player.name,
                                        photoUrl = player.photoUrl,
                                        size = 34.dp,
                                        accentColor = if (isStarter) PitchEmerald else CardStroke,
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Text(
                                                text = player.name,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = Color.White,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            if (isCaptain) Text("🅒", fontSize = 11.sp, color = ChampionGold)
                                            if (player.isFavorite) Icon(Icons.Default.Star, contentDescription = "مفضل", tint = ChampionGold, modifier = Modifier.size(13.dp))
                                            if (player.outMatches > 0) Icon(Icons.Default.LocalHospital, contentDescription = "مصاب", tint = AlertCrimson, modifier = Modifier.size(13.dp))
                                        }
                                        Text(
                                            text = "#${player.shirtNumber.takeIf { it > 0 } ?: (origIdx + 1)} • ${if (isStarter) "أساسي" else "بديل"} • عقد ${player.contractYears}س",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontSize = 10.sp,
                                            color = if (player.contractYears <= 1) AlertCrimson else TextSecondary,
                                            maxLines = 1,
                                        )
                                    }
                                }

                                DataCell(player.posCode, Modifier.width(62.dp), BroadcastCyan, FontWeight.Bold)
                                Text(
                                    text = player.nationality,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.width(80.dp),
                                )
                                DataCell("${player.age}", Modifier.width(52.dp), TextPrimary)
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.width(68.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                                    ) {
                                        Text(
                                            text = "${player.rating}",
                                            fontFamily = ReadexProFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = RatingColor(player.rating),
                                        )
                                        if (player.potential > player.rating) {
                                            Text(
                                                text = "↗${player.potential}",
                                                fontFamily = ReadexProFontFamily,
                                                fontSize = 9.sp,
                                                color = PitchEmerald,
                                            )
                                        }
                                    }
                                }
                                DataCell(
                                    text = if (player.outMatches > 0) "${player.outMatches}م" else "${player.fitness}%",
                                    modifier = Modifier.width(62.dp),
                                    color = fitColor,
                                    weight = FontWeight.SemiBold,
                                )
                                DataCell(String.format("%.1f", player.form), Modifier.width(62.dp), if (player.form >= 7f) PitchEmerald else ChampionGold)
                                DataCell("${player.goals}", Modifier.width(54.dp), if (player.goals > 0) ChampionGold else TextSecondary)
                                DataCell("${price}م", Modifier.width(68.dp), ChampionGold, FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SortableHeaderCell(
    label: String,
    sortKey: PlayersSortBy,
    currentSort: PlayersSortBy,
    sortAsc: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    alignStart: Boolean = false,
) {
    val active = sortKey == currentSort
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (alignStart) Arrangement.Start else Arrangement.Center,
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp)
            .testTag("players_col_${sortKey.name}"),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
            color = if (active) ChampionGold else Color.White,
            maxLines = 1,
        )
        if (active) {
            Spacer(modifier = Modifier.width(2.dp))
            Icon(
                imageVector = if (sortAsc) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                contentDescription = if (sortAsc) "تصاعدي" else "تنازلي",
                tint = ChampionGold,
                modifier = Modifier.size(12.dp),
            )
        }
    }
}

@Composable
private fun DataCell(
    text: String,
    modifier: Modifier,
    color: Color,
    weight: FontWeight = FontWeight.Normal,
) {
    Text(
        text = text,
        fontFamily = ReadexProFontFamily,
        fontWeight = weight,
        fontSize = 12.sp,
        color = color,
        textAlign = TextAlign.Center,
        modifier = modifier,
    )
}
