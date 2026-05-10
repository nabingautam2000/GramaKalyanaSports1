package com.gramakalyana.sports.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.gramakalyana.sports.data.model.*
import com.gramakalyana.sports.ui.components.*
import com.gramakalyana.sports.ui.theme.*
import com.gramakalyana.sports.viewmodel.LiveScorerViewModel
import com.gramakalyana.sports.viewmodel.ScorerState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveScorerScreen(
    matchId: String,
    onBack: () -> Unit,
    vm: LiveScorerViewModel = hiltViewModel()
) {
    val uiState by vm.uiState.collectAsState()
    val match by vm.match.collectAsState()

    LaunchedEffect(matchId) { vm.loadMatch(matchId) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Live Scorer", fontWeight = FontWeight.Black, color = OnSurface) },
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
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (uiState) {
                is ScorerState.EnterPin, is ScorerState.WrongPin -> {
                    PinEntryView(
                        matchId = matchId,
                        match = match,
                        isWrong = uiState is ScorerState.WrongPin,
                        onVerify = { pin -> vm.verifyPin(matchId, pin) }
                    )
                }
                is ScorerState.Scoring -> {
                    match?.let { m ->
                        ScoringView(
                            match = m,
                            onUpdateScore = { score -> vm.updateScore(matchId, score) },
                            onStartMatch = { vm.startMatch(matchId) },
                            onEndMatch = { momId, momName ->
                                vm.endMatch(matchId, momId, momName)
                            }
                        )
                    }
                }
                is ScorerState.Ended -> {
                    match?.let { m ->
                        MatchEndedView(match = m, onBack = onBack)
                    } ?: MatchEndedView(match = null, onBack = onBack)
                }
            }
        }
    }
}

// ─── PIN Entry ───────────────────────────────────────────────────────────────
@Composable
private fun PinEntryView(
    matchId: String, match: Match?, isWrong: Boolean,
    onVerify: (String) -> Unit
) {
    var pin by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Filled.Lock, null, tint = ScoreGreen, modifier = Modifier.size(64.dp))
        Spacer(Modifier.height(16.dp))
        Text("Scorer Access", fontSize = 24.sp, fontWeight = FontWeight.Black, color = OnSurface)
        Spacer(Modifier.height(8.dp))
        Text(
            match?.let { "${it.team1Name} vs ${it.team2Name}" } ?: "Loading match...",
            color = OnSurfaceVariant, textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(32.dp))

        OutlinedTextField(
            value = pin,
            onValueChange = { if (it.length <= 4 && it.all { c -> c.isDigit() }) pin = it },
            label = { Text("Enter 4-digit PIN", color = OnSurfaceVariant) },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                keyboardType = androidx.compose.ui.text.input.KeyboardType.NumberPassword
            ),
            isError = isWrong,
            supportingText = {
                if (isWrong) Text("Wrong PIN. Try again.", color = ScoreRed)
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ScoreGreen,
                unfocusedBorderColor = Color.White.copy(0.2f),
                focusedTextColor = OnSurface,
                unfocusedTextColor = OnSurface,
                cursorColor = ScoreGreen
            ),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))
        Text(
            "💡 PIN is shown in Firebase → matches → scorerPin",
            color = OnSurfaceVariant, fontSize = 12.sp, textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(24.dp))
        GKButton("Verify PIN", onClick = { if (pin.length == 4) onVerify(pin) },
            modifier = Modifier.fillMaxWidth(), enabled = pin.length == 4)
    }
}

// ─── Main Scoring View ───────────────────────────────────────────────────────
@Composable
private fun ScoringView(
    match: Match,
    onUpdateScore: (MatchScore) -> Unit,
    onStartMatch: () -> Unit,
    onEndMatch: (String, String) -> Unit
) {
    var showEndDialog by remember { mutableStateOf(false) }
    var momName by remember { mutableStateOf("") }
    val score = match.score
    val isLive = match.status == MatchStatus.LIVE.name

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically) {
            SportBadge(match.sport)
            if (isLive) LiveBadge()
            else if (match.status == MatchStatus.UPCOMING.name) {
                GKButton("Start Match", onStartMatch,
                    modifier = Modifier.height(36.dp), color = ScoreGreen)
            }
        }

        ScoreboardCard(match = match)

        if (isLive) {
            when (match.sport) {
                SportType.CRICKET.name -> CricketScorerPanel(score, onUpdateScore)
                else -> GenericScorerPanel(match.team1Name, match.team2Name, score, onUpdateScore)
            }

            Spacer(Modifier.height(8.dp))
            Divider(color = Color.White.copy(0.08f))
            GKButton(
                text = "End Match & Declare Result",
                onClick = { showEndDialog = true },
                modifier = Modifier.fillMaxWidth(),
                color = ScoreRed
            )
        }
    }

    if (showEndDialog) {
        AlertDialog(
            onDismissRequest = { showEndDialog = false },
            containerColor = SurfaceDark,
            title = { Text("End Match", color = OnSurface, fontWeight = FontWeight.Black) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Show current score summary
                    Card(colors = CardDefaults.cardColors(containerColor = SurfaceVariant)) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            val winner = when {
                                score.team1Score > score.team2Score -> match.team1Name
                                score.team2Score > score.team1Score -> match.team2Name
                                else -> "Draw"
                            }
                            Text("Final Score", color = OnSurfaceVariant, fontSize = 12.sp)
                            Text(
                                "${match.team1Name}: ${score.team1Score} vs ${match.team2Name}: ${score.team2Score}",
                                color = OnSurface, fontWeight = FontWeight.Bold
                            )
                            Text(
                                if (winner == "Draw") "Match is a Draw!" else "Winner: $winner",
                                color = ScoreGreen, fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Text("Man of the Match:", color = OnSurface)
                    GKTextField(momName, { momName = it }, "Enter Player Name")
                }
            },
            confirmButton = {
                GKButton("Confirm & End", onClick = {
                    onEndMatch("", momName)
                    showEndDialog = false
                }, color = ScoreGreen)
            },
            dismissButton = {
                TextButton(onClick = { showEndDialog = false }) {
                    Text("Cancel", color = OnSurfaceVariant)
                }
            }
        )
    }
}

// ─── Kabaddi / Volleyball Scorer ─────────────────────────────────────────────
@Composable
private fun GenericScorerPanel(
    team1Name: String, team2Name: String,
    score: MatchScore, onUpdate: (MatchScore) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Update Score", fontWeight = FontWeight.Black, fontSize = 18.sp, color = OnSurface)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            Column(horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(team1Name, color = ScoreBlue, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                ScoreButton("+1", { onUpdate(score.copy(team1Score = score.team1Score + 1)) }, ScoreBlue)
                ScoreButton("-1", {
                    if (score.team1Score > 0) onUpdate(score.copy(team1Score = score.team1Score - 1))
                }, Color(0xFF1A237E))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(team2Name, color = ScoreRed, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                ScoreButton("+1", { onUpdate(score.copy(team2Score = score.team2Score + 1)) }, ScoreRed)
                ScoreButton("-1", {
                    if (score.team2Score > 0) onUpdate(score.copy(team2Score = score.team2Score - 1))
                }, Color(0xFF7F0000))
            }
        }
    }
}

// ─── Cricket Scorer with Ball & Over tracking ─────────────────────────────────
@Composable
private fun CricketScorerPanel(score: MatchScore, onUpdate: (MatchScore) -> Unit) {
    val battingTeam = score.battingTeam

    // Parse current overs to get balls
    fun parseOvers(overs: String): Pair<Int, Int> {
        val parts = overs.split(".")
        val ov = parts.getOrNull(0)?.toIntOrNull() ?: 0
        val balls = parts.getOrNull(1)?.toIntOrNull() ?: 0
        return Pair(ov, balls)
    }

    fun addBall(currentOvers: String): String {
        val (ov, balls) = parseOvers(currentOvers)
        return if (balls >= 5) "${ov + 1}.0"  // 6 balls = new over
        else "$ov.${balls + 1}"
    }

    fun subtractBall(currentOvers: String): String {
        val (ov, balls) = parseOvers(currentOvers)
        return when {
            balls > 0 -> "$ov.${balls - 1}"
            ov > 0 -> "${ov - 1}.5"
            else -> "0.0"
        }
    }

    val currentOvers = if (battingTeam == 1) score.team1Overs else score.team2Overs
    val (ov, balls) = parseOvers(currentOvers)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Cricket Scorer", fontWeight = FontWeight.Black, fontSize = 18.sp, color = OnSurface)

        // Overs display
        Card(colors = CardDefaults.cardColors(containerColor = SurfaceVariant)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Batting: Team $battingTeam", color = ScoreYellow,
                        fontWeight = FontWeight.Bold)
                    Text("Over: $ov  Ball: $balls/6", color = OnSurfaceVariant, fontSize = 13.sp)
                }
                // Ball dots
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    repeat(6) { i ->
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .background(
                                    if (i < balls) ScoreGreen else Color.White.copy(0.2f),
                                    shape = androidx.compose.foundation.shape.CircleShape
                                )
                        )
                    }
                }
            }
        }

        // Run buttons
        Text("Add Runs (ball will be counted)", color = OnSurfaceVariant,
            fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            listOf(0, 1, 2, 3, 4, 6).forEach { runs ->
                Button(
                    onClick = {
                        val newOvers = addBall(currentOvers)
                        val updated = if (battingTeam == 1)
                            score.copy(
                                team1Score = score.team1Score + runs,
                                team1Overs = newOvers
                            )
                        else
                            score.copy(
                                team2Score = score.team2Score + runs,
                                team2Overs = newOvers
                            )
                        onUpdate(updated)
                    },
                    modifier = Modifier.size(52.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = when (runs) {
                            4 -> Color(0xFF1565C0)
                            6 -> ScoreYellow
                            0 -> SurfaceVariant
                            else -> SurfaceDark
                        }
                    ),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        runs.toString(), fontSize = 18.sp, fontWeight = FontWeight.Black,
                        color = if (runs == 6) Color.Black else OnSurface
                    )
                }
            }
        }

        // Wide / No Ball (doesn't count as a ball)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = {
                    val updated = if (battingTeam == 1)
                        score.copy(team1Score = score.team1Score + 1)
                    else
                        score.copy(team2Score = score.team2Score + 1)
                    onUpdate(updated)
                },
                modifier = Modifier.weight(1f),
                border = ButtonDefaults.outlinedButtonBorder
            ) {
                Text("Wide (+1)", color = ScoreYellow, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = {
                    val updated = if (battingTeam == 1)
                        score.copy(team1Score = score.team1Score + 1)
                    else
                        score.copy(team2Score = score.team2Score + 1)
                    onUpdate(updated)
                },
                modifier = Modifier.weight(1f),
                border = ButtonDefaults.outlinedButtonBorder
            ) {
                Text("No Ball (+1)", color = ScoreYellow, fontWeight = FontWeight.Bold)
            }
        }

        // Wicket button
        GKButton(
            text = "WICKET 🏏",
            onClick = {
                val newOvers = addBall(currentOvers)
                val updated = if (battingTeam == 1)
                    score.copy(
                        team1Wickets = (score.team1Wickets + 1).coerceAtMost(10),
                        team1Overs = newOvers
                    )
                else
                    score.copy(
                        team2Wickets = (score.team2Wickets + 1).coerceAtMost(10),
                        team2Overs = newOvers
                    )
                onUpdate(updated)
            },
            modifier = Modifier.fillMaxWidth(),
            color = ScoreRed
        )

        // Switch innings
        OutlinedButton(
            onClick = {
                onUpdate(score.copy(battingTeam = if (battingTeam == 1) 2 else 1))
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Switch Innings ⟳", color = ScoreYellow, fontWeight = FontWeight.Bold)
        }
    }
}

// ─── Match Ended Screen with MOM and Winner ───────────────────────────────────
@Composable
private fun MatchEndedView(match: Match?, onBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("🏆", fontSize = 80.sp)
        Spacer(Modifier.height(16.dp))
        Text("Match Ended!", fontSize = 28.sp, fontWeight = FontWeight.Black, color = ScoreGreen)
        Text("Result has been saved.", color = OnSurfaceVariant)

        match?.let { m ->
            Spacer(Modifier.height(24.dp))

            // Winner card
            val winner = when {
                m.score.team1Score > m.score.team2Score -> m.team1Name
                m.score.team2Score > m.score.team1Score -> m.team2Name
                else -> "Draw"
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = ScoreGreen.copy(0.15f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("🏆 Winner", color = ScoreGreen, fontWeight = FontWeight.Bold,
                        fontSize = 13.sp, letterSpacing = 2.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(winner, color = ScoreGreen, fontWeight = FontWeight.Black,
                        fontSize = 26.sp, textAlign = TextAlign.Center)
                }
            }

            // Final Score
            Spacer(Modifier.height(12.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Final Score", color = OnSurfaceVariant, fontSize = 12.sp,
                        fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    if (m.sport == SportType.CRICKET.name) {
                        Text("${m.team1Name}: ${m.score.team1Score}/${m.score.team1Wickets} (${m.score.team1Overs} ov)",
                            color = ScoreBlue, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("${m.team2Name}: ${m.score.team2Score}/${m.score.team2Wickets} (${m.score.team2Overs} ov)",
                            color = ScoreRed, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    } else {
                        Text("${m.team1Name}: ${m.score.team1Score}",
                            color = ScoreBlue, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("${m.team2Name}: ${m.score.team2Score}",
                            color = ScoreRed, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            }

            // Man of the Match
            if (m.manOfMatchName.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = ScoreYellow.copy(0.15f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("⭐", fontSize = 24.sp)
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text("Man of the Match", color = ScoreYellow,
                                fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(m.manOfMatchName, color = OnSurface,
                                fontWeight = FontWeight.Black, fontSize = 20.sp)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(32.dp))
        GKButton("Back to Home", onBack, modifier = Modifier.fillMaxWidth())
    }
}