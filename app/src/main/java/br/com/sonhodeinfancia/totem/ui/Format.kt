package br.com.sonhodeinfancia.totem.ui

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatPrice(cents: Int): String =
    "R$ %.2f".format(cents / 100.0).replace('.', ',')

fun formatDateTime(millis: Long): String =
    SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("pt", "BR")).format(Date(millis))
