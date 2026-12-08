package com.venrapido.app.data

/**
 * Normaliza teléfonos venezolanos a 11 dígitos con 0 inicial (04141234567).
 * Acepta +58, 58, 0 y espacios/guiones.
 */
fun normalizeVePhone(input: String): String {
    val digits = input.filter(Char::isDigit)
    return when {
        digits.startsWith("58") && digits.length > 10 -> "0" + digits.drop(2).take(10)
        digits.startsWith("0") -> digits.take(11)
        digits.length == 10 && digits.startsWith("4") -> "0$digits"
        else -> digits.take(11)
    }
}

fun isValidVePhone(input: String): Boolean {
    val digits = normalizeVePhone(input)
    return digits.length == 11 && digits.startsWith("04")
}

fun formatVePhone(input: String): String {
    val digits = normalizeVePhone(input)
    if (digits.length <= 4) return digits
    val prefix = digits.take(4)
    val rest = digits.drop(4)
    val middle = rest.take(3)
    val tail = rest.drop(3).take(4)
    return buildString {
        append(prefix)
        if (middle.isNotEmpty()) append(" ").append(middle)
        if (tail.isNotEmpty()) append(" ").append(tail)
    }
}

fun maskVePhone(input: String): String {
    val digits = normalizeVePhone(input)
    if (digits.length < 11) return formatVePhone(input)
    return "${digits.take(4)} ••• ${digits.takeLast(4)}"
}
