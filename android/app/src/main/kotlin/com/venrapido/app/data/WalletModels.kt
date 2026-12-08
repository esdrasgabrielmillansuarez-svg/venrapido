package com.venrapido.app.data

/**
 * Billetera interna de VenRapido.
 *
 * Cada carrera conciliada acredita el neto del conductor (tarifa menos comisión)
 * en su saldo. Al final del día el conductor reclama ese saldo y el dinero sale
 * al método de cobro registrado en su perfil. En la demo todo es local; en
 * producción el reclamo se envía a la Edge Function `claim-payout` con
 * idempotencia por `reference`.
 */
enum class PayoutStatus(val label: String) {
    Pending("Solicitado"),
    Paid("Pagado"),
}

data class PayoutClaim(
    val reference: String,
    val amountUsd: Double,
    val rateVes: Double,
    val createdAt: String,
    val method: String,
    val status: PayoutStatus = PayoutStatus.Pending,
) {
    val amountVes: Double get() = amountUsd * rateVes
}

data class DriverWallet(
    val balanceUsd: Double,
    val payoutMethod: String,
    val rate: RateSnapshot = DemoRate,
    val claims: List<PayoutClaim> = emptyList(),
) {
    val balanceVes: Double get() = balanceUsd * rate.rateVes
    val pendingUsd: Double get() = claims.filter { it.status == PayoutStatus.Pending }.sumOf { it.amountUsd }
    val paidUsd: Double get() = claims.filter { it.status == PayoutStatus.Paid }.sumOf { it.amountUsd }

    /** Un reclamo bloquea el saldo mientras el pago está en revisión. */
    fun claim(reference: String, createdAt: String): DriverWallet? {
        if (reference.isBlank() || balanceUsd <= 0.0) return null
        return copy(
            balanceUsd = 0.0,
            claims = listOf(
                PayoutClaim(
                    reference = reference,
                    amountUsd = balanceUsd,
                    rateVes = rate.rateVes,
                    createdAt = createdAt,
                    method = payoutMethod,
                ),
            ) + claims,
        )
    }

    /** Simulación del abono del operador; el backend sería la fuente de verdad. */
    fun markPaid(reference: String): DriverWallet = copy(
        claims = claims.map { if (it.reference == reference) it.copy(status = PayoutStatus.Paid) else it },
    )
}

val DemoDriverWallet = DriverWallet(
    balanceUsd = DemoEarnings.netUsd,
    payoutMethod = DemoEarnings.payoutMethod,
)
