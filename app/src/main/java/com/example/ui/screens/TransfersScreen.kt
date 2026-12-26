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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.TravelExplore
import androidx.compose.material.icons.filled.Upgrade
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.engine.GameEngine
import com.example.data.model.GameState
import com.example.data.model.IncomingOffer
import com.example.data.model.MarketListing
import com.example.data.model.NegotiationResult
import com.example.data.model.TransferRecord
import com.example.data.model.TransferWindowStatus
import com.example.ui.components.ClubCrestOrLogo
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
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun TransfersScreen(
    game: GameState,
    subTab: Int,
    searchQuery: String,
    groupFilter: String,
    selectedPlayerId: String?,
    lastNegotiationResult: NegotiationResult?,
    onSelectSubTab: (Int) -> Unit,
    onSearchChange: (String) -> Unit,
    onSelectGroup: (String) -> Unit,
    onSelectPlayer: (String) -> Unit,
    onUpgradeScouts: () -> Unit,
    onScoutPlayer: (String) -> Unit,
    onToggleShortlist: (String) -> Unit,
    onSubmitOffer: (sellerClubId: Int, playerId: String, fee: Int, wage: Float, years: Int) -> Unit,
    onClearNegotiationResult: () -> Unit,
    onAcceptOffer: (String) -> Unit,
    onCounterOffer: (String) -> Unit,
    onRejectOffer: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val windowStatus = game.transferWindowStatus
    val windowColor = when (windowStatus) {
        TransferWindowStatus.SUMMER -> PitchEmerald
        TransferWindowStatus.WINTER -> BroadcastCyan
        TransferWindowStatus.CLOSED -> AlertCrimson
    }
    val scoutCost = GameEngine.scoutUpgradeCost(game.scoutLevel)
    val onlyShortlist = subTab == 2
    val listings = remember(game.teams, game.scoutedPlayerIds, game.shortlistIds, game.scoutLevel, searchQuery, groupFilter, onlyShortlist) {
        GameEngine.buildTransferMarket(game, searchQuery, groupFilter, onlyShortlist)
    }
    val selectedListing = listings.firstOrNull { it.player.id == selectedPlayerId } ?: listings.firstOrNull()
    var negotiatingListing by remember { mutableStateOf<MarketListing?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Window Status & Scouts Header Card
        TacticalCard(
            containerColor = MidnightPitch.copy(alpha = 0.94f),
            borderColor = windowColor.copy(alpha = 0.45f),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(windowColor.copy(alpha = 0.16f), Color.Transparent)))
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
                            .background(windowColor.copy(alpha = 0.18f))
                            .border(1.dp, windowColor.copy(alpha = 0.7f), RoundedCornerShape(12.dp)),
                    ) {
                        Icon(Icons.Default.Storefront, contentDescription = "الانتقالات", tint = windowColor, modifier = Modifier.size(24.dp))
                    }
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("سوق الانتقالات والكشافة", style = MaterialTheme.typography.titleLarge, color = Color.White)
                            StatPill(windowStatus.label, windowColor)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("شبكة الكشافة: مستوى ${game.scoutLevel}/5", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            repeat(5) { idx ->
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = if (idx < game.scoutLevel) ChampionGold else CardStroke,
                                    modifier = Modifier.size(12.dp),
                                )
                            }
                            Text(" • الميزانية: ${game.money} مليون", style = MaterialTheme.typography.bodySmall, color = ChampionGold)
                        }
                    }
                }

                if (game.scoutLevel < 5) {
                    Button(
                        onClick = onUpgradeScouts,
                        enabled = game.money >= scoutCost,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ChampionGold,
                            contentColor = VoidNavy,
                            disabledContainerColor = CardSurfaceAlt,
                            disabledContentColor = TextSecondary,
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(48.dp).testTag("upgrade_scouts_btn"),
                    ) {
                        Icon(Icons.Default.Upgrade, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("تطوير الكشافة ($scoutCost م)", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                    }
                } else {
                    StatPill("كشافة عالمية", ChampionGold, ChampionGoldDark)
                }
            }
        }

        // Sub-tabs Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TransferSubTab("السوق والكشافة", subTab == 0, { onSelectSubTab(0) }, "tr_tab_market")
            TransferSubTab(
                label = "عروض البيع (${game.incomingOffers.size})",
                selected = subTab == 1,
                onClick = { onSelectSubTab(1) },
                testTag = "tr_tab_offers",
                highlightBadge = game.incomingOffers.isNotEmpty(),
            )
            TransferSubTab("المختصرة (${game.shortlistIds.size})", subTab == 2, { onSelectSubTab(2) }, "tr_tab_shortlist")
            TransferSubTab("سجل الصفقات (${game.transferHistory.size})", subTab == 3, { onSelectSubTab(3) }, "tr_tab_history")
        }

        when (subTab) {
            0, 2 -> MarketAndScoutsTab(
                game = game,
                listings = listings,
                selected = selectedListing,
                searchQuery = searchQuery,
                groupFilter = groupFilter,
                onlyShortlist = onlyShortlist,
                onSearchChange = onSearchChange,
                onSelectGroup = onSelectGroup,
                onSelectPlayer = onSelectPlayer,
                onScoutPlayer = onScoutPlayer,
                onToggleShortlist = onToggleShortlist,
                onStartNegotiation = { listing ->
                    onClearNegotiationResult()
                    negotiatingListing = listing
                },
                modifier = Modifier.weight(1f),
            )
            1 -> IncomingOffersTab(
                offers = game.incomingOffers,
                isWindowOpen = game.isTransferWindowOpen,
                onAccept = onAcceptOffer,
                onCounter = onCounterOffer,
                onReject = onRejectOffer,
                modifier = Modifier.weight(1f),
            )
            else -> TransferHistoryTab(
                records = game.transferHistory,
                modifier = Modifier.weight(1f),
            )
        }
    }

    negotiatingListing?.let { listing ->
        NegotiationDialog(
            game = game,
            listing = listing,
            result = lastNegotiationResult,
            onDismiss = {
                onClearNegotiationResult()
                negotiatingListing = null
            },
            onSubmit = { fee, wage, years ->
                onSubmitOffer(listing.sellerClubId, listing.player.id, fee, wage, years)
            },
        )
    }
}

@Composable
private fun TransferSubTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    highlightBadge: Boolean = false,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) PitchEmeraldDeep else CardSurface,
        border = BorderStroke(
            width = 1.dp,
            color = when {
                selected -> PitchEmerald
                highlightBadge -> ChampionGold
                else -> CardStroke
            },
        ),
        modifier = Modifier
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) Color.White else if (highlightBadge) ChampionGold else TextSecondary,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun MarketAndScoutsTab(
    game: GameState,
    listings: List<MarketListing>,
    selected: MarketListing?,
    searchQuery: String,
    groupFilter: String,
    onlyShortlist: Boolean,
    onSearchChange: (String) -> Unit,
    onSelectGroup: (String) -> Unit,
    onSelectPlayer: (String) -> Unit,
    onScoutPlayer: (String) -> Unit,
    onToggleShortlist: (String) -> Unit,
    onStartNegotiation: (MarketListing) -> Unit,
    modifier: Modifier = Modifier,
) {
    val groups = listOf("الكل", "حارس", "دفاع", "وسط", "هجوم")
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Search + Position Filters
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("ابحث باللاعب أو النادي أو المركز...", fontSize = 11.sp, color = TextSecondary) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp)) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Default.Close, contentDescription = "مسح", tint = TextSecondary, modifier = Modifier.size(18.dp))
                        }
                    }
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PitchEmerald,
                    unfocusedBorderColor = CardStroke,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedContainerColor = VoidNavy.copy(alpha = 0.85f),
                    unfocusedContainerColor = VoidNavy.copy(alpha = 0.85f),
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.width(260.dp).testTag("market_search_input"),
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                items(groups) { g ->
                    val active = g == groupFilter
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (active) PitchEmeraldDark else CardSurface,
                        border = BorderStroke(1.dp, if (active) PitchEmerald else CardStroke),
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelectGroup(g) }
                            .testTag("market_group_$g"),
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                            Text(g, style = MaterialTheme.typography.labelMedium, color = if (active) PitchEmerald else TextSecondary)
                        }
                    }
                }
            }
        }

        if (listings.isEmpty()) {
            TacticalCard(modifier = Modifier.fillMaxWidth().weight(1f)) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = if (onlyShortlist) "القائمة المختصرة فارغة — اضغط أيقونة الحفظ على أي لاعب في السوق" else "مفيش لاعيبة مطابقين للبحث أو الفلتر",
                        color = TextSecondary,
                    )
                }
            }
            return
        }

        Row(
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Market List (Right)
            TacticalCard(
                containerColor = MidnightPitch.copy(alpha = 0.90f),
                modifier = Modifier.weight(1.2f).fillMaxHeight(),
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    items(listings.take(80), key = { it.player.id }) { item ->
                        val p = item.player
                        val isSelected = p.id == selected?.player?.id
                        val isShortlisted = p.id in game.shortlistIds
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) CardSurfaceAlt else CardSurface.copy(alpha = 0.78f),
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) PitchEmerald else CardStroke.copy(alpha = 0.65f),
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelectPlayer(p.id) }
                                .testTag("market_row_${p.id}"),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                PlayerAvatar(p.name, p.photoUrl, size = 36.dp, accentColor = if (item.isScouted) PitchEmerald else CardStroke)
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(p.name, style = MaterialTheme.typography.titleSmall, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        if (isShortlisted) Icon(Icons.Default.Bookmark, contentDescription = "مختصرة", tint = ChampionGold, modifier = Modifier.size(13.dp))
                                    }
                                    Text(
                                        text = "${item.sellerClubName} • ${p.posCode} • ${p.age}س • عقد ${p.contractYears}س",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontSize = 10.sp,
                                        color = TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text("${p.rating}", fontFamily = ReadexProFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = RatingColor(p.rating))
                                        Text(
                                            text = if (item.isScouted) "↗${p.potential}" else "↗??",
                                            fontFamily = ReadexProFontFamily,
                                            fontSize = 10.sp,
                                            color = if (item.isScouted) PitchEmerald else TextSecondary,
                                        )
                                    }
                                    Text(
                                        text = "${item.askingPrice} م",
                                        fontFamily = ReadexProFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = ChampionGold,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Player Scouting & Negotiation Inspector (Left)
            TacticalCard(
                containerColor = MidnightPitch.copy(alpha = 0.94f),
                borderColor = PitchEmerald.copy(alpha = 0.45f),
                modifier = Modifier.weight(0.95f).fillMaxHeight(),
            ) {
                if (selected == null) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("اختر لاعباً لعرض تقرير الكشافة والتفاوض", color = TextSecondary)
                    }
                } else {
                    val p = selected.player
                    val isShortlisted = p.id in game.shortlistIds
                    val scoutPrice = if (game.scoutLevel >= 4) 0 else 1
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            PlayerAvatar(p.name, p.photoUrl, size = 54.dp, accentColor = RatingColor(p.rating))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(p.name, style = MaterialTheme.typography.titleLarge, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    ClubCrestOrLogo(selected.sellerClubId, 0xFF39C6E6L, selected.sellerClubName, selected.sellerLogoUrl, size = 18.dp)
                                    Text("${selected.sellerClubName} • ${p.nationality}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                                Text("${p.group} (${p.posCode}) • ${p.age} سنة • قدم ${p.preferredFoot}", style = MaterialTheme.typography.bodySmall, color = BroadcastCyan)
                            }
                            IconButton(
                                onClick = { onToggleShortlist(p.id) },
                                modifier = Modifier.testTag("shortlist_btn"),
                            ) {
                                Icon(
                                    imageVector = if (isShortlisted) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                    contentDescription = "القائمة المختصرة",
                                    tint = if (isShortlisted) ChampionGold else TextSecondary,
                                )
                            }
                        }

                        // Key valuation tiles
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            MarketInfoTile("القوة", "${p.rating}", RatingColor(p.rating), Modifier.weight(1f))
                            MarketInfoTile("الإمكانية", if (selected.isScouted) "${p.potential}" else "??", PitchEmerald, Modifier.weight(1f))
                            MarketInfoTile("السعر المطلوب", "${selected.askingPrice}م", ChampionGold, Modifier.weight(1f))
                            MarketInfoTile("المرتب", "${String.format("%.1f", selected.estimatedWage)}م", BroadcastCyan, Modifier.weight(1f))
                        }

                        // Scout Report Card
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected.isScouted) PitchEmeraldDark.copy(alpha = 0.55f) else VoidNavy.copy(alpha = 0.85f))
                                .border(1.dp, if (selected.isScouted) PitchEmerald.copy(alpha = 0.6f) else CardStroke, RoundedCornerShape(12.dp))
                                .padding(10.dp),
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = if (selected.isScouted) "✓ تقرير الكشافة مكتمل" else "🔭 تقرير كشافة مبدئي",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected.isScouted) PitchEmerald else ChampionGold,
                                )
                                Text(selected.scoutReport, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                            }
                        }

                        // Compact attribute overview
                        val attrs = p.attributes.entries.take(6).toList()
                        if (attrs.isNotEmpty()) {
                            attrs.chunked(2).forEach { pair ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    pair.forEach { (k, v) ->
                                        val displayVal = if (selected.isScouted) "$v" else "${v - 4}-${(v + 4).coerceAtMost(99)}"
                                        Row(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(CardSurface)
                                                .padding(horizontal = 8.dp, vertical = 5.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Text(k, fontSize = 11.sp, color = TextSecondary)
                                            Text(
                                                displayVal,
                                                fontFamily = ReadexProFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                color = if (selected.isScouted && v >= 74) PitchEmerald else TextPrimary,
                                            )
                                        }
                                    }
                                    if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.weight(1f, fill = true))

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (!selected.isScouted) {
                                OutlinedButton(
                                    onClick = { onScoutPlayer(p.id) },
                                    border = BorderStroke(1.dp, BroadcastCyan),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = BroadcastCyan),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("scout_player_btn"),
                                ) {
                                    Icon(Icons.Default.TravelExplore, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (scoutPrice == 0) "إرسال كشاف (مجاني)" else "إرسال كشاف (-1م)",
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                }
                            }
                            Button(
                                onClick = { onStartNegotiation(selected) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (game.isTransferWindowOpen) PitchEmeraldDeep else CardSurfaceAlt,
                                    contentColor = if (game.isTransferWindowOpen) Color.White else TextSecondary,
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("open_negotiation_btn"),
                            ) {
                                Icon(Icons.Default.Handshake, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (game.isTransferWindowOpen) "تفاوض على التعاقد" else "القيد مغلق حالياً",
                                    style = MaterialTheme.typography.labelLarge,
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
private fun NegotiationDialog(
    game: GameState,
    listing: MarketListing,
    result: NegotiationResult?,
    onDismiss: () -> Unit,
    onSubmit: (fee: Int, wage: Float, years: Int) -> Unit,
) {
    val maxFee = max(listing.askingPrice + 10, game.money).coerceAtLeast(5)
    var fee by remember(listing.player.id) { mutableIntStateOf(listing.askingPrice.coerceAtMost(maxFee)) }
    var wage by remember(listing.player.id) { mutableFloatStateOf(listing.estimatedWage) }
    var years by remember(listing.player.id) { mutableIntStateOf(3) }

    Dialog(onDismissRequest = onDismiss) {
        TacticalCard(
            containerColor = MidnightPitch,
            borderColor = PitchEmerald,
            borderWidth = 1.5.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text("مفاوضات التعاقد مع ${listing.player.name}", style = MaterialTheme.typography.titleLarge, color = Color.White)
                        Text(
                            text = "${listing.sellerClubName} • السعر المطلوب ~${listing.askingPrice}م • ميزانيتك ${game.money}م",
                            style = MaterialTheme.typography.bodySmall,
                            color = ChampionGold,
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "إغلاق", tint = TextSecondary)
                    }
                }

                if (result != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (result.success) PitchEmeraldDark else AlertCrimson.copy(alpha = 0.2f))
                            .border(1.dp, if (result.success) PitchEmerald else AlertCrimson, RoundedCornerShape(12.dp))
                            .padding(12.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(result.title, style = MaterialTheme.typography.titleSmall, color = if (result.success) PitchEmerald else AlertCrimson)
                            Text("النادي: ${result.clubFeedback}", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                            Text("اللاعب: ${result.playerFeedback}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                    if (result.success) {
                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(containerColor = PitchEmeraldDeep, contentColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                        ) {
                            Text("مبروك الصفقة — رجوع للسوق", style = MaterialTheme.typography.labelLarge)
                        }
                        return@Column
                    }
                }

                // Fee Control
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("سعر الانتقال", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            IconButton(onClick = { fee = (fee - 1).coerceAtLeast(1) }) {
                                Icon(Icons.Default.Remove, contentDescription = "تقليل", tint = ChampionGold)
                            }
                            Text("$fee مليون", fontFamily = ReadexProFontFamily, fontWeight = FontWeight.Bold, color = ChampionGold, fontSize = 15.sp)
                            IconButton(onClick = { fee = (fee + 1).coerceAtMost(maxFee) }) {
                                Icon(Icons.Default.Add, contentDescription = "زيادة", tint = PitchEmerald)
                            }
                        }
                    }
                    Slider(
                        value = fee.toFloat(),
                        onValueChange = { fee = it.roundToInt().coerceIn(1, maxFee) },
                        valueRange = 1f..maxFee.toFloat(),
                        colors = SliderDefaults.colors(thumbColor = ChampionGold, activeTrackColor = ChampionGold),
                    )
                }

                // Wage Control
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("المرتب السنوي (تقدير: ${String.format("%.1f", listing.estimatedWage)}م)", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            IconButton(onClick = { wage = ((wage - 0.1f).coerceAtLeast(0.1f) * 10).roundToInt() / 10f }) {
                                Icon(Icons.Default.Remove, contentDescription = "تقليل المرتب", tint = BroadcastCyan)
                            }
                            Text("${String.format("%.1f", wage)} م", fontFamily = ReadexProFontFamily, fontWeight = FontWeight.Bold, color = BroadcastCyan, fontSize = 15.sp)
                            IconButton(onClick = { wage = ((wage + 0.1f).coerceAtMost(4.0f) * 10).roundToInt() / 10f }) {
                                Icon(Icons.Default.Add, contentDescription = "زيادة المرتب", tint = PitchEmerald)
                            }
                        }
                    }
                }

                // Contract Years Chips
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("مدة العقد", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        (1..5).forEach { y ->
                            val active = y == years
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (active) PitchEmeraldDark else CardSurface,
                                border = BorderStroke(1.dp, if (active) PitchEmerald else CardStroke),
                                modifier = Modifier
                                    .height(48.dp)
                                    .width(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { years = y },
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("${y}س", fontFamily = ReadexProFontFamily, fontWeight = FontWeight.Bold, color = if (active) PitchEmerald else TextSecondary)
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = { onSubmit(fee, wage, years) },
                    enabled = game.isTransferWindowOpen && fee <= game.money,
                    colors = ButtonDefaults.buttonColors(containerColor = PitchEmeraldDeep, contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("submit_offer_btn"),
                ) {
                    Icon(Icons.Default.Handshake, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("تقديم العرض الرسمي ($fee م)", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun IncomingOffersTab(
    offers: List<IncomingOffer>,
    isWindowOpen: Boolean,
    onAccept: (String) -> Unit,
    onCounter: (String) -> Unit,
    onReject: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (offers.isEmpty()) {
        TacticalCard(modifier = modifier.fillMaxWidth()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.LocalOffer, contentDescription = null, tint = ChampionGold, modifier = Modifier.size(40.dp))
                    Text("مفيش عروض بيع واردة حالياً", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text(
                        text = if (isWindowOpen) "العروض تصل تلقائياً بعد الجولات أثناء فترة القيد" else "ستبدأ العروض بالوصول عند فتح فترة القيد القادمة",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            }
        }
        return
    }

    TacticalCard(containerColor = MidnightPitch.copy(alpha = 0.90f), modifier = modifier.fillMaxWidth()) {
        LazyColumn(modifier = Modifier.fillMaxSize().padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(offers, key = { it.id }) { offer ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, ChampionGold.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Column(modifier = Modifier.weight(1.3f)) {
                            Text("${offer.playerName} (${offer.posCode} • ${offer.rating})", style = MaterialTheme.typography.titleSmall, color = Color.White)
                            Text("عرض من نادي ${offer.buyerClubName} • ينتهي بعد الجولة ${offer.expiresRound}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        StatPill("${offer.offeredFee} مليون", ChampionGold, ChampionGoldDark)
                        Button(
                            onClick = { onAccept(offer.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = PitchEmeraldDeep, contentColor = Color.White),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(48.dp).testTag("accept_offer_${offer.id}"),
                        ) { Text("قبول", style = MaterialTheme.typography.labelLarge) }
                        OutlinedButton(
                            onClick = { onCounter(offer.id) },
                            border = BorderStroke(1.dp, BroadcastCyan),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = BroadcastCyan),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(48.dp).testTag("counter_offer_${offer.id}"),
                        ) { Text("+2م", style = MaterialTheme.typography.labelLarge) }
                        OutlinedButton(
                            onClick = { onReject(offer.id) },
                            border = BorderStroke(1.dp, AlertCrimson.copy(alpha = 0.8f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = AlertCrimson),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(48.dp).testTag("reject_offer_${offer.id}"),
                        ) { Text("رفض", style = MaterialTheme.typography.labelLarge) }
                    }
                }
            }
        }
    }
}

@Composable
private fun TransferHistoryTab(
    records: List<TransferRecord>,
    modifier: Modifier = Modifier,
) {
    if (records.isEmpty()) {
        TacticalCard(modifier = modifier.fillMaxWidth()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.History, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(40.dp))
                    Text("لم تتم أي صفقات بعد", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text("كل صفقات الشراء والبيع ستُسجّل هنا مع قيمتها وتفاصيل العقد", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
        }
        return
    }

    TacticalCard(containerColor = MidnightPitch.copy(alpha = 0.90f), modifier = modifier.fillMaxWidth()) {
        LazyColumn(modifier = Modifier.fillMaxSize().padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(records) { rec ->
                val accent = if (rec.isIncoming) PitchEmerald else ChampionGold
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, CardStroke),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${if (rec.isIncoming) "↙ تعاقد جديد" else "↗ بيع لاعب"} • ${rec.playerName}",
                                style = MaterialTheme.typography.titleSmall,
                                color = accent,
                            )
                            Text(
                                text = "${rec.fromClub} → ${rec.toClub} • م${rec.season} ج${rec.round} • عقد ${rec.years}س",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                        }
                        StatPill("${if (rec.isIncoming) "-" else "+"}${rec.fee} م", accent)
                    }
                }
            }
        }
    }
}

@Composable
private fun MarketInfoTile(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(VoidNavy.copy(alpha = 0.8f))
            .border(1.dp, CardStroke.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
            .padding(vertical = 6.dp, horizontal = 4.dp),
    ) {
        Text(value, fontFamily = ReadexProFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = color)
        Text(label, fontSize = 9.sp, color = TextSecondary, maxLines = 1)
    }
}
