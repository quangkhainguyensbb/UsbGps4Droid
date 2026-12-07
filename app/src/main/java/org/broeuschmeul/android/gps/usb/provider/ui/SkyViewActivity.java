package org.broeuschmeul.android.gps.usb.provider.ui;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.preference.PreferenceManager;

import org.broeuschmeul.android.gps.nmea.util.NmeaParser;
import org.broeuschmeul.android.gps.usb.provider.R;
import org.broeuschmeul.android.gps.usb.provider.USBGpsApplication;
import org.broeuschmeul.android.gps.usb.provider.driver.USBGpsProviderService;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Shows the satellites currently reported by the USB GPS on a sky plot, with their signal
 * strengths.
 */
public class SkyViewActivity extends USBGpsBaseActivity implements
        USBGpsApplication.SatelliteListener {

    private USBGpsApplication application;
    private SharedPreferences sharedPreferences;

    private SkyPlotView skyPlot;
    private SignalStrengthView signalStrength;
    private TextView summaryText;
    private TextView legendText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sky_view);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        application = (USBGpsApplication) getApplication();
        sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this);

        skyPlot = (SkyPlotView) findViewById(R.id.sky_plot);
        signalStrength = (SignalStrengthView) findViewById(R.id.signal_strength);
        summaryText = (TextView) findViewById(R.id.sky_view_summary);
        legendText = (TextView) findViewById(R.id.sky_view_legend);
    }

    @Override
    public void onResume() {
        super.onResume();
        application.registerSatelliteListener(this);
        showSatellites(application.getSatellitesInView());
    }

    @Override
    public void onPause() {
        application.unregisterSatelliteListener(this);
        super.onPause();
    }

    @Override
    public void onSatellitesUpdated(List<NmeaParser.Satellite> satellites) {
        showSatellites(satellites);
    }

    @Override
    public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String key) {
        super.onSharedPreferenceChanged(sharedPreferences, key);
        if (USBGpsProviderService.PREF_START_GPS_PROVIDER.equals(key)) {
            showSatellites(application.getSatellitesInView());
        }
    }

    private void showSatellites(List<NmeaParser.Satellite> reported) {
        boolean running = sharedPreferences.getBoolean(
                USBGpsProviderService.PREF_START_GPS_PROVIDER, false);
        List<SkyViewSatellite> satellites = running
                ? SkyViewSatellite.fromSatellites(reported)
                : Collections.<SkyViewSatellite>emptyList();

        skyPlot.setSatellites(satellites);
        signalStrength.setSatellites(satellites);

        String summary;
        if (!running) {
            summary = getString(R.string.sky_view_service_stopped);
        } else if (satellites.isEmpty()) {
            summary = getString(R.string.sky_view_no_satellites);
        } else {
            int used = 0;
            for (SkyViewSatellite satellite : satellites) {
                if (satellite.isUsedInFix()) {
                    used++;
                }
            }
            summary = getResources().getQuantityString(R.plurals.sky_view_summary,
                    satellites.size(), satellites.size(), used);
        }
        summaryText.setText(summary);
        skyPlot.setContentDescription(summary);
        legendText.setText(buildLegend(satellites));
    }

    private CharSequence buildLegend(List<SkyViewSatellite> satellites) {
        Set<Integer> systems = new LinkedHashSet<>();
        for (SkyViewSatellite satellite : satellites) {
            systems.add(satellite.getSystemId());
        }

        SpannableStringBuilder legend = new SpannableStringBuilder();
        for (int systemId : systems) {
            if (legend.length() > 0) {
                legend.append("   ");
            }
            int start = legend.length();
            legend.append("\u25CF");
            legend.setSpan(new ForegroundColorSpan(ContextCompat.getColor(this,
                            SkyViewSatellite.getSystemColorRes(systemId))),
                    start, legend.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            legend.append(' ').append(getString(SkyViewSatellite.getSystemNameRes(systemId)));
        }
        if (legend.length() > 0) {
            legend.append('\n').append(getString(R.string.sky_view_legend_used));
        }
        return legend;
    }
}
