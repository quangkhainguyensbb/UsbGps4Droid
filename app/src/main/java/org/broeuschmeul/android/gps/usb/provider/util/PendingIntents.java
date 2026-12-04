package org.broeuschmeul.android.gps.usb.provider.util;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

/**
 * Creates PendingIntents that follow the mutability rules of newer Android versions
 * while still working on Android 4.0.
 */
public final class PendingIntents {

    private PendingIntents() {
    }

    /**
     * Adds FLAG_IMMUTABLE (API 23+), or FLAG_MUTABLE (API 31+) when the system must fill in
     * extras such as the result of a USB permission request.
     */
    public static int flags(int flags, boolean mutable) {
        if (mutable) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                flags |= PendingIntent.FLAG_MUTABLE;
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }
        return flags;
    }

    /**
     * For a service that calls startForeground(), which must be started as a foreground
     * service on Android 8.0+.
     */
    public static PendingIntent foregroundService(Context context, int requestCode, Intent intent, int flags) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            return PendingIntent.getForegroundService(context, requestCode, intent, flags(flags, false));
        }
        return PendingIntent.getService(context, requestCode, intent, flags(flags, false));
    }
}
