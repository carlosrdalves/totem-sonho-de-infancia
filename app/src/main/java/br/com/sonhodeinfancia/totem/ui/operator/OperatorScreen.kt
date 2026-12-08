package br.com.sonhodeinfancia.totem.ui.operator

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.sonhodeinfancia.totem.data.OrderStatus
import br.com.sonhodeinfancia.totem.ui.TotemViewModel
import br.com.sonhodeinfancia.totem.ui.formatDateTime
import br.com.sonhodeinfancia.totem.ui.formatPrice
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OperatorPinScreen(
    pinError: Boolean,
    onUnlock: (String) -> Unit,
    onBack: () -> Unit
) {
    var pin by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Digite o PIN do operador",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = pin,
            onValueChange = { if (it.length <= 6 && it.all { c -> c.isDigit() }) pin = it },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        if (pinError) {
            Text(
                text = "PIN incorreto",
                modifier = Modifier.padding(top = 8.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = { onUnlock(pin) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Entrar", fontSize = 18.sp)
        }
        Spacer(modifier = Modifier.height(8.dp))
        TextButton(onClick = onBack) {
            Text("← Voltar")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OperatorScreen(viewModel: TotemViewModel) {
    var priceText by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }

    val orders = viewModel.orders
    val todayStart = remember {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
    val todayOrders = orders.filter { it.timestampMillis >= todayStart }
    val paidToday = todayOrders.filter { it.status == OrderStatus.PAGO.name }
    val totalToday = paidToday.sumOf { it.amountCents }
    val byFlavor = paidToday.groupBy { it.flavorName }.mapValues { it.value.size }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Área do operador",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "${viewModel.terminalModel} • S/N ${viewModel.terminalSerial}",
            fontSize = 14.sp,
            modifier = Modifier.padding(top = 4.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "Hoje: ${paidToday.size} sorvetes • ${formatPrice(totalToday)}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                if (byFlavor.isNotEmpty()) {
                    Text(
                        text = byFlavor.entries.joinToString("  •  ") { "${it.key}: ${it.value}" },
                        fontSize = 14.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }
        if (viewModel.operatorMessage.isNotBlank()) {
            Text(
                text = viewModel.operatorMessage,
                fontSize = 15.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { viewModel.reprintCustomerReceipt() },
                modifier = Modifier.weight(1f)
            ) { Text("Reimprimir via do cliente") }
            OutlinedButton(
                onClick = { viewModel.reprintEstablishmentReceipt() },
                modifier = Modifier.weight(1f)
            ) { Text("Reimprimir via da loja") }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(top = 8.dp)
        ) {
            OutlinedButton(
                onClick = { viewModel.voidLastSale() },
                modifier = Modifier.weight(1f)
            ) { Text("Estornar última venda") }
            OutlinedButton(
                onClick = { viewModel.rebootTerminal() },
                modifier = Modifier.weight(1f)
            ) { Text("Reiniciar maquininha") }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = 12.dp)
        ) {
            OutlinedTextField(
                value = priceText,
                onValueChange = { priceText = it.filter { c -> c.isDigit() || c == ',' || c == '.' } },
                label = { Text("Preço (R\$)") },
                placeholder = { Text(formatPrice(viewModel.priceCents)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    val cents = priceText.replace(',', '.').toDoubleOrNull()
                        ?.let { (it * 100).toInt() }
                    if (cents != null && cents > 0) {
                        viewModel.changePrice(cents)
                        priceText = ""
                    }
                },
                modifier = Modifier.padding(start = 8.dp)
            ) { Text("Salvar preço") }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = 8.dp)
        ) {
            OutlinedTextField(
                value = newPin,
                onValueChange = { if (it.length <= 6 && it.all { c -> c.isDigit() }) newPin = it },
                label = { Text("Novo PIN") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    if (newPin.length >= 4) {
                        viewModel.changePin(newPin)
                        newPin = ""
                    }
                },
                modifier = Modifier.padding(start = 8.dp)
            ) { Text("Trocar PIN") }
        }
        Text(
            text = "Pedidos de hoje",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
        )
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(todayOrders) { order ->
                Text(
                    text = "Ficha ${order.fichaNumber} • ${order.flavorName} • " +
                        "${order.paymentMethod} • ${formatPrice(order.amountCents)} • " +
                        "${order.status} • ${formatDateTime(order.timestampMillis)}",
                    fontSize = 14.sp,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }
        }
        TextButton(
            onClick = { viewModel.closeOperator() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Sair da área do operador", fontSize = 16.sp)
        }
    }
}
