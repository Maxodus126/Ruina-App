// IslandContent.kt
// Ruina Dynamic Island — the pill's inner content.
// Reuses Ruina's existing PillLyrics, PillReadings and coverAccent building blocks.

package com.ruina.ruinamusic.floating

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Text
import coil3.compose.AsyncImage
import com.ruina.ruinamusic.models.MediaMetadata
import kotlinx.coroutines.flow.Flow
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * The island's inner face for [content]. Reuses [PillLyrics] when showing the synced lyric
 * line (the same engine the classic bubble uses) so behaviour matches the rest of the app.
 */
@Composable
internal fun IslandContent(
    state: PillState,
    content: IslandContent,
    config: IslandConfig,
    modifier: Modifier = Modifier,
) {
    when (content) {
        IslandContent.COVER -> IslandCover(state, config, modifier)
        IslandContent.EQ -> IslandEq(state, config, modifier)
        IslandContent.TITLE -> IslandTitle(state, config, modifier)
        IslandContent.LYRICS -> IslandLyricLine(state, config, modifier)
        IslandContent.COVER_EQ -> Box(modifier.fillMaxSize()) {
            IslandCover(state, config, Modifier.fillMaxSize())
            IslandEq(state, config, Modifier.align(Alignment.CenterEnd).padding(end = 6.dp).width(28.dp).fillMaxHeight(0.6f))
        }
        IslandContent.COVER_TITLE -> Box(modifier.fillMaxSize()) {
            IslandCover(state, config, Modifier.fillMaxSize())
            IslandTitle(state, config, Modifier.align(Alignment.CenterEnd).padding(end = 6.dp))
        }
        IslandContent.COVER_LYRIC -> Box(modifier.fillMaxSize()) {
            IslandCover(state, config, Modifier.fillMaxSize())
            IslandLyricLine(state, config, Modifier.align(Alignment.CenterEnd).padding(end = 6.dp))
        }
    }
}

@Composable
private fun IslandCover(state: PillState, config: IslandConfig, modifier: Modifier) {
    val song = state.song
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val art = song?.thumbnailUrl
        if (art != null) {
            val coverRound = (16 * (config.roundness / 100f).coerceIn(0.2f, 1f)).dp
            AsyncImage(
                model = art,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(coverRound)),
            )
        } else {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color(0xFF2A2A3A))
                    .clip(RoundedCornerShape(16.dp)),
            )
        }
    }
}

@Composable
private fun IslandTitle(state: PillState, config: IslandConfig, modifier: Modifier) {
    val song = state.song
    Box(modifier.fillMaxSize().padding(horizontal = 12.dp), contentAlignment = Alignment.CenterStart) {
        Column {
            Text(
                text = song?.title ?: "Ruina Music",
                color = config.textColor.takeIf { it != Color.Unspecified } ?: Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
            Text(
                text = song?.artists?.joinToString(", ") ?: "",
                color = (config.textColor.takeIf { it != Color.Unspecified } ?: Color.White).copy(alpha = 0.7f),
                fontSize = 11.sp,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun IslandEq(state: PillState, config: IslandConfig, modifier: Modifier) {
    val transition = rememberInfiniteTransition(label = "eq")
    val phase = transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(2200), RepeatMode.Restart),
        label = "phase",
    )
    val ink = config.textColor.takeIf { it != Color.Unspecified } ?: Color.White
    when (config.eqStyle) {
        IslandEqStyle.DOTS -> Canvas(modifier.fillMaxSize().padding(horizontal = 8.dp)) {
            val n = 5
            val spacing = size.width / n
            for (i in 0 until n) {
                val k = 0.45f + 0.55f * abs(sin(phase.value * 0.02f + i * 0.9f))
                val r = spacing * 0.22f * (0.6f + 0.5f * k)
                val dy = size.height * 0.12f * sin(phase.value * 0.03f + i * 1.1f)
                drawCircle(
                    color = ink,
                    radius = r,
                    center = androidx.compose.ui.geometry.Offset(spacing * (i + 0.5f), size.height / 2f + dy),
                )
            }
        }
        IslandEqStyle.WAVE -> Canvas(modifier.fillMaxSize().padding(horizontal = 6.dp)) {
            val n = 16
            val path = Path()
            for (i in 0..n) {
                val t = i / n.toFloat()
                val env = (0.35f + 0.65f * kotlin.math.sin(Math.PI.toFloat() * t))
                val y = size.height / 2f - size.height * 0.3f * env * sin(t * 3.2f * Math.PI.toFloat() - phase.value * 0.03f + 0.6f)
                val x = size.width * t
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(path, color = ink, style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round))
        }
        else -> Canvas(modifier.fillMaxSize().padding(horizontal = 10.dp)) {
            val n = 5
            val spacing = size.width / (n + 1)
            for (i in 0 until n) {
                val base = 0.35f + 0.3f * abs(sin(phase.value * 0.02f + i * 0.9f))
                val barW = spacing * 0.35f
                val barH = size.height * base
                drawRoundRect(
                    color = ink,
                    topLeft = androidx.compose.ui.geometry.Offset((i + 1) * spacing - barW / 2, size.height - barH),
                    size = androidx.compose.ui.geometry.Size(barW, barH),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(barW / 2),
                )
            }
        }
    }
}

@Composable
private fun IslandLyricLine(state: PillState, config: IslandConfig, modifier: Modifier) {
    val script = state.script
    if (script == null) {
        IslandTitle(state, config, modifier)
        return
    }
    Box(modifier.fillMaxSize().padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
        PillLyrics(
            state = state,
            width = (config.width * config.size.scale).dp.coerceIn(120.dp, 360.dp),
            transparentEdge = false,
        )
    }
}

/** The small play/pause disc that sits at the island's trailing edge. */
@Composable
internal fun IslandPlayButton(state: PillState, host: PillHost, modifier: Modifier = Modifier) {
    val playing = animateFloatAsState(if (state.playing) 1f else 0f, label = "islandPlaying")
    Box(
        modifier
            .padding(end = 6.dp)
            .size(26.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.16f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { host.togglePlay() },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(11.dp)) {
            if (state.playing) {
                val barW = size.width * 0.28f
                drawRoundRect(Color.White, size = androidx.compose.ui.geometry.Size(barW, size.height))
                drawRoundRect(
                    Color.White,
                    topLeft = androidx.compose.ui.geometry.Offset(size.width - barW, 0f),
                    size = androidx.compose.ui.geometry.Size(barW, size.height),
                )
            } else {
                val path = androidx.compose.ui.graphics.Path().apply {
                    moveTo(0f, 0f)
                    lineTo(size.width, size.height / 2f)
                    lineTo(0f, size.height)
                    close()
                }
                drawPath(path, Color.White)
            }
        }
    }
}

/** The island's expanded card: cover, title/artist, progress and transport (mirrors Auvalys's card). */
@Composable
internal fun IslandCard(
    state: PillState,
    host: PillHost,
    config: IslandConfig,
    colors: IslandColors,
    progress: Float,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ink = config.textColor.takeIf { it != Color.Unspecified } ?: colors.text
    val song = state.song
    Box(modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Row(Modifier.fillMaxWidth().weight(1f), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(76.dp).clip(RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                val art = song?.thumbnailUrl
                if (art != null) {
                    AsyncImage(model = art, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                } else {
                    Box(Modifier.fillMaxSize().background(colors.middle))
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = song?.title ?: "Ruina",
                    color = ink,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                )
                if (config.showArtist) {
                    Text(
                        text = song?.artists?.joinToString(", ") ?: "",
                        color = ink.copy(alpha = 0.65f),
                        fontSize = 12.sp,
                        maxLines = 1,
                    )
                }
            }
        }
        if (config.showProgress) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(22.dp)
                    .pointerInput(Unit) {
                        detectTapGestures { o ->
                            val d = state.durationMs()
                            if (d > 0L) host.seekTo(((o.x / this.size.width.coerceAtLeast(1)) * d.toFloat()).toLong())
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                val played = progress.coerceIn(0f, 1f)
                Box(Modifier.fillMaxWidth().height(4.dp).clip(CircleShape).background(ink.copy(alpha = 0.22f))) {
                    Box(Modifier.fillMaxHeight().fillMaxWidth(played).clip(CircleShape).background(colors.accent))
                }
            }
        }
            if (config.showButtons) {
                Row(
                    Modifier.fillMaxWidth().padding(top = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IslandCardButton(Glyph.PREV, ink) { host.previous() }
                    Spacer(Modifier.width(20.dp))
                    IslandCardButton(if (state.playing) Glyph.PAUSE else Glyph.PLAY, ink) { host.togglePlay() }
                    Spacer(Modifier.width(20.dp))
                    IslandCardButton(Glyph.NEXT, ink) { host.next() }
                }
            }
        }
        // a small close button in the corner, so the card can be dismissed without fighting the controls
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp)
                .size(24.dp)
                .clip(CircleShape)
                .background(ink.copy(alpha = 0.12f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onBack,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(Modifier.size(10.dp)) {
                val s = size.minDimension
                val p = Path().apply {
                    moveTo(0f, 0f); lineTo(s, s); moveTo(s, 0f); lineTo(0f, s)
                }
                drawPath(p, ink, style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round))
            }
        }
    }
}

private enum class Glyph { PLAY, PAUSE, PREV, NEXT }

/** A round transport button (36 dp) with a hand-drawn glyph, using the resolved ink. */
@Composable
private fun IslandCardButton(g: Glyph, ink: Color, onClick: () -> Unit) {
    Box(
        Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(ink.copy(alpha = 0.12f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(18.dp)) {
            val u = size.minDimension / 24f
            val cx = size.width / 2f
            val cy = size.height / 2f
            val path = Path()
            fun tri(x0: Float, y0: Float, x1: Float, y1: Float, x2: Float, y2: Float) {
                path.moveTo(cx + x0 * u, cy + y0 * u)
                path.lineTo(cx + x1 * u, cy + y1 * u)
                path.lineTo(cx + x2 * u, cy + y2 * u)
                path.close()
            }
            when (g) {
                Glyph.PLAY -> tri(-4.6f, -7.2f, 7.4f, 0f, -4.6f, 7.2f)
                Glyph.PAUSE -> {
                    drawRoundRect(ink, topLeft = androidx.compose.ui.geometry.Offset(cx - 6.2f * u, cy - 7f * u), size = androidx.compose.ui.geometry.Size(4f * u, 14f * u), cornerRadius = androidx.compose.ui.geometry.CornerRadius(1.4f * u))
                    drawRoundRect(ink, topLeft = androidx.compose.ui.geometry.Offset(cx + 2.2f * u, cy - 7f * u), size = androidx.compose.ui.geometry.Size(4f * u, 14f * u), cornerRadius = androidx.compose.ui.geometry.CornerRadius(1.4f * u))
                }
                Glyph.PREV -> {
                    drawRoundRect(ink, topLeft = androidx.compose.ui.geometry.Offset(cx - 6.6f * u, cy - 6f * u), size = androidx.compose.ui.geometry.Size(2.2f * u, 12f * u), cornerRadius = androidx.compose.ui.geometry.CornerRadius(1.1f * u))
                    tri(6.2f, -6.2f, -2.8f, 0f, 6.2f, 6.2f)
                }
                Glyph.NEXT -> {
                    tri(-6.2f, -6.2f, 2.8f, 0f, -6.2f, 6.2f)
                    drawRoundRect(ink, topLeft = androidx.compose.ui.geometry.Offset(cx + 4.4f * u, cy - 6f * u), size = androidx.compose.ui.geometry.Size(2.2f * u, 12f * u), cornerRadius = androidx.compose.ui.geometry.CornerRadius(1.1f * u))
                }
            }
            drawPath(path, ink)
        }
    }
}
