package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.DetailScreen
import com.example.ui.HomeScreen
import com.example.ui.MovieViewModel
import com.example.ui.PlayerScreen
import com.example.ui.theme.MyApplicationTheme
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MovieApp()
            }
        }
    }
}

@Composable
fun MovieApp() {
    val navController = rememberNavController()
    val viewModel: MovieViewModel = viewModel()

    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen(viewModel = viewModel) { movie ->
                val encodedUrl = URLEncoder.encode(movie.detailUrl, StandardCharsets.UTF_8.toString())
                navController.navigate("detail/$encodedUrl")
            }
        }
        composable(
            route = "detail/{movieUrl}",
            arguments = listOf(navArgument("movieUrl") { type = NavType.StringType })
        ) { backStackEntry ->
            val encodedUrl = backStackEntry.arguments?.getString("movieUrl") ?: ""
            val movieUrl = URLDecoder.decode(encodedUrl, StandardCharsets.UTF_8.toString())
            DetailScreen(movieUrl = movieUrl, viewModel = viewModel) { episodeUrl ->
                val encodedEpUrl = URLEncoder.encode(episodeUrl, StandardCharsets.UTF_8.toString())
                navController.navigate("player/$encodedEpUrl")
            }
        }
        composable(
            route = "player/{episodeUrl}",
            arguments = listOf(navArgument("episodeUrl") { type = NavType.StringType })
        ) { backStackEntry ->
            val encodedUrl = backStackEntry.arguments?.getString("episodeUrl") ?: ""
            val episodeUrl = URLDecoder.decode(encodedUrl, StandardCharsets.UTF_8.toString())
            PlayerScreen(episodeUrl = episodeUrl, viewModel = viewModel) {
                navController.popBackStack()
            }
        }
    }
}
