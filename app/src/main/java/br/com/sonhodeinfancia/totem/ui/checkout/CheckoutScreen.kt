package br.com.sonhodeinfancia.totem.ui.checkout

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.sonhodeinfancia.totem.data.Flavor
import br.com.sonhodeinfancia.totem.ui.BackButton
import br.com.sonhodeinfancia.totem.ui.FlavorPhoto
import br.com.sonhodeinfancia.totem.ui.TotemButton
import br.com.sonhodeinfancia.totem.ui.formatPrice
import br.com.sonhodeinfancia.totem.ui.rememberAssetImage

@Composable
fun CheckoutScreen(
    flavor: Flavor,
    priceCents: Int,
    onPay: () -> Unit,
    onBack: () -> Unit
) {
    val image = rememberAssetImage(flavor.assetFile)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Confirme seu pedido",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))
        FlavorPhoto(
            image = image,
            contentDescription = "Sabor ${flavor.name}",
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
        )
        Text(
            text = flavor.name,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 12.dp)
        )
        Text(
            text = "1 sorvete • ${formatPrice(priceCents)}",
            fontSize = 20.sp,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.weight(1f))
        TotemButton(text = "PAGAR ${formatPrice(priceCents)}", onClick = onPay)
        Spacer(modifier = Modifier.height(8.dp))
        BackButton(onClick = onBack)
    }
}
