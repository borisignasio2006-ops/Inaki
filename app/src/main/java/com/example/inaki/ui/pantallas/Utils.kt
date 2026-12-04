package com.example.inaki.ui.pantallas

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.inaki.dominio.enums.Moneda
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.URL
import java.text.NumberFormat
import java.util.Locale

fun formatPrecio(moneda: Moneda, valor: Double): String {
    val simbolo = if (moneda == Moneda.BOB) "Bs" else "\$us"
    val formatter = NumberFormat.getInstance(Locale.forLanguageTag("es-BO")).apply {
        maximumFractionDigits = 0
    }
    return "$simbolo ${formatter.format(valor)}"
}

@Composable
fun ImagenUrl(
    url: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    textoFallback: String = "Foto"
) {
    val imageBitmapState = produceState<ImageBitmap?>(initialValue = null, key1 = url) {
        if (!url.isNullOrBlank() && (url.startsWith("http://") || url.startsWith("https://"))) {
            withContext(Dispatchers.IO) {
                try {
                    val stream = URL(url).openStream()
                    val bitmap = BitmapFactory.decodeStream(stream)
                    value = bitmap?.asImageBitmap()
                } catch (e: Exception) {
                    value = null
                }
            }
        } else {
            value = null
        }
    }

    val imageBitmap = imageBitmapState.value
    if (imageBitmap != null) {
        Image(
            bitmap = imageBitmap,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
    } else {
        Box(
            modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (!url.isNullOrBlank()) textoFallback else "Sin foto",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
