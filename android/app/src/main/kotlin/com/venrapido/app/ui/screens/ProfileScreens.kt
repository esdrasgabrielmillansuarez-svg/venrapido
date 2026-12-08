package com.venrapido.app.ui.screens

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.venrapido.app.data.Role
import com.venrapido.app.data.UserProfile
import com.venrapido.app.data.VEHICLE_PHOTO_LABELS
import com.venrapido.app.data.formatVePhone
import com.venrapido.app.data.isValidEmail
import com.venrapido.app.data.isValidVeId
import com.venrapido.app.data.isValidVePhone
import com.venrapido.app.data.isValidVePlate
import com.venrapido.app.data.normalizeVeId
import com.venrapido.app.data.normalizeVePhone
import com.venrapido.app.data.normalizeVePlate
import com.venrapido.app.ui.components.BorderSoft
import com.venrapido.app.ui.components.Brand
import com.venrapido.app.ui.components.BrandLight
import com.venrapido.app.ui.components.Danger
import com.venrapido.app.ui.components.InfoRow
import com.venrapido.app.ui.components.Ink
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
import kotlin.math.max

/** Alta/edición de perfil por pasos: tarjetas claras, progreso y revisión final. */
@Composable
fun ProfileSetupScreen(
    role: Role,
    profile: UserProfile,
    onProfileChange: (UserProfile) -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit,
) {
    val isDriver = role == Role.Driver
    val steps = remember(isDriver) {
        if (isDriver) {
            listOf("Datos", "Fotos", "Moto", "Licencia", "Cobro")
        } else {
            listOf("Datos", "Fotos", "Revisar")
        }
    }
    var step by remember(role) { mutableStateOf(0) }
    var error by remember { mutableStateOf<String?>(null) }
    val driver = profile.driver

    fun update(transform: (UserProfile) -> UserProfile) {
        onProfileChange(transform(profile))
        error = null
    }

    fun goNext() {
        val problem = validateStep(step, profile, isDriver)
        if (problem != null) {
            error = problem
            return
        }
        error = null
        if (step < steps.lastIndex) {
            step += 1
        } else {
            val finalProblem = validateProfile(profile, isDriver)
            if (finalProblem != null) error = finalProblem else onSave()
        }
    }

    fun goPrevious() {
        error = null
        if (step > 0) step -= 1 else onBack()
    }

    ScreenScaffold {
        ScreenHeader(
            title = if (isDriver) "Perfil del mototaxista" else "Tu perfil",
            subtitle = "Paso ${step + 1} de ${steps.size} · ${steps[step]}",
            trailing = {
                StatusPill(
                    "${profile.completionPercent} % completo",
                    if (profile.completionPercent == 100) PillTone.Success else PillTone.Waiting,
                )
            },
        )
        Column(Modifier.padding(horizontal = 20.dp)) {
            StepProgress(
                steps = steps,
                current = step,
                onStepSelected = { index ->
                    if (index < step) {
                        step = index
                        error = null
                    }
                },
            )
            SpacerH(14)
            Text(
                when (step) {
                    0 -> "Empecemos por tus datos personales"
                    1 -> "Agrega las fotos obligatorias"
                    2 -> if (isDriver) "Datos y fotos de tu moto" else "Revisa antes de continuar"
                    3 -> "Licencia y documentos de respaldo"
                    else -> "Datos para cobrar y revisión final"
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Ink,
            )
            SpacerH(10)

            when (step) {
                0 -> SectionCard {
                    Text("Datos personales", fontWeight = FontWeight.Bold, color = Ink)
                    SpacerH(4)
                    Text(
                        "Tal como aparecen en tu documento. El teléfono externo es opcional.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted,
                    )
                    SpacerH(8)
                    ProfileField(
                        label = "Nombre y apellido",
                        value = profile.fullName,
                        onChange = { value -> update { current -> current.copy(fullName = value) } },
                    )
                    ProfileField(
                        label = "Cédula (V-12345678)",
                        value = profile.idNumber,
                        onChange = { value -> update { current -> current.copy(idNumber = normalizeVeId(value)) } },
                    )
                    ProfileField(
                        label = "Teléfono principal",
                        value = profile.phone,
                        onChange = { value -> update { current -> current.copy(phone = normalizeVePhone(value)) } },
                        keyboardType = KeyboardType.Phone,
                    )
                    ProfileField(
                        label = "Teléfono externo / WhatsApp",
                        value = profile.alternatePhone,
                        onChange = { value ->
                            update { current -> current.copy(alternatePhone = normalizeVePhone(value)) }
                        },
                        keyboardType = KeyboardType.Phone,
                    )
                    ProfileField(
                        label = "Correo",
                        value = profile.email,
                        onChange = { value -> update { current -> current.copy(email = value) } },
                        keyboardType = KeyboardType.Email,
                    )
                    ProfileField(
                        label = "Dirección",
                        value = profile.address,
                        onChange = { value -> update { current -> current.copy(address = value) } },
                    )
                }

                1 -> SectionCard {
                    Text("Identificación", fontWeight = FontWeight.Bold, color = Ink)
                    SpacerH(4)
                    Text(
                        "Selecciona imágenes desde tu galería. En la demo se guardan solo en este dispositivo.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted,
                    )
                    SpacerH(8)
                    PhotoField("Foto de perfil", profile.photoUri) { uri ->
                        update { current -> current.copy(photoUri = uri) }
                    }
                    PhotoField("Cédula · frente", profile.idFrontUri) { uri ->
                        update { current -> current.copy(idFrontUri = uri) }
                    }
                    PhotoField("Cédula · reverso", profile.idBackUri) { uri ->
                        update { current -> current.copy(idBackUri = uri) }
                    }
                }

                2 -> if (isDriver && driver != null) {
                    SectionCard {
                        Text("Vehículo", fontWeight = FontWeight.Bold, color = Ink)
                        SpacerH(8)
                        ProfileField(
                            label = "Placa",
                            value = driver.plate,
                            onChange = { value ->
                                update { current -> current.withDriver { it.copy(plate = normalizeVePlate(value)) } }
                            },
                        )
                        ProfileField(
                            label = "Marca",
                            value = driver.brand,
                            onChange = { value ->
                                update { current -> current.withDriver { it.copy(brand = value) } }
                            },
                        )
                        ProfileField(
                            label = "Modelo",
                            value = driver.model,
                            onChange = { value ->
                                update { current -> current.withDriver { it.copy(model = value) } }
                            },
                        )
                        ProfileField(
                            label = "Color",
                            value = driver.color,
                            onChange = { value ->
                                update { current -> current.withDriver { it.copy(color = value) } }
                            },
                        )
                        ProfileField(
                            label = "Año",
                            value = driver.year,
                            onChange = { value ->
                                update { current ->
                                    current.withDriver { it.copy(year = value.filter(Char::isDigit).take(4)) }
                                }
                            },
                            keyboardType = KeyboardType.Number,
                        )
                    }
                    SpacerH(10)
                    SectionCard {
                        Text("Fotos del vehículo", fontWeight = FontWeight.Bold, color = Ink)
                        SpacerH(4)
                        Text(
                            "Las 4 son obligatorias para que el pasajero pueda identificarte.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Muted,
                        )
                        SpacerH(8)
                        VEHICLE_PHOTO_LABELS.forEachIndexed { index, label ->
                            PhotoField(
                                label,
                                driver.vehiclePhotoUris.getOrNull(index)?.takeIf { it.isNotBlank() },
                            ) { uri -> update { current -> current.withVehiclePhoto(index, uri) } }
                        }
                    }
                } else {
                    ReviewCard(profile, isDriver = false)
                }

                3 -> if (isDriver && driver != null) {
                    SectionCard {
                        Text("Credenciales del conductor", fontWeight = FontWeight.Bold, color = Ink)
                        SpacerH(8)
                        ProfileField(
                            label = "N.º de licencia",
                            value = driver.licenseNumber,
                            onChange = { value ->
                                update { current -> current.withDriver { it.copy(licenseNumber = value) } }
                            },
                        )
                        ProfileField(
                            label = "Grado de licencia",
                            value = driver.licenseCategory,
                            onChange = { value ->
                                update { current -> current.withDriver { it.copy(licenseCategory = value) } }
                            },
                        )
                        ProfileField(
                            label = "Vencimiento licencia",
                            value = driver.licenseExpiry,
                            onChange = { value ->
                                update { current -> current.withDriver { it.copy(licenseExpiry = value) } }
                            },
                        )
                        PhotoField("Foto de la licencia", driver.licensePhotoUri) { uri ->
                            update { current -> current.withDriver { it.copy(licensePhotoUri = uri) } }
                        }
                        SpacerH(6)
                        ProfileField(
                            label = "Póliza de responsabilidad",
                            value = driver.insurancePolicy,
                            onChange = { value ->
                                update { current -> current.withDriver { it.copy(insurancePolicy = value) } }
                            },
                        )
                        ProfileField(
                            label = "Revisión técnica",
                            value = driver.technicalReview,
                            onChange = { value ->
                                update { current -> current.withDriver { it.copy(technicalReview = value) } }
                            },
                        )
                    }
                } else {
                    Unit
                }

                4 -> if (isDriver && driver != null) {
                    SectionCard {
                        Text("Datos para cobros", fontWeight = FontWeight.Bold, color = Ink)
                        SpacerH(4)
                        Text(
                            "Estos datos solo se muestran en tu perfil y en la conciliación.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Muted,
                        )
                        SpacerH(8)
                        ProfileField(
                            label = "RIF",
                            value = driver.rif,
                            onChange = { value ->
                                update { current -> current.withDriver { it.copy(rif = value) } }
                            },
                        )
                        ProfileField(
                            label = "Banco",
                            value = driver.bank,
                            onChange = { value ->
                                update { current -> current.withDriver { it.copy(bank = value) } }
                            },
                        )
                        ProfileField(
                            label = "N.º de cuenta",
                            value = driver.accountNumber,
                            onChange = { value ->
                                update { current -> current.withDriver { it.copy(accountNumber = value) } }
                            },
                        )
                    }
                    SpacerH(10)
                    ReviewCard(profile, isDriver = true)
                } else {
                    Unit
                }

                else -> Unit
            }

            SpacerH(16)
            error?.let {
                ValidationMessage(it)
                SpacerH(10)
            }
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(Modifier.weight(1f)) {
                    SecondaryButton(if (step == 0) "Volver" else "Atrás", ::goPrevious)
                }
                Box(Modifier.weight(1.25f)) {
                    PrimaryButton(
                        if (step == steps.lastIndex) "Guardar y continuar" else "Siguiente",
                        ::goNext,
                    )
                }
            }
            SpacerH(12)
        }
    }
}

/** Vista del perfil. El cliente solo ve los documentos; el titular ve y edita todo. */
@Composable
fun ProfileDetailScreen(
    role: Role,
    profile: UserProfile,
    onBack: () -> Unit,
    onEdit: (() -> Unit)? = null,
    isClientView: Boolean = false,
) {
    val isDriver = role == Role.Driver
    val driver = profile.driver

    ScreenScaffold {
        ScreenHeader(
            title = if (isDriver) "Perfil del conductor" else "Perfil del pasajero",
            subtitle = "Datos verificados de VenRapido",
            trailing = {
                StatusPill(
                    if (profile.isComplete) "Completo" else "Incompleto",
                    if (profile.isComplete) PillTone.Success else PillTone.Waiting,
                )
            },
        )
        if (isClientView) {
            Column(Modifier.padding(horizontal = 20.dp)) {
                SectionCard {
                    Text("Documentos verificados", fontWeight = FontWeight.Bold, color = Ink)
                    SpacerH(4)
                    Text(
                        "Como cliente solo ves los documentos de identidad del perfil.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted,
                    )
                    SpacerH(6)
                    Text("${profile.fullName} · ${profile.idNumber}", color = Ink)
                    SpacerH(10)
                    Text("Cédula", fontWeight = FontWeight.Bold, color = Ink)
                    SpacerH(8)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(Modifier.weight(1f)) {
                            PhotoPreview(profile.idFrontUri, "Cédula frente", Modifier.fillMaxWidth().height(110.dp))
                        }
                        Box(Modifier.weight(1f)) {
                            PhotoPreview(profile.idBackUri, "Cédula reverso", Modifier.fillMaxWidth().height(110.dp))
                        }
                    }
                    if (isDriver && driver != null) {
                        SpacerH(12)
                        Text("Licencia de conducir", fontWeight = FontWeight.Bold, color = Ink)
                        SpacerH(8)
                        PhotoPreview(
                            driver.licensePhotoUri,
                            "Licencia",
                            Modifier.fillMaxWidth().height(120.dp),
                        )
                    }
                }
                SpacerH(16)
                SecondaryButton("Volver", onBack)
            }
        }
        return@ScreenScaffold
        Column(Modifier.padding(horizontal = 20.dp)) {
            SectionCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PhotoPreview(profile.photoUri, "Foto de perfil", Modifier.size(72.dp))
                    Spacer(Modifier.padding(horizontal = 12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(profile.fullName, fontWeight = FontWeight.Bold, color = Ink)
                        Text(profile.idNumber, style = MaterialTheme.typography.bodySmall, color = Muted)
                        StatusPill(
                            when {
                                !profile.isComplete -> "Datos pendientes"
                                isDriver -> "Conductor verificado"
                                else -> "Pasajero registrado"
                            },
                            if (profile.isComplete) PillTone.Brand else PillTone.Waiting,
                        )
                    }
                }
                SpacerH(10)
                InfoRow("Cédula", profile.idNumber)
                InfoRow("Teléfono", formatVePhone(profile.phone))
                InfoRow("Teléfono externo", formatVePhone(profile.alternatePhone))
                InfoRow("Correo", profile.email)
                InfoRow("Dirección", profile.address)
            }
            SpacerH(10)
            SectionCard {
                Text("Identificación", fontWeight = FontWeight.Bold, color = Ink)
                SpacerH(8)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(Modifier.weight(1f)) {
                        PhotoPreview(profile.idFrontUri, "Cédula frente", Modifier.fillMaxWidth().height(96.dp))
                    }
                    Box(Modifier.weight(1f)) {
                        PhotoPreview(profile.idBackUri, "Cédula reverso", Modifier.fillMaxWidth().height(96.dp))
                    }
                }
            }

            if (isDriver && driver != null) {
                SpacerH(10)
                SectionCard {
                    Text("Vehículo", fontWeight = FontWeight.Bold, color = Ink)
                    SpacerH(8)
                    InfoRow("Placa", driver.plate)
                    InfoRow("Marca", driver.brand)
                    InfoRow("Modelo", driver.model)
                    InfoRow("Color", driver.color)
                    InfoRow("Año", driver.year)
                    SpacerH(10)
                    Text("Fotos del vehículo", fontWeight = FontWeight.Bold, color = Ink)
                    SpacerH(8)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        VEHICLE_PHOTO_LABELS.forEachIndexed { index, label ->
                            Box(Modifier.weight(1f)) {
                                PhotoPreview(
                                    driver.vehiclePhotoUris.getOrNull(index)?.takeIf { it.isNotBlank() },
                                    label,
                                    Modifier.fillMaxWidth().height(74.dp),
                                )
                            }
                        }
                    }
                    SpacerH(4)
                    Text(
                        VEHICLE_PHOTO_LABELS.joinToString(" · "),
                        style = MaterialTheme.typography.labelSmall,
                        color = Muted,
                    )
                }
                SpacerH(10)
                SectionCard {
                    Text("Credenciales", fontWeight = FontWeight.Bold, color = Ink)
                    SpacerH(8)
                    InfoRow("Licencia N.º", driver.licenseNumber)
                    InfoRow("Grado", driver.licenseCategory)
                    InfoRow("Vencimiento", driver.licenseExpiry)
                    InfoRow("Póliza", driver.insurancePolicy)
                    InfoRow("Revisión técnica", driver.technicalReview)
                    SpacerH(8)
                    PhotoPreview(
                        driver.licensePhotoUri,
                        "Licencia",
                        Modifier.fillMaxWidth().height(110.dp),
                    )
                }
                SpacerH(10)
                SectionCard {
                    Text("Datos de cobro", fontWeight = FontWeight.Bold, color = Ink)
                    SpacerH(8)
                    InfoRow("RIF", driver.rif)
                    InfoRow("Banco", driver.bank)
                    InfoRow("Cuenta", driver.accountNumber)
                }
            }

            SpacerH(16)
            if (onEdit != null) PrimaryButton("Editar perfil", onEdit)
            SpacerH(8)
            SecondaryButton("Volver", onBack)
        }
    }
}

@Composable
private fun StepProgress(
    steps: List<String>,
    current: Int,
    onStepSelected: (Int) -> Unit,
) {
    Column {
        Row(
            Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(BorderSoft.copy(alpha = 0.35f)),
        ) {
            Box(
                Modifier
                    .fillMaxWidth((current + 1).toFloat() / steps.size)
                    .background(Brand),
            )
        }
        SpacerH(10)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            steps.forEachIndexed { index, label ->
                val done = index < current
                val active = index == current
                val bg = when {
                    active -> Brand
                    done -> Success.copy(alpha = 0.18f)
                    else -> Panel.copy(alpha = 0.55f)
                }
                val fg = when {
                    active -> Color.White
                    done -> Success
                    else -> Muted
                }
                Box(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(bg)
                        .border(
                            1.dp,
                            if (active) Brand else BorderSoft.copy(alpha = 0.6f),
                            RoundedCornerShape(12.dp),
                        )
                        .clickable(enabled = done) { onStepSelected(index) }
                        .padding(vertical = 8.dp, horizontal = 3.dp),
                    Alignment.Center,
                ) {
                    Text(
                        if (done) "✓ $label" else label,
                        color = fg,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Bold,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun ReviewCard(profile: UserProfile, isDriver: Boolean) {
    val driver = profile.driver
    val photoCount = listOf(profile.photoUri, profile.idFrontUri, profile.idBackUri).count { it != null }
    SectionCard {
        Text("Revisión final", fontWeight = FontWeight.Bold, color = Ink)
        SpacerH(4)
        Text(
            "Confirma que los datos y las fotos sean correctos antes de guardar.",
            style = MaterialTheme.typography.bodySmall,
            color = Muted,
        )
        SpacerH(10)
        InfoRow("Nombre", profile.fullName)
        InfoRow("Cédula", profile.idNumber)
        InfoRow("Teléfono", formatVePhone(profile.phone))
        InfoRow("Teléfono externo", formatVePhone(profile.alternatePhone))
        InfoRow("Correo", profile.email)
        InfoRow("Fotos personales", "$photoCount/3")
        if (isDriver && driver != null) {
            InfoRow("Placa", driver.plate.ifBlank { "Pendiente" })
            InfoRow(
                "Vehículo",
                listOf(driver.brand, driver.model).filter { it.isNotBlank() }.joinToString(" ")
                    .ifBlank { "Pendiente" },
            )
            InfoRow(
                "Fotos del vehículo",
                "${driver.vehiclePhotoUris.count { it.isNotBlank() }}/4",
            )
            InfoRow("Licencia", driver.licenseNumber.ifBlank { "Pendiente" })
            InfoRow(
                "Datos de cobro",
                if (listOf(driver.rif, driver.bank, driver.accountNumber).all { it.isNotBlank() }) {
                    "Listos"
                } else {
                    "Pendientes"
                },
            )
        }
        SpacerH(10)
        StatusPill(
            if (profile.isComplete) "Listo para guardar" else "Faltan datos por completar",
            if (profile.isComplete) PillTone.Success else PillTone.Waiting,
        )
    }
}

@Composable
private fun ValidationMessage(message: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Danger.copy(alpha = 0.10f))
            .border(1.dp, Danger.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
            .padding(12.dp),
    ) {
        Text("⚠️ $message", style = MaterialTheme.typography.bodySmall, color = Danger)
    }
}

@Composable
private fun ProfileField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    keyboardType: KeyboardType = KeyboardType.Text,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
    )
}

@Composable
private fun PhotoField(label: String, uri: String?, onPick: (String?) -> Unit) {
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { picked ->
        onPick(picked?.toString())
    }
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Panel.copy(alpha = 0.55f))
            .border(1.dp, BorderSoft.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PhotoPreview(uri, label, Modifier.size(58.dp))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(label, fontWeight = FontWeight.Bold, color = Ink)
            Text(
                if (uri == null) "Pendiente de cargar" else "Foto cargada ✓",
                style = MaterialTheme.typography.labelSmall,
                color = if (uri == null) Danger else Success,
            )
            TextButton(onClick = { launcher.launch("image/*") }) {
                Text(if (uri == null) "Cargar foto" else "Cambiar foto", color = BrandLight)
            }
        }
    }
}

@Composable
private fun PhotoPreview(uri: String?, label: String, modifier: Modifier = Modifier) {
    val bitmap = rememberDecodedBitmap(uri)
    Box(
        modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Panel)
            .border(1.dp, BorderSoft, RoundedCornerShape(12.dp)),
        Alignment.Center,
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = label,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Text("📷", fontSize = 20.sp)
        }
    }
}

@Composable
private fun rememberDecodedBitmap(uriString: String?): ImageBitmap? {
    val context = LocalContext.current
    return remember(uriString) {
        if (uriString.isNullOrBlank()) {
            null
        } else {
            val uri = Uri.parse(uriString)
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            }
            val sample = max(1, max(bounds.outWidth / 600, bounds.outHeight / 600))
            fun decode(factor: Int): ImageBitmap? =
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(
                        stream,
                        null,
                        BitmapFactory.Options().apply { inSampleSize = factor },
                    )?.asImageBitmap()
                }
            decode(sample) ?: decode(4)
        }
    }
}

private fun validateStep(step: Int, profile: UserProfile, isDriver: Boolean): String? =
    when (step) {
        0 -> validatePersonal(profile)
        1 -> validatePhotos(profile)
        2 -> if (isDriver) validateVehicle(profile) else null
        3 -> if (isDriver) validateCredentials(profile) else null
        4 -> if (isDriver) validatePayout(profile) else null
        else -> null
    }

private fun validatePersonal(profile: UserProfile): String? = when {
    profile.fullName.isBlank() -> "Escribe tu nombre y apellido."
    !isValidVeId(profile.idNumber) -> "La cédula debe ser V-12345678 o E-123456789."
    !isValidVePhone(profile.phone) -> "El teléfono principal debe ser venezolano (0414...)."
    profile.alternatePhone.isNotBlank() && !isValidVePhone(profile.alternatePhone) ->
        "El teléfono externo debe ser venezolano o dejarse vacío."
    !isValidEmail(profile.email) -> "Escribe un correo válido."
    profile.address.isBlank() -> "Escribe tu dirección."
    else -> null
}

private fun validatePhotos(profile: UserProfile): String? = when {
    profile.photoUri == null -> "Carga tu foto de perfil."
    profile.idFrontUri == null -> "Carga la foto del frente de la cédula."
    profile.idBackUri == null -> "Carga la foto del reverso de la cédula."
    else -> null
}

private fun validateVehicle(profile: UserProfile): String? {
    val driver = profile.driver ?: return "Faltan los datos del mototaxista."
    return when {
        !isValidVePlate(driver.plate) -> "La placa debe ser ABC-123 o AB123CD."
        listOf(driver.brand, driver.model, driver.color, driver.year).any { it.isBlank() } ->
            "Completa marca, modelo, color y año del vehículo."
        VEHICLE_PHOTO_LABELS.indices.any { index ->
            driver.vehiclePhotoUris.getOrNull(index).isNullOrBlank()
        } -> "Carga las 4 fotos del vehículo: frente, posterior, placa e interior."
        else -> null
    }
}

private fun validateCredentials(profile: UserProfile): String? {
    val driver = profile.driver ?: return "Faltan los datos del mototaxista."
    return when {
        listOf(
            driver.licenseNumber, driver.licenseCategory, driver.licenseExpiry,
            driver.insurancePolicy, driver.technicalReview,
        ).any { it.isBlank() } -> "Completa la licencia, la póliza y la revisión técnica."
        driver.licensePhotoUri == null -> "Carga la foto de la licencia."
        else -> null
    }
}

private fun validatePayout(profile: UserProfile): String? {
    val driver = profile.driver ?: return "Faltan los datos del mototaxista."
    return if (listOf(driver.rif, driver.bank, driver.accountNumber).any { it.isBlank() }) {
        "Completa RIF, banco y número de cuenta para cobrar."
    } else {
        null
    }
}

private fun validateProfile(profile: UserProfile, isDriver: Boolean): String? =
    validatePersonal(profile)
        ?: validatePhotos(profile)
        ?: if (isDriver) {
            validateVehicle(profile) ?: validateCredentials(profile) ?: validatePayout(profile)
        } else {
            null
        }
