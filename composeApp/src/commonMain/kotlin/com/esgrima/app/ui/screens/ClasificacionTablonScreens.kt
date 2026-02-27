package com.esgrima.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.esgrima.app.data.AppState
import com.esgrima.app.model.FaseCompeticion
import com.esgrima.app.ui.EsgrimaPrimary
import com.esgrima.app.ui.EsgrimaSecondary
import com.esgrima.app.ui.components.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import com.esgrima.app.model.AsaltoTablelon

@Composable
fun ClasificacionScreen(onBack: () -> Unit, onGenerarTablon: () -> Unit) {
    val comp = AppState.competicionActual.value
    val clasificacion = AppState.calcularClasificacionPoules()

    Scaffold(
        topBar = { EsgrimaTopBar("Clasificación", onBack = onBack) }
    ) { padding ->
        if (comp == null || clasificacion.isEmpty()) {
            EmptyState("No hay resultados todavía")
            return@Scaffold
        }

        Column(modifier = Modifier.padding(padding)) {
            // Cabecera tabla
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(EsgrimaPrimary)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("#", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.width(28.dp))
                Text("Tirador", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("V", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.width(24.dp))
                Text("D", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.width(24.dp))
                Text("TD", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.width(30.dp))
                Text("TR", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.width(30.dp))
                Text("Ind", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.width(30.dp))
            }

            LazyColumn(modifier = Modifier.weight(1f)) {
                itemsIndexed(clasificacion) { index, resultado ->
                    val tirador = comp.tiradores.find { it.id == resultado.tiradorId }
                    val bgColor = when (index) {
                        0 -> Color(0xFFFFF9C4) // Oro
                        1 -> Color(0xFFF5F5F5) // Plata
                        2 -> Color(0xFFFBE9E7) // Bronce
                        else -> Color.White
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(bgColor)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${index + 1}",
                            fontWeight = if (index < 3) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.width(28.dp),
                            color = if (index == 0) Color(0xFFB8860B) else Color.DarkGray
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                tirador?.let { "${it.nombre} ${it.apellidos}" } ?: "?",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(tirador?.club ?: "", fontSize = 10.sp, color = Color.Gray)
                        }
                        Text("${resultado.victorias}", modifier = Modifier.width(24.dp), fontSize = 13.sp)
                        Text("${resultado.derrotas}", modifier = Modifier.width(24.dp), fontSize = 13.sp)
                        Text("${resultado.tocadosDados}", modifier = Modifier.width(30.dp), fontSize = 13.sp)
                        Text("${resultado.tocadosRecibidos}", modifier = Modifier.width(30.dp), fontSize = 13.sp)
                        val ind = resultado.indice
                        Text(
                            if (ind > 0) "+$ind" else "$ind",
                            modifier = Modifier.width(30.dp),
                            fontSize = 13.sp,
                            color = if (ind > 0) Color(0xFF2E7D32) else if (ind < 0) Color.Red else Color.Gray
                        )
                    }
                    Divider(color = Color.LightGray, thickness = 0.5.dp)
                }
            }

            // Botón generar tablón
            if (comp.fase == FaseCompeticion.POULES) {
                EsgrimaButton(
                    text = "Generar Tablón de Eliminatorias",
                    onClick = {
                        AppState.generarTablon()
                        onGenerarTablon()
                    },
                    modifier = Modifier.fillMaxWidth().padding(16.dp)
                )
            }
        }
    }
}
@Composable
fun TablonScreen(onBack: () -> Unit) {
    val comp = AppState.competicionActual.value

    Scaffold(
        topBar = { EsgrimaTopBar("Tablón - Eliminatorias", onBack = onBack) }
    ) { padding ->
        if (comp == null || comp.tablonAsaltos.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(padding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("🏆", fontSize = 48.sp)
                Spacer(Modifier.height(8.dp))
                Text("El tablón se generará tras las poules", color = Color.Gray)
            }
            return@Scaffold
        }

        // Estado para diálogo de resultado
        var asaltoSeleccionado by remember { mutableStateOf<AsaltoTablelon?>(null) }

        if (asaltoSeleccionado != null) {
            val a = asaltoSeleccionado!!
            val t1Nombre = comp.tiradores.find { it.id == a.tirador1Id }
                ?.let { "${it.nombre} ${it.apellidos}" } ?: "BYE"
            val t2Nombre = comp.tiradores.find { it.id == a.tirador2Id }
                ?.let { "${it.nombre} ${it.apellidos}" } ?: "BYE"
            ResultadoTablonDialog(
                t1Nombre = t1Nombre,
                t2Nombre = t2Nombre,
                onConfirm = { t1, t2 ->
                    AppState.actualizarResultadoTablon(a.id, t1, t2)
                    asaltoSeleccionado = null
                },
                onDismiss = { asaltoSeleccionado = null }
            )
        }

        // Agrupar por ronda
        val rondasDisponibles = comp.tablonAsaltos.map { it.ronda }.distinct().sorted()
        val tamInicial = comp.tablonAsaltos.filter { it.ronda == 1 }.size * 2

        LazyColumn(
            modifier = Modifier.padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (comp.fase == FaseCompeticion.FINALIZADA) {
                item {
                    val campeon = comp.tablonAsaltos
                        .maxByOrNull { it.ronda }?.ganadorId
                        ?.let { id -> comp.tiradores.find { it.id == id } }
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF9C4)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp).fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("🏆", fontSize = 48.sp)
                            Text("CAMPEÓN", fontWeight = FontWeight.Bold,
                                color = Color(0xFFB8860B), fontSize = 18.sp)
                            Text(
                                campeon?.let { "${it.nombre} ${it.apellidos}" } ?: "?",
                                fontWeight = FontWeight.Bold, fontSize = 22.sp
                            )
                            campeon?.let { Text(it.club, color = Color.Gray, fontSize = 13.sp) }
                        }
                    }
                }
            }

            rondasDisponibles.forEach { ronda ->
                val asaltosRonda = comp.tablonAsaltos.filter { it.ronda == ronda }
                val todosFinalizados = asaltosRonda.all { it.finalizado }
                val esRondaActual = ronda == rondasDisponibles.last()

                item {
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            AppState.nombreRonda(ronda, tamInicial),
                            style = MaterialTheme.typography.titleMedium,
                            color = EsgrimaPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        if (todosFinalizados && !esRondaActual) {
                            Spacer(Modifier.width(8.dp))
                            Text("✓", color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                        }
                    }
                }

                itemsIndexed(asaltosRonda) { index, asalto ->
                    val t1 = comp.tiradores.find { it.id == asalto.tirador1Id }
                    val t2 = comp.tiradores.find { it.id == asalto.tirador2Id }
                    val ganador = comp.tiradores.find { it.id == asalto.ganadorId }
                    val clickable = esRondaActual && !asalto.finalizado

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(if (clickable) Modifier.clickable { asaltoSeleccionado = asalto } else Modifier),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = when {
                                asalto.finalizado -> Color(0xFFF1F8E9)
                                clickable -> MaterialTheme.colorScheme.surface
                                else -> Color(0xFFF5F5F5)
                            }
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Asalto ${index + 1}", fontSize = 11.sp, color = Color.Gray,
                                    modifier = Modifier.weight(1f))
                                if (clickable)
                                    Text("Tocar para resultado", fontSize = 10.sp, color = EsgrimaPrimary)
                            }
                            Spacer(Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        t1?.let { "${it.nombre} ${it.apellidos}" } ?: "BYE",
                                        fontWeight = if (ganador?.id == t1?.id) FontWeight.Bold else FontWeight.Normal,
                                        color = if (ganador?.id == t1?.id) EsgrimaPrimary else Color.Black,
                                        fontSize = 14.sp
                                    )
                                    t1?.let { Text(it.club, fontSize = 10.sp, color = Color.Gray) }
                                }
                                if (asalto.finalizado) {
                                    Text(
                                        "${asalto.tocadosTirador1} - ${asalto.tocadosTirador2}",
                                        fontWeight = FontWeight.Bold, fontSize = 18.sp,
                                        color = EsgrimaPrimary,
                                        modifier = Modifier.padding(horizontal = 8.dp)
                                    )
                                } else {
                                    Text("vs", color = Color.Gray,
                                        modifier = Modifier.padding(horizontal = 16.dp))
                                }
                                Column(modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.End) {
                                    Text(
                                        t2?.let { "${it.nombre} ${it.apellidos}" } ?: "BYE",
                                        fontWeight = if (ganador?.id == t2?.id) FontWeight.Bold else FontWeight.Normal,
                                        color = if (ganador?.id == t2?.id) EsgrimaPrimary else Color.Black,
                                        fontSize = 14.sp
                                    )
                                    t2?.let { Text(it.club, fontSize = 10.sp, color = Color.Gray) }
                                }
                            }
                            if (ganador != null) {
                                Spacer(Modifier.height(4.dp))
                                Text("🏆 ${ganador.nombre} ${ganador.apellidos}",
                                    fontSize = 12.sp, color = Color(0xFF2E7D32),
                                    fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultadoTablonDialog(
    t1Nombre: String,
    t2Nombre: String,
    onConfirm: (Int, Int) -> Unit,
    onDismiss: () -> Unit
) {
    var t1 by remember { mutableStateOf("") }
    var t2 by remember { mutableStateOf("") }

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
                        Text(t1Nombre, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        OutlinedTextField(
                            value = t1, onValueChange = { t1 = it },
                            label = { Text("Tocados") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true, modifier = Modifier.width(90.dp)
                        )
                    }
                    Text("vs", color = Color.Gray)
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                        Text(t2Nombre, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        OutlinedTextField(
                            value = t2, onValueChange = { t2 = it },
                            label = { Text("Tocados") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true, modifier = Modifier.width(90.dp)
                        )
                    }
                }
                Text("Máximo 15 tocados en eliminatorias", fontSize = 11.sp, color = Color.Gray)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val v1 = t1.toIntOrNull() ?: 0
                val v2 = t2.toIntOrNull() ?: 0
                if (v1 != v2) onConfirm(v1, v2)
            }) { Text("Guardar", color = EsgrimaPrimary) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}