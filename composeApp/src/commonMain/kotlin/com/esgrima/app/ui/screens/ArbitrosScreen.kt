package com.esgrima.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.esgrima.app.data.AppState
import com.esgrima.app.model.Arbitro
import com.esgrima.app.ui.EsgrimaPrimary
import com.esgrima.app.ui.components.*

@Composable
fun ArbitrosScreen(onBack: () -> Unit, onAddArbitro: () -> Unit) {
    val arbitros = AppState.arbitros

    Scaffold(
        topBar = {
            EsgrimaTopBar(
                title = "Árbitros (${arbitros.size})",
                onBack = onBack,
                actions = {
                        if (AppState.puedeAdministrar()) {
                            IconButton(onClick = onAddArbitro) {
                                Icon(Icons.Default.Add, contentDescription = "Añadir", tint = Color.White)
                            }
                        }
                }
            )
        }
    ) { padding ->
        if (arbitros.isEmpty()) {
            EmptyState("No hay árbitros registrados")
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(arbitros, key = { it.id }) { arbitro ->
                    ArbitroCard(
                        arbitro = arbitro,
                        onDelete = { AppState.removeArbitro(arbitro.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun ArbitroCard(arbitro: Arbitro, onDelete: () -> Unit) {
    var showDelete by remember { mutableStateOf(false) }

    if (showDelete) {
        AlertDialog(
            onDismissRequest = { showDelete = false },
            title = { Text("Eliminar árbitro") },
            text = { Text("¿Eliminar a ${arbitro.nombre} ${arbitro.apellidos}?") },
            confirmButton = {
                TextButton(onClick = { onDelete(); showDelete = false }) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { showDelete = false }) { Text("Cancelar") } }
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = EsgrimaPrimary.copy(alpha = 0.1f),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "👨‍⚖️",
                        fontSize = 20.sp
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text("${arbitro.nombre} ${arbitro.apellidos}", fontWeight = FontWeight.SemiBold)
                Text(arbitro.club, fontSize = 12.sp, color = Color.Gray)
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    arbitro.modalidades.forEach { mod ->
                        ModalidadChip(mod)
                    }
                }
            }

            IconButton(onClick = { showDelete = true }) {
                Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = Color.Gray)
            }
        }
    }
}

@Composable
fun ArbitroFormScreen(onBack: () -> Unit) {
    var nombre by remember { mutableStateOf("") }
    var apellidos by remember { mutableStateOf("") }
    var numeroFed by remember { mutableStateOf("") }
    var club by remember { mutableStateOf("") }
    val modalidades = remember { mutableStateListOf<String>() }

    val esValido = nombre.isNotBlank() && apellidos.isNotBlank() && numeroFed.isNotBlank()

    Scaffold(
        topBar = { EsgrimaTopBar(title = "Nuevo Árbitro", onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionHeader("Datos personales")

            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = apellidos,
                onValueChange = { apellidos = it },
                label = { Text("Apellidos *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = numeroFed,
                onValueChange = { numeroFed = it },
                label = { Text("Número federado *") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )
            OutlinedTextField(
                value = club,
                onValueChange = { club = it },
                label = { Text("Club") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            SectionHeader("Modalidades que puede arbitrar")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("espada", "florete", "sable").forEach { mod ->
                    FilterChip(
                        selected = modalidades.contains(mod),
                        onClick = {
                            if (modalidades.contains(mod)) modalidades.remove(mod)
                            else modalidades.add(mod)
                        },
                        label = { Text(mod.replaceFirstChar { it.uppercase() }) }
                    )
                }
            }

            EsgrimaButton(
                text = "Añadir Árbitro",
                onClick = {
                    AppState.addArbitro(
                        Arbitro(
                            id = 0,
                            nombre = nombre.trim(),
                            apellidos = apellidos.trim(),
                            numeroFederado = numeroFed.toInt(),
                            club = club.trim(),
                            modalidades = modalidades.toList()
                        )
                    )
                    onBack()
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = esValido
            )
        }
    }
}
