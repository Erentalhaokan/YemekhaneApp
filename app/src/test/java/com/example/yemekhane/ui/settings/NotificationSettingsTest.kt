package com.example.yemekhane.ui.settings

import android.provider.Settings
import org.junit.Assert.assertEquals
import org.junit.Test

/** "Bildirim izni yok" uyarısındaki Ayarlar düğmesi; minSdk 24, uygulama bildirim ekranı ise API 26'da geldi. */
class NotificationSettingsTest {
    @Test
    fun android8AndLaterOpenTheAppNotificationScreen() {
        assertEquals(Settings.ACTION_APP_NOTIFICATION_SETTINGS, notificationSettingsAction(26))
        assertEquals(Settings.ACTION_APP_NOTIFICATION_SETTINGS, notificationSettingsAction(37))
    }

    @Test
    fun android7OpensTheAppDetailsScreen() {
        assertEquals(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, notificationSettingsAction(24))
        assertEquals(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, notificationSettingsAction(25))
    }
}
