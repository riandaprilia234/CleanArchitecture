package com.rianda.tehkota.utils

import java.text.NumberFormat
import java.util.Locale

object CurrencyUtils {
    private val localeId = Locale("in", "ID")
    private val formatter: NumberFormat = NumberFormat.getCurrencyInstance(localeId).apply {
        maximumFractionDigits = 0
        minimumFractionDigits = 0
    }

    fun formatRupiah(amount: Double): String {
        return formatter.format(amount).replace("Rp", "Rp ").trim()
    }

    fun parseRupiah(input: String): Double {
        val cleanString = input.replace("[^\\d]".toRegex(), "")
        return cleanString.toDoubleOrNull() ?: 0.0
    }
}
