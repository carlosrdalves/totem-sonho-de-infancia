package br.com.sonhodeinfancia.totem.di

import android.content.Context
import br.com.sonhodeinfancia.totem.payment.PlugPagService
import br.com.uol.pagseguro.plugpagservice.wrapper.PlugPag
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

/**
 * O PlugPag é um singleton. Ele só existe de verdade na maquininha
 * PagBank, onde o serviço de pagamentos está instalado.
 *
 * Num celular ou tablet comum (teste/demonstração) a criação falha,
 * porque o serviço não existe — e o app não pode morrer por causa
 * disso. Por isso o [PlugPagService] é o singleton do Koin, e o
 * PlugPag é criado dentro dele numa função comum: o Koin não aceita
 * null como valor de um `single` (dava "Single instance created
 * couldn't return value" e o app fechava na abertura). Quando o
 * terminal não está disponível, o serviço fica com plugpag null e o
 * app entra em "modo demonstração".
 */
val plugPagModule = module {
    single { PlugPagService(createPlugPagOrNull(androidContext())) }
}

/** null fora da maquininha PagBank (celular/tablet comum). */
private fun createPlugPagOrNull(context: Context): PlugPag? =
    runCatching { PlugPag(context) }.getOrNull()
