package com.gramakalyana.sports.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gramakalyana.sports.data.model.*
import com.gramakalyana.sports.data.repository.TournamentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

// ─── Home ViewModel ──────────────────────────────────────────────────────────

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repo: TournamentRepository
) : ViewModel() {

    val liveMatches: StateFlow<List<Match>> = repo.observeAllLiveMatches()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tournaments: StateFlow<List<Tournament>> = repo.observeTournaments()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}

// ─── Tournament Setup ViewModel ──────────────────────────────────────────────

@HiltViewModel
class TournamentSetupViewModel @Inject constructor(
    private val repo: TournamentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<SetupUiState>(SetupUiState.Idle)
    val uiState: StateFlow<SetupUiState> = _uiState

    private val _currentTournamentId = MutableStateFlow<String?>(null)
    val currentTournamentId: StateFlow<String?> = _currentTournamentId

    private val _tournament = MutableStateFlow<Tournament?>(null)
    val tournament: StateFlow<Tournament?> = _tournament

    fun createTournament(name: String, sport: SportType, location: String) {
        viewModelScope.launch {
            _uiState.value = SetupUiState.Loading
            try {
                val t = Tournament(name = name, sport = sport.name, location = location)
                val id = repo.createTournament(t)
                _currentTournamentId.value = id
                loadTournament(id)
                _uiState.value = SetupUiState.TournamentCreated(id)
            } catch (e: Exception) {
                _uiState.value = SetupUiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun loadTournament(id: String) {
        viewModelScope.launch {
            repo.observeTournament(id).collect { _tournament.value = it }
        }
    }

    fun addTeam(tournamentId: String, teamName: String, village: String) {
        viewModelScope.launch {
            _uiState.value = SetupUiState.Loading
            try {
                repo.addTeamToTournament(tournamentId, Team(name = teamName, village = village))
                _uiState.value = SetupUiState.TeamAdded
            } catch (e: Exception) {
                _uiState.value = SetupUiState.Error(e.message ?: "Error")
            }
        }
    }

    fun addPlayer(
        tournamentId: String, teamId: String,
        playerName: String, jerseyNum: Int
    ) {
        viewModelScope.launch {
            try {
                repo.addPlayerToTeam(
                    tournamentId, teamId,
                    Player(name = playerName, jerseyNumber = jerseyNum)
                )
                _uiState.value = SetupUiState.PlayerAdded
            } catch (e: Exception) {
                _uiState.value = SetupUiState.Error(e.message ?: "Error")
            }
        }
    }

    fun createMatch(
        tournamentId: String, sport: String,
        team1Id: String, team1Name: String,
        team2Id: String, team2Name: String,
        scheduledAt: Long
    ) {
        viewModelScope.launch {
            try {
                val match = Match(
                    tournamentId = tournamentId, sport = sport,
                    team1Id = team1Id, team1Name = team1Name,
                    team2Id = team2Id, team2Name = team2Name,
                    scheduledAt = scheduledAt
                )
                val matchId = repo.createMatch(match)
                _uiState.value = SetupUiState.MatchCreated(matchId)
            } catch (e: Exception) {
                _uiState.value = SetupUiState.Error(e.message ?: "Error")
            }
        }
    }

    fun resetState() { _uiState.value = SetupUiState.Idle }
}

sealed class SetupUiState {
    object Idle : SetupUiState()
    object Loading : SetupUiState()
    data class TournamentCreated(val id: String) : SetupUiState()
    object TeamAdded : SetupUiState()
    object PlayerAdded : SetupUiState()
    data class MatchCreated(val matchId: String) : SetupUiState()
    data class Error(val message: String) : SetupUiState()
}

// ─── Live Scorer ViewModel ───────────────────────────────────────────────────

@HiltViewModel
class LiveScorerViewModel @Inject constructor(
    private val repo: TournamentRepository
) : ViewModel() {

    private val _match = MutableStateFlow<Match?>(null)
    val match: StateFlow<Match?> = _match

    private val _pinVerified = MutableStateFlow(false)
    val pinVerified: StateFlow<Boolean> = _pinVerified

    private val _uiState = MutableStateFlow<ScorerState>(ScorerState.EnterPin)
    val uiState: StateFlow<ScorerState> = _uiState

    fun loadMatch(matchId: String) {
        viewModelScope.launch {
            repo.observeMatch(matchId).collect { _match.value = it }
        }
    }

    fun verifyPin(matchId: String, pin: String) {
        viewModelScope.launch {
            val ok = repo.verifyPin(matchId, pin)
            if (ok) {
                _pinVerified.value = true
                _uiState.value = ScorerState.Scoring
            } else {
                _uiState.value = ScorerState.WrongPin
            }
        }
    }

    fun startMatch(matchId: String) {
        viewModelScope.launch { repo.startMatch(matchId) }
    }

    fun updateScore(matchId: String, score: MatchScore) {
        viewModelScope.launch { repo.updateScore(matchId, score) }
    }

    fun endMatch(matchId: String, manOfMatchId: String, manOfMatchName: String) {
        viewModelScope.launch {
            repo.endMatch(matchId, manOfMatchId, manOfMatchName)
            _uiState.value = ScorerState.Ended
        }
    }
}

sealed class ScorerState {
    object EnterPin : ScorerState()
    object WrongPin : ScorerState()
    object Scoring : ScorerState()
    object Ended : ScorerState()
}

// ─── Fan View ViewModel ──────────────────────────────────────────────────────

@HiltViewModel
class FanViewViewModel @Inject constructor(
    private val repo: TournamentRepository
) : ViewModel() {

    private val _match = MutableStateFlow<Match?>(null)
    val match: StateFlow<Match?> = _match

    fun observeMatch(matchId: String) {
        viewModelScope.launch {
            repo.observeMatch(matchId).collect { _match.value = it }
        }
    }
}

// ─── Player Stats ViewModel ─────────────────────────────────────────────────

@HiltViewModel
class PlayerStatsViewModel @Inject constructor(
    private val repo: TournamentRepository
) : ViewModel() {

    private val _tournament = MutableStateFlow<Tournament?>(null)
    val tournament: StateFlow<Tournament?> = _tournament

    fun loadTournament(id: String) {
        viewModelScope.launch {
            repo.observeTournament(id).collect { _tournament.value = it }
        }
    }

    // Flat list of all players with their team name
    val allPlayers: StateFlow<List<PlayerWithTeam>> = _tournament.map { t ->
        t?.teams?.flatMap { (_, team) ->
            team.players.values.map { player ->
                PlayerWithTeam(player, team.name)
            }
        } ?: emptyList()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}

data class PlayerWithTeam(val player: Player, val teamName: String)
