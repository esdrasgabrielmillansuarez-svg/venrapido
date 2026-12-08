package com.venrapido.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.venrapido.app.data.PaymentMethod
import com.venrapido.app.data.RateSnapshot
import com.venrapido.app.data.Ride
import com.venrapido.app.data.VerificationResult
import com.venrapido.app.data.VerificationState
import com.venrapido.app.ui.components.Accent
import com.venrapido.app.ui.components.BorderSoft
import com.venrapido.app.ui.components.Brand
import com.venrapido.app.ui.components.BrandLight
import com.venrapido.app.ui.components.Danger
import com.venrapido.app.ui.components.InfoRow
import com.venrapido.app.ui.components.Ink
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
import com.venrapido.app.ui.components.formatFare
import com.venrapido.app.ui.components.formatRate
import com.venrapido.app.ui.components.formatUsd
import com.venrapido.app.ui.components.formatVes

@Composable
fun PaymentScreen(
    rideId: String,
    amount: Double,
    rate: RateSnapshot,
    method: PaymentMethod,
    onMethodChange: (PaymentMethod) -> Unit,
    reference: String,
    onReferenceChange: (String) -> Unit,
    providerName: String,
    isVerifying: Boolean,
    result: VerificationResult?,
    onVerify: () -> Unit,
    onBack: () -> Unit,
    onRate: () -> Unit,
    onReceipt: () -> Unit,
    onHistory: () -> Unit,
    onRefreshRate: () -> Unit = {},
) {
    val expired = rate.isExpired()
    val amountUsd = if (rate.rateVes > 0.0) amount / rate.rateVes else 0.0
    ScreenScaffold {
        ScreenHeader("Pagar la carrera", "Tarifa en USD · cobro en Bs al BCV") {
            TextButton(onClick = onBack) { Text("←", color = BrandLight) }
        }
        Column(Modifier.padding(horizontal = 20.dp)) {
            SectionCard {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Tarifa de la carrera", style = MaterialTheme.typography.labelMedium, color = Muted)
                        Text(
                            formatUsd(amountUsd),
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Ink,
                        )
                        Text("Pagas ${formatVes(amount)} al BCV", style = MaterialTheme.typography.bodySmall, color = BrandLight)
                    }
                    StatusPill(
                        if (expired) "Tasa expirada" else "Tasa vigente",
                        if (expired) PillTone.Danger else PillTone.Success,
                    )
                }
                SpacerH(10)
                InfoRow("Carrera", rideId)
                InfoRow("Tasa BCV", formatRate(rate.rateVes))
                InfoRow("Fuente", rate.source)
                InfoRow("Actualizada", rate.fetchedAt)
                InfoRow("Vigencia", if (expired) "Expirada, recotiza" else "10 minutos", if (expired) Danger else Ink)
                SpacerH(8)
                Text(providerName, style = MaterialTheme.typography.labelSmall, color = BrandLight)
            }

            SpacerH(14)
            Text("¿Cómo quieres pagar?", fontWeight = FontWeight.ExtraBold, color = Ink)
            SpacerH(8)
            PaymentMethod.entries.forEach { option ->
                PaymentMethodOption(
                    method = option,
                    selected = method == option,
                    onClick = { onMethodChange(option) },
                )
                SpacerH(8)
            }

            SpacerH(6)
            if (method.requiresReference) {
                SectionCard {
                    Text(
                        if (method == PaymentMethod.PagoMovil) "Pago Móvil" else "Transferencia bancaria",
                        fontWeight = FontWeight.Bold,
                        color = Ink,
                    )
                    Text(
                        instructionsFor(method),
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted,
                    )
                    SpacerH(10)
                    OutlinedTextField(
                        value = reference,
                        onValueChange = { value -> onReferenceChange(value.filter { it.isDigit() }.take(8)) },
                        label = { Text("Referencia de 8 dígitos") },
                        singleLine = true,
                        enabled = !isVerifying,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                    )
                    Text(
                        "Verificamos contra el movimiento bancario. No aceptamos capturas de pantalla.",
                        style = MaterialTheme.typography.labelSmall,
                        color = Muted,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                    SpacerH(12)
                    PrimaryButton(
                        text = if (isVerifying) "Verificando..." else "Verificar pago",
                        onClick = onVerify,
                        enabled = !isVerifying && reference.length == 8 && !expired,
                    )
                }
            } else {
                SectionCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("💵", style = MaterialTheme.typography.headlineMedium)
                        Spacer(Modifier.padding(horizontal = 8.dp))
                        Column {
                            Text("Paga en efectivo", fontWeight = FontWeight.Bold, color = Ink)
                            Text(
                                "Confirma cuando el conductor reciba el monto.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Muted,
                            )
                        }
                    }
                    SpacerH(10)
                    InfoRow("Monto exacto", formatVes(amount))
                    InfoRow("Equivalente USD", formatUsd(amountUsd))
                    InfoRow("Vuelto", "Confírmalo con el conductor")
                    SpacerH(12)
                    PrimaryButton(
                        text = if (isVerifying) "Confirmando..." else "Confirmar pago en efectivo",
                        onClick = onVerify,
                        enabled = !isVerifying && !expired,
                    )
                }
            }

            if (isVerifying) {
                SpacerH(14)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(color = Accent, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.padding(horizontal = 10.dp))
                    Text(
                        if (method == PaymentMethod.Efectivo) "Registrando efectivo..." else "Consultando movimiento...",
                        color = Muted,
                    )
                }
            }

            if (result != null) {
                SpacerH(14)
                SectionCard {
                    StatusPill(labelFor(result.state), toneFor(result.state))
                    SpacerH(10)
                    Text(result.message, color = Ink)
                    result.providerReference?.let {
                        SpacerH(6)
                        InfoRow("Referencia proveedor", it)
                    }
                    InfoRow("Firma verificada", if (result.signatureValid) "Sí" else "No")
                    if (result.isPaid) {
                        SpacerH(12)
                        PrimaryButton("Ver comprobante", onReceipt)
                        SpacerH(8)
                        SecondaryButton("Continuar a calificación", onRate)
                    }
                }
            }

            if (expired) {
                SpacerH(10)
                SecondaryButton("Actualizar tasa BCV", onRefreshRate)
            }
            SpacerH(12)
            SecondaryButton("Ver historial", onHistory)
        }
    }
}

@Composable
private fun PaymentMethodOption(
    method: PaymentMethod,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                if (selected) {
                    Brush.linearGradient(listOf(Brand.copy(alpha = 0.24f), PanelHigh))
                } else {
                    Brush.linearGradient(listOf(PanelHigh, Panel))
                },
            )
            .border(1.dp, if (selected) Brand else BorderSoft, shape)
            .clickable(onClick = onClick),
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(if (selected) Brand.copy(alpha = 0.22f) else Panel),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    when (method) {
                        PaymentMethod.PagoMovil -> "📲"
                        PaymentMethod.Transferencia -> "🏦"
                        PaymentMethod.Efectivo -> "💵"
                    },
                )
            }
            Spacer(Modifier.padding(horizontal = 8.dp))
            Column(Modifier.weight(1f)) {
                Text(method.label, fontWeight = FontWeight.Bold, color = Ink)
                Text(method.description, style = MaterialTheme.typography.bodySmall, color = Muted)
            }
            Box(
                Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .border(2.dp, if (selected) Accent else BorderSoft, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                if (selected) {
                    Box(Modifier.size(10.dp).clip(CircleShape).background(Accent))
                }
            }
        }
    }
}

private fun instructionsFor(method: PaymentMethod): String = when (method) {
    PaymentMethod.PagoMovil ->
        "Envía el monto exacto a VenRapido · Banesco 0134 · 0414 123 4567 · RIF J-12345678-9 (datos demo)."
    PaymentMethod.Transferencia ->
        "Transfiere el monto exacto a Banco de Venezuela · 0102 · cuenta 0102 0000 0000 0000 0000 (datos demo)."
    PaymentMethod.Efectivo -> ""
}

private fun labelFor(state: VerificationState): String = when (state) {
    VerificationState.Verified -> "Conciliado"
    VerificationState.Review -> "En revisión"
    VerificationState.CashConfirmed -> "Efectivo confirmado"
    VerificationState.NotFound -> "No encontrado"
    VerificationState.Failed -> "Error de verificación"
}

private fun toneFor(state: VerificationState): PillTone = when (state) {
    VerificationState.Verified, VerificationState.CashConfirmed -> PillTone.Success
    VerificationState.Review -> PillTone.Waiting
    VerificationState.NotFound, VerificationState.Failed -> PillTone.Danger
}

@Composable
fun ReceiptScreen(
    ride: Ride,
    method: PaymentMethod,
    reference: String,
    onRate: () -> Unit,
    onBack: () -> Unit,
) {
    val rateVes = ride.rate.rateVes
    val tipUsd = 0.50
    val totalUsd = ride.fareUsd + tipUsd
    val commissionUsd = ride.fareUsd * 0.15
    val netDriverUsd = ride.fareUsd - commissionUsd

    ScreenScaffold {
        ScreenHeader("Comprobante", "Carrera ${ride.id}") {
            TextButton(onClick = onBack) { Text("←", color = BrandLight) }
        }
        Column(Modifier.padding(horizontal = 20.dp)) {
            SectionCard {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(Brand, Accent))),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("🏍️")
                    }
                    Spacer(Modifier.padding(horizontal = 10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("VenRapido", fontWeight = FontWeight.ExtraBold, color = Ink)
                        Text("RIF J-12345678-9 · Caracas", style = MaterialTheme.typography.bodySmall, color = Muted)
                    }
                    StatusPill("Pagado", PillTone.Success)
                }
                SpacerH(12)
                InfoRow("Origen", ride.origin)
                InfoRow("Destino", ride.destination)
                InfoRow("Distancia", ride.distanceKm)
                InfoRow("Duración", "${ride.durationMin} min")
            }
            SpacerH(10)
            SectionCard {
                Text("Desglose · USD al BCV", fontWeight = FontWeight.Bold, color = Ink)
                SpacerH(8)
                InfoRow("Tarifa", formatFare(ride.fareUsd, rateVes))
                InfoRow("Propina", formatFare(tipUsd, rateVes))
                InfoRow("Total", formatFare(totalUsd, rateVes))
                SpacerH(6)
                InfoRow("Comisión app (15 %)", formatFare(commissionUsd, rateVes))
                InfoRow("Neto conductor", formatFare(netDriverUsd, rateVes))
            }
            SpacerH(10)
            SectionCard {
                Text("Pago", fontWeight = FontWeight.Bold, color = Ink)
                SpacerH(8)
                InfoRow("Método", method.label)
                InfoRow("Referencia", reference.ifBlank { "cash_${ride.id}" })
                InfoRow("Tasa BCV", formatRate(ride.rate.rateVes))
                InfoRow("Fuente", ride.rate.source)
                InfoRow("Fecha", "26/11/2026 09:14")
                SpacerH(8)
                Text(
                    "Comprobante demo. La descarga en PDF se habilita al conectar el backend de pagos.",
                    style = MaterialTheme.typography.labelSmall,
                    color = Muted,
                    textAlign = TextAlign.Start,
                )
            }
            SpacerH(16)
            SecondaryButton("Calificar viaje", onRate)
            SpacerH(8)
            SecondaryButton("Volver", onBack)
        }
    }
}
