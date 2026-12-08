package com.venrapido.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.venrapido.app.BuildConfig
import com.venrapido.app.data.Role
import com.venrapido.app.data.formatVePhone
import com.venrapido.app.data.isValidVePhone
import com.venrapido.app.data.maskVePhone
import com.venrapido.app.data.normalizeVePhone
import com.venrapido.app.ui.components.Accent
import com.venrapido.app.ui.components.BorderSoft
import com.venrapido.app.ui.components.Brand
import com.venrapido.app.ui.components.BrandLight
import com.venrapido.app.ui.components.Danger
import com.venrapido.app.ui.components.Ink
import com.venrapido.app.ui.components.Muted
import com.venrapido.app.ui.components.Panel
import com.venrapido.app.ui.components.PanelHigh
import com.venrapido.app.ui.components.PillTone
import com.venrapido.app.ui.components.PrimaryButton
import com.venrapido.app.ui.components.ScreenScaffold
import com.venrapido.app.ui.components.SecondaryButton
import com.venrapido.app.ui.components.SectionCard
import com.venrapido.app.ui.components.SpacerH
import com.venrapido.app.ui.components.StatusPill
import com.venrapido.app.ui.components.ThemeToggleButton

@Composable
fun LoginScreen(
    phone: String,
    onPhoneChange: (String) -> Unit,
    onSendOtp: () -> Unit,
) {
    ScreenScaffold(centerContent = true) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 32.dp),
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                ThemeToggleButton()
            }
            SpacerH(4)
            BrandOrb()
            SpacerH(18)
            Text(
                "VENRAPIDO",
                style = MaterialTheme.typography.labelMedium,
                color = BrandLight,
                letterSpacing = 4.sp,
                fontWeight = FontWeight.ExtraBold,
            )
            SpacerH(8)
            Text(
                "Tu moto, en segundos.",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color = Ink,
            )
            SpacerH(8)
            Text(
                "Pide, sigue y paga con una referencia que sí se confirma. Sin capturas, sin dudas.",
                style = MaterialTheme.typography.bodyMedium,
                color = Muted,
            )
            SpacerH(24)
            SectionCard {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusPill("Pago verificado", PillTone.Success)
                    StatusPill("Conductor verificado", PillTone.Brand)
                }
                SpacerH(14)
                Text("Tu número", fontWeight = FontWeight.Bold, color = Ink)
                Text(
                    "Te enviamos el código por WhatsApp. SMS como respaldo.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
                SpacerH(10)
                OutlinedTextField(
                    value = phone,
                    onValueChange = { onPhoneChange(normalizeVePhone(it)) },
                    label = { Text("Teléfono móvil") },
                    placeholder = { Text("0414 123 4567") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    visualTransformation = VePhoneVisualTransformation,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                )
                if (phone.isNotEmpty() && !isValidVePhone(phone)) {
                    Text(
                        "Usa un móvil venezolano: 0414 123 4567",
                        style = MaterialTheme.typography.bodySmall,
                        color = Danger,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
                SpacerH(12)
                PrimaryButton(
                    text = "Enviar código OTP",
                    onClick = onSendOtp,
                    enabled = isValidVePhone(phone),
                )
                Text(
                    "Al continuar aceptas los términos y la política de privacidad.",
                    style = MaterialTheme.typography.labelSmall,
                    color = Muted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                )
            }
            SpacerH(16)
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                MiniFeature("⚡", "Match rápido")
                MiniFeature("🛡️", "SOS y viaje compartido")
                MiniFeature("💸", "Bs y efectivo")
            }
        }
    }
}

@Composable
private fun BrandOrb() {
    Box(
        Modifier
            .size(76.dp)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(Brand, Color(0xFF15803D), Accent)))
            .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text("🏍️", style = MaterialTheme.typography.headlineLarge)
    }
}

@Composable
private fun MiniFeature(icon: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(icon, fontSize = 20.sp)
        Text(label, style = MaterialTheme.typography.labelSmall, color = Muted, textAlign = TextAlign.Center)
    }
}

@Composable
fun OtpScreen(
    phone: String,
    code: String,
    error: String? = null,
    onCodeChange: (String) -> Unit,
    onBack: () -> Unit,
    onVerified: () -> Unit,
    onResend: () -> Unit = {},
) {
    ScreenScaffold(centerContent = true) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 24.dp),
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onBack) { Text("← Volver", color = BrandLight) }
                Spacer(Modifier.weight(1f))
                ThemeToggleButton()
            }
            SpacerH(8)
            Text(
                "Verifica tu número",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color = Ink,
            )
            SpacerH(8)
            Text(
                "Enviamos un código de 6 dígitos a ${maskVePhone(phone)}. En producción llega por WhatsApp, con SMS de respaldo.",
                color = Muted,
            )
            SpacerH(22)
            SectionCard {
                OutlinedTextField(
                    value = code,
                    onValueChange = { onCodeChange(it.filter(Char::isDigit).take(6)) },
                    label = { Text("Código de 6 dígitos") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    textStyle = MaterialTheme.typography.headlineMedium.copy(letterSpacing = 8.sp),
                )
                if (error != null) {
                    Text(
                        error,
                        style = MaterialTheme.typography.bodySmall,
                        color = Danger,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
                SpacerH(12)
                PrimaryButton(
                    text = "Verificar y continuar",
                    onClick = onVerified,
                    enabled = code.length == 6,
                )
                TextButton(onClick = onResend, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                    Text("Reenviar código", color = BrandLight)
                }
                if (BuildConfig.DEBUG) {
                    Text(
                        "Demo local: 428163",
                        style = MaterialTheme.typography.bodySmall,
                        color = Accent,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
fun RoleScreen(role: Role, onRoleChange: (Role) -> Unit, onContinue: () -> Unit) {
    ScreenScaffold(centerContent = true) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 28.dp),
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                ThemeToggleButton()
            }
            SpacerH(4)
            Text(
                "¿Cómo usarás VenRapido?",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color = Ink,
            )
            SpacerH(8)
            Text("Puedes cambiar de rol más adelante desde tu perfil.", color = Muted)
            SpacerH(22)
            RoleCard(
                emoji = "🧍",
                title = "Pasajero",
                description = "Pedir moto, seguir la carrera y pagar.",
                selected = role == Role.Passenger,
                onClick = { onRoleChange(Role.Passenger) },
            )
            SpacerH(10)
            RoleCard(
                emoji = "🏍️",
                title = "Mototaxista",
                description = "Recibir carreras por push y navegar.",
                selected = role == Role.Driver,
                onClick = { onRoleChange(Role.Driver) },
            )
            SpacerH(18)
            PrimaryButton(
                text = if (role == Role.Driver) "Continuar como mototaxista" else "Continuar como pasajero",
                onClick = onContinue,
            )
            SpacerH(10)
            SecondaryButton("Ver cómo funciona", onContinue)
        }
    }
}

private object VePhoneVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val formatted = formatVePhone(text.text)
        val mapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val digitsBefore = text.text.take(offset).count(Char::isDigit)
                var transformed = digitsBefore
                if (digitsBefore > 4) transformed++
                if (digitsBefore > 7) transformed++
                return transformed.coerceIn(0, formatted.length)
            }

            override fun transformedToOriginal(offset: Int): Int =
                formatted.take(offset).count(Char::isDigit).coerceIn(0, text.text.length)
        }
        return TransformedText(AnnotatedString(formatted), mapping)
    }
}

@Composable
private fun RoleCard(
    emoji: String,
    title: String,
    description: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                if (selected) {
                    Brush.linearGradient(listOf(Brand.copy(alpha = 0.28f), PanelHigh))
                } else {
                    Brush.linearGradient(listOf(PanelHigh, Panel))
                },
            )
            .border(1.dp, if (selected) Brand else BorderSoft, shape)
            .clickable(onClick = onClick),
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(if (selected) Brand.copy(alpha = 0.22f) else Panel),
                contentAlignment = Alignment.Center,
            ) {
                Text(emoji, style = MaterialTheme.typography.headlineSmall)
            }
            Spacer(Modifier.padding(horizontal = 8.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, color = Ink)
                Text(description, style = MaterialTheme.typography.bodySmall, color = Muted)
            }
            if (selected) {
                Text("✓", color = Accent, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
            }
        }
    }
}
