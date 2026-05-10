package com.gramakalyana.sports.data.repository

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.gramakalyana.sports.data.model.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TournamentRepository @Inject constructor() {

    private val db = FirebaseDatabase.getInstance()
    private val tournamentsRef = db.getReference("tournaments")
    private val matchesRef = db.getReference("matches")

    // ─── Tournament CRUD ────────────────────────────────────────

    suspend fun createTournament(tournament: Tournament): String {
        val key = tournamentsRef.push().key!!
        val newTournament = tournament.copy(
            id = key,
            createdAt = System.currentTimeMillis()
        )
        tournamentsRef.child(key).setValue(newTournament).await()
        return key
    }

    fun observeTournaments(): Flow<List<Tournament>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = snapshot.children.mapNotNull {
                    it.getValue(Tournament::class.java)
                }
                trySend(list.sortedByDescending { it.createdAt })
            }
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        tournamentsRef.addValueEventListener(listener)
        awaitClose { tournamentsRef.removeEventListener(listener) }
    }

    suspend fun addTeamToTournament(tournamentId: String, team: Team): String {
        val key = tournamentsRef.child(tournamentId).child("teams").push().key!!
        val newTeam = team.copy(id = key)
        tournamentsRef.child(tournamentId).child("teams").child(key).setValue(newTeam).await()
        return key
    }

    suspend fun addPlayerToTeam(tournamentId: String, teamId: String, player: Player): String {
        val key = tournamentsRef
            .child(tournamentId).child("teams").child(teamId).child("players").push().key!!
        val newPlayer = player.copy(id = key)
        tournamentsRef.child(tournamentId).child("teams").child(teamId)
            .child("players").child(key).setValue(newPlayer).await()
        return key
    }

    fun observeTournament(id: String): Flow<Tournament?> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                trySend(snapshot.getValue(Tournament::class.java))
            }
            override fun onCancelled(error: DatabaseError) { close(error.toException()) }
        }
        tournamentsRef.child(id).addValueEventListener(listener)
        awaitClose { tournamentsRef.child(id).removeEventListener(listener) }
    }

    // ─── Match CRUD ─────────────────────────────────────────────

    suspend fun createMatch(match: Match): String {
        val key = matchesRef.push().key!!
        val pin = (1000..9999).random().toString()
        val newMatch = match.copy(id = key, scorerPin = pin)
        matchesRef.child(key).setValue(newMatch).await()
        return key
    }

    fun observeMatches(tournamentId: String): Flow<List<Match>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = snapshot.children
                    .mapNotNull { it.getValue(Match::class.java) }
                    .filter { it.tournamentId == tournamentId }
                trySend(list.sortedBy { it.scheduledAt })
            }
            override fun onCancelled(error: DatabaseError) { close(error.toException()) }
        }
        matchesRef.addValueEventListener(listener)
        awaitClose { matchesRef.removeEventListener(listener) }
    }

    fun observeMatch(matchId: String): Flow<Match?> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                trySend(snapshot.getValue(Match::class.java))
            }
            override fun onCancelled(error: DatabaseError) { close(error.toException()) }
        }
        matchesRef.child(matchId).addValueEventListener(listener)
        awaitClose { matchesRef.child(matchId).removeEventListener(listener) }
    }

    // ─── Live Scoring ───────────────────────────────────────────

    suspend fun startMatch(matchId: String) {
        matchesRef.child(matchId).child("status").setValue(MatchStatus.LIVE.name).await()
        matchesRef.child(matchId).child("startedAt").setValue(System.currentTimeMillis()).await()
    }

    suspend fun updateScore(matchId: String, score: MatchScore) {
        matchesRef.child(matchId).child("score").setValue(score).await()
    }

    suspend fun endMatch(matchId: String, manOfMatchId: String, manOfMatchName: String) {
        matchesRef.child(matchId).child("status").setValue(MatchStatus.COMPLETED.name).await()
        matchesRef.child(matchId).child("endedAt").setValue(System.currentTimeMillis()).await()
        matchesRef.child(matchId).child("manOfMatchId").setValue(manOfMatchId).await()
        matchesRef.child(matchId).child("manOfMatchName").setValue(manOfMatchName).await()
    }

    // Update career points when match ends
    suspend fun updatePlayerStats(
        tournamentId: String, teamId: String, playerId: String,
        addPoints: Int, isManOfMatch: Boolean
    ) {
        val playerRef = tournamentsRef.child(tournamentId).child("teams")
            .child(teamId).child("players").child(playerId)

        val snapshot = playerRef.get().await()
        val player = snapshot.getValue(Player::class.java) ?: return

        val updated = player.copy(
            careerPoints = player.careerPoints + addPoints,
            manOfMatchCount = if (isManOfMatch) player.manOfMatchCount + 1 else player.manOfMatchCount
        )
        playerRef.setValue(updated).await()
    }

    // Verify scorer PIN
    suspend fun verifyPin(matchId: String, pin: String): Boolean {
        val snapshot = matchesRef.child(matchId).child("scorerPin").get().await()
        return snapshot.getValue(String::class.java) == pin
    }

    // Observe all live matches (for home screen)
    fun observeAllLiveMatches(): Flow<List<Match>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = snapshot.children
                    .mapNotNull { it.getValue(Match::class.java) }
                    .filter { it.status == MatchStatus.LIVE.name }
                trySend(list)
            }
            override fun onCancelled(error: DatabaseError) { close(error.toException()) }
        }
        matchesRef.addValueEventListener(listener)
        awaitClose { matchesRef.removeEventListener(listener) }
    }
}
