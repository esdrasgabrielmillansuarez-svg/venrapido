package com.venrapido.app.data

import java.util.Locale
import kotlin.math.ceil

/** Regla comercial: mínimo fijo hasta 5 km y US$ 0,20 por cada km iniciado de más. */
const val MIN_FARE_USD = 1.20
const val FARE_INCLUDED_KM = 5.0
const val FARE_PER_EXTRA_KM_USD = 0.20

private const val MIN_FARE_CENTS = 120
private const val EXTRA_KM_CENTS = 20

fun fareUsdForDistance(distanceKm: Double): Double {
    val chargedKm = fareExtraKmBlocks(distanceKm)
    return (MIN_FARE_CENTS + chargedKm * EXTRA_KM_CENTS) / 100.0
}

fun fareExtraKmBlocks(distanceKm: Double): Int =
    maxOf(0, ceil(distanceKm - FARE_INCLUDED_KM).toInt())

fun formatDistanceKm(distanceKm: Double): String =
    String.format(Locale.forLanguageTag("es-VE"), "%.1f", distanceKm) + " km"

enum class Role { Passenger, Driver }

enum class PaymentMethod(
    val label: String,
    val shortLabel: String,
    val description: String,
    val requiresReference: Boolean,
) {
    PagoMovil(
        label = "Pago Móvil",
        shortLabel = "Pago Móvil",
        description = "Verificamos la referencia contra el banco.",
        requiresReference = true,
    ),
    Transferencia(
        label = "Transferencia",
        shortLabel = "Transferencia",
        description = "Mismo banco o interbancaria, con referencia.",
        requiresReference = true,
    ),
    Efectivo(
        label = "Efectivo",
        shortLabel = "Efectivo",
        description = "Paga al conductor y confirma el cobro.",
        requiresReference = false,
    ),
}

/** Instantánea de la tasa oficial del Banco Central de Venezuela. */
data class RateSnapshot(
    val rateVes: Double,
    val source: String,
    val fetchedAt: String,
    val expiresAtMillis: Long,
) {
    fun isExpired(nowMillis: Long = System.currentTimeMillis()): Boolean = nowMillis >= expiresAtMillis
}

val DemoRate = RateSnapshot(
    rateVes = 924.35,
    source = "Banco Central de Venezuela (BCV)",
    fetchedAt = "27/11/2026 09:00",
    expiresAtMillis = System.currentTimeMillis() + 10 * 60 * 1000L,
)

/**
 * La tarifa se fija en dólares. El monto a cobrar en bolívares se calcula
 * siempre con la instantánea BCV vigente al momento de la carrera.
 */
data class Ride(
    val id: String,
    val origin: String,
    val destination: String,
    val distanceKm: String,
    val durationMin: Int,
    val fareUsd: Double,
    val rate: RateSnapshot = DemoRate,
    val driverName: String = "José Mendoza",
    val plate: String = "ABC-123",
    val rating: String = "4,9 · 812 viajes",
) {
    val fareVes: Double get() = fareUsd * rate.rateVes
    val distanceKmValue: Double get() = distanceKm.replace(',', '.').removeSuffix(" km").toDoubleOrNull() ?: 0.0

    /** Recalcula distancia y tarifa con la regla del mínimo y el km iniciado. */
    fun withDistanceKm(distanceKm: Double): Ride {
        val rounded = Math.round(distanceKm * 10) / 10.0
        return copy(
            distanceKm = formatDistanceKm(rounded),
            fareUsd = fareUsdForDistance(rounded),
        )
    }
}

val DemoRide = Ride(
    id = "VR-2048",
    origin = "Av. Francisco de Miranda, Chacao",
    destination = "Plaza Francia, Altamira",
    distanceKm = "3,2 km",
    durationMin = 9,
    fareUsd = MIN_FARE_USD,
)

data class Earnings(
    val grossUsd: Double,
    val commissionPct: Double,
    val payoutMethod: String,
    val rate: RateSnapshot = DemoRate,
) {
    val commissionUsd: Double get() = grossUsd * commissionPct / 100.0
    val netUsd: Double get() = grossUsd - commissionUsd
    val grossVes: Double get() = grossUsd * rate.rateVes
    val commissionVes: Double get() = commissionUsd * rate.rateVes
    val netVes: Double get() = netUsd * rate.rateVes
}

val DemoEarnings = Earnings(
    grossUsd = 12.50,
    commissionPct = 15.0,
    payoutMethod = "Pago Móvil · Banesco •••• 4821",
)
