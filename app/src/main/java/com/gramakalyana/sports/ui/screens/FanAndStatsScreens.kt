package com.gramakalyana.sports.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.gramakalyana.sports.data.model.MatchStatus
import com.gramakalyana.sports.data.model.SportType
import com.gramakalyana.sports.ui.components.*
import com.gramakalyana.sports.ui.theme.*
import com.gramakalyana.sports.viewmodel.FanViewViewModel
import com.gramakalyana.sports.viewmodel.PlayerStatsViewModel

// ════════════════════════════════════════════════════════════════
// FAN / PUBLIC VIEW SCREEN
// ════════════════════════════════════════════════════════════════
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FanViewScreen(
    matchId: String,
    onBack: () -> Unit,
    vm: FanViewViewModel = hiltViewModel()
) {
    val match by vm.match.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(matchId) { vm.observeMatch(matchId) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Live Score", fontWeight = FontWeight.Black, color = OnSurface) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, null, tint = ScoreGreen)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground),
                actions = {
                    // WhatsApp Share button
                    match?.let { m ->
                        IconButton(onClick = {
                            shareOnWhatsApp(context, buildScoreText(m))
                        }) {
                            Icon(Icons.Filled.Share, "Share on WhatsApp", tint = ScoreGreen)
                        }
                    }
                }
            )
        },
        containerColor = DarkBackground
    ) { padding ->
        match?.let { m ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item { Spacer(Modifier.height(8.dp)) }

                // Big scoreboard
                item { ScoreboardCard(match = m) }

                // Match info card
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SurfaceVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            InfoRow("Sport", m.sport)
                            InfoRow("Status", m.status)
                            if (m.status == MatchStatus.LIVE.name) {
                                InfoRow("Batting", if (m.sport == SportType.CRICKET.name)
                                    "Team ${m.score.battingTeam}" else "—")
                            }
                            if (m.status == MatchStatus.COMPLETED.name && m.manOfMatchName.isNotEmpty()) {
                                Divider(color = Color.White.copy(0.08f))
                                Row(verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("⭐", fontSize = 20.sp)
                                    Column {
                                        Text("Man of the Match", color = ScoreYellow,
                                            fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text(m.manOfMatchName, color = OnSurface,
                                            fontWeight = FontWeight.Black, fontSize = 17.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                // Winner declaration
                if (m.status == MatchStatus.COMPLETED.name) {
                    item {
                        val winner = when {
                            m.score.team1Score > m.score.team2Score -> m.team1Name
                            m.score.team2Score > m.score.team1Score -> m.team2Name
                            else -> "Draw"
                        }
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = ScoreGreen.copy(0.15f)
                            )
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("🏆 Winner", color = ScoreGreen,
                                    fontWeight = FontWeight.Bold, fontSize = 14.sp,
                                    letterSpacing = 2.sp)
                                Spacer(Modifier.height(4.dp))
                                Text(winner, color = ScoreGreen,
                                    fontWeight = FontWeight.Black, fontSize = 28.sp,
                                    textAlign = TextAlign.Center)
                            }
                        }
                    }
                }

                // WhatsApp share button
                item {
                    GKButton(
                        text = "📤 Share Scorecard on WhatsApp",
                        onClick = { shareOnWhatsApp(context, buildScoreText(m)) },
                        modifier = Modifier.fillMaxWidth(),
                        color = Color(0xFF25D366)
                    )
                    Spacer(Modifier.height(32.dp))
                }
            }
        } ?: Box(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = ScoreGreen)
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = OnSurfaceVariant, fontSize = 14.sp)
        Text(value, color = OnSurface, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}

private fun buildScoreText(match: com.gramakalyana.sports.data.model.Match): String {
    val header = "🏆 Grama-Kalyana Sports – Live Score\n"
    val sport = "🎯 ${match.sport}\n\n"
    val score = if (match.sport == SportType.CRICKET.name) {
        "${match.team1Name}: ${match.score.team1Score}/${match.score.team1Wickets} (${match.score.team1Overs} ov)\n" +
                "${match.team2Name}: ${match.score.team2Score}/${match.score.team2Wickets} (${match.score.team2Overs} ov)\n"
    } else {
        "${match.team1Name}: ${match.score.team1Score}\n${match.team2Name}: ${match.score.team2Score}\n"
    }
    val status = "Status: ${match.status}\n"
    val mom = if (match.manOfMatchName.isNotEmpty()) "⭐ Man of the Match: ${match.manOfMatchName}\n" else ""
    return header + sport + score + status + mom + "\nShared via Grama-Kalyana Sports App"
}

private fun shareOnWhatsApp(context: android.content.Context, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
        setPackage("com.whatsapp")
    }
    try {
        context.startActivity(intent)
    } catch (e: Exception) {
        // WhatsApp not installed – fallback to general share
        val fallback = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(fallback, "Share Scorecard"))
    }
}

// ════════════════════════════════════════════════════════════════
// PLAYER STATS SCREEN
// ════════════════════════════════════════════════════════════════
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerStatsScreen(
    tournamentId: String,
    onBack: () -> Unit,
    vm: PlayerStatsViewModel = hiltViewModel()
) {
    val tournament by vm.tournament.collectAsState()
    val allPlayers by vm.allPlayers.collectAsState()
    var sortBy by remember { mutableStateOf("points") }

    LaunchedEffect(tournamentId) { vm.loadTournament(tournamentId) }

    val sorted = remember(allPlayers, sortBy) {
        when (sortBy) {
            "mom" -> allPlayers.sortedByDescending { it.player.manOfMatchCount }
            else -> allPlayers.sortedByDescending { it.player.careerPoints }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Player Stats", fontWeight = FontWeight.Black, color = OnSurface)
                        Text(tournament?.name ?: "", fontSize = 12.sp, color = OnSurfaceVariant)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, null, tint = ScoreGreen)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground)
            )
        },
        containerColor = DarkBackground
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            // Sort chips
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = sortBy == "points",
                    onClick = { sortBy = "points" },
                    label = { Text("Career Points") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ScoreGreen,
                        selectedLabelColor = Color.Black
                    )
                )
                FilterChip(
                    selected = sortBy == "mom",
                    onClick = { sortBy = "mom" },
                    label = { Text("Man of Match") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ScoreYellow,
                        selectedLabelColor = Color.Black
                    )
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    // Header row
                    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp)) {
                        Text("#", color = OnSurfaceVariant, fontSize = 12.sp,
                            modifier = Modifier.width(28.dp))
                        Text("Player", color = OnSurfaceVariant, fontSize = 12.sp,
                            modifier = Modifier.weight(1f))
                        Text("Pts", color = OnSurfaceVariant, fontSize = 12.sp,
                            modifier = Modifier.width(40.dp), textAlign = TextAlign.End)
                        Text("⭐", fontSize = 12.sp, modifier = Modifier.width(36.dp),
                            textAlign = TextAlign.End)
                    }
                }

                itemsIndexed(sorted) { index, playerWithTeam ->
                    PlayerStatRow(
                        rank = index + 1,
                        player = playerWithTeam.player,
                        teamName = playerWithTeam.teamName
                    )
                }

                item { Spacer(Modifier.height(32.dp)) }
            }
        }
    }
}

@Composable
private fun PlayerStatRow(
    rank: Int,
    player: com.gramakalyana.sports.data.model.Player,
    teamName: String
) {
    val rankColor = when (rank) {
        1 -> ScoreYellow; 2 -> Color(0xFFB0BEC5); 3 -> Color(0xFFBF8A5A)
        else -> OnSurfaceVariant
    }
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (rank <= 3) SurfaceDark else SurfaceVariant
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                rank.toString(),
                color = rankColor, fontWeight = FontWeight.Black, fontSize = 16.sp,
                modifier = Modifier.width(28.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(player.name, fontWeight = FontWeight.Bold, color = OnSurface, fontSize = 15.sp)
                Text(teamName, color = OnSurfaceVariant, fontSize = 12.sp)
            }
            Text(
                player.careerPoints.toString(),
                color = ScoreGreen, fontWeight = FontWeight.Black, fontSize = 16.sp,
                modifier = Modifier.width(40.dp), textAlign = TextAlign.End
            )
            Text(
                "x${player.manOfMatchCount}",
                color = ScoreYellow, fontWeight = FontWeight.Bold, fontSize = 13.sp,
                modifier = Modifier.width(36.dp), textAlign = TextAlign.End
            )
        }
    }
}
