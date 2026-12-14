package com.example.inaki.ui.pantallas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.inaki.dominio.modelo.*
import com.example.inaki.ui.ModoApp
import com.example.inaki.ui.viewmodel.SesionViewModel
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun PerfilScreen(sesionViewModel: SesionViewModel) {
    val state by sesionViewModel.uiState.collectAsState()
    val usuario = state.usuarioActual ?: return
    val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale("es", "BO"))

    var mostrarDialogoEliminar by remember { mutableStateOf(false) }
    var claveEliminar by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Mi Perfil",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(text = usuario.nombre, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(text = "Correo: ${usuario.correo}", style = MaterialTheme.typography.bodyMedium)
                Text(text = "Teléfono: ${usuario.telefono}", style = MaterialTheme.typography.bodyMedium)
                Text(text = "Registro: ${dateFormat.format(usuario.fechaRegistro)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Text(text = "Roles y Permisos", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            usuario.roles.forEach { rol ->
                val label = when (rol) {
                    is RolBuscador -> "Buscador"
                    is RolAnunciante -> "Anunciante (${rol.tipo}${if (rol.verificado) " - Verificado" else ""})"
                    is RolAdministrador -> "Administrador"
                    else -> "Rol"
                }
                AssistChip(
                    onClick = {},
                    label = { Text(label, fontSize = 11.sp) }
                )
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

        Text(text = "Modo Activo", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ModoApp.entries.forEach { modo ->
                val permite = when (modo) {
                    ModoApp.BUSCADOR -> usuario.roles.any { it.tienePermiso("buscar") }
                    ModoApp.ANUNCIANTE -> usuario.roles.any { it.tienePermiso("publicar_anuncio") }
                    ModoApp.ADMINISTRADOR -> usuario.roles.any { it.tienePermiso("moderar_anuncio") }
                }

                FilterChip(
                    selected = state.modoActivo == modo,
                    onClick = {
                        if (permite) {
                            sesionViewModel.cambiarModo(modo)
                        } else {
                            // message handled in viewmodel or state
                        }
                    },
                    label = { Text(modo.name, fontSize = 11.sp) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { sesionViewModel.cerrarSesion() },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
        ) {
            Text("Cerrar Sesión")
        }

        OutlinedButton(
            onClick = { mostrarDialogoEliminar = true },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
        ) {
            Text("Eliminar mi cuenta")
        }

        if (state.mensaje != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = state.mensaje!!, color = MaterialTheme.colorScheme.error)
        }
    }

    if (mostrarDialogoEliminar) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoEliminar = false },
            title = { Text("Eliminar cuenta") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Esta acción es irreversible y borrará todos tus datos. Ingresa tu contraseña para confirmar:")
                    OutlinedTextField(
                        value = claveEliminar,
                        onValueChange = { claveEliminar = it },
                        label = { Text("Contraseña") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        sesionViewModel.eliminarCuenta(claveEliminar)
                        mostrarDialogoEliminar = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    enabled = !state.cargando
                ) {
                    Text("Eliminar permanentemente")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoEliminar = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}
