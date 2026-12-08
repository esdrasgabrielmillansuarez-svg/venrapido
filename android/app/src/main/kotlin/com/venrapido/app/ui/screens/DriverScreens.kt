package com.venrapido.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.venrapido.app.data.DemoDriverProfile
import com.venrapido.app.data.DemoDriverWallet
import com.venrapido.app.data.DemoEarnings
import com.venrapido.app.data.DemoPassengerProfile
import com.venrapido.app.data.DemoRide
import com.venrapido.app.data.DriverWallet
import com.venrapido.app.data.PayoutClaim
import com.venrapido.app.data.PayoutStatus
import com.venrapido.app.data.Ride
import com.venrapido.app.data.UserProfile
import com.venrapido.app.data.formatVePhone
import com.venrapido.app.ui.components.Accent
import com.venrapido.app.ui.components.BorderSoft
import com.venrapido.app.ui.components.Brand
import com.venrapido.app.ui.components.BrandLight
import com.venrapido.app.ui.components.DemoMap
import com.venrapido.app.ui.components.InfoRow
import com.venrapido.app.ui.components.Ink
import com.venrapido.app.ui.components.MapMode
import com.venrapido.app.ui.components.Muted
import com.venrapido.app.ui.components.Panel
import com.venrapido.app.ui.components.PillTone
import com.venrapido.app.ui.components.PrimaryButton
import com.venrapido.app.ui.components.ScreenHeader
import com.venrapido.app.ui.components.ScreenScaffold
import com.venrapido.app.ui.components.SecondaryButton
import com.venrapido.app.ui.components.SectionCard
import com.venrapido.app.ui.components.SpacerH
import com.venrapido.app.ui.components.StatusPill
import com.venrapido.app.ui.components.Success
import com.venrapido.app.ui.components.Warning
import com.venrapido.app.ui.components.formatFare
import com.venrapido.app.ui.components.formatRate
import com.venrapido.app.ui.components.formatUsd
import com.venrapido.app.ui.components.formatVes
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DriverHomeScreen(
    onOffer: () -> Unit,
    onHistory: () -> Unit,
    profile: UserProfile = DemoDriverProfile,
    onProfile: () -> Unit = {},
    onWallet: () -> Unit = {},
) {
    var online by remember { mutableStateOf(true) }
    ScreenScaffold {
        ScreenHeader(
            "Modo mototaxista",
            "Caracas · Chacao",
            trailing = {
                StatusPill(
                    if (online) "Disponible" else "Desconectado",
                    if (online) PillTone.Success else PillTone.Neutral,
                )
            },
        )
        Column(Modifier.padding(horizontal = 20.dp)) {
            DemoMap(mode = MapMode.Driver, height = 224.dp)
            SpacerH(12)
            SectionCard {
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Column {
                        Text("Ganancia de hoy (USD)", style = MaterialTheme.typography.labelMedium, color = Muted)
                        Text(
                            formatUsd(DemoEarnings.netUsd),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Ink,
                        )
                        Text("≈ ${formatVes(DemoEarnings.netVes)}", style = MaterialTheme.typography.labelSmall, color = Muted)
                    }
                    StatusPill("${DemoEarnings.commissionPct.toInt()} % comisión", PillTone.Brand)
                }
                SpacerH(8)
                InfoRow("Bruto", formatFare(DemoEarnings.grossUsd, DemoEarnings.rate.rateVes))
                InfoRow("Comisión app", formatFare(DemoEarnings.commissionUsd, DemoEarnings.rate.rateVes))
                InfoRow("Carreras", "7 completadas")
            }
            SpacerH(10)
            SectionCard {
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Text("Mi perfil y vehículo", fontWeight = FontWeight.Bold, color = Ink)
                    StatusPill(
                        if (profile.isComplete) "Completo" else "${profile.completionPercent} %",
                        if (profile.isComplete) PillTone.Success else PillTone.Waiting,
                    )
                }
                SpacerH(8)
                InfoRow("Cédula", profile.idNumber)
                InfoRow("Placa", profile.driver?.plate ?: "Pendiente")
                InfoRow("Vehículo", listOfNotNull(profile.driver?.brand, profile.driver?.model).joinToString(" ").ifBlank { "Pendiente" })
                InfoRow("Licencia", profile.driver?.licenseNumber ?: "Pendiente")
                InfoRow("Fotos del vehículo", "${profile.driver?.vehiclePhotoUris?.count { it.isNotBlank() } ?: 0}/4")
                InfoRow("Zona", "Chacao · Altamira · Los Palos Grandes")
                SpacerH(8)
                SecondaryButton("Ver todos mis datos", onProfile)
            }
            SpacerH(10)
            SectionCard {
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Recibir carreras", fontWeight = FontWeight.Bold, color = Ink)
                        Text(
                            "Push de alta prioridad con el teléfono bloqueado.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Muted,
                        )
                    }
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (online) Success.copy(alpha = 0.18f) else Panel)
                            .border(1.dp, if (online) Success else BorderSoft, RoundedCornerShape(999.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text(
                            if (online) "En línea" else "Pausado",
                            color = if (online) Success else Muted,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                        )
                    }
                }
            }
            SpacerH(16)
            PrimaryButton("Simular carrera entrante", onOffer)
            SecondaryButton("Mi billetera · Reclamar pago", onWallet)
            SecondaryButton("Ver ganancias", onHistory)
        }
    }
}

@Composable
fun DriverOfferScreen(
    onAccept: () -> Unit,
    onDecline: () -> Unit,
    ride: Ride = DemoRide,
    profile: UserProfile = DemoDriverProfile,
    passenger: UserProfile = DemoPassengerProfile,
    onPassengerProfile: () -> Unit = {},
) {
    ScreenScaffold {
        ScreenHeader("Nueva carrera", "Solicitud recibida por FCM", trailing = { StatusPill("Nueva", PillTone.Brand) })
        Column(Modifier.padding(horizontal = 20.dp)) {
            DemoMap(mode = MapMode.Passenger, height = 216.dp)
            SpacerH(12)
            SectionCard {
                InfoRow("Pasajero", passenger.fullName.ifBlank { "María R." })
                InfoRow("Cédula pasajero", passenger.idNumber)
                InfoRow("Teléfono", formatVePhone(passenger.phone))
                TextButton(onClick = onPassengerProfile) {
                    Text("Ver todos los datos del pasajero", color = BrandLight)
                }
                InfoRow("Recogida", ride.origin)
                InfoRow("Destino", ride.destination)
                InfoRow("Distancia", ride.distanceKm)
                InfoRow("Tu vehículo", "${profile.driver?.brand.orEmpty()} ${profile.driver?.model.orEmpty()} · ${profile.driver?.plate.orEmpty()}".trim())
                InfoRow("Tarifa al pasajero", formatFare(ride.fareUsd, ride.rate.rateVes))
                InfoRow("Tu neto estimado", formatFare(ride.fareUsd * 0.85, ride.rate.rateVes), Success)
            }
            SpacerH(10)
            SectionCard {
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Text("Pago del pasajero", fontWeight = FontWeight.Bold, color = Ink)
                    StatusPill("Pago Móvil", PillTone.Brand)
                }
                SpacerH(8)
                Text(
                    "El pago se valida contra el banco antes de cerrar la carrera. Si el pasajero elige efectivo, confirmas el cobro al finalizar.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
            }
            SpacerH(16)
            PrimaryButton("Aceptar carrera", onAccept)
            SecondaryButton("Rechazar", onDecline)
        }
    }
}

@Composable
fun DriverActiveScreen(
    onComplete: () -> Unit,
    onChat: () -> Unit,
    ride: Ride = DemoRide,
    profile: UserProfile = DemoDriverProfile,
    passenger: UserProfile = DemoPassengerProfile,
    onPassengerProfile: () -> Unit = {},
) {
    ScreenScaffold {
        ScreenHeader("Carrera activa", "Navegación y seguimiento", trailing = { StatusPill("En curso", PillTone.Waiting) })
        Column(Modifier.padding(horizontal = 20.dp)) {
            DemoMap(mode = MapMode.Tracking, height = 232.dp)
            SpacerH(12)
            SectionCard {
                InfoRow("Recogida", ride.origin)
                InfoRow("Destino", ride.destination)
                InfoRow("Distancia", ride.distanceKm)
                InfoRow("Pasajero", passenger.fullName.ifBlank { "María R." })
                InfoRow("Teléfono pasajero", formatVePhone(passenger.phone))
                TextButton(onClick = onPassengerProfile) {
                    Text("Ver todos los datos del pasajero", color = BrandLight)
                }
                InfoRow("Tu vehículo", "${profile.driver?.brand.orEmpty()} ${profile.driver?.model.orEmpty()} · ${profile.driver?.plate.orEmpty()}".trim())
                InfoRow("Tarifa", formatFare(ride.fareUsd, ride.rate.rateVes))
                InfoRow("Tu neto", formatFare(ride.fareUsd * 0.85, ride.rate.rateVes), Success)
            }
            SpacerH(10)
            SectionCard {
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Text("Ubicación en vivo", fontWeight = FontWeight.Bold, color = Ink)
                    StatusPill("Compartida", PillTone.Success)
                }
                SpacerH(8)
                Text(
                    "La posición se publica a Supabase PostGIS cada 5 s; el pasajero ve la moto en tiempo real.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
            }
            SpacerH(16)
            Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp)) {
                Box(Modifier.weight(1f)) { PrimaryButton("Chat", onChat) }
                Box(Modifier.weight(1f)) { SecondaryButton("Finalizar", onComplete) }
            }
        }
    }
}

@Composable
fun DriverEarningsScreen(
    onHome: () -> Unit,
    profile: UserProfile = DemoDriverProfile,
    onEditProfile: () -> Unit = {},
    onWallet: () -> Unit = {},
) {
    ScreenScaffold {
        ScreenHeader("Ganancias", "Resumen del día")
        Column(Modifier.padding(horizontal = 20.dp)) {
            SectionCard {
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Column {
                        Text("Neto a recibir (USD)", style = MaterialTheme.typography.labelMedium, color = Muted)
                        Text(
                            formatUsd(DemoEarnings.netUsd),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Ink,
                        )
                        Text("≈ ${formatVes(DemoEarnings.netVes)}", style = MaterialTheme.typography.labelSmall, color = Muted)
                    }
                    StatusPill("7 carreras", PillTone.Success)
                }
                SpacerH(10)
                InfoRow("Bruto", formatFare(DemoEarnings.grossUsd, DemoEarnings.rate.rateVes))
                InfoRow(
                    "Comisión app (${DemoEarnings.commissionPct.toInt()} %)",
                    formatFare(DemoEarnings.commissionUsd, DemoEarnings.rate.rateVes),
                )
                InfoRow("Neto", formatFare(DemoEarnings.netUsd, DemoEarnings.rate.rateVes), Success)
                InfoRow("Método de retiro", DemoEarnings.payoutMethod)
            }
            SpacerH(10)
            SectionCard {
                Text("Conciliación", fontWeight = FontWeight.Bold, color = Ink)
                SpacerH(6)
                Text(
                    "Cada pago se confirma contra el movimiento bancario. La tarifa es en USD; comisión y neto se calculan con la instantánea BCV de la carrera.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
                SpacerH(10)
                StatusPill("Payout listo", PillTone.Success)
            }
            SpacerH(10)
            SectionCard {
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Text("Documentos y fotos", fontWeight = FontWeight.Bold, color = Ink)
                    StatusPill(
                        if (profile.isComplete) "Completos" else "Pendientes",
                        if (profile.isComplete) PillTone.Success else PillTone.Waiting,
                    )
                }
                SpacerH(8)
                DocumentRow("Cédula ${profile.idNumber}", profile.idFrontUri != null && profile.idBackUri != null)
                DocumentRow("Foto de perfil", profile.photoUri != null)
                DocumentRow("Licencia ${profile.driver?.licenseNumber.orEmpty()}", profile.driver?.licensePhotoUri != null)
                DocumentRow(
                    "Fotos del vehículo (${profile.driver?.vehiclePhotoUris?.count { it.isNotBlank() } ?: 0}/4)",
                    profile.driver?.vehiclePhotoUris?.count { it.isNotBlank() } == 4,
                )
                DocumentRow("Póliza de responsabilidad", profile.driver?.insurancePolicy.isNullOrBlank().not())
                DocumentRow("Revisión técnica", profile.driver?.technicalReview.isNullOrBlank().not())
                SpacerH(8)
                SecondaryButton("Ver/editar todos mis datos", onEditProfile)
            }
            SpacerH(16)
            PrimaryButton("Reclamar pago en mi billetera", onWallet)
            SpacerH(8)
            SecondaryButton("Volver al inicio", onHome)
            TextButton(onClick = onHome, modifier = Modifier.fillMaxWidth()) {
                Text("Cerrar sesión", color = BrandLight)
            }
        }
    }
}

@Composable
fun WalletScreen(
    wallet: DriverWallet = DemoDriverWallet,
    onWalletChange: (DriverWallet) -> Unit = {},
    onHome: () -> Unit = {},
) {
    var notice by remember { mutableStateOf<String?>(null) }
    val dateLabel = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.forLanguageTag("es-VE")).format(Date())

    ScreenScaffold {
        ScreenHeader(
            "Mi billetera",
            "Cierre del día · VenRapido",
            trailing = { StatusPill("Billetera activa", PillTone.Success) },
        )
        Column(Modifier.padding(horizontal = 20.dp)) {
            SectionCard {
                Text("Saldo disponible (USD)", style = MaterialTheme.typography.labelMedium, color = Muted)
                Text(
                    formatUsd(wallet.balanceUsd),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Ink,
                )
                Text("≈ ${formatVes(wallet.balanceVes)}", style = MaterialTheme.typography.labelSmall, color = Muted)
                SpacerH(10)
                InfoRow("Carreras liquidadas", "7")
                InfoRow("Tasa BCV", formatRate(wallet.rate.rateVes))
            }
            SpacerH(10)
            SectionCard {
                Text("Cobro al final del día", fontWeight = FontWeight.Bold, color = Ink)
                SpacerH(6)
                Text(
                    "El neto de cada carrera se acredita aquí automáticamente. Reclama una sola vez al terminar tu jornada; el dinero se envía al método registrado en tu perfil.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
                SpacerH(10)
                InfoRow("Método de pago", wallet.payoutMethod)
                InfoRow("RIF", "J-12345678-9")
                SpacerH(12)
                if (wallet.balanceUsd > 0.0) {
                    PrimaryButton(
                        text = "Reclamar pago de hoy",
                        onClick = {
                            val reference = "RET-${dateLabel.take(10).replace("/", "")}-${(wallet.claims.size + 1).toString().padStart(3, '0')}"
                            val updated = wallet.claim(reference, dateLabel)
                            if (updated != null) {
                                onWalletChange(updated)
                                notice = "Reclamo $reference enviado. Pago en revisión."
                            }
                        },
                    )
                } else {
                    StatusPill("Sin saldo para reclamar", PillTone.Neutral)
                }
                notice?.let {
                    SpacerH(10)
                    Text(it, style = MaterialTheme.typography.labelSmall, color = Warning)
                }
            }
            SpacerH(10)
            SectionCard {
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Text("Historial de reclamos", fontWeight = FontWeight.Bold, color = Ink)
                    StatusPill("${wallet.claims.size}", PillTone.Neutral)
                }
                SpacerH(8)
                if (wallet.claims.isEmpty()) {
                    Text("Aún no has reclamado pagos.", style = MaterialTheme.typography.bodySmall, color = Muted)
                } else {
                    wallet.claims.forEach { claim ->
                        ClaimRow(claim) { onWalletChange(wallet.markPaid(claim.reference)) }
                    }
                }
            }
            SpacerH(16)
            SecondaryButton("Volver al inicio", onHome)
        }
    }
}

@Composable
private fun ClaimRow(claim: PayoutClaim, onMarkPaid: () -> Unit) {
    Column(Modifier.padding(vertical = 8.dp)) {
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Text(claim.reference, fontWeight = FontWeight.Bold, color = Ink)
            StatusPill(
                claim.status.label,
                if (claim.status == PayoutStatus.Paid) PillTone.Success else PillTone.Waiting,
            )
        }
        SpacerH(4)
        InfoRow("Monto", formatFare(claim.amountUsd, claim.rateVes))
        InfoRow("Fecha", claim.createdAt)
        InfoRow("Destino", claim.method)
        if (claim.status == PayoutStatus.Pending) {
            SpacerH(6)
            SecondaryButton("Simular abono recibido", onMarkPaid)
        }
    }
}

@Composable
private fun DocumentRow(label: String, ok: Boolean) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .clip(CircleShape)
                .background(if (ok) Success.copy(alpha = 0.16f) else Warning.copy(alpha = 0.16f))
                .padding(horizontal = 8.dp, vertical = 2.dp),
        ) {
            Text(if (ok) "✓" else "!", color = if (ok) Success else Warning, fontWeight = FontWeight.Bold)
        }
        Text(
            label,
            modifier = Modifier.weight(1f).padding(start = 8.dp),
            style = MaterialTheme.typography.bodySmall,
            color = Ink,
        )
        Text(
            if (ok) "Vigente" else "Pendiente",
            style = MaterialTheme.typography.labelSmall,
            color = if (ok) Success else Warning,
        )
    }
}
