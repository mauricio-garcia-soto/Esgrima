package com.esgrima.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import com.esgrima.app.model.Asalto
import com.esgrima.app.model.Poule
import com.esgrima.app.ui.EsgrimaPrimary
import com.esgrima.app.ui.EsgrimaSecondary
import com.esgrima.app.ui.components.*

@Composable
fun PoulesScreen(onBack: () -> Unit, onPouleClick: (Int) -> Unit) {
    val comp = AppState.competicionActual.value

    Scaffold(
        topBar = { EsgrimaTopBar(title = "Poules", onBack = onBack) }
    ) { padding ->
        if (comp == null || comp.poules.isEmpty()) {
            EmptyState("No hay poules generadas")
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier.padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(comp.poules) { poule ->
                val tiradores = poule.tiradorIds.mapNotNull { id ->
                    comp.tiradores.find { it.id == id }
                }
                val asaltosFinalizados = poule.asaltos.count { it.finalizado }
                val totalAsaltos = poule.asaltos.size

                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onPouleClick(poule.id) },
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Número poule
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = EsgrimaPrimary,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    "${poule.id}",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp
                                )
                            }
                        }

                        Spacer(Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(poule.nombre, fontWeight = FontWeight.Bold)
                            Text("${tiradores.size} tiradores", fontSize = 12.sp, color = Color.Gray)
                            Spacer(Modifier.height(4.dp))
                            // Progreso asaltos
                            LinearProgressIndicator(
                                progress = { if (totalAsaltos > 0) asaltosFinalizados.toFloat() / totalAsaltos else 0f },
                                modifier = Modifier.fillMaxWidth(),
                                color = EsgrimaSecondary
                            )
                            Text("$asaltosFinalizados / $totalAsaltos asaltos", fontSize = 11.sp, color = Color.Gray)
                        }

                        Text("→", fontSize = 18.sp, color = EsgrimaPrimary)
                    }
                }
            }
        }
    }
}

@Composable
fun PouleDetalleScreen(pouleId: Int, onBack: () -> Unit) {
    val comp = AppState.competicionActual.value
    val poule = comp?.poules?.find { it.id == pouleId }

    // 1. Obtenemos el permiso desde el AppState
    val puedeEditar = AppState.puedeEscribirResultados()

    if (poule == null) {
        return
    }

    var asaltoSeleccionado by remember { mutableStateOf<Asalto?>(null) }
    val asaltoParaEditar = asaltoSeleccionado

    // 2. El diálogo solo se renderiza si hay un asalto y el usuario TIENE permiso
    if (asaltoParaEditar != null && puedeEditar) {
        ResultadoDialog(
            asalto = asaltoParaEditar,
            tirador1Nombre = comp.tiradores.find { it.id == asaltoParaEditar.tirador1Id }
                ?.let { "${it.nombre} ${it.apellidos}" } ?: "T1",
            tirador2Nombre = comp.tiradores.find { it.id == asaltoParaEditar.tirador2Id }
                ?.let { "${it.nombre} ${it.apellidos}" } ?: "T2",
            onConfirm = { t1, t2 ->
                AppState.actualizarResultadoAsalto(pouleId, asaltoParaEditar.id, t1, t2)
                asaltoSeleccionado = null
            },
            onDismiss = { asaltoSeleccionado = null } // Asegúrate que esté bien escrito: onDismiss
        )
    }

    Scaffold(
        topBar = { EsgrimaTopBar(poule.nombre, onBack = onBack) }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding)) {
            // ... (sección de tiradores)

            items(poule.asaltos) { asalto ->
                val t1 = comp.tiradores.find { it.id == asalto.tirador1Id }
                val t2 = comp.tiradores.find { it.id == asalto.tirador2Id }

                AsaltoCard(
                    t1Nombre = t1?.let { "${it.nombre} ${it.apellidos}" } ?: "?",
                    t2Nombre = t2?.let { "${it.nombre} ${it.apellidos}" } ?: "?",
                    asalto = asalto,
                    // 3. Solo permitimos el click si puede editar
                    onClick = {
                        if (puedeEditar) {
                            asaltoSeleccionado = asalto
                        }
                    }
                )
            }
        }
    }
    }

@Composable
private fun AsaltoCard(
    t1Nombre: String,
    t2Nombre: String,
    asalto: Asalto,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (asalto.finalizado) Color(0xFFF1F8E9) else MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(t1Nombre, fontSize = 13.sp, fontWeight = if (asalto.tocadosTirador1 > asalto.tocadosTirador2 && asalto.finalizado) FontWeight.Bold else FontWeight.Normal)
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 8.dp)
            ) {
                if (asalto.finalizado) {
                    Text(
                        "${asalto.tocadosTirador1} - ${asalto.tocadosTirador2}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = EsgrimaPrimary
                    )
                } else {
                    Text("vs", color = Color.Gray, fontSize = 12.sp)
                    Text("Tocar para introducir", fontSize = 9.sp, color = Color.Gray)
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.End
            ) {
                Text(t2Nombre, fontSize = 13.sp, fontWeight = if (asalto.tocadosTirador2 > asalto.tocadosTirador1 && asalto.finalizado) FontWeight.Bold else FontWeight.Normal)
            }
        }
    }
}

@Composable
private fun ResultadoDialog(
    asalto: Asalto,
    tirador1Nombre: String,
    tirador2Nombre: String,
    onConfirm: (Int, Int) -> Unit,
    onDismiss: () -> Unit
) {
    var t1 by remember { mutableStateOf(asalto.tocadosTirador1.toString()) }
    var t2 by remember { mutableStateOf(asalto.tocadosTirador2.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Resultado del asalto") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(tirador1Nombre, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        OutlinedTextField(
                            value = t1,
                            onValueChange = { t1 = it },
                            label = { Text("Tocados") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.width(90.dp)
                        )
                    }
                    Text("vs", color = Color.Gray)
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                        Text(tirador2Nombre, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        OutlinedTextField(
                            value = t2,
                            onValueChange = { t2 = it },
                            label = { Text("Tocados") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.width(90.dp)
                        )
                    }
                }
                Text("Máximo 5 tocados en poules", fontSize = 11.sp, color = Color.Gray)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onConfirm(t1.toIntOrNull() ?: 0, t2.toIntOrNull() ?: 0)
            }) {
                Text("Guardar", color = EsgrimaPrimary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
