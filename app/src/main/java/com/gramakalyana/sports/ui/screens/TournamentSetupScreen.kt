package com.gramakalyana.sports.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.gramakalyana.sports.data.model.SportType
import com.gramakalyana.sports.data.model.Team
import com.gramakalyana.sports.ui.components.*
import com.gramakalyana.sports.ui.theme.*
import com.gramakalyana.sports.viewmodel.SetupUiState
import com.gramakalyana.sports.viewmodel.TournamentSetupViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TournamentSetupScreen(
    onBack: () -> Unit,
    onMatchCreated: (String) -> Unit,
    vm: TournamentSetupViewModel = hiltViewModel()
) {
    val uiState by vm.uiState.collectAsState()
    val tournamentId by vm.currentTournamentId.collectAsState()
    val tournament by vm.tournament.collectAsState()

    // step: 0=create tournament, 1=add teams, 2=schedule match
    var step by remember { mutableStateOf(0) }

    // Snackbar
    val snackbarHost = remember { SnackbarHostState() }

    LaunchedEffect(uiState) {
        when (val s = uiState) {
            is SetupUiState.TournamentCreated -> { step = 1; vm.resetState() }
            is SetupUiState.TeamAdded -> { snackbarHost.showSnackbar("Team added!"); vm.resetState() }
            is SetupUiState.PlayerAdded -> { snackbarHost.showSnackbar("Player added!"); vm.resetState() }
            is SetupUiState.MatchCreated -> { onMatchCreated(s.matchId); vm.resetState() }
            is SetupUiState.Error -> { snackbarHost.showSnackbar(s.message); vm.resetState() }
            else -> Unit
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHost) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        when (step) {
                            0 -> "Create Tournament"
                            1 -> "Add Teams & Players"
                            else -> "Schedule Match"
                        },
                        fontWeight = FontWeight.Black, color = OnSurface
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { if (step > 0) step-- else onBack() }) {
                        Icon(Icons.Filled.ArrowBack, null, tint = ScoreGreen)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground),
                actions = {
                    if (step == 1 && tournamentId != null) {
                        TextButton(onClick = { step = 2 }) {
                            Text("Schedule Match", color = ScoreYellow, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            )
        },
        containerColor = DarkBackground
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (step) {
                0 -> StepCreateTournament(
                    isLoading = uiState is SetupUiState.Loading,
                    onCreate = { name, sport, location ->
                        vm.createTournament(name, sport, location)
                    }
                )
                1 -> StepAddTeams(
                    tournamentId = tournamentId ?: "",
                    tournament = tournament,
                    isLoading = uiState is SetupUiState.Loading,
                    onAddTeam = { tId, name, village -> vm.addTeam(tId, name, village) },
                    onAddPlayer = { tId, teamId, name, jersey ->
                        vm.addPlayer(tId, teamId, name, jersey)
                    }
                )
                2 -> StepScheduleMatch(
                    tournamentId = tournamentId ?: "",
                    teams = tournament?.teams?.values?.toList() ?: emptyList(),
                    sport = tournament?.sport ?: SportType.KABADDI.name,
                    isLoading = uiState is SetupUiState.Loading,
                    onCreateMatch = { tId, sport, t1Id, t1Name, t2Id, t2Name ->
                        vm.createMatch(tId, sport, t1Id, t1Name, t2Id, t2Name,
                            System.currentTimeMillis())
                    }
                )
            }
        }
    }
}

// ─── Step 0: Create Tournament ───────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StepCreateTournament(
    isLoading: Boolean,
    onCreate: (String, SportType, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var selectedSport by remember { mutableStateOf(SportType.KABADDI) }

    Column(
        modifier = Modifier.fillMaxWidth().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionHeader("Tournament Details", "Fill in the basic info")
        Spacer(Modifier.height(8.dp))

        GKTextField(value = name, onValueChange = { name = it },
            label = "Tournament Name (e.g. Village Cup 2026)")

        GKTextField(value = location, onValueChange = { location = it },
            label = "Location / Village Name")

        Text("Sport", fontWeight = FontWeight.Bold, color = OnSurface)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SportType.values().forEach { sport ->
                FilterChip(
                    selected = selectedSport == sport,
                    onClick = { selectedSport = sport },
                    label = { Text(sport.displayName) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ScoreGreen,
                        selectedLabelColor = Color.Black
                    )
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        GKButton(
            text = if (isLoading) "Creating..." else "Create Tournament →",
            onClick = { if (name.isNotBlank() && location.isNotBlank()) onCreate(name, selectedSport, location) },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading && name.isNotBlank()
        )
    }
}

// ─── Step 1: Add Teams & Players ─────────────────────────────────────────────
@Composable
private fun StepAddTeams(
    tournamentId: String,
    tournament: com.gramakalyana.sports.data.model.Tournament?,
    isLoading: Boolean,
    onAddTeam: (String, String, String) -> Unit,
    onAddPlayer: (String, String, String, Int) -> Unit
) {
    var teamName by remember { mutableStateOf("") }
    var village by remember { mutableStateOf("") }
    var playerName by remember { mutableStateOf("") }
    var jerseyNum by remember { mutableStateOf("") }
    var selectedTeamId by remember { mutableStateOf("") }

    val teams = tournament?.teams?.values?.toList() ?: emptyList()

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SectionHeader("Add Teams", "Add at least 2 teams")
            Spacer(Modifier.height(8.dp))
            GKTextField(teamName, { teamName = it }, "Team Name")
            Spacer(Modifier.height(8.dp))
            GKTextField(village, { village = it }, "Village")
            Spacer(Modifier.height(8.dp))
            GKButton(
                text = "Add Team",
                onClick = {
                    if (teamName.isNotBlank())
                        onAddTeam(tournamentId, teamName, village)
                    teamName = ""; village = ""
                },
                modifier = Modifier.fillMaxWidth(),
                color = ScoreBlue
            )
        }

        // List teams
        if (teams.isNotEmpty()) {
            item { Divider(color = Color.White.copy(0.08f)) }
            item { Text("Teams Added (${teams.size})", fontWeight = FontWeight.Bold, color = ScoreGreen) }
            items(teams) { team ->
                TeamItem(
                    team = team,
                    isSelected = selectedTeamId == team.id,
                    onClick = { selectedTeamId = team.id }
                )
            }
        }

        // Add player to selected team
        if (selectedTeamId.isNotEmpty()) {
            item {
                Divider(color = Color.White.copy(0.08f))
                Spacer(Modifier.height(4.dp))
                val selectedTeam = teams.find { it.id == selectedTeamId }
                SectionHeader(
                    "Add Player to ${selectedTeam?.name ?: ""}",
                    "${selectedTeam?.players?.size ?: 0} players added"
                )
                Spacer(Modifier.height(12.dp))
                GKTextField(playerName, { playerName = it }, "Player Name")
                Spacer(Modifier.height(8.dp))
                GKTextField(jerseyNum, { jerseyNum = it }, "Jersey Number",
                    keyboardType = KeyboardType.Number)
                Spacer(Modifier.height(8.dp))
                GKButton(
                    text = "Add Player",
                    onClick = {
                        if (playerName.isNotBlank())
                            onAddPlayer(tournamentId, selectedTeamId, playerName,
                                jerseyNum.toIntOrNull() ?: 0)
                        playerName = ""; jerseyNum = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    color = ScoreYellow
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TeamItem(team: Team, isSelected: Boolean, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) ScoreGreen.copy(0.15f) else SurfaceVariant
        ),
        border = if (isSelected)
            CardDefaults.outlinedCardBorder().copy(width = 1.dp)
        else null
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(team.name, fontWeight = FontWeight.Bold, color = OnSurface)
                Text("📍${team.village}  👥${team.players.size} players",
                    color = OnSurfaceVariant, fontSize = 12.sp)
            }
            if (isSelected)
                Icon(Icons.Filled.CheckCircle, null, tint = ScoreGreen)
        }
    }
}

// ─── Step 2: Schedule Match ───────────────────────────────────────────────────
@Composable
private fun StepScheduleMatch(
    tournamentId: String, teams: List<Team>, sport: String, isLoading: Boolean,
    onCreateMatch: (String, String, String, String, String, String) -> Unit
) {
    var team1Index by remember { mutableStateOf(0) }
    var team2Index by remember { mutableStateOf(if (teams.size > 1) 1 else 0) }

    Column(
        modifier = Modifier.fillMaxWidth().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionHeader("Schedule a Match")

        if (teams.size < 2) {
            Text("Add at least 2 teams first.", color = ScoreRed)
            return@Column
        }

        Text("Select Teams", fontWeight = FontWeight.Bold, color = OnSurface)

        // Team 1 picker
        Text("Team 1", color = ScoreBlue, fontWeight = FontWeight.Bold)
        teams.forEachIndexed { i, team ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = team1Index == i,
                    onClick = { team1Index = i },
                    colors = RadioButtonDefaults.colors(selectedColor = ScoreBlue)
                )
                Text(team.name, color = OnSurface)
            }
        }

        // Team 2 picker
        Text("Team 2", color = ScoreRed, fontWeight = FontWeight.Bold)
        teams.forEachIndexed { i, team ->
            if (i != team1Index) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = team2Index == i,
                        onClick = { team2Index = i },
                        colors = RadioButtonDefaults.colors(selectedColor = ScoreRed)
                    )
                    Text(team.name, color = OnSurface)
                }
            }
        }

        // Match preview
        if (team1Index != team2Index && teams.isNotEmpty()) {
            val t1 = teams[team1Index]
            val t2 = teams.getOrNull(team2Index) ?: teams.first()
            Card(colors = CardDefaults.cardColors(containerColor = SurfaceVariant)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(t1.name, color = ScoreBlue, fontWeight = FontWeight.Black, fontSize = 18.sp)
                    Text("VS", color = OnSurfaceVariant, fontWeight = FontWeight.Black)
                    Text(t2.name, color = ScoreRed, fontWeight = FontWeight.Black, fontSize = 18.sp)
                }
            }

            GKButton(
                text = if (isLoading) "Creating..." else "Create Match & Get PIN →",
                onClick = {
                    val t1s = teams[team1Index]
                    val t2s = teams.getOrNull(team2Index) ?: return@GKButton
                    onCreateMatch(tournamentId, sport, t1s.id, t1s.name, t2s.id, t2s.name)
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            )
        }
    }
}

// ─── Common Text Field ───────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GKTextField(
    value: String, onValueChange: (String) -> Unit, label: String,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = OnSurfaceVariant) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = ScoreGreen,
            unfocusedBorderColor = Color.White.copy(0.2f),
            focusedTextColor = OnSurface,
            unfocusedTextColor = OnSurface,
            cursorColor = ScoreGreen
        )
    )
}
