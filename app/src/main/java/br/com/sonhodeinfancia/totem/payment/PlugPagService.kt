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
 * Camada fina sobre o PlugPag (singleton via Koin).
 *
 * Regras do README do demo oficial, respeitadas aqui:
 * - operações de pagamento/estorno/impressão são BLOCANTES: nunca duas
 *   ao mesmo tempo — antes de chamar, verificar [isBusy];
 * - antes de ativar, verificar [isAuthenticated];
 * - registrar o listener de eventos para mostrar as instruções ao cliente.
 */
class PlugPagService(private val plugpag: PlugPag) {

    fun isAuthenticated(): Boolean = plugpag.isAuthenticated()

    fun startOnBoarding() = plugpag.startOnBoarding()

    fun isBusy(): Boolean = plugpag.isServiceBusy()

    fun abort() = plugpag.abort()

    fun getModel(): String = runCatching { plugpag.getModel() }.getOrDefault("?")

    fun getSerial(): String = runCatching { plugpag.getSerialNumber() }.getOrDefault("?")

    fun reboot() = plugpag.reboot()

    /** Cores da identidade Sonho de Infância nas telas transacionais do PlugPag. */
    fun applyBrandStyle() {
        runCatching {
            plugpag.setStyleData(
                PlugPagStyleData(
                    genericButtonBackground = Color.rgb(0xE8, 0x43, 0x7D),
                    genericButtonTextColor = Color.WHITE
                )
            )
        }
    }

    /** O app abre ao iniciar uma venda (Launcher PagBank 2.2.0+). */
    fun configureDeepLink() {
        runCatching {
            plugpag.setDeeplink(DeepLink.SELL, "app://totemsonho/home")
        }
    }

    /**
     * Cobra [amountCents] no tipo informado. Chamada blocante — roda fora
     * da thread principal. O [onEvent] recebe as mensagens do serviço
     * ("insira o cartão", "aproxime o cartão", QR Code do Pix...); quando
     * o texto é "*", é um dígito de senha sendo digitado.
     */
    suspend fun pay(
        amountCents: Int,
        type: Int,
        userCode: String,
        onEvent: (String) -> Unit
    ): PlugPagTransactionResult = withContext(Dispatchers.Default) {
        plugpag.setEventListener(object : PlugPagEventListener {
            override fun onEvent(data: PlugPagEventData) {
                when (data.eventCode) {
                    PlugPagEventData.EVENT_CODE_DIGIT_PASSWORD -> onEvent("*")
                    PlugPagEventData.EVENT_CODE_NO_PASSWORD -> onEvent("Digite a senha")
                    else -> data.customMessage?.let { onEvent(it) }
                }
            }
        })

        plugpag.setPlugPagCustomPrinterLayout(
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

        plugpag.doPayment(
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
        plugpag.printFromFile(
            PlugPagPrinterData(path, printerQuality = 4, steps = 0)
        )
    }

    fun reprintCustomerReceipt() = runCatching { plugpag.reprintCustomerReceipt() }

    fun reprintEstablishmentReceipt() = runCatching { plugpag.reprintStablishmentReceipt() }

    /**
     * Estorna a última transação aprovada. Retorna null quando não há
     * transação válida para estornar.
     */
    suspend fun voidLastTransaction(): PlugPagTransactionResult? = withContext(Dispatchers.Default) {
        val last = plugpag.getLastApprovedTransaction()
        if (last.result == null || last.transactionCode.isNullOrEmpty() ||
            last.transactionId.isNullOrEmpty()
        ) {
            return@withContext null
        }
        plugpag.voidPayment(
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
