package br.com.sonhodeinfancia.totem.ui.attract

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.sonhodeinfancia.totem.ui.TotemButton
import br.com.sonhodeinfancia.totem.ui.formatPrice
import br.com.sonhodeinfancia.totem.ui.rememberAssetImage

@Composable
fun AttractScreen(
    priceCents: Int,
    demoMode: Boolean = false,
    onStart: () -> Unit,
    onOperator: () -> Unit
) {
    val photo = rememberAssetImage("attract.jpg", maxSize = 720)

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (photo != null) {
            Image(
                bitmap = photo,
                contentDescription = "Sorvete americano Sonho de Infância",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
        } else {
            Spacer(modifier = Modifier.weight(1f))
        }
        Text(
            text = "SONHO DE INFÂNCIA",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 16.dp, start = 16.dp, end = 16.dp)
        )
        Text(
            text = "Sorvete americano • ${formatPrice(priceCents)}",
            fontSize = 20.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.dp)
        )
        if (demoMode) {
            Text(
                text = "Modo demonstração — o pagamento só funciona na maquininha",
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp, start = 16.dp, end = 16.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        TotemButton(
            text = "TOQUE PARA PEDIR",
            onClick = onStart,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
        TextButton(onClick = onOperator) {
            Text("Operador", fontSize = 14.sp)
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}
