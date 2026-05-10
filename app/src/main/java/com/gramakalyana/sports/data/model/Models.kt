package com.gramakalyana.sports.data.model

// ─── Sport Types ───────────────────────────────────────────────
enum class SportType(val displayName: String, val scoreLabel: String) {
    KABADDI("Kabaddi", "Points"),
    VOLLEYBALL("Volleyball", "Points"),
    CRICKET("Cricket", "Runs/Wickets")
}

// ─── Player ────────────────────────────────────────────────────
data class Player(
    val id: String = "",
    val name: String = "",
    val jerseyNumber: Int = 0,
    val careerPoints: Int = 0,
    val manOfMatchCount: Int = 0
) {
    // Firebase needs no-arg constructor
    constructor() : this("", "", 0, 0, 0)
}

// ─── Team ──────────────────────────────────────────────────────
data class Team(
    val id: String = "",
    val name: String = "",
    val village: String = "",
    val players: Map<String, Player> = emptyMap()
) {
    constructor() : this("", "", "", emptyMap())
}

// ─── Match Score ───────────────────────────────────────────────
data class MatchScore(
    val team1Score: Int = 0,
    val team2Score: Int = 0,
    // Cricket-specific
    val team1Wickets: Int = 0,
    val team2Wickets: Int = 0,
    val team1Overs: String = "0.0",
    val team2Overs: String = "0.0",
    val battingTeam: Int = 1  // 1 or 2
) {
    constructor() : this(0, 0, 0, 0, "0.0", "0.0", 1)
}

// ─── Match ─────────────────────────────────────────────────────
data class Match(
    val id: String = "",
    val tournamentId: String = "",
    val sport: String = SportType.KABADDI.name,
    val team1Id: String = "",
    val team2Id: String = "",
    val team1Name: String = "",
    val team2Name: String = "",
    val score: MatchScore = MatchScore(),
    val status: String = MatchStatus.UPCOMING.name,   // UPCOMING, LIVE, COMPLETED
    val manOfMatchId: String = "",
    val manOfMatchName: String = "",
    val scheduledAt: Long = 0L,
    val startedAt: Long = 0L,
    val endedAt: Long = 0L,
    val scorerPin: String = ""   // 4-digit PIN to authenticate scorer
) {
    constructor() : this("", "", SportType.KABADDI.name, "", "", "", "",
        MatchScore(), MatchStatus.UPCOMING.name, "", "", 0L, 0L, 0L, "")
}

enum class MatchStatus { UPCOMING, LIVE, COMPLETED }

// ─── Tournament ────────────────────────────────────────────────
data class Tournament(
    val id: String = "",
    val name: String = "",
    val sport: String = SportType.KABADDI.name,
    val location: String = "",
    val teams: Map<String, Team> = emptyMap(),
    val createdAt: Long = 0L
) {
    constructor() : this("", "", SportType.KABADDI.name, "", emptyMap(), 0L)
}
