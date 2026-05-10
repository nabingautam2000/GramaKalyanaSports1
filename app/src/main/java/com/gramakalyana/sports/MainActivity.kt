package com.gramakalyana.sports

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.gramakalyana.sports.ui.screens.*
import com.gramakalyana.sports.ui.theme.DarkBackground
import com.gramakalyana.sports.ui.theme.GramaKalyanaTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GramaKalyanaTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = DarkBackground
                ) {
                    GramaKalyanNavGraph()
                }
            }
        }
    }
}

// ─── Navigation Destinations ─────────────────────────────────────────────────
object NavRoutes {
    const val HOME = "home"
    const val SETUP = "setup"
    const val SCORER = "scorer/{matchId}"
    const val FAN_VIEW = "fan/{matchId}"
    const val PLAYER_STATS = "stats/{tournamentId}"
    const val MATCH_CREATED = "match_created/{matchId}/{pin}"

    fun scorer(matchId: String) = "scorer/$matchId"
    fun fanView(matchId: String) = "fan/$matchId"
    fun playerStats(tournamentId: String) = "stats/$tournamentId"
    fun matchCreated(matchId: String, pin: String) = "match_created/$matchId/$pin"
}

@Composable
fun GramaKalyanNavGraph() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = NavRoutes.HOME) {

        // Home
        composable(NavRoutes.HOME) {
            HomeScreen(
                onNavigateToSetup = { navController.navigate(NavRoutes.SETUP) },
                onNavigateToFanView = { matchId -> navController.navigate(NavRoutes.fanView(matchId)) },
                onNavigateToScorer = { matchId ->
                    if (matchId.isNotEmpty()) navController.navigate(NavRoutes.scorer(matchId))
                },
                onNavigateToStats = { tournamentId ->
                    navController.navigate(NavRoutes.playerStats(tournamentId))
                }
            )
        }

        // Tournament Setup
        composable(NavRoutes.SETUP) {
            TournamentSetupScreen(
                onBack = { navController.popBackStack() },
                onMatchCreated = { matchId ->
                    navController.navigate(NavRoutes.scorer(matchId)) {
                        popUpTo(NavRoutes.SETUP)
                    }
                }
            )
        }

        // Live Scorer (PIN protected)
        composable(
            NavRoutes.SCORER,
            arguments = listOf(navArgument("matchId") { type = NavType.StringType })
        ) { backStack ->
            val matchId = backStack.arguments?.getString("matchId") ?: ""
            LiveScorerScreen(
                matchId = matchId,
                onBack = { navController.popBackStack() }
            )
        }

        // Fan / Public View
        composable(
            NavRoutes.FAN_VIEW,
            arguments = listOf(navArgument("matchId") { type = NavType.StringType })
        ) { backStack ->
            val matchId = backStack.arguments?.getString("matchId") ?: ""
            FanViewScreen(
                matchId = matchId,
                onBack = { navController.popBackStack() }
            )
        }

        // Player Stats
        composable(
            NavRoutes.PLAYER_STATS,
            arguments = listOf(navArgument("tournamentId") { type = NavType.StringType })
        ) { backStack ->
            val tournamentId = backStack.arguments?.getString("tournamentId") ?: ""
            PlayerStatsScreen(
                tournamentId = tournamentId,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
