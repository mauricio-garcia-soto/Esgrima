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
import com.esgrima.app.model.Competicion
import com.esgrima.app.model.FaseCompeticion
import com.esgrima.app.ui.EsgrimaPrimary
import com.esgrima.app.ui.components.EsgrimaButton
import com.esgrima.app.ui.components.EsgrimaTopBar

@Composable
fun CompeticionesListScreen(
    onNuevaCompeticion: () -> Unit,
    onSelectCompeticion: (Int) -> Unit,
    onLogout: () -> Unit
) {
    val competiciones = AppState.competiciones
    val rol = AppState.rolActual.value

    Scaffold(
        topBar = {
            EsgrimaTopBar(
                title = "🤺 Competiciones",
                actions = {
                    Text(
                        rol?.name?.lowercase() ?: "",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 12.sp,
                        modifier = Modifier.padding(end = 4.dp)
                    )
                    TextButton(onClick = onLogout) {
                        Text("Salir", color = Color.White)
                    }
                    if (AppState.puedeAdministrar()) {
                        IconButton(onClick = onNuevaCompeticion) {
                            Icon(Icons.Default.Add, contentDescription = "Nueva", tint = Color.White)
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (competiciones.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("🏆", fontSize = 48.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("No hay competiciones", color = Color.Gray)
                    if (AppState.puedeAdministrar()) {
                        Spacer(Modifier.height(24.dp))
                        EsgrimaButton("Nueva Competición", onClick = onNuevaCompeticion)
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(competiciones, key = { it.id }) { comp ->
                        CompeticionListItem(
                            comp = comp,
                            onClick = { onSelectCompeticion(comp.id) },
                            onDelete = if (AppState.puedeAdministrar()) {
                                { AppState.eliminarCompeticion(comp.id) }
                            } else null
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompeticionListItem(
    comp: Competicion,
    onClick: () -> Unit,
    onDelete: (() -> Unit)?
) {
    var showDelete by remember { mutableStateOf(false) }

    if (showDelete) {
        AlertDialog(
            onDismissRequest = { showDelete = false },
            title = { Text("Eliminar competición") },
            text = { Text("¿Eliminar \"${comp.nombre}\"?") },
            confirmButton = {
                TextButton(onClick = { onDelete?.invoke(); showDelete = false }) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDelete = false }) { Text("Cancelar") }
            }
        )
    }

    val faseColor = when (comp.fase) {
        FaseCompeticion.CONFIGURACION -> Color.Gray
        FaseCompeticion.POULES -> Color(0xFF1976D2)
        FaseCompeticion.TABLON -> Color(0xFFE65100)
        FaseCompeticion.FINALIZADA -> Color(0xFF2E7D32)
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
            Column(modifier = Modifier.weight(1f)) {
                Text(comp.nombre, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                if (comp.entidadOrganizadora.isNotBlank())
                    Text(comp.entidadOrganizadora, fontSize = 12.sp, color = Color.Gray)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (comp.fecha.isNotBlank())
                        Text("📅 ${comp.fecha}", fontSize = 11.sp, color = Color.Gray)
                    if (comp.lugar.isNotBlank())
                        Text("📍 ${comp.lugar}", fontSize = 11.sp, color = Color.Gray)
                }
                Spacer(Modifier.height(4.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = faseColor.copy(alpha = 0.12f)
                ) {
                    Text(comp.fase.name,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        fontSize = 11.sp, color = faseColor, fontWeight = FontWeight.SemiBold)
                }
            }
            Text("${comp.tiradores.size}", fontWeight = FontWeight.Bold,
                color = EsgrimaPrimary, fontSize = 18.sp)
            Text(" tir.", fontSize = 11.sp, color = Color.Gray)
            if (onDelete != null) {
                Spacer(Modifier.width(8.dp))
                IconButton(onClick = { showDelete = true }) {
                    Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = Color.Gray)
                }
            }
        }
    }
}