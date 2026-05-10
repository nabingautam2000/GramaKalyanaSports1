package com.gramakalyana.sports.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gramakalyana.sports.data.model.Match
import com.gramakalyana.sports.data.model.MatchStatus
import com.gramakalyana.sports.data.model.SportType
import com.gramakalyana.sports.ui.theme.*

// ─── Live Badge ──────────────────────────────────────────────────────────────
@Composable
fun LiveBadge(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 1f, targetValue = 0.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "alpha"
    )
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(LivePulse.copy(alpha = 0.15f))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            Icons.Filled.FiberManualRecord,
            contentDescription = null,
            tint = LivePulse.copy(alpha = alpha),
            modifier = Modifier.size(10.dp)
        )
        Text("LIVE", color = LivePulse, fontSize = 12.sp, fontWeight = FontWeight.Black,
            letterSpacing = 2.sp)
    }
}

// ─── Sport Badge ─────────────────────────────────────────────────────────────
@Composable
fun SportBadge(sport: String) {
    val color = when (sport) {
        SportType.KABADDI.name -> Color(0xFFFF6F00)
        SportType.VOLLEYBALL.name -> Color(0xFF0288D1)
        SportType.CRICKET.name -> Color(0xFF388E3C)
        else -> MaterialTheme.colorScheme.primary
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(color.copy(alpha = 0.2f))
            .border(1.dp, color.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(sport, color = color, fontSize = 11.sp, fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp)
    }
}

// ─── Scoreboard Card ─────────────────────────────────────────────────────────
@Composable
fun ScoreboardCard(
    match: Match,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val isLive = match.status == MatchStatus.LIVE.name
    val cardContent: @Composable () -> Unit = {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(SurfaceDark, SurfaceVariant)
                    )
                )
                .border(
                    width = if (isLive) 1.5.dp else 0.5.dp,
                    color = if (isLive) ScoreGreen.copy(0.6f) else Color.White.copy(0.08f),
                    shape = RoundedCornerShape(16.dp)
                )
                .clip(RoundedCornerShape(16.dp))
                .padding(20.dp)
        ) {
            // Header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SportBadge(match.sport)
                if (isLive) LiveBadge()
                else Text(
                    if (match.status == MatchStatus.COMPLETED.name) "FULL TIME" else "UPCOMING",
                    color = OnSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }

            Spacer(Modifier.height(20.dp))

            // Score row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Team 1
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        match.team1Name,
                        style = MaterialTheme.typography.titleLarge,
                        color = ScoreBlue,
                        textAlign = TextAlign.Center,
                        maxLines = 2
                    )
                    Spacer(Modifier.height(8.dp))
                    if (match.sport == SportType.CRICKET.name) {
                        Text(
                            "${match.score.team1Score}/${match.score.team1Wickets}",
                            fontSize = 36.sp, fontWeight = FontWeight.Black, color = OnSurface,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            match.score.team1Overs + " ov",
                            color = OnSurfaceVariant, fontSize = 13.sp
                        )
                    } else {
                        Text(
                            match.score.team1Score.toString(),
                            fontSize = 56.sp, fontWeight = FontWeight.Black, color = OnSurface,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // VS divider
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("VS", color = OnSurfaceVariant, fontSize = 14.sp,
                        fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                }

                // Team 2
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        match.team2Name,
                        style = MaterialTheme.typography.titleLarge,
                        color = ScoreRed,
                        textAlign = TextAlign.Center,
                        maxLines = 2
                    )
                    Spacer(Modifier.height(8.dp))
                    if (match.sport == SportType.CRICKET.name) {
                        Text(
                            "${match.score.team2Score}/${match.score.team2Wickets}",
                            fontSize = 36.sp, fontWeight = FontWeight.Black, color = OnSurface,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            match.score.team2Overs + " ov",
                            color = OnSurfaceVariant, fontSize = 13.sp
                        )
                    } else {
                        Text(
                            match.score.team2Score.toString(),
                            fontSize = 56.sp, fontWeight = FontWeight.Black, color = OnSurface,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Man of the Match
            if (match.status == MatchStatus.COMPLETED.name && match.manOfMatchName.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Divider(color = Color.White.copy(0.08f))
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()) {
                    Text("⭐ Man of the Match: ", color = ScoreYellow, fontSize = 13.sp,
                        fontWeight = FontWeight.Bold)
                    Text(match.manOfMatchName, color = OnSurface, fontSize = 13.sp,
                        fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (onClick != null) {
        Card(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            shape = RoundedCornerShape(16.dp)
        ) { cardContent() }
    } else {
        Box(modifier = modifier.fillMaxWidth()) { cardContent() }
    }
}

// ─── Section Header ──────────────────────────────────────────────────────────
@Composable
fun SectionHeader(title: String, subtitle: String = "") {
    Column {
        Text(title, style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Black)
        if (subtitle.isNotEmpty())
            Text(subtitle, style = MaterialTheme.typography.bodyMedium,
                color = OnSurfaceVariant)
    }
}

// ─── Primary Action Button ───────────────────────────────────────────────────
@Composable
fun GKButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = ScoreGreen,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(52.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = color,
            contentColor = Color.Black
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(text, fontWeight = FontWeight.Black, letterSpacing = 1.sp, fontSize = 15.sp)
    }
}

// ─── Score Button (Scorer View) ──────────────────────────────────────────────
@Composable
fun ScoreButton(label: String, onClick: () -> Unit, color: Color = ScoreGreen) {
    Button(
        onClick = onClick,
        modifier = Modifier.size(72.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color),
        shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(0.dp)
    ) {
        Text(label, fontSize = 28.sp, fontWeight = FontWeight.Black, color = Color.Black)
    }
}
