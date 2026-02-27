package com.esgrima.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.esgrima.app.data.AppState
import com.esgrima.app.navigation.Screen
import com.esgrima.app.ui.EsgrimaPrimary
import com.esgrima.app.ui.EsgrimaSecondary
import com.esgrima.app.ui.components.EsgrimaTopBar

@Composable
fun HomeScreen(onNavigate: (String) -> Unit, onVolverLista: () -> Unit) {
    val competicion = AppState.competicionActual.value

    Scaffold(
        topBar = {
            EsgrimaTopBar(
                title = competicion?.nombre ?: "🤺 Esgrima App",
                onBack = onVolverLista
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Banner competición
            if (competicion != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = EsgrimaPrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Competición activa", color = EsgrimaSecondary, fontSize = 12.sp)
                        Text(competicion.nombre, color = Color.White,
                            fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("${competicion.fecha} · ${competicion.lugar}",
                            color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                        Text("Fase: ${competicion.fase.name}",
                            color = EsgrimaSecondary, fontSize = 12.sp)
                    }
                }
            }

            // Gestión (solo admin)
            if (AppState.puedeAdministrar()) {
                Text("Gestión", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Gray)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MenuCard(
                        emoji = "🗡️", title = "Tiradores",
                        subtitle = "${AppState.tiradores.size} registrados",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(Screen.Tiradores.route) }
                    )
                    MenuCard(
                        emoji = "👨‍⚖️", title = "Árbitros",
                        subtitle = "${AppState.arbitros.size} registrados",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(Screen.Arbitros.route) }
                    )
                }
            }

            if (competicion != null) {
                Text("Competición", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Gray)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MenuCard(
                        emoji = "⚔️", title = "Poules",
                        subtitle = "${competicion.poules.size} grupos",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(Screen.Poules.route) }
                    )
                    MenuCard(
                        emoji = "🏆", title = "Clasificación",
                        subtitle = "Ver resultados",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(Screen.Clasificacion.route) }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MenuCard(
                        emoji = "🎯", title = "Tablón",
                        subtitle = "Eliminatorias",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(Screen.Tablon.route) }
                    )
                    if (AppState.puedeAdministrar()) {
                        MenuCard(
                            emoji = "⚙️", title = "Competición",
                            subtitle = "Configurar",
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate(Screen.Competicion.route) }
                        )
                    } else {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuCard(
    emoji: String, title: String, subtitle: String,
    modifier: Modifier = Modifier, onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(emoji, fontSize = 32.sp)
            Spacer(Modifier.height(4.dp))
            Text(title, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text(subtitle, fontSize = 11.sp, color = Color.Gray, textAlign = TextAlign.Center)
        }
    }
}