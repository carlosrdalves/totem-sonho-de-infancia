package br.com.sonhodeinfancia.totem.payment

/**
 * Tradução dos códigos de erro do PlugPag para mensagens simples,
 * seguindo a tabela documentada no demo oficial SmartCoffee.
 */
object PaymentErrors {

    fun isApproved(errorCode: String?): Boolean = errorCode == "0000"

    fun isUserCancelled(errorCode: String?): Boolean =
        errorCode == "C13" || errorCode == "B018"

    /** Erro de tipo de cartão diferente do selecionado: vale sugerir trocar débito/crédito. */
    fun suggestOtherCardType(errorCode: String?): Boolean =
        errorCode == "C70" || errorCode == "C84"

    fun friendlyMessage(errorCode: String?): String = when (errorCode) {
        "0000" -> "Pagamento aprovado."
        "C13", "B018" -> "Pagamento cancelado."
        "R 05", "R 14", "R 51", "R 57", "R 59", "R 62", "R 63", "R 65",
        "R 75", "R 78", "R 82", "R 91", "B024", "M3011" ->
            "Pagamento recusado pelo banco ou pela operadora do cartão."
        "R 55" -> "Senha incorreta. Tente novamente."
        "A050", "A306", "A307", "A019", "B028", "A011", "A053", "A012" ->
            "Falha de comunicação. Verifique a internet da maquininha e tente de novo."
        "C40", "C43", "C60", "C61" ->
            "Erro na leitura do cartão. Tente novamente."
        "C70", "C84" ->
            "O cartão inserido é de outro tipo. Se escolheu débito, tente crédito — ou o contrário."
        "C83", "C87" -> "Cartão por aproximação inválido. Use o chip."
        "S20" -> "Pagamento duplicado. Aguarde um pouco antes de tentar de novo."
        "C12" -> "Tempo esgotado para aproximar ou inserir o cartão."
        "B059" -> "Tempo esgotado para ler o QR Code do Pix."
        "SV03", "PP1047" -> "A maquininha está ocupada. Aguarde e tente de novo."
        "M831", "M815", "M826" -> "Venda não autorizada por risco. Tente via chip."
        "S46" -> "Muitas tentativas com este cartão."
        else -> "Não foi possível concluir o pagamento (código ${errorCode ?: "?"}). Tente novamente."
    }
}
