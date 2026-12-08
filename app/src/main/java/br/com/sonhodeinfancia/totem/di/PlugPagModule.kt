package br.com.sonhodeinfancia.totem.di

import br.com.uol.pagseguro.plugpagservice.wrapper.PlugPag
import org.koin.dsl.module

/**
 * O PlugPag é um singleton. Ele só existe de verdade na maquininha
 * PagBank, onde o serviço de pagamentos está instalado.
 *
 * Num celular ou tablet comum (teste/demonstração) a criação falha,
 * porque o serviço não existe — e o app não pode morrer por causa
 * disso. Por isso a criação é preguiçosa e devolve null quando o
 * terminal não está disponível; o [br.com.sonhodeinfancia.totem.payment.PlugPagService]
 * trata o null como "modo demonstração".
 */
val plugPagModule = module {
    single<PlugPag?> {
        runCatching { PlugPag(get()) }.getOrNull()
    }
}
