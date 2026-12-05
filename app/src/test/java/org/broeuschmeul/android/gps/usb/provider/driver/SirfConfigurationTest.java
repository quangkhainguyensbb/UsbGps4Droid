package org.broeuschmeul.android.gps.usb.provider.driver;

import static org.junit.Assert.assertEquals;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;

import org.broeuschmeul.android.gps.usb.provider.R;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class SirfConfigurationTest {
    private final List<String> sent = new ArrayList<>();
    private SirfConfiguration configuration;

    @Before
    public void setUp() {
        configuration = new SirfConfiguration(new SirfConfiguration.Commands() {
            @Override
            public void sendNmea(int resourceId) {
                sent.add("nmea:" + resourceId);
            }

            @Override
            public void setNmeaMode(boolean enabled) {
                sent.add("mode:" + enabled);
            }

            @Override
            public void setStaticNavigation(boolean enabled) {
                sent.add("static:" + enabled);
            }
        });
    }

    @Test
    public void bundleAppliesRequestedOptionsInOrderAndPrioritizesStaticNavigation() {
        Bundle options = new Bundle();
        options.putBoolean(USBGpsProviderService.PREF_SIRF_ENABLE_GGA, false);
        options.putBoolean(USBGpsProviderService.PREF_SIRF_ENABLE_RMC, true);
        options.putBoolean(USBGpsProviderService.PREF_SIRF_ENABLE_GLL, true);
        options.putBoolean(USBGpsProviderService.PREF_SIRF_ENABLE_VTG, false);
        options.putBoolean(USBGpsProviderService.PREF_SIRF_ENABLE_GSA, true);
        options.putBoolean(USBGpsProviderService.PREF_SIRF_ENABLE_GSV, false);
        options.putBoolean(USBGpsProviderService.PREF_SIRF_ENABLE_ZDA, true);
        options.putBoolean(USBGpsProviderService.PREF_SIRF_ENABLE_STATIC_NAVIGATION, false);
        options.putBoolean(USBGpsProviderService.PREF_SIRF_ENABLE_NMEA, true);
        options.putBoolean(USBGpsProviderService.PREF_SIRF_ENABLE_SBAS, false);

        configuration.apply(options);

        assertEquals(Arrays.asList(
                "nmea:" + R.string.sirf_nmea_gga_off,
                "nmea:" + R.string.sirf_nmea_rmc_on,
                "nmea:" + R.string.sirf_nmea_gll_on,
                "nmea:" + R.string.sirf_nmea_vtg_off,
                "nmea:" + R.string.sirf_nmea_gsa_on,
                "nmea:" + R.string.sirf_nmea_gsv_off,
                "nmea:" + R.string.sirf_nmea_zda_on,
                "static:false",
                "nmea:" + R.string.sirf_nmea_sbas_off), sent);
    }

    @Test
    public void bundleSkipsAbsentOptionsAndCanSetNmeaMode() {
        configuration.apply(new Bundle());
        assertEquals(Collections.emptyList(), sent);

        Bundle options = new Bundle();
        options.putBoolean(USBGpsProviderService.PREF_SIRF_ENABLE_NMEA, false);
        configuration.apply(options);
        assertEquals(Collections.singletonList("mode:false"), sent);
    }

    @Test
    public void preferencesRetainInitialGgaRmcCommandsAndConfiguredOverrides() {
        SharedPreferences options = preferences();
        options.edit()
                .putBoolean(USBGpsProviderService.PREF_SIRF_ENABLE_GLL, false)
                .putBoolean(USBGpsProviderService.PREF_SIRF_ENABLE_VTG, true)
                .putBoolean(USBGpsProviderService.PREF_SIRF_ENABLE_GSA, false)
                .putBoolean(USBGpsProviderService.PREF_SIRF_ENABLE_GSV, true)
                .putBoolean(USBGpsProviderService.PREF_SIRF_ENABLE_ZDA, false)
                .putBoolean(USBGpsProviderService.PREF_SIRF_ENABLE_STATIC_NAVIGATION, true)
                .putBoolean(USBGpsProviderService.PREF_SIRF_ENABLE_NMEA, false)
                .putBoolean(USBGpsProviderService.PREF_SIRF_ENABLE_SBAS, true)
                .putBoolean(USBGpsProviderService.PREF_SIRF_ENABLE_GGA, false)
                .putBoolean(USBGpsProviderService.PREF_SIRF_ENABLE_RMC, false)
                .commit();

        configuration.apply(options);

        assertEquals(Arrays.asList(
                "nmea:" + R.string.sirf_nmea_gll_off,
                "nmea:" + R.string.sirf_nmea_vtg_on,
                "nmea:" + R.string.sirf_nmea_gsa_off,
                "nmea:" + R.string.sirf_nmea_gsv_on,
                "nmea:" + R.string.sirf_nmea_zda_off,
                "static:true",
                "nmea:" + R.string.sirf_nmea_sbas_on,
                "nmea:" + R.string.sirf_nmea_gga_on,
                "nmea:" + R.string.sirf_nmea_rmc_on,
                "nmea:" + R.string.sirf_nmea_gga_off,
                "nmea:" + R.string.sirf_nmea_rmc_off), sent);
    }

    @Test
    public void preferencesWithoutStaticNavigationApplyNmeaModeBeforeRequiredSentences() {
        SharedPreferences options = preferences();
        options.edit().putBoolean(USBGpsProviderService.PREF_SIRF_ENABLE_NMEA, true).commit();

        configuration.apply(options);

        assertEquals(Arrays.asList("mode:true", "nmea:" + R.string.sirf_nmea_gga_on,
                "nmea:" + R.string.sirf_nmea_rmc_on), sent);
    }

    private SharedPreferences preferences() {
        SharedPreferences options = RuntimeEnvironment.getApplication()
                .getSharedPreferences("sirf-test", Context.MODE_PRIVATE);
        options.edit().clear().commit();
        return options;
    }
}
