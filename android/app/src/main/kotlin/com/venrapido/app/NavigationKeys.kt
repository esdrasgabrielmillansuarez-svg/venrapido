package com.venrapido.app

import androidx.navigation3.runtime.NavKey
import com.venrapido.app.data.Role as UserRole
import kotlinx.serialization.Serializable

@Serializable data object Login : NavKey
@Serializable data object Otp : NavKey
@Serializable data object Role : NavKey
@Serializable data object ProfileSetup : NavKey
@Serializable data class ProfileDetail(val role: UserRole) : NavKey
@Serializable data object PassengerHome : NavKey
@Serializable data object Quote : NavKey
@Serializable data object Searching : NavKey
@Serializable data object Tracking : NavKey
@Serializable data object Payment : NavKey
@Serializable data object Rate : NavKey
@Serializable data object Receipt : NavKey
@Serializable data object History : NavKey
@Serializable data object DriverHome : NavKey
@Serializable data object DriverOffer : NavKey
@Serializable data object DriverActive : NavKey
@Serializable data object DriverEarnings : NavKey
@Serializable data object Wallet : NavKey
@Serializable data object Chat : NavKey
