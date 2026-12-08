package com.venrapido.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileModelsTest {
    @Test
    fun normalizesVenezuelanIdentityAndPlate() {
        assertEquals("V-18456789", normalizeVeId("v-18.456.789"))
        assertTrue(isValidVeId("E-123456789"))
        assertFalse(isValidVeId("12345"))

        assertEquals("ABC-123", normalizeVePlate("abc123"))
        assertTrue(isValidVePlate("AB123CD"))
        assertFalse(isValidVePlate("AB-12"))
    }

    @Test
    fun driverProfileRequiresAllFourVehiclePhotos() {
        val base = DemoDriverProfile.copy(
            photoUri = "content://photo",
            idFrontUri = "content://id-front",
            idBackUri = "content://id-back",
            driver = DemoDriverProfile.driver!!.copy(licensePhotoUri = "content://license"),
        )

        assertFalse(base.isComplete)

        val complete = base.withVehiclePhoto(0, "content://front")
            .withVehiclePhoto(1, "content://rear")
            .withVehiclePhoto(2, "content://plate")
            .withVehiclePhoto(3, "content://interior")

        assertTrue(complete.isComplete)
        assertEquals(100, complete.completionPercent)
        assertEquals(4, complete.driver!!.vehiclePhotoUris.size)
    }

    @Test
    fun passengerProfileDoesNotRequireDriverFields() {
        val complete = DemoPassengerProfile.copy(
            photoUri = "content://photo",
            idFrontUri = "content://id-front",
            idBackUri = "content://id-back",
        )

        assertTrue(complete.isComplete)
        assertEquals(100, complete.completionPercent)
    }
}
