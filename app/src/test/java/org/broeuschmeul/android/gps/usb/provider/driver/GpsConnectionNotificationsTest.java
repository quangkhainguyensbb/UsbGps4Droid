package org.broeuschmeul.android.gps.usb.provider.driver;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.Notification;
import android.content.Context;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowPendingIntent;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 31})
public class GpsConnectionNotificationsTest {
    @Test
    public void connectionProblemStopsProvider() {
        Context context = RuntimeEnvironment.getApplication();
        Notification notification = GpsConnectionNotifications.connectionProblem(context).build();
        ShadowPendingIntent pendingIntent = shadowOf(notification.contentIntent);

        assertTrue(pendingIntent.isService());
        assertTrue(pendingIntent.isImmutable());
        assertEquals(USBGpsProviderService.ACTION_STOP_GPS_PROVIDER,
                pendingIntent.getSavedIntent().getAction());
        assertEquals(USBGpsProviderService.class.getName(),
                pendingIntent.getSavedIntent().getComponent().getClassName());
    }

    @Test
    public void serviceStoppedRestartsProviderAsForegroundService() {
        Context context = RuntimeEnvironment.getApplication();
        Notification notification = GpsConnectionNotifications.serviceStopped(context).build();
        ShadowPendingIntent pendingIntent = shadowOf(notification.contentIntent);

        assertTrue(pendingIntent.isForegroundService());
        assertTrue(pendingIntent.isImmutable());
        assertEquals(USBGpsProviderService.ACTION_START_GPS_PROVIDER,
                pendingIntent.getSavedIntent().getAction());
        assertEquals(USBGpsProviderService.class.getName(),
                pendingIntent.getSavedIntent().getComponent().getClassName());
    }
}
