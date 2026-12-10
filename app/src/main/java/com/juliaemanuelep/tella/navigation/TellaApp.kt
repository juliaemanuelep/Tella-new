package com.juliaemanuelep.tella.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch

private object Routes {
    const val SERIES = "series"
    const val MOVIES = "movies"
    const val DISCOVER = "discover"
    const val PROFILE = "profile"
    const val SETTINGS = "settings"
    const val DETAILS = "details/{titleId}"
}

private data class Destination(
    val route: String,
    val label: String,
    val symbol: String
)

private val bottomDestinations = listOf(
    Destination(Routes.SERIES, "Minha lista", "▤"),
    Destination(Routes.MOVIES, "Filmes", "▣"),
    Destination(Routes.DISCOVER, "Descobrir", "⌕"),
    Destination(Routes.PROFILE, "Perfil", "●")
)

@Composable
fun TellaApp() {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: Routes.SERIES
    val showBottomBar = bottomDestinations.any { it.route == currentRoute }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Text(
                    "TELLA",
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold
                )
                HorizontalDivider()
                listOf(
                    Destination(Routes.PROFILE, "Perfil", "●"),
                    Destination(Routes.SERIES, "Minha lista", "▤"),
                    Destination(Routes.MOVIES, "Filmes", "▣"),
                    Destination(Routes.DISCOVER, "Descobrir", "⌕"),
                    Destination(Routes.SETTINGS, "Configurações", "⚙")
                ).forEach { destination ->
                    NavigationDrawerItem(
                        label = { Text(destination.label) },
                        selected = currentRoute == destination.route,
                        onClick = {
                            scope.launch { drawerState.close() }
                            navController.navigate(destination.route) {
                                launchSingleTop = true
                            }
                        },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                }
            }
        }
    ) {
        Scaffold(
            bottomBar = {
                if (showBottomBar) {
                    NavigationBar {
                        bottomDestinations.forEach { destination ->
                            NavigationBarItem(
                                selected = backStack?.destination?.hierarchy?.any {
                                    it.route == destination.route
                                } == true,
                                onClick = {
                                    navController.navigate(destination.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = { Text(destination.symbol) },
                                label = { Text(destination.label) }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Routes.SERIES,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(Routes.SERIES) {
                    TellaPage("Minha lista", onMenu = { scope.launch { drawerState.open() } })
                }
                composable(Routes.MOVIES) {
                    TellaPage("Filmes", onMenu = { scope.launch { drawerState.open() } })
                }
                composable(Routes.DISCOVER) {
                    TellaPage("Descobrir", onMenu = { scope.launch { drawerState.open() } })
                }
                composable(Routes.PROFILE) {
                    TellaPage("Perfil", onMenu = { scope.launch { drawerState.open() } })
                }
                composable(Routes.SETTINGS) {
                    TellaPage("Configurações", onMenu = { scope.launch { drawerState.open() } })
                }
                composable(Routes.DETAILS) { entry ->
                    TellaPage("Detalhes", onMenu = { navController.popBackStack() })
                }
            }
        }
    }
}

@Composable
private fun TellaPage(title: String, onMenu: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Top
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onMenu) { Text("☰") }
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
        Box(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "Estrutura de navegação criada. A interface desta tela será construída na Etapa 3.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
