package com.venrapido.app.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.venrapido.app.data.DemoDriverProfile
import com.venrapido.app.data.DemoPassengerProfile
import com.venrapido.app.data.DemoRate
import com.venrapido.app.data.DemoRide
import com.venrapido.app.data.PaymentMethod
import com.venrapido.app.data.Role
import com.venrapido.app.ui.theme.VenRapidoTheme

@Preview(showBackground = true, showSystemUi = true, widthDp = 390, heightDp = 844, name = "Login")
@Composable
private fun LoginPreview() {
    VenRapidoTheme {
        LoginScreen(phone = "04141234567", onPhoneChange = {}, onSendOtp = {})
    }
}

@Preview(showBackground = true, showSystemUi = true, widthDp = 390, heightDp = 844, name = "Role")
@Composable
private fun RolePreview() {
    VenRapidoTheme { RoleScreen(role = Role.Passenger, onRoleChange = {}, onContinue = {}) }
}

@Preview(showBackground = true, showSystemUi = true, widthDp = 390, heightDp = 844, name = "Passenger home")
@Composable
private fun PassengerHomePreview() {
    VenRapidoTheme {
        PassengerHomeScreen(rate = DemoRate, onQuote = {}, onRequest = {}, onHistory = {})
    }
}

@Preview(showBackground = true, showSystemUi = true, widthDp = 390, heightDp = 844, name = "Tracking")
@Composable
private fun TrackingPreview() {
    VenRapidoTheme {
        TrackingScreen(paymentStatus = null, onArrived = {}, onChat = {}, onCancel = {})
    }
}

@Preview(showBackground = true, showSystemUi = true, widthDp = 390, heightDp = 844, name = "Payment")
@Composable
private fun PaymentPreview() {
    VenRapidoTheme {
        PaymentScreen(
            rideId = DemoRide.id,
            amount = DemoRide.fareVes,
            rate = DemoRate,
            method = PaymentMethod.PagoMovil,
            onMethodChange = {},
            reference = "12345678",
            onReferenceChange = {},
            providerName = "Mock · listo para Pabilo/VEX Pay",
            isVerifying = false,
            result = null,
            onVerify = {},
            onBack = {},
            onRate = {},
            onReceipt = {},
            onHistory = {},
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, widthDp = 390, heightDp = 844, name = "Receipt")
@Composable
private fun ReceiptPreview() {
    VenRapidoTheme {
        ReceiptScreen(
            ride = DemoRide,
            method = PaymentMethod.PagoMovil,
            reference = "12345678",
            onRate = {},
            onBack = {},
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, widthDp = 390, heightDp = 844, name = "Driver home")
@Composable
private fun DriverHomePreview() {
    VenRapidoTheme { DriverHomeScreen(onOffer = {}, onHistory = {}) }
}

@Preview(showBackground = true, showSystemUi = true, widthDp = 390, heightDp = 844, name = "Driver earnings")
@Composable
private fun DriverEarningsPreview() {
    VenRapidoTheme { DriverEarningsScreen(onHome = {}) }
}

@Preview(showBackground = true, showSystemUi = true, widthDp = 390, heightDp = 844, name = "Profile setup")
@Composable
private fun ProfileSetupPreview() {
    VenRapidoTheme {
        ProfileSetupScreen(
            role = Role.Driver,
            profile = DemoDriverProfile,
            onProfileChange = {},
            onSave = {},
            onBack = {},
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, widthDp = 390, heightDp = 844, name = "Driver full profile")
@Composable
private fun DriverProfilePreview() {
    VenRapidoTheme {
        ProfileDetailScreen(
            role = Role.Driver,
            profile = DemoDriverProfile,
            onBack = {},
            onEdit = {},
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, widthDp = 390, heightDp = 844, name = "Passenger full profile")
@Composable
private fun PassengerProfilePreview() {
    VenRapidoTheme {
        ProfileDetailScreen(
            role = Role.Passenger,
            profile = DemoPassengerProfile,
            onBack = {},
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, widthDp = 390, heightDp = 844, name = "Driver profile · client view")
@Composable
private fun DriverProfileClientPreview() {
    VenRapidoTheme {
        ProfileDetailScreen(
            role = Role.Driver,
            profile = DemoDriverProfile,
            onBack = {},
            isClientView = true,
        )
    }
}
