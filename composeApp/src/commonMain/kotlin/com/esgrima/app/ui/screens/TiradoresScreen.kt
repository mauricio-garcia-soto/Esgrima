package com.esgrima.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.esgrima.app.data.AppState
import com.esgrima.app.model.Tirador
import com.esgrima.app.navigation.Screen
import com.esgrima.app.ui.EsgrimaPrimary
import com.esgrima.app.ui.components.*

@Composable
fun TiradoresScreen(onNavigate: (String) -> Unit, onBack: () -> Unit) {
    var searchQuery by remember { mutableStateOf("") }
    var filterModalidad by remember { mutableStateOf("Todos") }

    val tiradores = AppState.tiradores
    val filtrados = tiradores.filter { t ->
        (searchQuery.isEmpty() || "${t.nombre} ${t.apellidos}".contains(searchQuery, ignoreCase = true)) &&
        (filterModalidad == "Todos" || t.modalidad.equals(filterModalidad, ignoreCase = true))
    }

    Scaffold(
        topBar = {
            EsgrimaTopBar(
                title = "Tiradores (${tiradores.size})",
                onBack = onBack,
                actions = {
                    if (AppState.puedeAdministrar()) {
                        IconButton(onClick = { onNavigate(Screen.TiradorForm.nuevo()) }) {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = "Añadir",
                                tint = Color.White
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            // Búsqueda
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Buscar tirador...") },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            // Filtros modalidad
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Todos", "espada", "florete", "sable").forEach { mod ->
                    FilterChip(
                        selected = filterModalidad == mod,
                        onClick = { filterModalidad = mod },
                        label = { Text(mod.replaceFirstChar { it.uppercase() }) }
                    )
                }
            }

            if (filtrados.isEmpty()) {
                EmptyState("No hay tiradores")
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filtrados, key = { it.id }) { tirador ->
                        TiradorCard(
                            tirador = tirador,
                            onClick = { onNavigate(Screen.TiradorDetalle.withId(tirador.id)) },
                            onDelete = if (AppState.puedeAdministrar()) {
                                { AppState.removeTirador(tirador.id) }
                            } else null
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TiradorCard(tirador: Tirador, onClick: () -> Unit, onDelete: (() -> Unit)? = null) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Eliminar tirador") },
            text = { Text("¿Eliminar a ${tirador.nombre} ${tirador.apellidos}?") },
            confirmButton = {
                TextButton(onClick = { onDelete?.invoke(); showDeleteDialog = false }) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancelar") }
            }
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar con inicial
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .padding(2.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = EsgrimaPrimary.copy(alpha = 0.1f),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = tirador.nombre.first().uppercaseChar().toString(),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = EsgrimaPrimary
                        )
                    }
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "${tirador.nombre} ${tirador.apellidos}",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )
                Text(tirador.club, fontSize = 12.sp, color = Color.Gray)
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ModalidadChip(tirador.modalidad)
                    Text("Nº ${tirador.numeroFederado}", fontSize = 11.sp, color = Color.Gray,
                        modifier = Modifier.align(Alignment.CenterVertically))
                }
            }

            if (onDelete != null) {
                IconButton(onClick = { showDeleteDialog = true }) {
                    Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = Color.Gray)
                }
            }
        }
    }
}
