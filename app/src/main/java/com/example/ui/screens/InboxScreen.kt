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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material.icons.filled.SportsSoccer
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GameState
import com.example.data.model.InboxCategory
import com.example.data.model.InboxMessage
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
import com.example.ui.viewmodel.InboxFilter

@Composable
fun InboxScreen(
    game: GameState,
    filter: InboxFilter,
    selectedMessageId: String?,
    onSelectFilter: (InboxFilter) -> Unit,
    onSelectMessage: (String) -> Unit,
    onResolveAction: (messageId: String, actionId: String) -> Unit,
    onMarkAllRead: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val filtered = remember(game.inbox, filter) {
        when (filter) {
            InboxFilter.ALL -> game.inbox
            InboxFilter.URGENT -> game.inbox.filter { it.isUrgent || (it.requiresAction && it.resolvedLabel.isEmpty()) }
            InboxFilter.BOARD -> game.inbox.filter { it.category == InboxCategory.BOARD }
            InboxFilter.SQUAD -> game.inbox.filter { it.category == InboxCategory.SQUAD || it.category == InboxCategory.MEDICAL }
            InboxFilter.MATCH -> game.inbox.filter { it.category == InboxCategory.MATCH }
        }
    }
    val selected = filtered.firstOrNull { it.id == selectedMessageId } ?: filtered.firstOrNull()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Header + filters + mark all read
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "البريد الوارد",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                    )
                    if (game.unreadInboxCount > 0) {
                        StatPill("${game.unreadInboxCount} غير مقروءة", accentColor = PitchEmerald)
                    }
                    if (game.pendingActionInboxCount > 0) {
                        StatPill("${game.pendingActionInboxCount} قرار مطلوب", accentColor = AlertCrimson)
                    }
                }
                Text(
                    text = "اليوم ${game.currentDay} • الموسم ${game.season} • الجولة ${minOf(game.round + 1, game.totalRounds)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }

            if (game.unreadInboxCount > 0) {
                OutlinedButton(
                    onClick = onMarkAllRead,
                    border = BorderStroke(1.dp, CardStroke),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.height(48.dp).testTag("inbox_mark_all_read"),
                ) {
                    Icon(Icons.Default.DoneAll, contentDescription = null, tint = PitchEmerald, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("قراءة الكل", color = PitchEmerald, style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        // Filter row with live counts per category
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(InboxFilter.entries) { f ->
                val active = f == filter
                val matching = remember(game.inbox, f) {
                    when (f) {
                        InboxFilter.ALL -> game.inbox
                        InboxFilter.URGENT -> game.inbox.filter { it.isUrgent || (it.requiresAction && it.resolvedLabel.isEmpty()) }
                        InboxFilter.BOARD -> game.inbox.filter { it.category == InboxCategory.BOARD }
                        InboxFilter.SQUAD -> game.inbox.filter { it.category == InboxCategory.SQUAD || it.category == InboxCategory.MEDICAL }
                        InboxFilter.MATCH -> game.inbox.filter { it.category == InboxCategory.MATCH }
                    }
                }
                val unreadInTab = matching.count { !it.isRead }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (active) PitchEmeraldDark else CardSurface,
                    border = BorderStroke(
                        1.dp,
                        when {
                            active -> PitchEmerald
                            unreadInTab > 0 && f == InboxFilter.URGENT -> AlertCrimson.copy(alpha = 0.7f)
                            unreadInTab > 0 -> PitchEmerald.copy(alpha = 0.45f)
                            else -> CardStroke
                        }
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelectFilter(f) }
                        .testTag("inbox_filter_${f.name}"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 12.dp),
                    ) {
                        Text(
                            text = f.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (active) PitchEmerald else TextSecondary,
                        )
                        if (matching.isNotEmpty()) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(
                                        when {
                                            unreadInTab > 0 && f == InboxFilter.URGENT -> AlertCrimson
                                            unreadInTab > 0 -> PitchEmerald
                                            else -> VoidNavy.copy(alpha = 0.85f)
                                        }
                                    )
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                            ) {
                                Text(
                                    text = "${matching.size}",
                                    fontFamily = ReadexProFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = if (unreadInTab > 0 && f != InboxFilter.URGENT) VoidNavy else if (unreadInTab > 0) Color.White else TextSecondary,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Split Pane (RTL: Right = Messages List, Left = Message Reader)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            TacticalCard(
                containerColor = MidnightPitch.copy(alpha = 0.90f),
                modifier = Modifier
                    .weight(0.95f)
                    .fillMaxHeight(),
            ) {
                if (filtered.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Default.Email, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(40.dp))
                            Text("مفيش رسايل في القسم ده", color = TextSecondary)
                            if (game.inbox.isNotEmpty() && filter != InboxFilter.ALL) {
                                Button(
                                    onClick = { onSelectFilter(InboxFilter.ALL) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = PitchEmeraldDeep,
                                        contentColor = Color.White,
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.height(48.dp).testTag("inbox_show_all_button"),
                                ) {
                                    Text("عرض كل الرسايل (${game.inbox.size})", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        items(filtered, key = { it.id }) { msg ->
                            val isSelected = msg.id == selected?.id
                            InboxRowCard(
                                msg = msg,
                                isSelected = isSelected,
                                onClick = { onSelectMessage(msg.id) },
                            )
                        }
                    }
                }
            }

            // Reader panel
            TacticalCard(
                containerColor = MidnightPitch.copy(alpha = 0.92f),
                borderColor = if (selected?.requiresAction == true && selected.resolvedLabel.isEmpty()) AlertCrimson.copy(alpha = 0.7f) else CardStroke,
                modifier = Modifier
                    .weight(1.25f)
                    .fillMaxHeight(),
            ) {
                if (selected == null) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("اختار رسالة لقراءتها", color = TextSecondary)
                    }
                } else {
                    InboxReaderPane(
                        msg = selected,
                        onResolveAction = { actionId -> onResolveAction(selected.id, actionId) },
                    )
                }
            }
        }
    }
}

@Composable
private fun InboxRowCard(
    msg: InboxMessage,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val (catIcon, catColor) = categoryVisuals(msg.category)
    val needsDecision = msg.requiresAction && msg.resolvedLabel.isEmpty()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(
                when {
                    isSelected -> PitchEmeraldDark
                    !msg.isRead -> CardSurface.copy(alpha = 0.95f)
                    else -> CardSurfaceAlt.copy(alpha = 0.65f)
                }
            )
            .border(
                width = if (isSelected) 1.5.dp else if (needsDecision) 1.dp else 0.dp,
                color = when {
                    isSelected -> PitchEmerald
                    needsDecision -> AlertCrimson.copy(alpha = 0.75f)
                    else -> Color.Transparent
                },
                shape = RoundedCornerShape(12.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp)
            .testTag("inbox_row_${msg.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(catColor.copy(alpha = 0.16f)),
        ) {
            Icon(catIcon, contentDescription = null, tint = catColor, modifier = Modifier.size(18.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                if (!msg.isRead) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(if (needsDecision) AlertCrimson else PitchEmerald)
                    )
                }
                Text(
                    text = msg.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = if (!msg.isRead) FontWeight.Bold else FontWeight.Normal,
                    color = if (isSelected) Color.White else TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = msg.sender,
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 11.sp,
                    color = catColor,
                    maxLines = 1,
                )
                Text(
                    text = "ي${msg.day} م${msg.season}",
                    fontFamily = ReadexProFontFamily,
                    fontSize = 10.sp,
                    color = TextSecondary,
                )
            }
        }
        if (needsDecision) {
            Icon(Icons.Default.PriorityHigh, contentDescription = "قرار مطلوب", tint = AlertCrimson, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun InboxReaderPane(
    msg: InboxMessage,
    onResolveAction: (String) -> Unit,
) {
    val (catIcon, catColor) = categoryVisuals(msg.category)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(catColor.copy(alpha = 0.16f)),
                    ) {
                        Icon(catIcon, contentDescription = null, tint = catColor, modifier = Modifier.size(22.dp))
                    }
                    Column {
                        Text(msg.sender, style = MaterialTheme.typography.titleSmall, color = catColor)
                        Text(
                            text = "${msg.category.label} • اليوم ${msg.day} — الموسم ${msg.season}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                }
                if (msg.requiresAction && msg.resolvedLabel.isEmpty()) {
                    StatPill("محتاج قرار", accentColor = AlertCrimson)
                } else if (msg.resolvedLabel.isNotEmpty()) {
                    StatPill(msg.resolvedLabel, accentColor = PitchEmerald)
                }
            }

            Text(
                text = msg.title,
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(CardStroke.copy(alpha = 0.6f))
            )

            Text(
                text = msg.body,
                style = MaterialTheme.typography.bodyLarge,
                color = TextPrimary,
                lineHeight = 24.sp,
            )
        }

        // Action Buttons if interactive
        if (msg.actions.isNotEmpty()) {
            Spacer(modifier = Modifier.height(18.dp))
            if (msg.resolvedLabel.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(PitchEmerald.copy(alpha = 0.14f))
                        .border(1.dp, PitchEmerald.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = PitchEmerald)
                    Text(
                        text = "القرار المتخذ: ${msg.resolvedLabel}",
                        style = MaterialTheme.typography.titleSmall,
                        color = PitchEmerald,
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    msg.actions.forEach { act ->
                        if (act.isPrimary) {
                            Button(
                                onClick = { onResolveAction(act.id) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = PitchEmeraldDeep,
                                    contentColor = Color.White,
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("inbox_action_${act.id}"),
                            ) {
                                Text(act.label, style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center)
                            }
                        } else {
                            OutlinedButton(
                                onClick = { onResolveAction(act.id) },
                                border = BorderStroke(1.dp, CardStroke),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("inbox_action_${act.id}"),
                            ) {
                                Text(act.label, style = MaterialTheme.typography.titleSmall, color = TextPrimary, textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun categoryVisuals(category: InboxCategory) = when (category) {
    InboxCategory.BOARD -> Icons.Default.Business to ChampionGold
    InboxCategory.MEDICAL -> Icons.Default.LocalHospital to AlertCrimson
    InboxCategory.SQUAD -> Icons.Default.Groups to BroadcastCyan
    InboxCategory.MATCH -> Icons.Default.SportsSoccer to PitchEmerald
    InboxCategory.NEWS -> Icons.Default.Newspaper to TextSecondary
}
