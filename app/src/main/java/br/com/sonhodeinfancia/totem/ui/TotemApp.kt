package br.com.sonhodeinfancia.totem.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import br.com.sonhodeinfancia.totem.ui.attract.AttractScreen
import br.com.sonhodeinfancia.totem.ui.checkout.CheckoutScreen
import br.com.sonhodeinfancia.totem.ui.flavors.FlavorScreen
import br.com.sonhodeinfancia.totem.ui.operator.OperatorPinScreen
import br.com.sonhodeinfancia.totem.ui.operator.OperatorScreen
import br.com.sonhodeinfancia.totem.ui.payment.PayMethodScreen
import br.com.sonhodeinfancia.totem.ui.payment.PayingScreen
import br.com.sonhodeinfancia.totem.ui.result.ResultScreen
import br.com.sonhodeinfancia.totem.ui.theme.TotemSonhoDeInfanciaTheme
import kotlinx.coroutines.delay

@Composable
fun TotemApp(viewModel: TotemViewModel) {
    // Verifica a inatividade a cada 5 s e volta para a atração sozinho.
    LaunchedEffect(Unit) {
        while (true) {
            delay(5000)
            viewModel.checkInactivity()
        }
    }

    TotemSonhoDeInfanciaTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            when (viewModel.screen) {
                Screen.Attract -> AttractScreen(
                    priceCents = viewModel.priceCents,
                    demoMode = viewModel.isDemoMode,
                    onStart = { viewModel.startOrder() },
                    onOperator = { viewModel.openOperator() }
                )
                Screen.Flavors -> FlavorScreen(
                    priceCents = viewModel.priceCents,
                    onSelect = { viewModel.selectFlavor(it) },
                    onBack = { viewModel.resetToAttract() }
                )
                Screen.Checkout -> {
                    val flavor = viewModel.selectedFlavor
                    if (flavor != null) {
                        CheckoutScreen(
                            flavor = flavor,
                            priceCents = viewModel.priceCents,
                            onPay = { viewModel.confirmOrder() },
                            onBack = { viewModel.backToFlavors() }
                        )
                    }
                }
                Screen.PayMethod -> PayMethodScreen(
                    onMethod = { viewModel.pay(it) },
                    onBack = { viewModel.backToCheckout() }
                )
                Screen.Paying -> PayingScreen(
                    eventText = viewModel.eventText,
                    onCancel = { viewModel.cancelPayment() }
                )
                Screen.Result -> ResultScreen(
                    outcome = viewModel.lastOutcome,
                    fichaNumber = viewModel.lastFicha,
                    flavorName = viewModel.selectedFlavor?.name,
                    printMessage = viewModel.printMessage,
                    onTryAgain = { viewModel.tryAgain() },
                    onNewOrder = { viewModel.resetToAttract() }
                )
                Screen.OperatorPin -> OperatorPinScreen(
                    pinError = viewModel.pinError,
                    onUnlock = { viewModel.unlockOperator(it) },
                    onBack = { viewModel.resetToAttract() }
                )
                Screen.Operator -> OperatorScreen(viewModel = viewModel)
            }
        }
    }
}
