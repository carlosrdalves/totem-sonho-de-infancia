package br.com.sonhodeinfancia.totem.data

import br.com.uol.pagseguro.plugpagservice.wrapper.PlugPag

enum class PaymentMethod(val label: String, val plugPagType: Int) {
    DEBITO("Débito", PlugPag.TYPE_DEBITO),
    CREDITO("Crédito", PlugPag.TYPE_CREDITO),
    PIX("Pix", PlugPag.TYPE_PIX)
}

data class Flavor(
    val id: String,
    val name: String,
    val colorHex: String,
    val assetFile: String
)

/** Os 5 sabores com que o Carlos trabalha — mesma ordem do totem web. */
val FLAVORS = listOf(
    Flavor("uva", "Uva", "#7B4BA8", "flavors/uva.jpg"),
    Flavor("morango", "Morango", "#E8437D", "flavors/morango.jpg"),
    Flavor("abacaxi", "Abacaxi", "#F5A623", "flavors/abacaxi.jpg"),
    Flavor("groselha", "Groselha", "#D32F2F", "flavors/groselha.jpg"),
    Flavor("groselha-azul", "Groselha Azul", "#1E88E5", "flavors/groselha-azul.jpg")
)

enum class OrderStatus {
    PAGO, CANCELADO, ESTORNADO
}

data class Order(
    val fichaNumber: Int,
    val flavorId: String,
    val flavorName: String,
    val amountCents: Int,
    val paymentMethod: String,
    val transactionCode: String?,
    val transactionId: String?,
    val timestampMillis: Long,
    val status: String
)
