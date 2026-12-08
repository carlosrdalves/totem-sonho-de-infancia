package br.com.sonhodeinfancia.totem.ui.payment

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.sonhodeinfancia.totem.data.PaymentMethod
import br.com.sonhodeinfancia.totem.ui.BackButton
import br.com.sonhodeinfancia.totem.ui.TotemButton

@Composable
fun PayMethodScreen(
    onMethod: (PaymentMethod) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Como você vai pagar?",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Text(
            text = "O pagamento é feito na própria maquininha.",
            fontSize = 16.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
        )
        TotemButton(text = "Débito", onClick = { onMethod(PaymentMethod.DEBITO) })
        Spacer(modifier = Modifier.height(16.dp))
        TotemButton(text = "Crédito", onClick = { onMethod(PaymentMethod.CREDITO) })
        Spacer(modifier = Modifier.height(16.dp))
        TotemButton(text = "Pix", onClick = { onMethod(PaymentMethod.PIX) })
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "No Pix, aponte a câmera do seu celular para o QR Code que aparece na tela.",
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.weight(1f))
        BackButton(onClick = onBack)
    }
}

@Composable
fun PayingScreen(
    eventText: String,
    onCancel: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.weight(1f))
        CircularProgressIndicator()
        Text(
            text = eventText.ifBlank { "Aguarde..." },
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 24.dp)
        )
        Spacer(modifier = Modifier.weight(1f))
        TotemButton(text = "Cancelar", onClick = onCancel)
    }
}
