package com.flashcompany.flashlogin.util

import java.util.Locale

fun formatPrice(cents: Long): String {
    val reais = cents / 100
    val centavos = cents % 100
    val grouped = reais.toString()
        .reversed()
        .chunked(3)
        .joinToString(".")
        .reversed()
    return String.format(Locale.ROOT, "R$ %s,%02d", grouped, centavos)
}
