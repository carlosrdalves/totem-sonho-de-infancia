package br.com.sonhodeinfancia.totem.ui

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext

/**
 * Carrega uma imagem dos assets do app, reduzida para no máximo
 * [maxSize] px no maior lado (economiza memória na maquininha).
 * Devolve null se o arquivo não existir ou não for uma imagem válida.
 */
@Composable
fun rememberAssetImage(assetPath: String, maxSize: Int = 512): ImageBitmap? {
    val context = LocalContext.current
    return remember(assetPath) { loadAssetImage(context, assetPath, maxSize) }
}

fun loadAssetImage(context: Context, assetPath: String, maxSize: Int = 512): ImageBitmap? {
    return try {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.assets.open(assetPath).use {
            BitmapFactory.decodeStream(it, null, bounds)
        }
        var sample = 1
        val maxDim = maxOf(bounds.outWidth, bounds.outHeight)
        while (maxDim / sample > maxSize) sample *= 2
        val options = BitmapFactory.Options().apply { inSampleSize = sample }
        context.assets.open(assetPath).use {
            BitmapFactory.decodeStream(it, null, options)?.asImageBitmap()
        }
    } catch (e: Exception) {
        null
    }
}
