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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.engine.CompetitionsEngine
import com.example.data.model.CareerSlotMeta
import com.example.data.storage.SaveRepository
import com.example.ui.components.ClubCrestOrLogo
import com.example.ui.components.StatPill
import com.example.ui.components.TacticalCard
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.BroadcastCyan
import com.example.ui.theme.CardStroke
import com.example.ui.theme.CardSurface
import com.example.ui.theme.ChampionGold
import com.example.ui.theme.MidnightPitch
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.PitchEmeraldDark
import com.example.ui.theme.PitchEmeraldDeep
import com.example.ui.theme.ReadexProFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidNavy

/**
 * Full-screen landscape overlay displaying all 9 coaching save slots (3x3 grid).
 * Lets the user load any coached club, delete a slot, or pick an empty slot to train a new club.
 */
@Composable
fun SaveSlotsOverlay(
    slots: List<CareerSlotMeta>,
    activeSlotIndex: Int,
    onLoadSlot: (Int) -> Unit,
    onStartNewInSlot: (Int) -> Unit,
    onDeleteSlot: (Int) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val slotMap = remember(slots) { slots.associateBy { it.slotIndex } }
    var confirmDeleteSlot by remember { mutableIntStateOf(-1) }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .background(VoidNavy.copy(alpha = 0.90f))
            .clickable(enabled = true, onClick = onDismiss)
            .padding(horizontal = 20.dp, vertical = 14.dp),
    ) {
        TacticalCard(
            containerColor = MidnightPitch.copy(alpha = 0.98f),
            borderColor = PitchEmerald.copy(alpha = 0.65f),
            borderWidth = 1.5.dp,
            cornerRadius = 20.dp,
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.95f)
                .clickable(enabled = true) {}, // consume clicks inside dialog
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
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
                                .border(1.dp, PitchEmerald.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                        ) {
                            Icon(Icons.Default.FolderOpen, contentDescription = null, tint = PitchEmerald, modifier = Modifier.size(22.dp))
                        }
                        Column {
                            Text(
                                text = "تحميل النادي — مساحات التدريب (${slots.size}/${SaveRepository.MAX_SLOTS})",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary,
                            )
                            Text(
                                text = "تقدر تدرب لحد 9 نوادي مختلفة في نفس الوقت وتتنقل بينهم بحرية",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_slots_overlay"),
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "إغلاق", tint = TextPrimary)
                    }
                }

                // 3x3 Grid of 9 slots
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    for (row in 0 until 3) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            for (col in 0 until 3) {
                                val slotIdx = row * 3 + col
                                val meta = slotMap[slotIdx]
                                val isActive = slotIdx == activeSlotIndex && meta != null
                                SaveSlotTile(
                                    slotIndex = slotIdx,
                                    meta = meta,
                                    isActive = isActive,
                                    confirmingDelete = confirmDeleteSlot == slotIdx,
                                    onLoad = { onLoadSlot(slotIdx) },
                                    onStartNew = { onStartNewInSlot(slotIdx) },
                                    onRequestDelete = { confirmDeleteSlot = slotIdx },
                                    onCancelDelete = { confirmDeleteSlot = -1 },
                                    onConfirmDelete = {
                                        onDeleteSlot(slotIdx)
                                        confirmDeleteSlot = -1
                                    },
                                    modifier = Modifier.weight(1f),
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
private fun SaveSlotTile(
    slotIndex: Int,
    meta: CareerSlotMeta?,
    isActive: Boolean,
    confirmingDelete: Boolean,
    onLoad: () -> Unit,
    onStartNew: () -> Unit,
    onRequestDelete: () -> Unit,
    onCancelDelete: () -> Unit,
    onConfirmDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (meta == null) {
        // Empty slot — tap to start coaching a new club in this slot
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = CardSurface.copy(alpha = 0.55f),
            border = BorderStroke(1.dp, CardStroke),
            modifier = modifier
                .height(142.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onStartNew)
                .testTag("empty_slot_$slotIndex"),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    imageVector = Icons.Default.AddCircleOutline,
                    contentDescription = "درب نادي جديد",
                    tint = PitchEmerald.copy(alpha = 0.85f),
                    modifier = Modifier.size(30.dp),
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "مساحة رقم ${slotIndex + 1}",
                    fontFamily = ReadexProFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = TextPrimary,
                )
                Text(
                    text = "فاضية • اضغط لتدريب نادي جديد",
                    fontSize = 11.sp,
                    color = PitchEmerald,
                    textAlign = TextAlign.Center,
                )
            }
        }
        return
    }

    // Occupied slot
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isActive) PitchEmeraldDark.copy(alpha = 0.55f) else CardSurface.copy(alpha = 0.92f),
        border = BorderStroke(
            width = if (isActive) 1.5.dp else 1.dp,
            color = if (confirmingDelete) AlertCrimson else if (isActive) PitchEmerald else CardStroke,
        ),
        modifier = modifier
            .height(142.dp)
            .testTag("save_slot_$slotIndex"),
    ) {
        if (confirmingDelete) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "حذف ${meta.clubName} نهائياً؟",
                    style = MaterialTheme.typography.titleSmall,
                    color = AlertCrimson,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = onCancelDelete,
                        border = BorderStroke(1.dp, CardStroke),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                    ) {
                        Text("إلغاء", fontSize = 12.sp, color = TextPrimary)
                    }
                    Button(
                        onClick = onConfirmDelete,
                        colors = ButtonDefaults.buttonColors(containerColor = AlertCrimson, contentColor = Color.White),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("confirm_delete_slot_$slotIndex"),
                    ) {
                        Text("حذف", fontSize = 12.sp)
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ClubCrestOrLogo(
                        clubIndex = slotIndex,
                        clubColorHex = meta.colorHex,
                        clubName = meta.clubName,
                        logoUrl = meta.logoUrl,
                        size = 38.dp,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = meta.clubName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isActive) PitchEmerald else TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "مساحة ${slotIndex + 1} • ${CompetitionsEngine.tierName(meta.leagueTier)}",
                            fontSize = 10.sp,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    IconButton(
                        onClick = onRequestDelete,
                        modifier = Modifier.testTag("delete_slot_$slotIndex"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "حذف ${meta.clubName}",
                            tint = AlertCrimson.copy(alpha = 0.85f),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StatPill("م${meta.season} ج${meta.round}/${meta.totalRounds}", accentColor = BroadcastCyan)
                    StatPill("${meta.money}م", accentColor = ChampionGold)
                    if (meta.trophiesCount > 0) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = ChampionGold, modifier = Modifier.size(13.dp))
                            Text("${meta.trophiesCount}", fontSize = 11.sp, color = ChampionGold, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Button(
                    onClick = onLoad,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isActive) PitchEmerald else PitchEmeraldDeep,
                        contentColor = if (isActive) VoidNavy else Color.White,
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("load_slot_$slotIndex"),
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (isActive) "متابعة النادي الحالي" else "تحميل النادي",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
