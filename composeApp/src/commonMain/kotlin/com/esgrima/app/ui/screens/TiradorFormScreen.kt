package com.esgrima.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.esgrima.app.data.AppState
import com.esgrima.app.model.Tirador
import com.esgrima.app.ui.components.*

@Composable
fun TiradorFormScreen(tiradorId: Int, onBack: () -> Unit) {
    val existente = if (tiradorId > 0) AppState.tiradores.find { it.id == tiradorId } else null

    var nombre by remember { mutableStateOf(existente?.nombre ?: "") }
    var apellidos by remember { mutableStateOf(existente?.apellidos ?: "") }
    var edad by remember { mutableStateOf(existente?.edad?.toString() ?: "") }
    var numeroFed by remember { mutableStateOf(existente?.numeroFederado?.toString() ?: "") }
    var club by remember { mutableStateOf(existente?.club ?: "") }
    var pais by remember { mutableStateOf(existente?.pais ?: "España") }
    var modalidad by remember { mutableStateOf(existente?.modalidad ?: "espada") }
    var genero by remember { mutableStateOf(existente?.genero ?: "masculino") }

    var errorMsg by remember { mutableStateOf("") }

    val esValido = nombre.isNotBlank() && apellidos.isNotBlank() && numeroFed.isNotBlank()

    Scaffold(
        topBar = {
            EsgrimaTopBar(
                title = if (existente == null) "Nuevo Tirador" else "Editar Tirador",
                onBack = onBack
            )
        }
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
                value = edad,
                onValueChange = { edad = it },
                label = { Text("Edad") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )

            // Género
            Text("Género", style = MaterialTheme.typography.bodyMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("masculino", "femenino", "otro").forEach { g ->
                    FilterChip(
                        selected = genero == g,
                        onClick = { genero = g },
                        label = { Text(g.replaceFirstChar { it.uppercase() }) }
                    )
                }
            }

            SectionHeader("Datos de federación")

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
            OutlinedTextField(
                value = pais,
                onValueChange = { pais = it },
                label = { Text("País") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Modalidad
            Text("Modalidad", style = MaterialTheme.typography.bodyMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("espada", "florete", "sable").forEach { mod ->
                    FilterChip(
                        selected = modalidad == mod,
                        onClick = { modalidad = mod },
                        label = { Text(mod.replaceFirstChar { it.uppercase() }) }
                    )
                }
            }

            if (errorMsg.isNotEmpty()) {
                Text(errorMsg, color = MaterialTheme.colorScheme.error)
            }

            Spacer(Modifier.height(8.dp))

            EsgrimaButton(
                text = if (existente == null) "Añadir Tirador" else "Guardar Cambios",
                onClick = {
                    if (!esValido) {
                        errorMsg = "Nombre, apellidos y número federado son obligatorios"
                        return@EsgrimaButton
                    }
                    val tirador = Tirador(
                        id = existente?.id ?: 0,
                        nombre = nombre.trim(),
                        apellidos = apellidos.trim(),
                        genero = genero,
                        edad = edad.toIntOrNull() ?: 0,
                        numeroFederado = numeroFed.toInt(),
                        club = club.trim(),
                        pais = pais.trim(),
                        modalidad = modalidad
                    )
                    if (existente == null) AppState.addTirador(tirador)
                    else AppState.updateTirador(tirador)
                    onBack()
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = esValido
            )
        }
    }
}
