package com.example.animedex

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.animedex.data.AnimeDatabase
import com.example.animedex.data.SettingsRepository
import com.example.animedex.ui.CatalogScreen
import com.example.animedex.ui.CatalogViewModel
import com.example.animedex.ui.DetailScreen
import com.example.animedex.ui.SettingsScreen
import com.example.animedex.ui.theme.AnimeDexTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val app = LocalContext.current.applicationContext
            val vm: CatalogViewModel = viewModel(
                factory = viewModelFactory {
                    initializer {
                        CatalogViewModel(
                            dao = AnimeDatabase.get(app).animeDao(),
                            repo = SettingsRepository(app)
                        )
                    }
                }
            )

            val settings by vm.settings.collectAsStateWithLifecycle()
            val query by vm.query.collectAsStateWithLifecycle()
            val animes by vm.animes.collectAsStateWithLifecycle()
            val favorites by vm.favoriteAnimes.collectAsStateWithLifecycle()

            var selectedTab by rememberSaveable { mutableIntStateOf(0) }
            val navController = rememberNavController()

            AnimeDexTheme(darkTheme = settings.darkTheme) {
                NavHost(
                    navController = navController,
                    startDestination = "home"
                ) {
                    composable("home") {
                        Scaffold(
                            modifier = Modifier.fillMaxSize(),
                            bottomBar = {
                                NavigationBar {
                                    NavigationBarItem(
                                        selected = selectedTab == 0,
                                        onClick = { selectedTab = 0 },
                                        icon = { Icon(Icons.Default.Home, contentDescription = "Catálogo") },
                                        label = { Text("Catálogo") }
                                    )
                                    NavigationBarItem(
                                        selected = selectedTab == 1,
                                        onClick = { selectedTab = 1 },
                                        icon = { Icon(Icons.Default.Favorite, contentDescription = "Favoritos") },
                                        label = { Text("Favoritos") }
                                    )
                                    NavigationBarItem(
                                        selected = selectedTab == 2,
                                        onClick = { selectedTab = 2 },
                                        icon = { Icon(Icons.Default.Settings, contentDescription = "Ajustes") },
                                        label = { Text("Ajustes") }
                                    )
                                }
                            }
                        ) { innerPadding ->
                            when (selectedTab) {
                                0 -> CatalogScreen(
                                    animes = animes,
                                    favorites = settings.favorites,
                                    onToggleFavorite = vm::toggleFavorite,
                                    onAnimeClick = { id -> navController.navigate("detail/$id") },
                                    query = query,
                                    onQueryChange = { vm.query.value = it },
                                    modifier = Modifier.padding(innerPadding)
                                )
                                1 -> CatalogScreen(
                                    animes = favorites,
                                    favorites = settings.favorites,
                                    onToggleFavorite = vm::toggleFavorite,
                                    onAnimeClick = { id -> navController.navigate("detail/$id") },
                                    modifier = Modifier.padding(innerPadding)
                                )
                                2 -> SettingsScreen(
                                    settings = settings,
                                    onSortChange = vm::setSort,
                                    onMinScoreChange = vm::setMinScore,
                                    onDarkThemeChange = vm::setDarkTheme,
                                    modifier = Modifier.padding(innerPadding)
                                )
                            }
                        }
                    }

                    composable(
                        route = "detail/{id}",
                        arguments = listOf(navArgument("id") { type = NavType.IntType })
                    ) { backStackEntry ->
                        val id = backStackEntry.arguments?.getInt("id") ?: return@composable
                        DetailScreen(
                            animeId = id,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}