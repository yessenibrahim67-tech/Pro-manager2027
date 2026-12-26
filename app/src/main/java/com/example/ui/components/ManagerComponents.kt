package com.example.ui.components

import androidx.annotation.DrawableRes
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.engine.GameConstants
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.BroadcastCyan
import com.example.ui.theme.CardStroke
import com.example.ui.theme.CardSurface
import com.example.ui.theme.ChampionGold
import com.example.ui.theme.PitchEmerald
import com.example.ui.theme.ReadexProFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidNavy
import com.example.ui.theme.WarnAmber

@Composable
fun AtmosphericBackdrop(
    @DrawableRes drawableRes: Int,
    contentDescription: String,
    scrimAlpha: Float = 0.78f,
    modifier: Modifier = Modifier,
) {
    val isPreview = LocalInspectionMode.current
    val previewPainter = if (isPreview) painterResource(drawableRes) else null
    val context = LocalContext.current
    val request = if (isPreview) {
        drawableRes
    } else {
        androidx.compose.runtime.remember(drawableRes) {
            ImageRequest.Builder(context)
                .data(drawableRes)
                .crossfade(false)
                .allowHardware(true)
                .build()
        }
    }
    Box(modifier = modifier.fillMaxSize().background(VoidNavy)) {
        AsyncImage(
            model = request,
            contentDescription = contentDescription,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            VoidNavy.copy(alpha = (scrimAlpha * 0.90f).coerceIn(0f, 1f)),
                            VoidNavy.copy(alpha = scrimAlpha),
                            VoidNavy.copy(alpha = (scrimAlpha + 0.14f).coerceIn(0f, 1f)),
                        )
                    )
                )
        )
    }
}

@Composable
fun ClubCrestBadge(
    clubIndex: Int,
    clubColorHex: Long,
    clubName: String,
    size: Dp = 56.dp,
    modifier: Modifier = Modifier,
) {
    val baseColor = Color(clubColorHex)
    val darkShade = baseColor.copy(
        red = (baseColor.red * 0.45f),
        green = (baseColor.green * 0.45f),
        blue = (baseColor.blue * 0.45f),
    )
    val monogram = GameConstants.CLUB_MONOS.getOrNull(clubIndex) ?: clubName.take(1)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .drawWithCache {
                val w = this.size.width
                val h = this.size.height
                val shieldPath = Path().apply {
                    moveTo(w * 0.50f, h * 0.04f)
                    lineTo(w * 0.90f, h * 0.18f)
                    lineTo(w * 0.86f, h * 0.58f)
                    quadraticTo(w * 0.78f, h * 0.82f, w * 0.50f, h * 0.96f)
                    quadraticTo(w * 0.22f, h * 0.82f, w * 0.14f, h * 0.58f)
                    lineTo(w * 0.10f, h * 0.18f)
                    close()
                }
                val sashPath = Path().apply {
                    moveTo(w * 0.22f, h * 0.14f)
                    lineTo(w * 0.44f, h * 0.08f)
                    lineTo(w * 0.78f, h * 0.70f)
                    lineTo(w * 0.56f, h * 0.86f)
                    close()
                }
                val fillBrush = Brush.linearGradient(
                    colors = listOf(baseColor, darkShade),
                    start = Offset(0f, 0f),
                    end = Offset(w, h),
                )
                val strokeBrush = Brush.linearGradient(
                    colors = listOf(ChampionGold, Color.White.copy(alpha = 0.85f), ChampionGold.copy(alpha = 0.6f))
                )
                val strokeStyle = Stroke(width = w * 0.06f, cap = StrokeCap.Round)
                onDrawBehind {
                    drawPath(path = shieldPath, brush = fillBrush)
                    drawPath(path = sashPath, color = Color.White.copy(alpha = 0.16f))
                    drawPath(path = shieldPath, brush = strokeBrush, style = strokeStyle)
                }
            },
    ) {
        Text(
            text = monogram,
            color = Color.White,
            fontFamily = ReadexProFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.36f).sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = (size.value * 0.05f).dp),
        )
    }
}

private fun isValidRemoteImageUrl(url: String): Boolean {
    val trimmed = url.trim()
    if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) return false
    val lower = trimmed.lowercase()
    return !lower.contains("default.") &&
        !lower.contains("keine") &&
        !lower.contains("platzhalter") &&
        !lower.contains("placeholder") &&
        !lower.contains("silhouette") &&
        !lower.endsWith(".svg")
}

private fun buildRemoteImageRequest(context: android.content.Context, url: String): ImageRequest {
    val lower = url.lowercase()
    val referer = when {
        "transfermarkt" in lower || "tmssl.akamaized" in lower -> "https://www.transfermarkt.com/"
        "espn" in lower -> "https://www.espn.com/"
        else -> null
    }
    return ImageRequest.Builder(context)
        .data(url.trim())
        .addHeader(
            "User-Agent",
            "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36",
        )
        .addHeader("Accept", "image/avif,image/webp,image/apng,image/*,*/*;q=0.8")
        .apply { if (referer != null) addHeader("Referer", referer) }
        .crossfade(160)
        .build()
}

@Composable
fun ClubCrestOrLogo(
    clubIndex: Int,
    clubColorHex: Long,
    clubName: String,
    logoUrl: String,
    size: Dp = 56.dp,
    modifier: Modifier = Modifier,
) {
    if (!isValidRemoteImageUrl(logoUrl) || LocalInspectionMode.current) {
        ClubCrestBadge(
            clubIndex = clubIndex,
            clubColorHex = clubColorHex,
            clubName = clubName,
            size = size,
            modifier = modifier,
        )
    } else {
        val context = LocalContext.current
        val request = androidx.compose.runtime.remember(logoUrl) {
            buildRemoteImageRequest(context, logoUrl)
        }
        val stateHolder = androidx.compose.runtime.remember(logoUrl) {
            androidx.compose.runtime.mutableStateOf(false)
        }
        if (stateHolder.value) {
            ClubCrestBadge(
                clubIndex = clubIndex,
                clubColorHex = clubColorHex,
                clubName = clubName,
                size = size,
                modifier = modifier,
            )
        } else {
            Box(
                contentAlignment = Alignment.Center,
                modifier = modifier
                    .size(size)
                    .clip(RoundedCornerShape(size * 0.22f))
                    .background(Color.White.copy(alpha = 0.08f))
                    .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(size * 0.22f))
                    .padding((size.value * 0.08f).dp),
            ) {
                AsyncImage(
                    model = request,
                    contentDescription = "شعار $clubName",
                    contentScale = ContentScale.Fit,
                    onError = { stateHolder.value = true },
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}

@Composable
fun PlayerAvatar(
    name: String,
    photoUrl: String,
    size: Dp = 56.dp,
    accentColor: Color = PitchEmerald,
    modifier: Modifier = Modifier,
) {
    val initials = name.trim().split(" ").filter { it.isNotBlank() }.take(2)
        .joinToString("") { it.take(1) }.ifBlank { "ل" }
    val failed = androidx.compose.runtime.remember(photoUrl) {
        androidx.compose.runtime.mutableStateOf(false)
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.verticalGradient(
                    listOf(accentColor.copy(alpha = 0.30f), VoidNavy)
                )
            )
            .border(2.dp, accentColor.copy(alpha = 0.85f), CircleShape),
    ) {
        if (!isValidRemoteImageUrl(photoUrl) || failed.value || LocalInspectionMode.current) {
            Text(
                text = initials,
                color = Color.White,
                fontFamily = ReadexProFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.34f).sp,
                textAlign = TextAlign.Center,
            )
        } else {
            val context = LocalContext.current
            val request = androidx.compose.runtime.remember(photoUrl) {
                buildRemoteImageRequest(context, photoUrl)
            }
            AsyncImage(
                model = request,
                contentDescription = "صورة $name",
                contentScale = ContentScale.Crop,
                onError = { failed.value = true },
                modifier = Modifier.fillMaxSize().clip(CircleShape),
            )
        }
    }
}


@Composable
fun TacticalCard(
    modifier: Modifier = Modifier,
    containerColor: Color = CardSurface.copy(alpha = 0.92f),
    borderColor: Color = CardStroke,
    borderWidth: Dp = 1.dp,
    cornerRadius: Dp = 18.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        shape = shape,
        color = containerColor,
        border = BorderStroke(borderWidth, borderColor),
        tonalElevation = 2.dp,
        modifier = if (onClick != null) {
            modifier.clip(shape).clickable(onClick = onClick)
        } else {
            modifier
        },
    ) {
        content()
    }
}

@Composable
fun StatPill(
    text: String,
    accentColor: Color = PitchEmerald,
    backgroundColor: Color = VoidNavy.copy(alpha = 0.8f),
    modifier: Modifier = Modifier,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(backgroundColor)
            .border(1.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(
            text = text,
            color = accentColor,
            style = MaterialTheme.typography.labelMedium,
            fontFamily = ReadexProFontFamily,
            maxLines = 1,
        )
    }
}

@Composable
fun AnimatedMetricBar(
    label: String,
    value: Int,
    modifier: Modifier = Modifier,
) {
    val clamped = value.coerceIn(0, 100)
    val progress by animateFloatAsState(
        targetValue = clamped / 100f,
        animationSpec = tween(durationMillis = 450),
        label = "metricBar",
    )
    val barColor = when {
        clamped >= 60 -> PitchEmerald
        clamped >= 40 -> ChampionGold
        else -> AlertCrimson
    }
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )
            Text(
                text = "$clamped%",
                style = MaterialTheme.typography.labelMedium,
                fontFamily = ReadexProFontFamily,
                color = barColor,
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(VoidNavy.copy(alpha = 0.85f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(6.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(barColor.copy(alpha = 0.75f), barColor)
                        )
                    )
            )
        }
    }
}

@Composable
fun FormBadgesRow(
    form: List<String>,
    modifier: Modifier = Modifier,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier,
    ) {
        if (form.isEmpty()) {
            Text(
                text = "لسه مفيش ماتشات",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )
        } else {
            form.forEach { mark ->
                val (label, color) = when (mark) {
                    "✅" -> "ف" to PitchEmerald
                    "➖" -> "ت" to ChampionGold
                    else -> "خ" to AlertCrimson
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(color.copy(alpha = 0.2f))
                        .border(1.5.dp, color, CircleShape),
                ) {
                    Text(
                        text = label,
                        color = color,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                    )
                }
            }
        }
    }
}

@Composable
fun RatingColor(rating: Int): Color = when {
    rating >= 80 -> ChampionGold
    rating >= 72 -> PitchEmerald
    rating >= 64 -> BroadcastCyan
    else -> WarnAmber
}

@Composable
fun FitnessColor(fitness: Int, isOut: Boolean): Color = when {
    isOut -> AlertCrimson
    fitness >= 80 -> PitchEmerald
    fitness >= 60 -> ChampionGold
    else -> WarnAmber
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(22.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(PitchEmerald)
        )
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
        }
    }
}
