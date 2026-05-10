package com.gramakalyana.sports.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.gramakalyana.sports.ui.components.*
import com.gramakalyana.sports.ui.theme.*
import com.gramakalyana.sports.viewmodel.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToSetup: () -> Unit,
    onNavigateToFanView: (String) -> Unit,
    onNavigateToScorer: (String) -> Unit,
    onNavigateToStats: (String) -> Unit,
    vm: HomeViewModel = hiltViewModel()
) {
    val liveMatches by vm.liveMatches.collectAsState()
    val tournaments by vm.tournaments.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("🏆 Grama-Kalyana", fontWeight = FontWeight.Black, fontSize = 20.sp,
                            color = ScoreGreen)
                        Text("Sports – Digital Scoreboard", fontSize = 12.sp,
                            color = OnSurfaceVariant)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DarkBackground
                ),
                actions = {
                    IconButton(onClick = onNavigateToSetup) {
                        Icon(Icons.Filled.Add, contentDescription = "New Tournament",
                            tint = ScoreGreen)
                    }
                }
            )
        },
        containerColor = DarkBackground
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ── Quick Actions ──
            item {
                Spacer(Modifier.height(8.dp))
                SectionHeader("Quick Actions")
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickActionCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Filled.SportsSoccer,
                        label = "New Tournament",
                        color = ScoreGreen,
                        onClick = onNavigateToSetup
                    )
                    QuickActionCard(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Filled.Scoreboard,
                        label = "Live Scorer",
                        color = ScoreYellow,
                        onClick = { /* Navigate to match picker */ }
                    )
                }
            }

            // ── Live Matches ──
            item {
                Spacer(Modifier.height(4.dp))
                SectionHeader(
                    title = "🔴 Live Now",
                    subtitle = if (liveMatches.isEmpty()) "No matches live right now"
                    else "${liveMatches.size} match(es) ongoing"
                )
            }

            if (liveMatches.isEmpty()) {
                item {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .background(SurfaceDark, shape = MaterialTheme.shapes.medium)
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No live matches. Start one from the scorer view.",
                            color = OnSurfaceVariant, fontSize = 14.sp)
                    }
                }
            } else {
                items(liveMatches) { match ->
                    ScoreboardCard(
                        match = match,
                        onClick = { onNavigateToFanView(match.id) }
                    )
                }
            }

            // ── Tournaments ──
            item {
                Spacer(Modifier.height(4.dp))
                SectionHeader(title = "Tournaments",
                    subtitle = "${tournaments.size} total")
            }

            items(tournaments) { t ->
                TournamentListItem(
                    name = t.name,
                    sport = t.sport,
                    location = t.location,
                    teamCount = t.teams.size,
                    onStatsClick = { onNavigateToStats(t.id) },
                    onScorerClick = { onNavigateToScorer("") }  // will prompt match pick
                )
            }

            item { Spacer(Modifier.height(32.dp)) }
        }
    }
}

@Composable
private fun QuickActionCard(
    icon: ImageVector,
    label: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.height(80.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(0.12f)),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
            Text(label, color = color, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun TournamentListItem(
    name: String, sport: String, location: String, teamCount: Int,
    onStatsClick: () -> Unit, onScorerClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceVariant),
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(name, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = OnSurface)
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SportBadge(sport)
                    Text("📍$location  👥$teamCount teams",
                        color = OnSurfaceVariant, fontSize = 12.sp)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = onStatsClick) {
                    Icon(Icons.Filled.BarChart, null, tint = ScoreYellow)
                }
                IconButton(onClick = onScorerClick) {
                    Icon(Icons.Filled.PlayCircle, null, tint = ScoreGreen)
                }
            }
        }
    }
}
