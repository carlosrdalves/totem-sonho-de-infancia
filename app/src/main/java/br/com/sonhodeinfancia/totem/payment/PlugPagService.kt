package br.com.sonhodeinfancia.totem.payment

import android.graphics.Color
import br.com.uol.pagseguro.plugpagservice.wrapper.PlugPag
import br.com.uol.pagseguro.plugpagservice.wrapper.PlugPagCustomPrinterLayout
import br.com.uol.pagseguro.plugpagservice.wrapper.PlugPagEventData
import br.com.uol.pagseguro.plugpagservice.wrapper.PlugPagEventListener
import br.com.uol.pagseguro.plugpagservice.wrapper.PlugPagPaymentData
import br.com.uol.pagseguro.plugpagservice.wrapper.PlugPagPrintResult
import br.com.uol.pagseguro.plugpagservice.wrapper.PlugPagPrinterData
import br.com.uol.pagseguro.plugpagservice.wrapper.PlugPagStyleData
import br.com.uol.pagseguro.plugpagservice.wrapper.PlugPagTransactionResult
import br.com.uol.pagseguro.plugpagservice.wrapper.PlugPagVoidData
import br.com.uol.pagseguro.plugpagservice.wrapper.deeplink.enums.DeepLink
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Camada fina sobre o PlugPag (singleton via Koin, pode ser null).
 *
 * O [plugpag] é null quando o app roda fora da maquininha PagBank
 * (celular ou tablet comum, para teste/demonstração): nesse caso o
 * app abre normalmente, mostra "modo demonstração" e só o pagamento,
 * o estorno e a impressão ficam indisponíveis — nada aqui pode
 * derrubar o app.
 *
 * Regras do README do demo oficial, respeitadas aqui:
 * - operações de pagamento/estorno/impressão são BLOCANTES: nunca duas
 *   ao mesmo tempo — antes de chamar, verificar [isBusy];
 * - antes de ativar, verificar [isAuthenticated];
 * - registrar o listener de eventos para mostrar as instruções ao cliente.
 */
class PlugPagService(private val plugpag: PlugPag?) {

    /** false quando o app roda fora da maquininha (modo demonstração). */
    fun isTerminalAvailable(): Boolean = plugpag != null

    fun isAuthenticated(): Boolean = plugpag?.isAuthenticated() ?: false

    fun startOnBoarding() {
        plugpag?.startOnBoarding()
    }

    fun isBusy(): Boolean = plugpag?.isServiceBusy() ?: false

    fun abort() {
        plugpag?.abort()
    }

    fun getModel(): String =
        plugpag?.let { pp -> runCatching { pp.getModel() }.getOrDefault("?") } ?: "?"

    fun getSerial(): String =
        plugpag?.let { pp -> runCatching { pp.getSerialNumber() }.getOrDefault("?") } ?: "?"

    fun reboot() {
        plugpag?.reboot()
    }

    /** Cores da identidade Sonho de Infância nas telas transacionais do PlugPag. */
    fun applyBrandStyle() {
        val pp = plugpag ?: return
        runCatching {
            pp.setStyleData(
                PlugPagStyleData(
                    genericButtonBackground = Color.rgb(0xE8, 0x43, 0x7D),
                    genericButtonTextColor = Color.WHITE
                )
            )
        }
    }

    /** O app abre ao iniciar uma venda (Launcher PagBank 2.2.0+). */
    fun configureDeepLink() {
        val pp = plugpag ?: return
        runCatching {
            pp.setDeeplink(DeepLink.SELL, "app://totemsonho/home")
        }
    }

    /**
     * Cobra [amountCents] no tipo informado. Chamada blocante — roda fora
     * da thread principal. O [onEvent] recebe as mensagens do serviço
     * ("insira o cartão", "aproxime o cartão", QR Code do Pix...); quando
     * o texto é "*", é um dígito de senha sendo digitado.
     *
     * Lança IllegalStateException quando não há terminal (modo demonstração);
     * quem chama deve verificar [isTerminalAvailable] antes.
     */
    suspend fun pay(
        amountCents: Int,
        type: Int,
        userCode: String,
        onEvent: (String) -> Unit
    ): PlugPagTransactionResult = withContext(Dispatchers.Default) {
        val pp = plugpag ?: throw IllegalStateException("Terminal PagBank não disponível")
        pp.setEventListener(object : PlugPagEventListener {
            override fun onEvent(data: PlugPagEventData) {
                when (data.eventCode) {
                    PlugPagEventData.EVENT_CODE_DIGIT_PASSWORD -> onEvent("*")
                    PlugPagEventData.EVENT_CODE_NO_PASSWORD -> onEvent("Digite a senha")
                    else -> data.customMessage?.let { onEvent(it) }
                }
            }
        })

        pp.setPlugPagCustomPrinterLayout(
            PlugPagCustomPrinterLayout(
                "Imprimir via do cliente?",
                "#000000",
                "#FFFFFF",
                "#A0A0A0",
                "#FFFFFF",
                "#000000",
                "#808080",
                "#FFFFFF",
                60 // tempo de espera máximo do popup de impressão
            )
        )

        pp.doPayment(
            PlugPagPaymentData(
                type,
                amountCents,
                PlugPag.INSTALLMENT_TYPE_A_VISTA,
                1,
                userCode,
                true // imprimir comprovante
            )
        )
    }

    /** Imprime um arquivo de imagem (a ficha) — caminho absoluto do arquivo. */
    suspend fun printFile(path: String): PlugPagPrintResult = withContext(Dispatchers.Default) {
        val pp = plugpag ?: throw IllegalStateException("Terminal PagBank não disponível")
        pp.printFromFile(
            PlugPagPrinterData(path, printerQuality = 4, steps = 0)
        )
    }

    fun reprintCustomerReceipt() =
        plugpag?.let { pp -> runCatching { pp.reprintCustomerReceipt() } }

    fun reprintEstablishmentReceipt() =
        plugpag?.let { pp -> runCatching { pp.reprintEstablishmentReceipt() } }

    /**
     * Estorna a última transação aprovada. Retorna null quando não há
     * transação válida para estornar ou quando não há terminal.
     */
    suspend fun voidLastTransaction(): PlugPagTransactionResult? = withContext(Dispatchers.Default) {
        val pp = plugpag ?: return@withContext null
        val last = pp.getLastApprovedTransaction()
        if (last.result == null || last.transactionCode.isNullOrEmpty() ||
            last.transactionId.isNullOrEmpty()
        ) {
            return@withContext null
        }
        pp.voidPayment(
            PlugPagVoidData(
                transactionCode = last.transactionCode!!,
                transactionId = last.transactionId!!,
                voidType = if (last.paymentType == PlugPag.TYPE_PIX ||
                    last.paymentType == PlugPag.TYPE_QRCODE ||
                    last.paymentType == PlugPag.TYPE_QRCODE_CREDITO
                ) {
                    PlugPag.VOID_QRCODE
                } else {
                    PlugPag.VOID_PAYMENT
                },
                printReceipt = true
            )
        )
    }
}
