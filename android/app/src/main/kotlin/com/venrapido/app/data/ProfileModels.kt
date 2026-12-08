package com.venrapido.app.data

/** Etiquetas de las fotos obligatorias del vehículo. */
val VEHICLE_PHOTO_LABELS = listOf("Frente", "Posterior", "Placa", "Interior")

/** Datos del conductor; se muestran también en la app del pasajero antes del viaje. */
data class DriverProfileData(
    val plate: String = "",
    val brand: String = "",
    val model: String = "",
    val color: String = "",
    val year: String = "",
    val vehiclePhotoUris: List<String> = emptyList(),
    val licenseNumber: String = "",
    val licenseCategory: String = "",
    val licenseExpiry: String = "",
    val licensePhotoUri: String? = null,
    val insurancePolicy: String = "",
    val technicalReview: String = "",
    val rif: String = "",
    val bank: String = "",
    val accountNumber: String = "",
)

/** Perfil de pasajero o conductor. Las fotos se guardan como URI local en la demo. */
data class UserProfile(
    val fullName: String = "",
    val idNumber: String = "",
    val phone: String = "",
    val email: String = "",
    val address: String = "",
    val alternatePhone: String = "",
    val photoUri: String? = null,
    val idFrontUri: String? = null,
    val idBackUri: String? = null,
    val driver: DriverProfileData? = null,
) {
    val isComplete: Boolean
        get() = listOf(
            fullName, idNumber, phone, email, address,
        ).all { it.isNotBlank() } && photoUri != null && idFrontUri != null && idBackUri != null &&
            isValidVeId(idNumber) && isValidVePhone(phone) &&
            (driver == null || driver.isComplete)

    val completionPercent: Int
        get() {
            val base = listOf(
                fullName, idNumber, phone, email, address, alternatePhone,
            ).count { it.isNotBlank() } + listOf(photoUri, idFrontUri, idBackUri).count { it != null }
            val totalBase = 9
            val driverFields = driver?.completionCount ?: 0
            val driverTotal = if (driver != null) DRIVER_PROFILE_FIELDS else 0
            return ((base + driverFields) * 100) / (totalBase + driverTotal)
        }

    fun withVehiclePhoto(index: Int, uri: String?): UserProfile {
        val data = driver ?: return this
        val updated = data.vehiclePhotoUris.toMutableList()
        while (updated.size <= index) updated.add("")
        updated[index] = uri ?: ""
        return copy(driver = data.copy(vehiclePhotoUris = updated))
    }

    fun withDriver(transform: (DriverProfileData) -> DriverProfileData): UserProfile =
        if (driver == null) this else copy(driver = transform(driver))
}

const val VEHICLE_PHOTO_SLOTS = 4
private const val DRIVER_PROFILE_FIELDS = 18

private val DriverProfileData.completionCount: Int
    get() = listOf(
        plate, brand, model, color, year, licenseNumber, licenseCategory, licenseExpiry,
        insurancePolicy, technicalReview, rif, bank, accountNumber,
    ).count { it.isNotBlank() } + listOf(licensePhotoUri).count { it != null } +
        VEHICLE_PHOTO_LABELS.indices.count { index ->
            vehiclePhotoUris.getOrNull(index)?.isNotBlank() == true
        }

private val DriverProfileData.isComplete: Boolean
    get() = completionCount == DRIVER_PROFILE_FIELDS && isValidVePlate(plate)

val DemoPassengerProfile = UserProfile(
    fullName = "María Rodríguez",
    idNumber = "V-18.456.789",
    phone = "04141234567",
    email = "maria@example.com",
    address = "Av. Francisco de Miranda, Chacao",
    alternatePhone = "04241234567",
)

val DemoDriverProfile = UserProfile(
    fullName = "José Mendoza",
    idNumber = "V-12.345.678",
    phone = "04162345678",
    email = "jose@example.com",
    address = "Los Palos Grandes, Caracas",
    alternatePhone = "04242345678",
    driver = DriverProfileData(
        plate = "ABC-123",
        brand = "Yamaha",
        model = "YBR 125",
        color = "Rojo",
        year = "2023",
        licenseNumber = "L-987654",
        licenseCategory = "2.º grado",
        licenseExpiry = "12/2027",
        insurancePolicy = "PÓLIZA-2026-114",
        technicalReview = "Vigente hasta 04/2027",
        rif = "J-12345678-9",
        bank = "Banesco",
        accountNumber = "0134 0000 0000 4821",
    ),
)

/** Cédula venezolana: V-12345678 o E-123456789 (sin espacios). */
fun normalizeVeId(input: String): String {
    val cleaned = input.uppercase().replace(Regex("[^VE0-9]"), "")
    return when {
        cleaned.startsWith("V") || cleaned.startsWith("E") -> {
            val prefix = cleaned.take(1)
            "$prefix-${cleaned.drop(1).take(9)}"
        }
        cleaned.isNotBlank() -> "V-$cleaned"
        else -> ""
    }
}

fun isValidVeId(input: String): Boolean =
    Regex("^[VE]-\\d{8,9}$").matches(normalizeVeId(input))

/** Placa venezolana: ABC-123 o AB123CD. */
fun normalizeVePlate(input: String): String {
    val cleaned = input.uppercase().replace(Regex("[^A-Z0-9]"), "").take(7)
    return when {
        Regex("^[A-Z]{3}\\d{3}$").matches(cleaned) -> "${cleaned.take(3)}-${cleaned.drop(3)}"
        Regex("^[A-Z]{2}\\d{3}[A-Z]{2}$").matches(cleaned) -> cleaned
        else -> cleaned
    }
}

fun isValidVePlate(input: String): Boolean {
    val value = normalizeVePlate(input)
    return Regex("^[A-Z]{3}-\\d{3}$").matches(value) || Regex("^[A-Z]{2}\\d{3}[A-Z]{2}$").matches(value)
}

fun isValidEmail(value: String): Boolean =
    Regex("^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}$", RegexOption.IGNORE_CASE).matches(value.trim())
