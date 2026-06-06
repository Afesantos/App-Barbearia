package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.example.data.Appointment
import com.example.ui.theme.MyApplicationTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class GreetingScreenshotTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun greeting_screenshot() {
    val mockAppt = Appointment(
        id = 42,
        clientId = 1,
        clientName = "Bruno Henrique",
        clientPhone = "11988888888",
        dateTimeMillis = 1780740000000L, // Static timestamp for consistent snapshots
        serviceType = "Degradê + Hidratação",
        price = 75.00,
        status = "Scheduled",
        paymentMethod = "Pendente",
        notes = "Usar pomada matte clássica"
    )

    composeTestRule.setContent {
        MyApplicationTheme {
            AppointmentItemCard(
                appointment = mockAppt,
                onWhatsAppClick = {},
                onStatusChange = {},
                onPaymentClick = {},
                onDeleteClick = {}
            )
        }
    }

    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/greeting.png")
  }
}
