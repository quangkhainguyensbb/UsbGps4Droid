/*
 * Copyright (C) 2016, 2017 Oliver Bell
 * Copyright (C) 2010, 2011, 2012 Herbert von Broeuschmeul
 * Copyright (C) 2010, 2011, 2012 BluetoothGPS4Droid Project
 * Copyright (C) 2011, 2012 UsbGPS4Droid Project
 *
 * This file is part of UsbGPS4Droid.
 *
 * UsbGPS4Droid is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */
package org.broeuschmeul.android.gps.usb.provider.driver;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import androidx.core.app.NotificationCompat;

import org.broeuschmeul.android.gps.usb.provider.R;
import org.broeuschmeul.android.gps.usb.provider.util.PendingIntents;

final class GpsConnectionNotifications {
    private GpsConnectionNotifications() {
    }

    static NotificationCompat.Builder connectionProblem(Context context) {
        Intent stopIntent = new Intent(context, USBGpsProviderService.class)
                .setAction(USBGpsProviderService.ACTION_STOP_GPS_PROVIDER);
        PendingIntent stopPendingIntent = PendingIntent.getService(
                context, 0, stopIntent, PendingIntents.flags(PendingIntent.FLAG_CANCEL_CURRENT, false));

        return new NotificationCompat.Builder(context, USBGpsProviderService.NOTIFICATION_CHANNEL_ID)
                .setContentIntent(stopPendingIntent)
                .setSmallIcon(R.drawable.ic_stat_notify);
    }

    static NotificationCompat.Builder serviceStopped(Context context) {
        Intent restartIntent = new Intent(context, USBGpsProviderService.class)
                .setAction(USBGpsProviderService.ACTION_START_GPS_PROVIDER);
        PendingIntent restartPendingIntent = PendingIntents.foregroundService(
                context, 0, restartIntent, PendingIntent.FLAG_CANCEL_CURRENT);

        return new NotificationCompat.Builder(context, USBGpsProviderService.NOTIFICATION_CHANNEL_ID)
                .setContentIntent(restartPendingIntent)
                .setSmallIcon(R.drawable.ic_stat_notify)
                .setContentTitle(context.getString(R.string.service_closed_because_connection_problem_notification_title))
                .setContentText(context.getString(R.string.service_closed_because_connection_problem_notification));
    }
}
