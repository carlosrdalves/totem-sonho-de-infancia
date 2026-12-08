package br.com.sonhodeinfancia.totem.printing

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Gera a imagem da ficha (bitmap) e salva num arquivo para imprimir
 * com `printFromFile` do PlugPag.
 *
 * Impressora de 58 mm: bitmap de 384 px de largura, preto e branco,
 * texto grande. O arquivo fica no armazenamento externo do app, num
 * caminho que o serviço PlugPag consegue ler.
 */
class FichaPrinter(private val context: Context) {

    fun generateFichaBitmap(
        fichaNumber: Int,
        flavorName: String,
        amountCents: Int,
        dateMillis: Long
    ): Bitmap {
        val width = 384
        val padding = 16
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textAlign = Paint.Align.CENTER
        }
        val dateText = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("pt", "BR"))
            .format(Date(dateMillis))
        val priceText = "R$ %.2f".format(amountCents / 100.0).replace('.', ',')

        // Linhas da ficha: texto, tamanho, negrito, espaço extra depois.
        val lines = listOf(
            Line("SONHO DE INFÂNCIA", 30f, true, 6f),
            Line("Sorvete americano", 22f, false, 14f),
            Line("FICHA Nº $fichaNumber", 52f, true, 8f),
            Line(flavorName.uppercase(Locale("pt", "BR")), 34f, true, 8f),
            Line(priceText, 30f, false, 8f),
            Line(dateText, 20f, false, 14f),
            Line("Retire no balcão", 22f, false, 6f),
            Line("Obrigado!", 20f, false, 0f)
        )

        // Mede a altura total antes de criar o bitmap.
        var height = padding * 2
        lines.forEach { line ->
            paint.textSize = line.size
            paint.typeface = if (line.bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
            val metrics = paint.fontMetrics
            height += ((metrics.bottom - metrics.top).toInt() + 4) + line.spaceAfter.toInt()
        }
        height += 44 // duas linhas divisórias (22 px cada, igual ao desenho)

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)
        var y = padding.toFloat()
        lines.forEachIndexed { index, line ->
            paint.textSize = line.size
            paint.typeface = if (line.bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
            val metrics = paint.fontMetrics
            y += -metrics.top
            canvas.drawText(line.text, width / 2f, y, paint)
            y += metrics.bottom + 4 + line.spaceAfter
            if (index == 1 || index == 4) {
                // Linha divisória após o cabeçalho e após o preço.
                paint.strokeWidth = 2f
                canvas.drawLine(padding.toFloat(), y + 4, (width - padding).toFloat(), y + 4, paint)
                y += 22
            }
        }
        return bitmap
    }

    /** Salva o bitmap como PNG e devolve o arquivo. */
    fun saveFichaFile(bitmap: Bitmap, fichaNumber: Int): File {
        val dir = context.getExternalFilesDir(null)
            ?: context.filesDir
        val file = File(dir, "ficha-$fichaNumber.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        return file
    }

    private data class Line(
        val text: String,
        val size: Float,
        val bold: Boolean,
        val spaceAfter: Float
    )
}
