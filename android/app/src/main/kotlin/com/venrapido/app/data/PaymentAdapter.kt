package com.venrapido.app.data

import kotlinx.coroutines.delay

/**
 * Resultado neutral: la UI nunca conoce al proveedor (Pabilo, VEX Pay, etc.).
 * En producción, la implementación llama a la Edge Function verify-payment;
 * la firma del webhook y la idempotencia viven en el servidor.
 */
enum class VerificationState {
    Verified,
    Review,
    CashConfirmed,
    NotFound,
    Failed,
}

data class VerificationResult(
    val state: VerificationState,
    val providerReference: String?,
    val signatureValid: Boolean,
    val message: String,
) {
    val isPaid: Boolean
        get() = state == VerificationState.Verified || state == VerificationState.CashConfirmed
}

data class PaymentCapabilities(
    val providerName: String,
    val supportsPagoMovil: Boolean,
    val supportsTransfer: Boolean,
    val supportsCash: Boolean,
    val supportsC2P: Boolean,
    val supportsPayout: Boolean,
    val supportsSignedWebhook: Boolean,
    val isDemo: Boolean,
)

interface PaymentAdapter {
    val capabilities: PaymentCapabilities

    suspend fun verify(
        rideId: String,
        reference: String,
        amount: Double,
        method: PaymentMethod = PaymentMethod.PagoMovil,
    ): VerificationResult
}

/** Adaptador de demostración: no toca bancos ni APIs reales. */
class MockPaymentAdapter : PaymentAdapter {
    override val capabilities = PaymentCapabilities(
        providerName = "Mock · listo para Pabilo/VEX Pay",
        supportsPagoMovil = true,
        supportsTransfer = true,
        supportsCash = true,
        supportsC2P = false,
        supportsPayout = false,
        supportsSignedWebhook = true,
        isDemo = true,
    )

    override suspend fun verify(
        rideId: String,
        reference: String,
        amount: Double,
        method: PaymentMethod,
    ): VerificationResult {
        delay(700)
        if (method == PaymentMethod.Efectivo) {
            val ok = amount > 0
            return VerificationResult(
                state = if (ok) VerificationState.CashConfirmed else VerificationState.Failed,
                providerReference = if (ok) "cash_$rideId" else null,
                signatureValid = ok,
                message = if (ok) {
                    "Efectivo confirmado. El conductor recibió el monto acordado."
                } else {
                    "Monto inválido para pago en efectivo"
                },
            )
        }

        val ok = Regex("^\\d{8}$").matches(reference) && amount > 0
        return VerificationResult(
            state = if (ok) VerificationState.Verified else VerificationState.NotFound,
            providerReference = if (ok) "demo_$reference" else null,
            signatureValid = ok,
            message = if (ok) {
                "Pago conciliado contra movimiento bancario (demo)."
            } else {
                "Referencia inválida o movimiento no encontrado."
            },
        )
    }
}
