package com.venrapido.app.data

import org.junit.Assert.assertEquals
import org.junit.Test

class FareModelsTest {

    @Test
    fun `la tarifa minima se mantiene hasta cinco kilometros`() {
        listOf(0.0, 1.2, 3.2, 5.0).forEach { km ->
            assertEquals(1.20, fareUsdForDistance(km), 0.0)
            assertEquals(0, fareExtraKmBlocks(km))
        }
        assertEquals(1.20, DemoRide.fareUsd, 0.0)
    }

    @Test
    fun `despues de cinco kilometros cobra veinte centavos por kilometro iniciado`() {
        assertEquals(1.40, fareUsdForDistance(5.1), 0.0)
        assertEquals(1.40, fareUsdForDistance(6.0), 0.0)
        assertEquals(1.60, fareUsdForDistance(6.1), 0.0)
        assertEquals(1.80, fareUsdForDistance(8.0), 0.0)
        assertEquals(2, fareExtraKmBlocks(7.0))
    }

    @Test
    fun `cambiar distancia recalcula etiqueta y tarifa`() {
        val ride = DemoRide.withDistanceKm(6.1)

        assertEquals("6,1 km", ride.distanceKm)
        assertEquals(1.60, ride.fareUsd, 0.0)
    }
}
