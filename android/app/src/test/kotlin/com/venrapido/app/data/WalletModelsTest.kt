package com.venrapido.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WalletModelsTest {

    private val wallet = DriverWallet(
        balanceUsd = 10.0,
        payoutMethod = "Pago Móvil · Banesco •••• 4821",
        rate = DemoRate,
    )

    @Test
    fun `reclamo mueve el saldo a pendiente con la tasa de la carrera`() {
        val updated = wallet.claim("RET-20261127-001", "27/11/2026 20:00")!!

        assertEquals(0.0, updated.balanceUsd, 0.0)
        assertEquals(1, updated.claims.size)
        assertEquals(10.0, updated.claims.first().amountUsd, 0.0)
        assertEquals(DemoRate.rateVes, updated.claims.first().rateVes, 0.0)
        assertEquals(PayoutStatus.Pending, updated.claims.first().status)
        assertEquals(10.0, updated.pendingUsd, 0.0)
    }

    @Test
    fun `no se puede reclamar sin saldo ni con referencia vacia`() {
        assertNull(wallet.claim(" ", "27/11/2026 20:00"))
        assertNull(wallet.copy(balanceUsd = 0.0).claim("RET-001", "27/11/2026 20:00"))
    }

    @Test
    fun `simular abono cierra el reclamo y lo suma a pagado`() {
        val claimed = wallet.claim("RET-001", "27/11/2026 20:00")!!
        val paid = claimed.markPaid("RET-001")

        assertEquals(PayoutStatus.Paid, paid.claims.first().status)
        assertEquals(0.0, paid.pendingUsd, 0.0)
        assertEquals(10.0, paid.paidUsd, 0.0)
        assertTrue(paid.claims.first().amountVes > 0.0)
    }
}
