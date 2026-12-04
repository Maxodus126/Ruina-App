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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.graphics.StrokeCap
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
    Canvas(Modifier.fillMaxSize().padding(horizontal = 10.dp)) {
        val n = 5
        val spacing = size.width / (n + 1)
        for (i in 0 until n) {
            val base = 0.35f + 0.3f * abs(sin(phase.value * 0.02f + i * 0.9f))
            val barW = spacing * 0.35f
            val barH = size.height * base
            drawRoundRect(
                color = Color(0xFFB18CFF),
                topLeft = androidx.compose.ui.geometry.Offset((i + 1) * spacing - barW / 2, size.height - barH),
                size = androidx.compose.ui.geometry.Size(barW, barH),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(barW / 2),
            )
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
