package com.esgrima.app

import androidx.compose.runtime.*
import com.esgrima.app.data.AppState
import com.esgrima.app.navigation.Screen
import com.esgrima.app.ui.EsgrimaTheme
import com.esgrima.app.ui.screens.*

@Composable
fun App() {
    EsgrimaTheme {
        val usuario = AppState.usuarioActual.value

        if (usuario == null) {
            LoginScreen()
            return@EsgrimaTheme
        }

        val backStack = remember { mutableStateListOf<String>("competiciones") }
        val currentRoute = backStack.last()

        fun navigate(route: String) { backStack.add(route) }
        fun goBack() { if (backStack.size > 1) backStack.removeAt(backStack.size - 1) }

        when {
            currentRoute == "competiciones" -> {
                CompeticionesListScreen(
                    onNuevaCompeticion = { navigate(Screen.CompeticionForm.route) },
                    onSelectCompeticion = { id ->
                        AppState.seleccionarCompeticion(id)
                        navigate(Screen.Home.route)
                    },
                    onLogout = { AppState.logout() }
                )
            }

            currentRoute == Screen.Home.route -> {
                HomeScreen(onNavigate = { navigate(it) },
                    onVolverLista = { goBack() })
            }

            currentRoute == Screen.Tiradores.route -> {
                TiradoresScreen(onNavigate = { navigate(it) }, onBack = { goBack() })
            }

            currentRoute.startsWith("tirador_form") -> {
                val id = currentRoute.substringAfter("id=").toIntOrNull() ?: -1
                TiradorFormScreen(tiradorId = id, onBack = { goBack() })
            }

            currentRoute.startsWith("tirador/") -> {
                val id = currentRoute.substringAfter("tirador/").toIntOrNull() ?: -1
                TiradorDetalleScreen(tiradorId = id, onBack = { goBack() },
                    onEdit = { navigate(Screen.TiradorForm.editar(id)) })
            }

            currentRoute == Screen.Arbitros.route -> {
                ArbitrosScreen(onBack = { goBack() },
                    onAddArbitro = { navigate("arbitro_form?id=-1") })
            }

            currentRoute.startsWith("arbitro_form") -> {
                ArbitroFormScreen(onBack = { goBack() })
            }

            currentRoute == Screen.CompeticionForm.route -> {
                CompeticionFormScreen(onBack = { goBack() })
            }

            currentRoute == Screen.Competicion.route -> {
                CompeticionScreen(onBack = { goBack() },
                    onNavigatePoules = { navigate(Screen.Poules.route) })
            }

            currentRoute == Screen.Poules.route -> {
                PoulesScreen(onBack = { goBack() },
                    onPouleClick = { id -> navigate(Screen.PouleDetalle.withId(id)) })
            }

            currentRoute.startsWith("poule/") -> {
                val id = currentRoute.substringAfter("poule/").toIntOrNull() ?: -1
                PouleDetalleScreen(pouleId = id, onBack = { goBack() })
            }

            currentRoute == Screen.Clasificacion.route -> {
                ClasificacionScreen(onBack = { goBack() },
                    onGenerarTablon = { navigate(Screen.Tablon.route) })
            }

            currentRoute == Screen.Tablon.route -> {
                TablonScreen(onBack = { goBack() })
            }

            else -> {
                HomeScreen(onNavigate = { navigate(it) }, onVolverLista = { goBack() })
            }
        }
    }
}