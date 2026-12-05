/*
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

import android.content.SharedPreferences;
import android.os.Bundle;

import org.broeuschmeul.android.gps.usb.provider.R;

final class SirfConfiguration {
    interface Commands {
        void sendNmea(int resourceId);
        void setNmeaMode(boolean enabled);
        void setStaticNavigation(boolean enabled);
    }

    private final Commands commands;

    SirfConfiguration(Commands commands) {
        this.commands = commands;
    }

    void apply(Bundle extra) {
        if (extra.containsKey(USBGpsProviderService.PREF_SIRF_ENABLE_GGA)) {
            sendToggle(extra.getBoolean(USBGpsProviderService.PREF_SIRF_ENABLE_GGA, true),
                    R.string.sirf_nmea_gga_on, R.string.sirf_nmea_gga_off);
        }
        if (extra.containsKey(USBGpsProviderService.PREF_SIRF_ENABLE_RMC)) {
            sendToggle(extra.getBoolean(USBGpsProviderService.PREF_SIRF_ENABLE_RMC, true),
                    R.string.sirf_nmea_rmc_on, R.string.sirf_nmea_rmc_off);
        }
        if (extra.containsKey(USBGpsProviderService.PREF_SIRF_ENABLE_GLL)) {
            sendToggle(extra.getBoolean(USBGpsProviderService.PREF_SIRF_ENABLE_GLL, false),
                    R.string.sirf_nmea_gll_on, R.string.sirf_nmea_gll_off);
        }
        if (extra.containsKey(USBGpsProviderService.PREF_SIRF_ENABLE_VTG)) {
            sendToggle(extra.getBoolean(USBGpsProviderService.PREF_SIRF_ENABLE_VTG, false),
                    R.string.sirf_nmea_vtg_on, R.string.sirf_nmea_vtg_off);
        }
        if (extra.containsKey(USBGpsProviderService.PREF_SIRF_ENABLE_GSA)) {
            sendToggle(extra.getBoolean(USBGpsProviderService.PREF_SIRF_ENABLE_GSA, false),
                    R.string.sirf_nmea_gsa_on, R.string.sirf_nmea_gsa_off);
        }
        if (extra.containsKey(USBGpsProviderService.PREF_SIRF_ENABLE_GSV)) {
            sendToggle(extra.getBoolean(USBGpsProviderService.PREF_SIRF_ENABLE_GSV, false),
                    R.string.sirf_nmea_gsv_on, R.string.sirf_nmea_gsv_off);
        }
        if (extra.containsKey(USBGpsProviderService.PREF_SIRF_ENABLE_ZDA)) {
            sendToggle(extra.getBoolean(USBGpsProviderService.PREF_SIRF_ENABLE_ZDA, false),
                    R.string.sirf_nmea_zda_on, R.string.sirf_nmea_zda_off);
        }
        if (extra.containsKey(USBGpsProviderService.PREF_SIRF_ENABLE_STATIC_NAVIGATION)) {
            commands.setStaticNavigation(extra.getBoolean(
                    USBGpsProviderService.PREF_SIRF_ENABLE_STATIC_NAVIGATION, false));
        } else if (extra.containsKey(USBGpsProviderService.PREF_SIRF_ENABLE_NMEA)) {
            commands.setNmeaMode(extra.getBoolean(USBGpsProviderService.PREF_SIRF_ENABLE_NMEA, true));
        }
        if (extra.containsKey(USBGpsProviderService.PREF_SIRF_ENABLE_SBAS)) {
            sendToggle(extra.getBoolean(USBGpsProviderService.PREF_SIRF_ENABLE_SBAS, true),
                    R.string.sirf_nmea_sbas_on, R.string.sirf_nmea_sbas_off);
        }
    }

    void apply(SharedPreferences extra) {
        if (extra.contains(USBGpsProviderService.PREF_SIRF_ENABLE_GLL)) {
            sendToggle(extra.getBoolean(USBGpsProviderService.PREF_SIRF_ENABLE_GLL, false),
                    R.string.sirf_nmea_gll_on, R.string.sirf_nmea_gll_off);
        }
        if (extra.contains(USBGpsProviderService.PREF_SIRF_ENABLE_VTG)) {
            sendToggle(extra.getBoolean(USBGpsProviderService.PREF_SIRF_ENABLE_VTG, false),
                    R.string.sirf_nmea_vtg_on, R.string.sirf_nmea_vtg_off);
        }
        if (extra.contains(USBGpsProviderService.PREF_SIRF_ENABLE_GSA)) {
            sendToggle(extra.getBoolean(USBGpsProviderService.PREF_SIRF_ENABLE_GSA, false),
                    R.string.sirf_nmea_gsa_on, R.string.sirf_nmea_gsa_off);
        }
        if (extra.contains(USBGpsProviderService.PREF_SIRF_ENABLE_GSV)) {
            sendToggle(extra.getBoolean(USBGpsProviderService.PREF_SIRF_ENABLE_GSV, false),
                    R.string.sirf_nmea_gsv_on, R.string.sirf_nmea_gsv_off);
        }
        if (extra.contains(USBGpsProviderService.PREF_SIRF_ENABLE_ZDA)) {
            sendToggle(extra.getBoolean(USBGpsProviderService.PREF_SIRF_ENABLE_ZDA, false),
                    R.string.sirf_nmea_zda_on, R.string.sirf_nmea_zda_off);
        }
        if (extra.contains(USBGpsProviderService.PREF_SIRF_ENABLE_STATIC_NAVIGATION)) {
            commands.setStaticNavigation(extra.getBoolean(
                    USBGpsProviderService.PREF_SIRF_ENABLE_STATIC_NAVIGATION, false));
        } else if (extra.contains(USBGpsProviderService.PREF_SIRF_ENABLE_NMEA)) {
            commands.setNmeaMode(extra.getBoolean(USBGpsProviderService.PREF_SIRF_ENABLE_NMEA, true));
        }
        if (extra.contains(USBGpsProviderService.PREF_SIRF_ENABLE_SBAS)) {
            sendToggle(extra.getBoolean(USBGpsProviderService.PREF_SIRF_ENABLE_SBAS, true),
                    R.string.sirf_nmea_sbas_on, R.string.sirf_nmea_sbas_off);
        }
        commands.sendNmea(R.string.sirf_nmea_gga_on);
        commands.sendNmea(R.string.sirf_nmea_rmc_on);
        if (extra.contains(USBGpsProviderService.PREF_SIRF_ENABLE_GGA)) {
            sendToggle(extra.getBoolean(USBGpsProviderService.PREF_SIRF_ENABLE_GGA, true),
                    R.string.sirf_nmea_gga_on, R.string.sirf_nmea_gga_off);
        }
        if (extra.contains(USBGpsProviderService.PREF_SIRF_ENABLE_RMC)) {
            sendToggle(extra.getBoolean(USBGpsProviderService.PREF_SIRF_ENABLE_RMC, true),
                    R.string.sirf_nmea_rmc_on, R.string.sirf_nmea_rmc_off);
        }
    }

    private void sendToggle(boolean enabled, int onResourceId, int offResourceId) {
        commands.sendNmea(enabled ? onResourceId : offResourceId);
    }
}
