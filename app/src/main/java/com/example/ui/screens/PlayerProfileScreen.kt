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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbUp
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
import com.example.data.engine.GameEngine
import com.example.data.engine.WorldCatalog
import com.example.data.model.GameState
import com.example.data.model.Player
import com.example.ui.components.PlayerAvatar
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
fun PlayerProfileScreen(
    game: GameState,
    playerIndex: Int,
    comparePlayerIndex: Int,
    playerNote: String,
    onBack: () -> Unit,
    onStepPlayer: (Int) -> Unit,
    onSetCaptain: (String) -> Unit,
    onToggleFavorite: (Int) -> Unit,
    onSetShirtNumber: (Int, Int) -> Unit,
    onRenewContract: (Int) -> Unit,
    onTalkPlayer: (Int, Float) -> Unit,
    onSelectCompare: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val team = game.myTeam
    val safeIdx = playerIndex.coerceIn(0, (team.players.size - 1).coerceAtLeast(0))
    val player = team.players.getOrNull(safeIdx) ?: return
    val isCaptain = game.captainName == player.name && player.name.isNotBlank()
    val price = GameEngine.playerPrice(player)
    val renewCost = (price * 0.2).toInt().coerceAtLeast(1)
    val wageEst = String.format("%.2f", 0.05 + (player.rating - 50).coerceAtLeast(0) * 0.015)
    val starCount = ((player.rating - 50) / 8).coerceIn(1, 5)
    val attrKeys = if (player.posCode == "GK") WorldCatalog.GK_ATTR_KEYS else WorldCatalog.OUTFIELD_ATTR_KEYS
    val effectiveAttrs = remember(player) {
        if (player.attributes.isNotEmpty()) player.attributes
        else WorldCatalog.generateAttributes(player.posCode, player.rating, player.name)
    }
    val effectivePot = maxOf(player.potential, player.rating)

    var showShirtDialog by remember { mutableStateOf(false) }
    var showComparePicker by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Hero Player Banner
        TacticalCard(
            borderColor = RatingColor(player.rating).copy(alpha = 0.7f),
            borderWidth = 1.5.dp,
            containerColor = Color.Transparent,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                RatingColor(player.rating).copy(alpha = 0.22f),
                                MidnightPitch.copy(alpha = 0.94f),
                                CardSurface.copy(alpha = 0.94f),
                            )
                        )
                    )
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    OutlinedButton(
                        onClick = onBack,
                        border = BorderStroke(1.dp, CardStroke),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(48.dp).testTag("profile_back_btn"),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "رجوع", tint = TextPrimary, modifier = Modifier.size(18.dp))
                    }

                    PlayerAvatar(
                        name = player.name,
                        photoUrl = player.photoUrl,
                        size = 72.dp,
                        accentColor = RatingColor(player.rating),
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = player.name,
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (isCaptain) StatPill("قائد 🅒", accentColor = ChampionGold)
                            if (player.isFavorite) Icon(Icons.Default.Star, contentDescription = "مفضل", tint = ChampionGold, modifier = Modifier.size(18.dp))
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            StatPill(player.posCode, accentColor = BroadcastCyan)
                            StatPill(player.group, accentColor = PitchEmerald)
                            Text(
                                text = "★".repeat(starCount) + "☆".repeat(5 - starCount),
                                color = ChampionGold,
                                fontSize = 13.sp,
                            )
                            Text(
                                text = "• ${team.club} #${player.shirtNumber.takeIf { it > 0 } ?: (safeIdx + 1)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                        }
                    }
                }

                // OVR + Potential + Prev/Next arrows
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .background(VoidNavy)
                                .border(2.5.dp, RatingColor(player.rating), CircleShape),
                        ) {
                            Text(
                                text = "${player.rating}",
                                fontFamily = ReadexProFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                color = RatingColor(player.rating),
                            )
                        }
                        Text(
                            text = "إمكانية $effectivePot",
                            fontFamily = ReadexProFontFamily,
                            fontSize = 10.sp,
                            color = PitchEmerald,
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = { onStepPlayer(-1) },
                            border = BorderStroke(1.dp, CardStroke),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(48.dp).testTag("profile_prev_btn"),
                        ) {
                            Text("السابق", fontSize = 11.sp, color = TextPrimary)
                        }
                        OutlinedButton(
                            onClick = { onStepPlayer(1) },
                            border = BorderStroke(1.dp, CardStroke),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(48.dp).testTag("profile_next_btn"),
                        ) {
                            Text("التالي", fontSize = 11.sp, color = TextPrimary)
                        }
                    }
                }
            }
        }

        if (playerNote.isNotBlank()) {
            TacticalCard(
                containerColor = PitchEmerald.copy(alpha = 0.14f),
                borderColor = PitchEmerald,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = playerNote,
                    style = MaterialTheme.typography.titleSmall,
                    color = PitchEmerald,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                )
            }
        }

        // Main Split: Left/Right = Info Cards & FM Attributes
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Right column: Personal + Contract + Performance
            Column(
                modifier = Modifier.weight(1.15f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                InfoSectionCard(
                    title = "المعلومات الشخصية",
                    items = listOf(
                        "الجنسية" to player.nationality,
                        "السن" to "${player.age} سنة",
                        "تاريخ الميلاد" to player.birthDate.ifBlank { "غير متوفر" },
                        "القدم المفضلة" to player.preferredFoot,
                        "الطول" to "${player.heightCm} سم",
                        "الوزن" to "${player.weightKg} كجم",
                    ),
                )

                InfoSectionCard(
                    title = "العقد والقيمة السوقية",
                    items = listOf(
                        "القيمة السوقية" to "$price مليون",
                        "باقي في العقد" to "${player.contractYears} سنين",
                        "الراتب التقديري" to "$wageEst م/جولة",
                        "رقم القميص" to "#${player.shirtNumber.takeIf { it > 0 } ?: (safeIdx + 1)}",
                    ),
                )

                InfoSectionCard(
                    title = "الحالة والأداء",
                    items = listOf(
                        "اللياقة" to if (player.outMatches > 0) "${player.outReason} (${player.outMatches})" else "${player.fitness}%",
                        "الفورمة" to String.format("%.1f / 10", player.form),
                        "الأهداف" to "${player.goals} هدف",
                        "البطاقات الصفراء" to "${player.yellowCards}",
                        "الإمكانية القصوى" to "$effectivePot",
                        "الميزة" to player.trait.ifBlank { "لاعب متوازن" },
                    ),
                )
            }

            // Left column: FM Attribute Bars + Manager Actions
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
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
                            Text("المهارات والقدرات (FM)", style = MaterialTheme.typography.titleMedium, color = ChampionGold)
                            StatPill(if (player.posCode == "GK") "حارس مرمى" else "لاعب ميدان", accentColor = BroadcastCyan)
                        }
                        attrKeys.forEach { key ->
                            val value = effectiveAttrs[key] ?: player.rating
                            AttributeProgressBar(label = key, value = value)
                        }
                    }
                }

                // Action Buttons Grid
                TacticalCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text("قرارات المدرب", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            ActionChipButton(
                                label = if (isCaptain) "القائد ✓" else "تعيين قائد",
                                icon = Icons.Default.Star,
                                accent = ChampionGold,
                                onClick = { onSetCaptain(player.name) },
                                modifier = Modifier.weight(1f).testTag("profile_captain_btn"),
                            )
                            ActionChipButton(
                                label = if (player.isFavorite) "إزالة مفضل" else "المفضلة",
                                icon = if (player.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                accent = AlertCrimson,
                                onClick = { onToggleFavorite(safeIdx) },
                                modifier = Modifier.weight(1f).testTag("profile_fav_btn"),
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            ActionChipButton(
                                label = "امدحه (+فورمة)",
                                icon = Icons.Default.ThumbUp,
                                accent = PitchEmerald,
                                onClick = { onTalkPlayer(safeIdx, 0.3f) },
                                modifier = Modifier.weight(1f).testTag("profile_praise_btn"),
                            )
                            ActionChipButton(
                                label = "انتقده",
                                icon = Icons.Default.ThumbDown,
                                accent = WarnAmber,
                                onClick = { onTalkPlayer(safeIdx, -0.3f) },
                                modifier = Modifier.weight(1f).testTag("profile_criticize_btn"),
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            ActionChipButton(
                                label = "رقم القميص",
                                icon = Icons.Default.Edit,
                                accent = BroadcastCyan,
                                onClick = { showShirtDialog = true },
                                modifier = Modifier.weight(1f).testTag("profile_shirt_btn"),
                            )
                            ActionChipButton(
                                label = "مقارنة بلاعب",
                                icon = Icons.Default.CompareArrows,
                                accent = TextPrimary,
                                onClick = { showComparePicker = true },
                                modifier = Modifier.weight(1f).testTag("profile_compare_btn"),
                            )
                        }
                        Button(
                            onClick = { onRenewContract(safeIdx) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PitchEmeraldDeep,
                                contentColor = Color.White,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("profile_renew_btn"),
                        ) {
                            Text(
                                text = "تجديد العقد سنتين ($renewCost مليون)",
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            }
        }
    }

    // Shirt Number Picker Dialog (1..40)
    if (showShirtDialog) {
        AlertDialog(
            onDismissRequest = { showShirtDialog = false },
            containerColor = MidnightPitch,
            title = { Text("اختار رقم القميص", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    (1..40).chunked(5).forEach { rowNums ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            rowNums.forEach { num ->
                                val selected = num == player.shirtNumber
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (selected) PitchEmeraldDeep else CardSurface,
                                    border = BorderStroke(1.dp, if (selected) PitchEmerald else CardStroke),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable {
                                            onSetShirtNumber(safeIdx, num)
                                            showShirtDialog = false
                                        },
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "$num",
                                            fontFamily = ReadexProFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) Color.White else TextPrimary,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showShirtDialog = false }) {
                    Text("إغلاق", color = PitchEmerald)
                }
            },
        )
    }

    // Compare Player Picker Dialog
    if (showComparePicker) {
        AlertDialog(
            onDismissRequest = { showComparePicker = false },
            containerColor = MidnightPitch,
            title = { Text("اختار لاعب للمقارنة", color = TextPrimary) },
            text = {
                LazyColumn(
                    modifier = Modifier.height(260.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    itemsIndexed(team.players) { idx, candidate ->
                        if (idx != safeIdx) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(CardSurface)
                                    .clickable {
                                        onSelectCompare(idx)
                                        showComparePicker = false
                                    }
                                    .padding(horizontal = 10.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("${candidate.name} (${candidate.posCode})", color = TextPrimary, style = MaterialTheme.typography.bodyMedium)
                                Text("${candidate.rating}", fontFamily = ReadexProFontFamily, fontWeight = FontWeight.Bold, color = RatingColor(candidate.rating))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showComparePicker = false }) {
                    Text("إغلاق", color = TextSecondary)
                }
            },
        )
    }

    // Side-by-Side Comparison Dialog
    if (comparePlayerIndex in team.players.indices && comparePlayerIndex != safeIdx) {
        val other = team.players[comparePlayerIndex]
        AlertDialog(
            onDismissRequest = { onSelectCompare(-1) },
            containerColor = MidnightPitch,
            title = { Text("مقارنة اللاعبين", color = ChampionGold) },
            text = {
                ComparePlayersContent(playerA = player, playerB = other, attrKeys = attrKeys)
            },
            confirmButton = {
                TextButton(onClick = { onSelectCompare(-1) }) {
                    Text("تمام", color = PitchEmerald)
                }
            },
        )
    }
}

@Composable
private fun InfoSectionCard(
    title: String,
    items: List<Pair<String, String>>,
) {
    TacticalCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = PitchEmerald)
            items.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    pair.forEach { (label, value) ->
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(VoidNavy.copy(alpha = 0.72f))
                                .border(1.dp, CardStroke.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                        ) {
                            Text(label, style = MaterialTheme.typography.bodySmall, fontSize = 10.sp, color = TextSecondary)
                            Text(
                                text = value,
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun AttributeProgressBar(
    label: String,
    value: Int,
) {
    val clamped = value.coerceIn(0, 99)
    val progress by animateFloatAsState(
        targetValue = clamped / 99f,
        animationSpec = tween(420),
        label = "attr_$label",
    )
    val barColor = when {
        clamped >= 82 -> PitchEmerald
        clamped >= 70 -> ChampionGold
        clamped >= 55 -> BroadcastCyan
        else -> AlertCrimson
    }
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
            Text(
                text = "$clamped",
                fontFamily = ReadexProFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = barColor,
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(VoidNavy.copy(alpha = 0.85f)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(6.dp))
                    .background(barColor),
            )
        }
    }
}

@Composable
private fun ActionChipButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = CardSurfaceElevated.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.65f)),
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 8.dp),
        ) {
            Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(5.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextPrimary, maxLines = 1)
        }
    }
}

@Composable
private fun ComparePlayersContent(
    playerA: Player,
    playerB: Player,
    attrKeys: List<String>,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(GameEngine.shortName(playerA.name), color = PitchEmerald, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
            Text("المعيار", color = TextSecondary, modifier = Modifier.width(72.dp), textAlign = TextAlign.Center)
            Text(GameEngine.shortName(playerB.name), color = BroadcastCyan, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
        }
        val rows = mutableListOf(
            Triple("القوة", playerA.rating, playerB.rating),
            Triple("الإمكانية", maxOf(playerA.potential, playerA.rating), maxOf(playerB.potential, playerB.rating)),
            Triple("القيمة (م)", GameEngine.playerPrice(playerA), GameEngine.playerPrice(playerB)),
            Triple("السن", playerA.age, playerB.age),
        )
        attrKeys.forEach { k ->
            val aVal = playerA.attributes[k] ?: playerA.rating
            val bVal = playerB.attributes[k] ?: playerB.rating
            rows.add(Triple(k, aVal, bVal))
        }
        rows.forEach { (label, a, b) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(VoidNavy.copy(alpha = 0.7f))
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "$a",
                    fontFamily = ReadexProFontFamily,
                    fontWeight = if (a >= b) FontWeight.Bold else FontWeight.Normal,
                    color = if (a > b) PitchEmerald else TextPrimary,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                )
                Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary, modifier = Modifier.width(72.dp), textAlign = TextAlign.Center)
                Text(
                    text = "$b",
                    fontFamily = ReadexProFontFamily,
                    fontWeight = if (b >= a) FontWeight.Bold else FontWeight.Normal,
                    color = if (b > a) BroadcastCyan else TextPrimary,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
