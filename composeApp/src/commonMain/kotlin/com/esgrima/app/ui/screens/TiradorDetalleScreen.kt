package com.esgrima.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.esgrima.app.data.AppState
import com.esgrima.app.ui.EsgrimaPrimary
import com.esgrima.app.ui.components.*

@Composable
fun TiradorDetalleScreen(tiradorId: Int, onBack: () -> Unit, onEdit: () -> Unit) {
    val tirador = AppState.tiradores.find { it.id == tiradorId }

    Scaffold(
        topBar = {
            EsgrimaTopBar(
                title = "Tirador",
                onBack = onBack,
                actions = {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Editar", tint = Color.White)
                    }
                }
            )
        }
    ) { padding ->
        if (tirador == null) {
            EmptyState("Tirador no encontrado")
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Avatar grande
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = EsgrimaPrimary)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = RoundedCornerShape(40.dp),
                        color = Color.White.copy(alpha = 0.2f),
                        modifier = Modifier.size(80.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                tirador.nombre.first().uppercaseChar().toString(),
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "${tirador.nombre} ${tirador.apellidos}",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                    ModalidadChip(tirador.modalidad)
                }
            }

            // Info personal
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SectionHeader("Información")
                    InfoRow("Edad", "${tirador.edad} años")
                    InfoRow("Género", tirador.genero.replaceFirstChar { it.uppercase() })
                    InfoRow("País", tirador.pais)
                }
            }

            // Info federativa
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SectionHeader("Datos federativos")
                    InfoRow("Nº federado", tirador.numeroFederado.toString())
                    InfoRow("Club", tirador.club)
                    InfoRow("Modalidad", tirador.modalidad.replaceFirstChar { it.uppercase() })
                }
            }
        }
    }
}
