package br.com.sonhodeinfancia.totem.ui.result

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import br.com.sonhodeinfancia.totem.ui.PaymentOutcome
import br.com.sonhodeinfancia.totem.ui.TotemButton

@Composable
fun ResultScreen(
    outcome: PaymentOutcome?,
    fichaNumber: Int?,
    flavorName: String?,
    printMessage: String?,
    onTryAgain: () -> Unit,
    onNewOrder: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.weight(1f))
        if (outcome?.approved == true) {
            Text(text = "✓", fontSize = 72.sp, textAlign = TextAlign.Center)
            Text(
                text = "Pagamento aprovado!",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 16.dp)
            )
            if (fichaNumber != null) {
                Text(
                    text = "FICHA Nº $fichaNumber",
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 16.dp)
                )
                if (flavorName != null) {
                    Text(
                        text = flavorName,
                        fontSize = 24.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
            if (printMessage != null) {
                Text(
                    text = printMessage,
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }
        } else {
            Text(text = "✕", fontSize = 72.sp, textAlign = TextAlign.Center)
            Text(
                text = outcome?.message ?: "Pagamento não concluído.",
                fontSize = 22.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 16.dp)
            )
            if (outcome?.suggestOtherCard == true) {
                Text(
                    text = "Tente pagar com o outro tipo de cartão.",
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            TotemButton(text = "Tentar de novo", onClick = onTryAgain)
        }
        Spacer(modifier = Modifier.weight(1f))
        TotemButton(text = "Novo pedido", onClick = onNewOrder)
    }
}
