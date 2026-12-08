package br.com.sonhodeinfancia.totem.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.sonhodeinfancia.totem.data.Flavor
import br.com.sonhodeinfancia.totem.data.Order
import br.com.sonhodeinfancia.totem.data.OrderRepository
import br.com.sonhodeinfancia.totem.data.OrderStatus
import br.com.sonhodeinfancia.totem.data.PaymentMethod
import br.com.sonhodeinfancia.totem.payment.PaymentErrors
import br.com.sonhodeinfancia.totem.payment.PlugPagService
import br.com.sonhodeinfancia.totem.printing.FichaPrinter
import br.com.uol.pagseguro.plugpagservice.wrapper.PlugPag
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

sealed class Screen {
    object Attract : Screen()
    object Flavors : Screen()
    object Checkout : Screen()
    object PayMethod : Screen()
    object Paying : Screen()
    object Result : Screen()
    object OperatorPin : Screen()
    object Operator : Screen()
}

data class PaymentOutcome(
    val approved: Boolean,
    val message: String,
    val suggestOtherCard: Boolean = false
)

/**
 * Máquina de estados do totem:
 * ATRAÇÃO → SABORES → CONFIRMAÇÃO → MEIO DE PAGAMENTO → PAGANDO → RESULTADO
 * A área do operador é acessada pela tela de atração (botão "Operador" + PIN).
 *
 * Regras do PlugPag respeitadas: nunca duas operações blocantes ao mesmo
 * tempo (o flag [paying] bloqueia uma nova cobrança enquanto outra roda) e
 * o terminal é verificado com isAuthenticated antes de cobrar.
 */
class TotemViewModel(
    private val plugPagService: PlugPagService,
    private val repository: OrderRepository,
    private val fichaPrinter: FichaPrinter
) : ViewModel() {

    var screen by mutableStateOf<Screen>(Screen.Attract)
        private set
    var selectedFlavor by mutableStateOf<Flavor?>(null)
        private set
    var priceCents by mutableStateOf(OrderRepository.DEFAULT_PRICE_CENTS)
        private set
    var eventText by mutableStateOf("")
        private set
    var paying by mutableStateOf(false)
        private set
    var lastFicha by mutableStateOf<Int?>(null)
        private set
    var lastOutcome by mutableStateOf<PaymentOutcome?>(null)
        private set
    var lastMethod by mutableStateOf<PaymentMethod?>(null)
        private set
    var printMessage by mutableStateOf<String?>(null)
        private set
    var orders by mutableStateOf<List<Order>>(emptyList())
        private set
    var terminalModel by mutableStateOf("")
        private set
    var terminalSerial by mutableStateOf("")
        private set
    var operatorMessage by mutableStateOf("")
        private set
    var pinError by mutableStateOf(false)
        private set

    /** true quando o app roda num celular/tablet comum, sem a maquininha. */
    val isDemoMode: Boolean
        get() = !plugPagService.isTerminalAvailable()

    private var lastInteractionMillis = System.currentTimeMillis()
    private var paymentJob: Job? = null
    private var paymentCancelled = false

    init {
        viewModelScope.launch {
            priceCents = repository.getPriceCents()
            plugPagService.applyBrandStyle()
            plugPagService.configureDeepLink()
        }
    }

    /** Chamado a cada toque do cliente; zera o temporizador de inatividade. */
    fun touch() {
        lastInteractionMillis = System.currentTimeMillis()
    }

    /** Volta para a atração após 60 s sem interação (45 s na tela de resultado). */
    fun checkInactivity() {
        val idleSeconds = (System.currentTimeMillis() - lastInteractionMillis) / 1000
        val limit = if (screen == Screen.Result) 45 else 60
        val inCustomerFlow = screen == Screen.Flavors || screen == Screen.Checkout ||
            screen == Screen.PayMethod || screen == Screen.Result
        if (inCustomerFlow && idleSeconds >= limit) {
            resetToAttract()
        }
    }

    fun startOrder() {
        touch()
        selectedFlavor = null
        lastFicha = null
        lastOutcome = null
        printMessage = null
        screen = Screen.Flavors
    }

    fun selectFlavor(flavor: Flavor) {
        touch()
        selectedFlavor = flavor
        screen = Screen.Checkout
    }

    fun backToFlavors() {
        touch()
        screen = Screen.Flavors
    }

    fun confirmOrder() {
        touch()
        screen = Screen.PayMethod
    }

    fun backToCheckout() {
        touch()
        screen = Screen.Checkout
    }

    fun pay(method: PaymentMethod) {
        val flavor = selectedFlavor ?: return
        if (paying) return
        touch()
        paying = true
        paymentCancelled = false
        lastMethod = method
        eventText = "Aguarde..."
        screen = Screen.Paying

        paymentJob = viewModelScope.launch {
            var ficha = -1
            try {
                ficha = repository.reserveFichaNumber()
                if (!plugPagService.isTerminalAvailable()) {
                    finishFailed(
                        ficha, flavor, method,
                        "Modo demonstração: o pagamento só funciona na maquininha PagBank."
                    )
                    return@launch
                }
                if (!plugPagService.isAuthenticated()) {
                    plugPagService.startOnBoarding()
                    finishFailed(
                        ficha, flavor, method,
                        "Terminal não ativado. Conclua a ativação com o código de 6 dígitos e tente de novo."
                    )
                    return@launch
                }
                val result = plugPagService.pay(
                    amountCents = priceCents,
                    type = method.plugPagType,
                    userCode = "FICHA-$ficha"
                ) { text ->
                    eventText = if (text == "*") eventText + "*" else text
                }
                if (paymentCancelled) {
                    lastOutcome = PaymentOutcome(false, "Pagamento cancelado.")
                    screen = Screen.PayMethod
                    return@launch
                }
                if (PaymentErrors.isApproved(result.errorCode)) {
                    val order = Order(
                        fichaNumber = ficha,
                        flavorId = flavor.id,
                        flavorName = flavor.name,
                        amountCents = priceCents,
                        paymentMethod = method.label,
                        transactionCode = result.transactionCode,
                        transactionId = result.transactionId,
                        timestampMillis = System.currentTimeMillis(),
                        status = OrderStatus.PAGO.name
                    )
                    repository.saveOrder(order)
                    lastFicha = ficha
                    lastOutcome = PaymentOutcome(true, "Pagamento aprovado!")
                    printFicha(ficha, flavor)
                    screen = Screen.Result
                } else {
                    finishFailed(
                        ficha, flavor, method,
                        PaymentErrors.friendlyMessage(result.errorCode),
                        PaymentErrors.suggestOtherCardType(result.errorCode)
                    )
                }
            } catch (e: Exception) {
                if (ficha >= 0) {
                    finishFailed(
                        ficha, flavor, method,
                        "Não foi possível falar com a maquininha. Tente de novo."
                    )
                } else {
                    lastOutcome = PaymentOutcome(
                        false, "Não foi possível falar com a maquininha. Tente de novo."
                    )
                    screen = Screen.PayMethod
                }
            } finally {
                paying = false
            }
        }
    }

    private suspend fun finishFailed(
        ficha: Int,
        flavor: Flavor,
        method: PaymentMethod,
        message: String,
        suggestOtherCard: Boolean = false
    ) {
        val order = Order(
            fichaNumber = ficha,
            flavorId = flavor.id,
            flavorName = flavor.name,
            amountCents = priceCents,
            paymentMethod = method.label,
            transactionCode = null,
            transactionId = null,
            timestampMillis = System.currentTimeMillis(),
            status = OrderStatus.CANCELADO.name
        )
        repository.saveOrder(order)
        lastOutcome = PaymentOutcome(false, message, suggestOtherCard)
        screen = Screen.Result
    }

    private suspend fun printFicha(ficha: Int, flavor: Flavor) {
        try {
            val bitmap = fichaPrinter.generateFichaBitmap(
                fichaNumber = ficha,
                flavorName = flavor.name,
                amountCents = priceCents,
                dateMillis = System.currentTimeMillis()
            )
            val file = fichaPrinter.saveFichaFile(bitmap, ficha)
            val result = plugPagService.printFile(file.absolutePath)
            printMessage = if (result.result == PlugPag.RET_OK) {
                "Ficha impressa. Retire no balcão!"
            } else {
                "A ficha não imprimiu (código ${result.errorCode ?: "?"}). " +
                    "Peça a reimpressão na área do operador."
            }
        } catch (e: Exception) {
            printMessage = "Não foi possível imprimir a ficha. " +
                "Peça a reimpressão na área do operador."
        }
    }

    /** Cancela a cobrança em andamento; o resultado chega e volta para a escolha do meio. */
    fun cancelPayment() {
        touch()
        if (screen != Screen.Paying) return
        paymentCancelled = true
        eventText = "Cancelando..."
        // abort() é blocante: roda fora da thread principal, como no demo.
        viewModelScope.launch(Dispatchers.Default) { plugPagService.abort() }
    }

    fun tryAgain() {
        touch()
        lastOutcome = null
        screen = Screen.PayMethod
    }

    fun resetToAttract() {
        selectedFlavor = null
        lastFicha = null
        lastOutcome = null
        printMessage = null
        lastMethod = null
        eventText = ""
        lastInteractionMillis = System.currentTimeMillis()
        screen = Screen.Attract
    }

    // ---- Área do operador ----

    fun openOperator() {
        touch()
        pinError = false
        screen = Screen.OperatorPin
    }

    fun unlockOperator(pin: String) {
        viewModelScope.launch {
            if (pin == repository.getPin()) {
                pinError = false
                loadOperatorData()
                screen = Screen.Operator
            } else {
                pinError = true
            }
        }
    }

    fun loadOperatorData() {
        viewModelScope.launch {
            orders = repository.getOrders()
            terminalModel = plugPagService.getModel()
            terminalSerial = plugPagService.getSerial()
        }
    }

    fun changePrice(newPriceCents: Int) {
        viewModelScope.launch {
            repository.setPriceCents(newPriceCents)
            priceCents = newPriceCents
            operatorMessage = "Preço atualizado para ${formatPrice(newPriceCents)}."
        }
    }

    fun changePin(newPin: String) {
        viewModelScope.launch {
            repository.setPin(newPin)
            operatorMessage = "PIN do operador alterado."
        }
    }

    fun voidLastSale() {
        viewModelScope.launch {
            operatorMessage = "Estornando última venda..."
            val result = plugPagService.voidLastTransaction()
            if (result == null) {
                operatorMessage = "Não há venda aprovada para estornar."
            } else if (PaymentErrors.isApproved(result.errorCode)) {
                val lastPaid = orders.firstOrNull { it.status == OrderStatus.PAGO.name }
                if (lastPaid != null) {
                    repository.updateOrderStatus(lastPaid.fichaNumber, OrderStatus.ESTORNADO)
                }
                operatorMessage = "Última venda estornada."
                loadOperatorData()
            } else {
                operatorMessage = "Estorno não concluído: " +
                    PaymentErrors.friendlyMessage(result.errorCode)
            }
        }
    }

    fun reprintCustomerReceipt() {
        plugPagService.reprintCustomerReceipt()
        operatorMessage = "Reimprimindo via do cliente..."
    }

    fun reprintEstablishmentReceipt() {
        plugPagService.reprintEstablishmentReceipt()
        operatorMessage = "Reimprimindo via do estabelecimento..."
    }

    fun rebootTerminal() {
        plugPagService.reboot()
    }

    fun closeOperator() {
        touch()
        operatorMessage = ""
        resetToAttract()
    }
}
