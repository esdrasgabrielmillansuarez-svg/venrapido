package com.venrapido.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.venrapido.app.data.FARE_INCLUDED_KM
import com.venrapido.app.data.FARE_PER_EXTRA_KM_USD
import com.venrapido.app.data.MIN_FARE_USD
import com.venrapido.app.data.DemoDriverProfile
import com.venrapido.app.data.DemoRide
import com.venrapido.app.data.RateSnapshot
import com.venrapido.app.data.Ride
import com.venrapido.app.data.fareExtraKmBlocks
import com.venrapido.app.data.VerificationResult
import com.venrapido.app.data.VerificationState
import com.venrapido.app.data.UserProfile
import com.venrapido.app.data.formatVePhone
import com.venrapido.app.ui.components.Accent
import com.venrapido.app.ui.components.BorderSoft
import com.venrapido.app.ui.components.Brand
import com.venrapido.app.ui.components.BrandLight
import com.venrapido.app.ui.components.Danger
import com.venrapido.app.ui.components.DemoMap
import com.venrapido.app.ui.components.InfoRow
import com.venrapido.app.ui.components.Ink
import com.venrapido.app.ui.components.MapMode
import com.venrapido.app.ui.components.Muted
import com.venrapido.app.ui.components.Panel
import com.venrapido.app.ui.components.PanelHigh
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

@Composable
fun PassengerHomeScreen(
    rate: RateSnapshot,
    ride: Ride = DemoRide,
    onQuote: () -> Unit,
    onRequest: () -> Unit,
    onHistory: () -> Unit,
    onRefreshRate: () -> Unit = {},
    onProfile: () -> Unit = {},
) {
    val expired = rate.isExpired()
    ScreenScaffold {
        ScreenHeader(
            title = "¿A dónde vamos?",
            subtitle = "Caracas · Chacao disponible ahora",
            trailing = { Avatar("MR", onProfile) },
        )
        DemoMap(mode = MapMode.Passenger, height = 268.dp, modifier = Modifier.padding(horizontal = 12.dp))
        Column(Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
            SectionCard {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Panel)
                        .border(1.dp, BorderSoft, RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("🔎")
                    Spacer(Modifier.padding(horizontal = 8.dp))
                    Text(
                        "Buscar destino: Chacao, Plaza Francia...",
                        color = Muted,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                SpacerH(12)
                LocationRow("🟣", "Origen actual", ride.origin)
                LocationRow("⚡", "Destino", ride.destination)
                SpacerH(10)
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                    Text(
                        "${ride.distanceKm} · ${ride.durationMin} min",
                        color = Muted,
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Column(horizontalAlignment = Alignment.End) {
                        Text(formatUsd(ride.fareUsd), fontWeight = FontWeight.ExtraBold, color = Ink)
                        Text("≈ ${formatVes(ride.fareVes)}", style = MaterialTheme.typography.labelSmall, color = Muted)
                    }
                }
                SpacerH(10)
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Text("Tasa BCV ${formatRate(rate.rateVes)}", style = MaterialTheme.typography.labelSmall, color = Muted)
                    StatusPill(
                        if (expired) "Tasa expirada" else "Vigente 10 min",
                        if (expired) PillTone.Danger else PillTone.Success,
                    )
                }
                SpacerH(12)
                PrimaryButton(
                    text = if (expired) "Actualizar tasa BCV" else "Pedir moto · ${formatUsd(ride.fareUsd)}",
                    onClick = if (expired) onRefreshRate else onRequest,
                )
                SecondaryButton("Ajustar destino y tarifa", onQuote)
                TextButton(onClick = onHistory, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                    Text("Ver mis carreras", color = BrandLight)
                }
            }
            SpacerH(10)
            Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp)) {
                TrustChip("🛡️", "Conductor verificado", Modifier.weight(1f))
                TrustChip("💸", "Pago en Bs o efectivo", Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun Avatar(text: String, onClick: () -> Unit = {}) {
    Box(
        Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(Brand, Accent)))
            .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
            .clickable(onClick = onClick),
        Alignment.Center,
    ) {
        Text(text, color = Color.White, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun TrustChip(icon: String, label: String, modifier: Modifier = Modifier) {
    Row(
        modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Panel.copy(alpha = 0.7f))
            .border(1.dp, BorderSoft, RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(icon, fontSize = 14.sp)
        Spacer(Modifier.padding(horizontal = 4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = Muted)
    }
}

@Composable
private fun LocationRow(dot: String, title: String, address: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.Top) {
        Text(dot)
        Spacer(Modifier.padding(horizontal = 8.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Bold, color = Ink)
            Text(address, style = MaterialTheme.typography.bodySmall, color = Muted)
        }
    }
}

@Composable
fun QuoteScreen(
    rate: RateSnapshot,
    ride: Ride = DemoRide,
    onDistanceChange: (Double) -> Unit = {},
    onBack: () -> Unit,
    onRequest: () -> Unit,
    onRefreshRate: () -> Unit = {},
) {
    val expired = rate.isExpired()
    val extraKmBlocks = fareExtraKmBlocks(ride.distanceKmValue)
    ScreenScaffold {
        ScreenHeader("Ajustar destino", "Tarifa calculada con Routes API") {
            TextButton(onClick = onBack) { Text("←", color = BrandLight) }
        }
        Column(Modifier.padding(horizontal = 20.dp)) {
            OutlinedTextField(
                value = ride.destination,
                onValueChange = {},
                label = { Text("Destino") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
            )
            SpacerH(12)
            SectionCard {
                Text("Distancia de la carrera", fontWeight = FontWeight.Bold, color = Ink)
                SpacerH(8)
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    TextButton(onClick = { onDistanceChange(ride.distanceKmValue - 0.5) }) {
                        Text("- 0,5 km", color = BrandLight)
                    }
                    Text(ride.distanceKm, fontWeight = FontWeight.ExtraBold, color = Ink)
                    TextButton(onClick = { onDistanceChange(ride.distanceKmValue + 0.5) }) {
                        Text("+ 0,5 km", color = BrandLight)
                    }
                }
                Text(
                    "Mínimo ${formatUsd(MIN_FARE_USD)} hasta ${FARE_INCLUDED_KM.toInt()} km. Después se suma ${formatUsd(FARE_PER_EXTRA_KM_USD)} por cada km iniciado.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
            }
            SpacerH(10)
            SectionCard {
                StatusPill("10.000 req gratis/mes", PillTone.Success)
                SpacerH(10)
                InfoRow("Distancia", ride.distanceKm)
                InfoRow("Duración", "${ride.durationMin} min")
                InfoRow("Tarifa mínima", formatUsd(MIN_FARE_USD))
                InfoRow(
                    "Kms adicionales",
                    if (extraKmBlocks == 0) {
                        "0 (incluidos en el mínimo)"
                    } else {
                        "$extraKmBlocks × ${formatUsd(FARE_PER_EXTRA_KM_USD)} = ${formatUsd(extraKmBlocks * FARE_PER_EXTRA_KM_USD)}"
                    },
                )
                InfoRow("Total", formatUsd(ride.fareUsd), Ink)
                InfoRow("Equivalente BCV", formatVes(ride.fareVes))
                InfoRow("Tasa usada", formatRate(rate.rateVes))
                InfoRow("Fuente", rate.source)
                InfoRow("Actualizada", rate.fetchedAt)
                InfoRow(
                    "Vigencia",
                    if (expired) "Expirada, recotiza" else "10 minutos",
                    if (expired) Danger else Ink,
                )
            }
            SpacerH(10)
            SectionCard {
                Text("Cálculo anti-inflación", fontWeight = FontWeight.Bold, color = Ink)
                Text(
                    "La tarifa es en USD. Si la tasa BCV se mueve más de 3 % o vence, la app invalida el botón y pide recotizar. Nunca cobramos con una tasa vieja.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
            }
            SpacerH(16)
            PrimaryButton(
                text = if (expired) "Actualizar tasa BCV" else "Pedir moto ahora",
                onClick = if (expired) onRefreshRate else onRequest,
            )
            SecondaryButton("Volver", onBack)
        }
    }
}

@Composable
fun SearchingScreen(onAccepted: () -> Unit, onCancel: () -> Unit) {
    ScreenScaffold {
        ScreenHeader("Buscando tu moto", "Mototaxistas en un radio de 2 km")
        Column(Modifier.padding(horizontal = 20.dp)) {
            DemoMap(mode = MapMode.Searching, height = 300.dp)
            SpacerH(14)
            SectionCard {
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Text("Conductores cerca", fontWeight = FontWeight.Bold, color = Ink)
                    StatusPill("12 disponibles", PillTone.Success)
                }
                SpacerH(10)
                Text(
                    "Búsqueda geoespacial con PostGIS: radio de 2 km, ordenada por distancia y reputación.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
            }
            SpacerH(10)
            SectionCard {
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Text("Oferta enviada", fontWeight = FontWeight.Bold, color = Ink)
                    StatusPill("Push enviado", PillTone.Brand)
                }
                SpacerH(10)
                Text(
                    "3 mototaxistas recibieron la carrera con el teléfono bloqueado. El primero en aceptar se la queda.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
            }
            SpacerH(16)
            PrimaryButton("Simular aceptación", onAccepted)
            SecondaryButton("Cancelar pedido", onCancel)
        }
    }
}

@Composable
fun TrackingScreen(
    paymentStatus: VerificationResult?,
    onArrived: () -> Unit,
    onChat: () -> Unit,
    onCancel: () -> Unit,
    ride: Ride = DemoRide,
    driver: UserProfile = DemoDriverProfile,
    onDriverProfile: () -> Unit = {},
) {
    var sosSent by remember { mutableStateOf(false) }
    var shared by remember { mutableStateOf(false) }

    ScreenScaffold {
        ScreenHeader("Tu moto está en camino", "Llegada estimada: 3 min") {
            StatusPill("En curso", PillTone.Waiting)
        }
        Column(Modifier.padding(horizontal = 20.dp)) {
            SectionCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Avatar("JM", onDriverProfile)
                    Spacer(Modifier.padding(horizontal = 10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(driver.fullName.ifBlank { DemoRide.driverName }, fontWeight = FontWeight.Bold, color = Ink)
                        Text(
                            "Moto · ${driver.driver?.model ?: "YBR 125"} · ${driver.driver?.plate ?: DemoRide.plate}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Muted,
                        )
                        Text("Cédula ${driver.idNumber}", style = MaterialTheme.typography.labelSmall, color = Muted)
                        Text("Tel. ${formatVePhone(driver.phone)}", style = MaterialTheme.typography.labelSmall, color = Muted)
                        Text("★★★★★ ${DemoRide.rating}", style = MaterialTheme.typography.bodySmall, color = Warning)
                    }
                    Column {
                        TextButton(onClick = onChat) { Text("Chat", color = BrandLight) }
                        TextButton(onClick = onDriverProfile) { Text("Ver datos", color = BrandLight) }
                    }
                }
            }
            SpacerH(10)
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Text("Estado del pago", style = MaterialTheme.typography.labelMedium, color = Muted)
                PaymentBadge(paymentStatus)
            }
            SpacerH(12)
            DemoMap(mode = MapMode.Tracking, height = 236.dp)
            SpacerH(12)
            Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp)) {
                StatBox("3 min", "Llegada", Modifier.weight(1f))
                StatBox("1,4 km", "Restante", Modifier.weight(1f))
                StatBox(formatUsd(ride.fareUsd), "Tarifa USD", Modifier.weight(1f))
            }
            SpacerH(12)
            Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp)) {
                Box(Modifier.weight(1f)) {
                    SecondaryButton(if (sosSent) "SOS enviado ✓" else "🆘 SOS", { sosSent = true })
                }
                Box(Modifier.weight(1f)) {
                    SecondaryButton(if (shared) "Viaje compartido ✓" else "🔗 Compartir", { shared = true })
                }
            }
            if (sosSent) {
                SpacerH(8)
                Text(
                    "SOS enviado con tu ubicación a soporte.",
                    style = MaterialTheme.typography.labelSmall,
                    color = Danger,
                )
            }
            if (shared) {
                SpacerH(8)
                Text(
                    "Enlace de seguimiento copiado. Válido solo durante esta carrera.",
                    style = MaterialTheme.typography.labelSmall,
                    color = Success,
                )
            }
            SpacerH(16)
            PrimaryButton("Simular llegada y pagar", onArrived)
            SecondaryButton("Cancelar carrera", onCancel)
        }
    }
}

@Composable
private fun PaymentBadge(result: VerificationResult?) {
    val (label, tone) = when (result?.state) {
        VerificationState.Verified -> "Pagado" to PillTone.Success
        VerificationState.CashConfirmed -> "Efectivo confirmado" to PillTone.Success
        VerificationState.Review -> "En revisión" to PillTone.Waiting
        VerificationState.NotFound, VerificationState.Failed -> "Rechazado" to PillTone.Danger
        null -> "Pendiente" to PillTone.Neutral
    }
    StatusPill(label, tone)
}

@Composable
private fun StatBox(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(PanelHigh)
            .border(1.dp, BorderSoft, RoundedCornerShape(16.dp))
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(value, fontWeight = FontWeight.ExtraBold, color = Ink)
        Text(label, style = MaterialTheme.typography.labelSmall, color = Muted)
    }
}

@Composable
fun HistoryScreen(onHome: () -> Unit, onReceipt: () -> Unit) {
    ScreenScaffold {
        ScreenHeader("Mis carreras", "Historial y comprobantes")
        Column(Modifier.padding(horizontal = 20.dp)) {
            TripCard("Plaza Francia · 3,2 km", "24 nov · ${formatUsd(2.50)}", "VR-2048", PillTone.Success, "Pagado", onReceipt)
            TripCard("CCCT · 5,1 km", "22 nov · ${formatUsd(3.80)}", "VR-2031", PillTone.Success, "Pagado", onReceipt)
            TripCard("Las Mercedes · 2,4 km", "19 nov · Cancelada", "VR-2017", PillTone.Danger, "Cancelado", onReceipt)
            SpacerH(16)
            SecondaryButton("Volver al inicio", onHome)
        }
    }
}

@Composable
private fun TripCard(
    title: String,
    detail: String,
    id: String,
    tone: PillTone,
    status: String,
    onOpen: () -> Unit,
) {
    SectionCard(modifier = Modifier.clickable(onClick = onOpen)) {
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Text(title, fontWeight = FontWeight.Bold, color = Ink)
            StatusPill(status, tone)
        }
        SpacerH(8)
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
            Text(detail, style = MaterialTheme.typography.bodySmall, color = Muted)
            Text(id, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = Ink)
        }
        SpacerH(6)
        Text("Ver comprobante →", style = MaterialTheme.typography.labelSmall, color = BrandLight)
    }
    SpacerH(10)
}

@Composable
fun RateScreen(onHome: () -> Unit, onHistory: () -> Unit, onReceipt: () -> Unit) {
    ScreenScaffold(centerContent = true) {
        Column(
            Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Spacer(Modifier.height(64.dp))
            Box(
                Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(Brand, Accent))),
                contentAlignment = Alignment.Center,
            ) {
                Text("✨", style = MaterialTheme.typography.displaySmall)
            }
            SpacerH(18)
            Text(
                "¿Cómo fue tu viaje?",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Ink,
                textAlign = TextAlign.Center,
            )
            Text(
                "Califica a José y ayuda a mantener la comunidad segura.",
                color = Muted,
                textAlign = TextAlign.Center,
            )
            SpacerH(20)
            Text("⭐⭐⭐⭐⭐", style = MaterialTheme.typography.displayMedium)
            SpacerH(28)
            PrimaryButton("Enviar calificación", onHome)
            SecondaryButton("Ver comprobante", onReceipt)
            TextButton(onClick = onHistory, modifier = Modifier.fillMaxWidth()) {
                Text("Ver historial", color = BrandLight)
            }
        }
    }
}
