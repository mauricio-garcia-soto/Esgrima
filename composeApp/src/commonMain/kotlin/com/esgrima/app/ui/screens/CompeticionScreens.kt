package com.esgrima.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.esgrima.app.data.AppState
import com.esgrima.app.model.Competicion
import com.esgrima.app.model.FaseCompeticion
import com.esgrima.app.ui.EsgrimaPrimary
import com.esgrima.app.ui.EsgrimaSecondary
import com.esgrima.app.ui.components.*

@Composable
fun CompeticionFormScreen(onBack: () -> Unit) {
    var nombre by remember { mutableStateOf("") }
    var entidad by remember { mutableStateOf("") }
    var fecha by remember { mutableStateOf("") }
    var lugar by remember { mutableStateOf("") }
    var modalidad by remember { mutableStateOf("espada") }

    val esValido = nombre.isNotBlank()

    Scaffold(
        topBar = { EsgrimaTopBar(title = "Nueva Competición", onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionHeader("Datos de la competición")

            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre de la competición *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = entidad,
                onValueChange = { entidad = it },
                label = { Text("Entidad organizadora") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = fecha,
                onValueChange = { fecha = it },
                label = { Text("Fecha (ej: 15/03/2026)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = lugar,
                onValueChange = { lugar = it },
                label = { Text("Lugar") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Text("Modalidad de arma", style = MaterialTheme.typography.bodyMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("espada", "florete", "sable").forEach { mod ->
                    FilterChip(
                        selected = modalidad == mod,
                        onClick = { modalidad = mod },
                        label = { Text(mod.replaceFirstChar { it.uppercase() }) }
                    )
                }
            }

            EsgrimaButton(
                text = "Crear Competición",
                onClick = {
                    val comp = Competicion(
                        nombre = nombre.trim(),
                        entidadOrganizadora = entidad.trim(),
                        fecha = fecha.trim(),
                        lugar = lugar.trim(),
                        modalidad = modalidad
                    )
                    val creada = AppState.crearCompeticion(comp)
                    AppState.seleccionarCompeticion(creada.id)
                    onBack()
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = esValido
            )
        }
    }
}

@Composable
fun CompeticionScreen(onBack: () -> Unit, onNavigatePoules: () -> Unit) {
    val comp = AppState.competicionActual.value

    Scaffold(
        topBar = { EsgrimaTopBar(title = "Competición", onBack = onBack) }
    ) { padding ->
        if (comp == null) {
            EmptyState("No hay competición activa")
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Info
            Card(
                colors = CardDefaults.cardColors(containerColor = EsgrimaPrimary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(comp.nombre, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Text(comp.entidadOrganizadora, color = Color.White.copy(0.8f), fontSize = 13.sp)
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        InfoChip("📅", comp.fecha)
                        InfoChip("📍", comp.lugar)
                        InfoChip("⚔️", comp.modalidad)
                    }
                }
            }

            // Stats
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatCard("Tiradores", comp.tiradores.size.toString(), modifier = Modifier.weight(1f))
                StatCard("Árbitros", comp.arbitros.size.toString(), modifier = Modifier.weight(1f))
                StatCard("Poules", comp.poules.size.toString(), modifier = Modifier.weight(1f))
            }

            SectionHeader("Fase actual: ${comp.fase.name}")

            when (comp.fase) {
                FaseCompeticion.CONFIGURACION -> {
                    if (AppState.puedeAdministrar()) {
                        Text("La competición está en configuración.")
                        var numPoules by remember { mutableStateOf(2) }
                        val maxPoules = maxOf(1, comp.tiradores.size / 4)
                        Text("Número de poules: $numPoules (${comp.tiradores.size} tiradores)")
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(onClick = { if (numPoules > 1) numPoules-- }) { Text("-") }
                            Text(numPoules.toString(), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            TextButton(onClick = { if (numPoules < maxPoules) numPoules++ }) { Text("+") }
                        }
                        val tirPorPoule = if (numPoules > 0) comp.tiradores.size / numPoules else 0
                        Text("≈ $tirPorPoule tiradores por poule", color = Color.Gray, fontSize = 13.sp)
                        EsgrimaButton(
                            text = "Generar Poules",
                            onClick = { AppState.generarPoules(numPoules); onNavigatePoules() },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = comp.tiradores.size >= 2
                        )
                    } else {
                        Text("En espera de que el administrador configure las poules.",
                            color = Color.Gray)
                    }
                }
                FaseCompeticion.POULES -> {
                    EsgrimaButton(
                        text = "Ver Poules",
                        onClick = onNavigatePoules,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                else -> {
                    Text("Fase: ${comp.fase.name}")
                }
            }
        }
    }
}

@Composable
private fun InfoChip(emoji: String, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(emoji, fontSize = 14.sp)
        Spacer(Modifier.width(4.dp))
        Text(text, color = Color.White.copy(0.9f), fontSize = 13.sp)
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, shape = RoundedCornerShape(8.dp)) {
        Column(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = EsgrimaPrimary)
            Text(label, fontSize = 11.sp, color = Color.Gray)
        }
    }
}
