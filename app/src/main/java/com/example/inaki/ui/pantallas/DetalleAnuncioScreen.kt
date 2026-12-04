package com.example.inaki.ui.pantallas

import android.app.Application
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.inaki.dominio.enums.CanalContacto
import com.example.inaki.dominio.enums.MotivoReporte
import com.example.inaki.dominio.modelo.*
import com.example.inaki.ui.viewmodel.DetalleAnuncioViewModel
import com.example.inaki.ui.viewmodel.SesionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleAnuncioScreen(
    sesionViewModel: SesionViewModel,
    anuncioId: Int
) {
    val context = LocalContext.current
    val detalleViewModel: DetalleAnuncioViewModel = viewModel(
        factory = DetalleAnuncioViewModel.provideFactory(context.applicationContext as Application, anuncioId)
    )

    val detalleState by detalleViewModel.uiState.collectAsState()
    val sesionState by sesionViewModel.uiState.collectAsState()
    val usuario = sesionState.usuarioActual

    LaunchedEffect(usuario) {
        detalleViewModel.verificarFavorito(usuario)
    }

    val anuncio = detalleState.anuncio

    if (anuncio == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Cargando anuncio...")
        }
        return
    }

    var horizonteMeses by remember { mutableFloatStateOf(12f) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(anuncio.titulo, maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = { sesionViewModel.volver() }) {
                        Text("❌", fontSize = 18.sp)
                    }
                },
                actions = {
                    IconButton(onClick = {
                        detalleViewModel.alternarFavorito(usuario)
                    }) {
                        Text(if (detalleState.esFavorito) "❤️" else "🤍", fontSize = 20.sp)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val fotos = anuncio.inmueble.fotos
            val pagerState = rememberPagerState(pageCount = { if (fotos.isEmpty()) 1 else fotos.size })

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f * (page + 1))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (fotos.isNotEmpty()) "Foto ${page + 1} (${fotos[page].url})" else "Sin fotos",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Text(text = anuncio.titulo, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(
                text = "Zona: ${anuncio.inmueble.ubicacion.zona.nombre} | ${if (anuncio.inmueble.ubicacion.esAproximada) "Ubicación aproximada" else anuncio.inmueble.ubicacion.direccion}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Ficha del Inmueble", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("Tipo: ${anuncio.inmueble.tipo}")
                    Text("Superficie: ${anuncio.inmueble.superficieM2} m²")
                    Text("Dormitorios: ${anuncio.inmueble.dormitorios} | Baños: ${anuncio.inmueble.banos}")
                    Text("Amoblado: ${if (anuncio.inmueble.amoblado) "Sí" else "No"}")
                    Text("Acepta mascotas: ${if (anuncio.inmueble.aceptaMascotas) "Sí" else "No"}")
                    if (anuncio.inmueble.serviciosIncluidos.isNotBlank()) {
                        Text("Servicios incluidos: ${anuncio.inmueble.serviciosIncluidos}")
                    }
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Condiciones de Operación (${anuncio.condicion.tipo()})", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    when (val cond = anuncio.condicion) {
                        is Alquiler -> {
                            Text("Precio Mensual: ${formatPrecio(cond.moneda, cond.precioMensual)}")
                            Text("Garantía: ${formatPrecio(cond.moneda, cond.garantia)}")
                            Text("Meses mínimos: ${cond.mesesMinimos}")

                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Cálculo Costo Total (${horizonteMeses.toInt()} meses): ${formatPrecio(cond.moneda, cond.calcularCostoTotal(horizonteMeses.toInt()))}")
                            Slider(
                                value = horizonteMeses,
                                onValueChange = { horizonteMeses = it },
                                valueRange = 1f..36f,
                                steps = 35
                            )
                        }
                        is Venta -> {
                            Text("Precio Venta: ${formatPrecio(cond.moneda, cond.precio)}")
                            Text("Negociable: ${if (cond.negociable) "Sí" else "No"}")
                        }
                        is Anticretico -> {
                            Text("Monto Anticrético: ${formatPrecio(cond.moneda, cond.montoAnticretico)}")
                            Text("Plazo: ${cond.plazoMeses} meses")
                            Text("Capital inmovilizado: ${formatPrecio(cond.moneda, cond.calcularCapitalInmovilizado())}")
                        }
                    }
                    if (anuncio.condicion.condicionesExtra.isNotBlank()) {
                        Text("Condiciones extra: ${anuncio.condicion.condicionesExtra}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            EntornoCercanoSection(
                latitud = anuncio.inmueble.ubicacion.latitud,
                longitud = anuncio.inmueble.ubicacion.longitud,
                esAproximada = anuncio.inmueble.ubicacion.esAproximada
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        detalleViewModel.enviarConsulta("Me interesa este inmueble", CanalContacto.APP, usuario)
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Consultar", fontSize = 12.sp)
                }
                Button(
                    onClick = {
                        detalleViewModel.enviarConsulta("Solicito visita para este inmueble", CanalContacto.APP, usuario)
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Visita", fontSize = 12.sp)
                }
                OutlinedButton(
                    onClick = {
                        detalleViewModel.reportar(MotivoReporte.OTRO, "Reporte desde la app", usuario)
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Reportar", fontSize = 12.sp)
                }
            }

            if (detalleState.mensaje != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = detalleState.mensaje!!, color = MaterialTheme.colorScheme.primary)
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
