package com.venrapido.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.venrapido.app.ui.theme.LocalIsDarkTheme
import com.venrapido.app.ui.theme.LocalToggleTheme
import java.util.Locale

// Paleta conmutada por el tema: verde + blanco en claro, verde neón en oscuro.
val Brand: Color
    @Composable get() = MaterialTheme.colorScheme.primary

val BrandLight: Color
    @Composable get() = if (LocalIsDarkTheme.current) Color(0xFF86EFAC) else Color(0xFF15803D)

val Accent: Color
    @Composable get() = MaterialTheme.colorScheme.secondary

val AccentPink: Color
    @Composable get() = if (LocalIsDarkTheme.current) Color(0xFFF472B6) else Color(0xFFDB2777)

val Ink: Color
    @Composable get() = MaterialTheme.colorScheme.onBackground

val Muted: Color
    @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant

val Night: Color
    @Composable get() = MaterialTheme.colorScheme.background

val NightSoft: Color
    @Composable get() = MaterialTheme.colorScheme.surface

val Panel: Color
    @Composable get() = MaterialTheme.colorScheme.surface

val PanelHigh: Color
    @Composable get() = MaterialTheme.colorScheme.surfaceVariant

val BorderSoft: Color
    @Composable get() = MaterialTheme.colorScheme.outline

val Success: Color
    @Composable get() = if (LocalIsDarkTheme.current) Color(0xFF34D399) else Color(0xFF15803D)

val Warning: Color
    @Composable get() = if (LocalIsDarkTheme.current) Color(0xFFFBBF24) else Color(0xFFB45309)

val Danger: Color
    @Composable get() = MaterialTheme.colorScheme.error

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(16.dp)
    val dark = LocalIsDarkTheme.current
    val start = if (dark) Color(0xFF22C55E) else Color(0xFF15803D)
    val end = if (dark) Color(0xFF2DD4BF) else Color(0xFF16A34A)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .shadow(
                elevation = if (enabled) 16.dp else 0.dp,
                shape = shape,
                ambientColor = start.copy(alpha = 0.45f),
                spotColor = end.copy(alpha = 0.55f),
            )
            .clip(shape)
            .background(
                if (enabled) {
                    Brush.horizontalGradient(listOf(start, end))
                } else {
                    Brush.horizontalGradient(listOf(PanelHigh, PanelHigh))
                },
            )
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = if (enabled) Color.White else Muted,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.2.sp,
        )
    }
}

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(shape)
            .background(Panel.copy(alpha = 0.72f))
            .border(1.dp, Brand.copy(alpha = if (enabled) 0.55f else 0.18f), shape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = if (enabled) BrandLight else Muted,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(PanelHigh.copy(alpha = 0.96f), Panel.copy(alpha = 0.98f)),
                ),
            )
            .border(1.dp, BorderSoft.copy(alpha = 0.9f), shape),
    ) {
        Column(Modifier.padding(16.dp), content = content)
    }
}

@Composable
fun ThemeToggleButton(modifier: Modifier = Modifier) {
    val dark = LocalIsDarkTheme.current
    val toggle = LocalToggleTheme.current
    Box(
        modifier = modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(Panel.copy(alpha = 0.9f))
            .border(1.dp, BorderSoft, CircleShape)
            .clickable(onClick = toggle),
        contentAlignment = Alignment.Center,
    ) {
        Text(if (dark) "☀️" else "🌙", fontSize = 14.sp)
    }
}

@Composable
fun ScreenHeader(
    title: String,
    subtitle: String? = null,
    trailing: @Composable (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = Ink,
            )
            if (subtitle != null) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
            }
        }
        trailing?.invoke()
        Spacer(Modifier.size(6.dp))
        ThemeToggleButton()
    }
}

@Composable
fun StatusPill(text: String, tone: PillTone = PillTone.Success) {
    val dark = LocalIsDarkTheme.current
    val (bg, fg) = when (tone) {
        PillTone.Success -> if (dark) {
            Color(0xFF0E3A2E) to Color(0xFF5EEAD4)
        } else {
            Color(0xFFDCFCE7) to Color(0xFF15803D)
        }
        PillTone.Waiting -> if (dark) {
            Color(0xFF3A2A0E) to Warning
        } else {
            Color(0xFFFEF3C7) to Color(0xFF92400E)
        }
        PillTone.Danger -> if (dark) {
            Color(0xFF3A1020) to Danger
        } else {
            Color(0xFFFFE4E6) to Color(0xFFBE123C)
        }
        PillTone.Brand -> if (dark) {
            Color(0xFF123524) to Color(0xFF86EFAC)
        } else {
            Color(0xFFDCFCE7) to Color(0xFF166534)
        }
        PillTone.Neutral -> if (dark) {
            Color(0xFF1B2B22) to Muted
        } else {
            Color(0xFFEDF3EF) to Color(0xFF4B6B5A)
        }
    }
    Box(
        modifier = Modifier
            .background(bg, RoundedCornerShape(999.dp))
            .border(1.dp, fg.copy(alpha = 0.25f), RoundedCornerShape(999.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp),
    ) {
        Text(
            text,
            color = fg,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.3.sp,
        )
    }
}

enum class PillTone { Success, Waiting, Danger, Brand, Neutral }

@Composable
fun InfoRow(label: String, value: String, valueColor: Color = Ink) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = Muted)
        Text(
            value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = valueColor,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1.2f).padding(start = 12.dp),
        )
    }
}

enum class MapMode { Passenger, Searching, Tracking, Driver }

/** Mapa ilustrativo sin API key; la app real cambia este composable por Google Maps. */
@Composable
fun DemoMap(modifier: Modifier = Modifier, mode: MapMode = MapMode.Passenger, height: Dp = 260.dp) {
    val pulse by rememberInfiniteTransition(label = "map-pulse").animateFloat(
        initialValue = 0.35f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse",
    )
    val dark = LocalIsDarkTheme.current
    val brand = Brand
    val accent = Accent
    val success = Success
    val border = BorderSoft
    val mapBg = if (dark) Color(0xFF07160F) else Color(0xFFEAF5ED)
    val gridColor = if (dark) Color.White.copy(alpha = 0.035f) else Color(0xFF0B1F16).copy(alpha = 0.06f)
    val roadBase = if (dark) Color(0xFF1A3A28) else Color(0xFFC7DCCB)
    val roadTop = if (dark) Color(0xFF235038) else Color(0xFFAECBB8)
    val blockColor = if (dark) Color(0xFF10281B) else Color(0xFFDCEBE1)
    val routeLine = if (dark) Color.White.copy(alpha = 0.85f) else Color.White

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(24.dp))
            .background(mapBg)
            .border(1.dp, border.copy(alpha = 0.9f), RoundedCornerShape(24.dp)),
    ) {
        val w = maxWidth
        val h = maxHeight
        Canvas(Modifier.fillMaxSize()) {
            drawRect(mapBg)
            val grid = 34.dp.toPx()
            var gx = 0f
            while (gx < size.width) {
                drawLine(gridColor, Offset(gx, 0f), Offset(gx, size.height), 1f)
                gx += grid
            }
            var gy = 0f
            while (gy < size.height) {
                drawLine(gridColor, Offset(0f, gy), Offset(size.width, gy), 1f)
                gy += grid
            }

            val roads = listOf(
                Offset(-20f, size.height * 0.24f) to Offset(size.width + 20f, size.height * 0.14f),
                Offset(-20f, size.height * 0.76f) to Offset(size.width + 20f, size.height * 0.86f),
                Offset(size.width * 0.27f, -20f) to Offset(size.width * 0.36f, size.height + 20f),
                Offset(size.width * 0.72f, -20f) to Offset(size.width * 0.63f, size.height + 20f),
            )
            roads.forEach { (start, end) ->
                drawLine(roadBase, start, end, strokeWidth = 12.dp.toPx(), cap = StrokeCap.Round)
                drawLine(roadTop, start, end, strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)
            }

            listOf(
                Offset(size.width * 0.38f, size.height * 0.30f) to Size(size.width * 0.14f, size.height * 0.13f),
                Offset(size.width * 0.58f, size.height * 0.34f) to Size(size.width * 0.11f, size.height * 0.11f),
                Offset(size.width * 0.40f, size.height * 0.78f) to Size(size.width * 0.18f, size.height * 0.10f),
            ).forEach { (topLeft, blockSize) ->
                drawRoundRect(blockColor, topLeft, blockSize, CornerRadius(8.dp.toPx()))
            }

            when (mode) {
                MapMode.Searching -> {
                    val center = Offset(size.width * 0.5f, size.height * 0.5f)
                    drawCircle(brand.copy(alpha = 0.06f), size.width * (0.28f + 0.06f * pulse), center)
                    drawCircle(brand.copy(alpha = 0.12f), size.width * 0.22f, center)
                    drawCircle(
                        accent.copy(alpha = 0.7f), size.width * 0.22f, center,
                        style = Stroke(
                            width = 2.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f),
                        ),
                    )
                    listOf(0.32f to 0.38f, 0.68f to 0.31f, 0.63f to 0.72f).forEach { (x, y) ->
                        drawCircle(success.copy(alpha = 0.22f), 12.dp.toPx(), Offset(size.width * x, size.height * y))
                        drawCircle(success, 6.dp.toPx(), Offset(size.width * x, size.height * y))
                    }
                }
                MapMode.Driver -> {
                    val center = Offset(size.width * 0.5f, size.height * 0.52f)
                    drawCircle(success.copy(alpha = 0.06f), size.width * (0.26f + 0.06f * pulse), center)
                    drawCircle(success.copy(alpha = 0.12f), size.width * 0.20f, center)
                    drawCircle(
                        success.copy(alpha = 0.75f), size.width * 0.20f, center,
                        style = Stroke(
                            width = 2.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f),
                        ),
                    )
                }
                else -> {
                    val route = Path().apply {
                        moveTo(size.width * 0.37f, size.height * 0.74f)
                        quadraticTo(size.width * 0.52f, size.height * 0.48f, size.width * 0.64f, size.height * 0.38f)
                    }
                    drawPath(
                        route,
                        brand.copy(alpha = 0.16f),
                        style = Stroke(width = 20.dp.toPx(), cap = StrokeCap.Round),
                    )
                    drawPath(
                        route,
                        brand.copy(alpha = 0.55f),
                        style = Stroke(
                            width = 7.dp.toPx(),
                            cap = StrokeCap.Round,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(14.dp.toPx(), 10.dp.toPx()), 0f),
                        ),
                    )
                    drawPath(
                        route,
                        routeLine,
                        style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round),
                    )
                    drawCircle(brand.copy(alpha = 0.16f * pulse), 22.dp.toPx(), Offset(size.width * 0.37f, size.height * 0.74f))
                    drawCircle(brand, 7.dp.toPx(), Offset(size.width * 0.37f, size.height * 0.74f))
                    drawCircle(accent.copy(alpha = 0.16f * pulse), 20.dp.toPx(), Offset(size.width * 0.64f, size.height * 0.38f))
                    drawCircle(accent, 7.dp.toPx(), Offset(size.width * 0.64f, size.height * 0.38f))
                    if (mode == MapMode.Tracking) {
                        drawCircle(success.copy(alpha = 0.2f * pulse), 16.dp.toPx(), Offset(size.width * 0.30f, size.height * 0.68f))
                        drawCircle(success, 7.dp.toPx(), Offset(size.width * 0.30f, size.height * 0.68f))
                    }
                }
            }
        }

        Box(Modifier.align(Alignment.TopStart).padding(12.dp)) {
            StatusPill(
                text = when (mode) {
                    MapMode.Searching -> "Buscando · 2 km"
                    MapMode.Driver -> "En línea · Chacao"
                    MapMode.Tracking -> "En vivo · GPS"
                    MapMode.Passenger -> "Caracas · GPS"
                },
                tone = PillTone.Success,
            )
        }

        when (mode) {
            MapMode.Passenger -> {
                Text("📍", modifier = Modifier.offset(x = w * 0.35f, y = h * 0.65f))
                Text("🏁", modifier = Modifier.offset(x = w * 0.62f, y = h * 0.28f))
            }
            MapMode.Searching -> Text("📍", modifier = Modifier.offset(x = w * 0.47f, y = h * 0.43f))
            MapMode.Tracking -> {
                Text("🏍️", modifier = Modifier.offset(x = w * 0.27f, y = h * 0.60f))
                Text("📍", modifier = Modifier.offset(x = w * 0.62f, y = h * 0.28f))
            }
            MapMode.Driver -> Text("🏍️", modifier = Modifier.offset(x = w * 0.47f, y = h * 0.44f))
        }
    }
}

@Composable
fun SpacerH(dp: Int) = Spacer(Modifier.height(dp.dp))

@Composable
fun ScreenScaffold(
    centerContent: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val dark = LocalIsDarkTheme.current
    val brand = Brand
    val accent = Accent
    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Night, NightSoft, Night))),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        brand.copy(alpha = if (dark) 0.18f else 0.12f),
                        Color.Transparent,
                    ),
                    center = Offset(size.width * 0.95f, size.height * 0.03f),
                    radius = size.width * 0.85f,
                ),
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accent.copy(alpha = if (dark) 0.12f else 0.08f),
                        Color.Transparent,
                    ),
                    center = Offset(size.width * 0.02f, size.height * 0.95f),
                    radius = size.width * 0.8f,
                ),
            )
        }
        Scaffold(containerColor = Color.Transparent) { padding ->
            val base = Modifier.fillMaxSize().padding(padding).imePadding()
            if (centerContent) {
                BoxWithConstraints(base) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .heightIn(min = maxHeight),
                        verticalArrangement = Arrangement.Center,
                        content = content,
                    )
                }
            } else {
                Column(
                    base.verticalScroll(rememberScrollState()),
                    content = content,
                )
            }
        }
    }
}

/** Tarifa siempre en dólares; el cobro se deriva de la tasa BCV. */
fun formatUsd(amount: Double): String =
    "US$ " + String.format(Locale.forLanguageTag("es-VE"), "%.2f", amount)

fun formatVes(amount: Double): String =
    "Bs " + String.format(Locale.forLanguageTag("es-VE"), "%.2f", amount)

/** Etiqueta compacta: dólares primero y equivalente BCV entre paréntesis. */
fun formatFare(usd: Double, rateVes: Double): String =
    "${formatUsd(usd)} (${formatVes(usd * rateVes)})"

fun formatRate(rate: Double): String =
    String.format(Locale.forLanguageTag("es-VE"), "%.2f", rate) + " Bs/USD"
