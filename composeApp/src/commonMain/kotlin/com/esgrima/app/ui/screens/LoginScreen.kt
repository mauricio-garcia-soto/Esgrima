package com.esgrima.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.esgrima.app.data.AppState
import com.esgrima.app.ui.EsgrimaPrimary
import com.esgrima.app.ui.components.EsgrimaButton

@Composable
fun LoginScreen() {
    var usuario by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("🤺", fontSize = 64.sp)
        Spacer(Modifier.height(8.dp))
        Text("Esgrima App", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = EsgrimaPrimary)
        Text("Gestión de competiciones", fontSize = 14.sp, color = Color.Gray)
        Spacer(Modifier.height(40.dp))

        OutlinedTextField(
            value = usuario,
            onValueChange = { usuario = it; error = false },
            label = { Text("Usuario") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it; error = false },
            label = { Text("Contraseña") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
        )

        if (error) {
            Spacer(Modifier.height(8.dp))
            Text("Usuario o contraseña incorrectos",
                color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
        }

        Spacer(Modifier.height(24.dp))
        EsgrimaButton(
            text = "Entrar",
            onClick = { if (!AppState.login(usuario.trim(), password.trim())) error = true },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5)),
            shape = RoundedCornerShape(8.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text("Usuarios de prueba:", fontSize = 11.sp,
                    fontWeight = FontWeight.Bold, color = Color.Gray)
                Spacer(Modifier.height(4.dp))
                Text("admin / 1234  →  gestión completa", fontSize = 11.sp, color = Color.Gray)
                Text("arbitro / 0000  →  introducir resultados", fontSize = 11.sp, color = Color.Gray)
                Text("espectador / 1111  →  solo ver", fontSize = 11.sp, color = Color.Gray)
            }
        }
    }
}