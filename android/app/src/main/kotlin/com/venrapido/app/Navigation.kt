package com.venrapido.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.venrapido.app.data.DemoDriverProfile
import com.venrapido.app.data.DemoDriverWallet
import com.venrapido.app.data.DemoPassengerProfile
import com.venrapido.app.data.DemoRate
import com.venrapido.app.data.DemoRide
import com.venrapido.app.data.MockPaymentAdapter
import com.venrapido.app.data.PaymentMethod
import com.venrapido.app.data.Role as UserRole
import com.venrapido.app.data.VerificationResult
import com.venrapido.app.ui.screens.ChatScreen
import com.venrapido.app.ui.screens.DriverActiveScreen
import com.venrapido.app.ui.screens.DriverEarningsScreen
import com.venrapido.app.ui.screens.DriverHomeScreen
import com.venrapido.app.ui.screens.DriverOfferScreen
import com.venrapido.app.ui.screens.HistoryScreen
import com.venrapido.app.ui.screens.LoginScreen
import com.venrapido.app.ui.screens.OtpScreen
import com.venrapido.app.ui.screens.PassengerHomeScreen
import com.venrapido.app.ui.screens.PaymentScreen
import com.venrapido.app.ui.screens.ProfileDetailScreen
import com.venrapido.app.ui.screens.ProfileSetupScreen
import com.venrapido.app.ui.screens.QuoteScreen
import com.venrapido.app.ui.screens.RateScreen
import com.venrapido.app.ui.screens.ReceiptScreen
import com.venrapido.app.ui.screens.RoleScreen
import com.venrapido.app.ui.screens.SearchingScreen
import com.venrapido.app.ui.screens.TrackingScreen
import com.venrapido.app.ui.screens.WalletScreen
import java.text.SimpleDateFormat
import java.util.Locale
import kotlinx.coroutines.launch

private const val DEMO_OTP = "428163"

@Composable
fun MainNavigation() {
    val backStack = rememberNavBackStack(Login)
    var role by remember { mutableStateOf(UserRole.Passenger) }
    var phone by remember { mutableStateOf("") }
    var otp by remember { mutableStateOf("") }
    var otpError by remember { mutableStateOf<String?>(null) }
    var paymentMethod by remember { mutableStateOf(PaymentMethod.PagoMovil) }
    var paymentReference by remember { mutableStateOf("") }
    var verification by remember { mutableStateOf<VerificationResult?>(null) }
    var isVerifying by remember { mutableStateOf(false) }
    var rate by remember { mutableStateOf(DemoRate) }
    var currentRide by remember { mutableStateOf(DemoRide) }
    var passengerProfile by remember { mutableStateOf(DemoPassengerProfile) }
    var driverProfile by remember { mutableStateOf(DemoDriverProfile) }
    var driverWallet by remember { mutableStateOf(DemoDriverWallet) }
    val paymentAdapter = remember { MockPaymentAdapter() }
    val scope = rememberCoroutineScope()

    fun go(key: NavKey) {
        if (backStack.lastOrNull() != key) backStack.add(key)
    }

    fun back() {
        backStack.removeLastOrNull()
    }

    fun resetTo(key: NavKey) {
        backStack.clear()
        backStack.add(key)
    }

    fun refreshRate() {
        val now = System.currentTimeMillis()
        rate = rate.copy(
            fetchedAt = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.forLanguageTag("es-VE")).format(now),
            expiresAtMillis = now + 10 * 60 * 1000L,
        )
    }

    fun verifyPayment() {
        if (isVerifying) return
        scope.launch {
            isVerifying = true
            verification = paymentAdapter.verify(
                rideId = currentRide.id,
                reference = paymentReference,
                amount = currentRide.fareUsd * rate.rateVes,
                method = paymentMethod,
            )
            isVerifying = false
            if (verification?.isPaid == true) go(Receipt)
        }
    }

    fun homeForRole() {
        resetTo(if (role == UserRole.Driver) DriverHome else PassengerHome)
    }

    NavDisplay(
        backStack = backStack,
        onBack = { back() },
        entryProvider = entryProvider {
            entry<Login> {
                LoginScreen(
                    phone = phone,
                    onPhoneChange = {
                        phone = it
                        otpError = null
                    },
                    onSendOtp = {
                        otp = ""
                        otpError = null
                        go(Otp)
                    },
                )
            }
            entry<Otp> {
                OtpScreen(
                    phone = phone,
                    code = otp,
                    error = otpError,
                    onCodeChange = {
                        otp = it
                        otpError = null
                    },
                    onBack = { back() },
                    onVerified = {
                        val accepted = BuildConfig.DEBUG && otp == DEMO_OTP
                        if (accepted) {
                            otpError = null
                            passengerProfile = passengerProfile.copy(phone = phone)
                            driverProfile = driverProfile.copy(phone = phone)
                            go(Role)
                        } else {
                            otpError = if (BuildConfig.DEBUG) {
                                "Código incorrecto. Usa el código demo 428163."
                            } else {
                                "No pudimos validar el código. Revisa e intenta de nuevo."
                            }
                        }
                    },
                    onResend = {
                        otp = ""
                        otpError = null
                    },
                )
            }
            entry<Role> {
                RoleScreen(
                    role = role,
                    onRoleChange = { role = it },
                    onContinue = { go(ProfileSetup) },
                )
            }
            entry<ProfileSetup> {
                ProfileSetupScreen(
                    role = role,
                    profile = if (role == UserRole.Driver) driverProfile else passengerProfile,
                    onProfileChange = { updated ->
                        if (role == UserRole.Driver) driverProfile = updated else passengerProfile = updated
                    },
                    onSave = { homeForRole() },
                    onBack = { back() },
                )
            }
            entry<ProfileDetail> { key ->
                ProfileDetailScreen(
                    role = key.role,
                    profile = if (key.role == UserRole.Driver) driverProfile else passengerProfile,
                    onBack = { back() },
                    onEdit = if (key.role == role) {
                        {
                            role = key.role
                            go(ProfileSetup)
                        }
                    } else {
                        null
                    },
                    isClientView = key.role != role,
                )
            }
            entry<PassengerHome> {
                PassengerHomeScreen(
                    rate = rate,
                    ride = currentRide.copy(rate = rate),
                    onQuote = { go(Quote) },
                    onRequest = { go(Searching) },
                    onHistory = { go(History) },
                    onRefreshRate = { refreshRate() },
                    onProfile = { go(ProfileDetail(UserRole.Passenger)) },
                )
            }
            entry<Quote> {
                QuoteScreen(
                    rate = rate,
                    ride = currentRide.copy(rate = rate),
                    onDistanceChange = { km -> currentRide = currentRide.withDistanceKm(km) },
                    onBack = { back() },
                    onRequest = { go(Searching) },
                    onRefreshRate = { refreshRate() },
                )
            }
            entry<Searching> {
                SearchingScreen(
                    onAccepted = { go(Tracking) },
                    onCancel = { back() },
                )
            }
            entry<Tracking> {
                TrackingScreen(
                    paymentStatus = verification,
                    onArrived = {
                        verification = null
                        paymentReference = ""
                        go(Payment)
                    },
                    onChat = { go(Chat) },
                    onCancel = { resetTo(PassengerHome) },
                    ride = currentRide.copy(rate = rate),
                    driver = driverProfile,
                    onDriverProfile = { go(ProfileDetail(UserRole.Driver)) },
                )
            }
            entry<Payment> {
                PaymentScreen(
                    rideId = currentRide.id,
                    amount = currentRide.fareUsd * rate.rateVes,
                    rate = rate,
                    method = paymentMethod,
                    onMethodChange = {
                        paymentMethod = it
                        verification = null
                        paymentReference = ""
                    },
                    reference = paymentReference,
                    onReferenceChange = { paymentReference = it },
                    providerName = paymentAdapter.capabilities.providerName,
                    isVerifying = isVerifying,
                    result = verification,
                    onVerify = { verifyPayment() },
                    onBack = { back() },
                    onRate = { go(Rate) },
                    onReceipt = { go(Receipt) },
                    onHistory = { go(History) },
                    onRefreshRate = { refreshRate() },
                )
            }
            entry<Rate> {
                RateScreen(
                    onHome = { homeForRole() },
                    onHistory = { go(History) },
                    onReceipt = { go(Receipt) },
                )
            }
            entry<Receipt> {
                ReceiptScreen(
                    ride = currentRide.copy(rate = rate),
                    method = paymentMethod,
                    reference = paymentReference,
                    onRate = { go(Rate) },
                    onBack = { back() },
                )
            }
            entry<History> {
                HistoryScreen(
                    onHome = { homeForRole() },
                    onReceipt = { go(Receipt) },
                )
            }
            entry<DriverHome> {
                DriverHomeScreen(
                    onOffer = { go(DriverOffer) },
                    onHistory = { go(DriverEarnings) },
                    profile = driverProfile,
                    onProfile = { go(ProfileDetail(UserRole.Driver)) },
                    onWallet = { go(Wallet) },
                )
            }
            entry<DriverOffer> {
                DriverOfferScreen(
                    onAccept = { go(DriverActive) },
                    onDecline = { back() },
                    ride = currentRide.copy(rate = rate),
                    profile = driverProfile,
                    passenger = passengerProfile,
                    onPassengerProfile = { go(ProfileDetail(UserRole.Passenger)) },
                )
            }
            entry<DriverActive> {
                DriverActiveScreen(
                    onComplete = {
                        verification = null
                        paymentReference = ""
                        go(Payment)
                    },
                    onChat = { go(Chat) },
                    ride = currentRide.copy(rate = rate),
                    profile = driverProfile,
                    passenger = passengerProfile,
                    onPassengerProfile = { go(ProfileDetail(UserRole.Passenger)) },
                )
            }
            entry<DriverEarnings> {
                DriverEarningsScreen(
                    onHome = { resetTo(DriverHome) },
                    profile = driverProfile,
                    onEditProfile = { go(ProfileDetail(UserRole.Driver)) },
                    onWallet = { go(Wallet) },
                )
            }
            entry<Wallet> {
                WalletScreen(
                    wallet = driverWallet,
                    onWalletChange = { driverWallet = it },
                    onHome = { resetTo(DriverHome) },
                )
            }
            entry<Chat> { ChatScreen(onBack = { back() }) }
        },
    )
}
