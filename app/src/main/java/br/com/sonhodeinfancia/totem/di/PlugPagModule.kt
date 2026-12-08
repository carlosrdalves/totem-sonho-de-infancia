package br.com.sonhodeinfancia.totem.di

import br.com.uol.pagseguro.plugpagservice.wrapper.PlugPag
import org.koin.dsl.module

/**
 * O PlugPag é um singleton, criado no início do app, como orienta
 * o README do demo oficial SmartCoffee.
 */
val plugPagModule = module {
    single(createdAtStart = true) { PlugPag(get()) }
}
