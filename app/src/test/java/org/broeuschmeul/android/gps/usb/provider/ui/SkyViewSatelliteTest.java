package org.broeuschmeul.android.gps.usb.provider.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.broeuschmeul.android.gps.nmea.util.NmeaParser;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.List;
import java.util.Locale;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class SkyViewSatelliteTest {
    private static final float DELTA = 0.001f;

    private NmeaParser parser;
    private final float[] point = new float[2];

    @Before
    public void setUp() {
        parser = new NmeaParser(null);
    }

    @Test
    public void projectsNorthUpEastRightWithZenithInCentre() {
        SkyViewSatellite.project(0, 0, 100f, point);
        assertPoint(0f, -100f);

        SkyViewSatellite.project(90, 0, 100f, point);
        assertPoint(100f, 0f);

        SkyViewSatellite.project(180, 45, 100f, point);
        assertPoint(0f, 50f);

        SkyViewSatellite.project(270, 90, 100f, point);
        assertPoint(0f, 0f);
    }

    @Test
    public void clampsElevationBelowHorizonToHorizon() {
        SkyViewSatellite.project(90, -10, 100f, point);
        assertPoint(100f, 0f);
    }

    @Test
    public void mergesSignalsOfSameSatelliteAndSortsByConstellation() {
        parser.parseNmeaSentence(sentence("GLGSV,1,1,1,70,20,300,25"));
        parser.parseNmeaSentence(sentence("GPGSV,1,1,1,04,40,100,30,1"));
        parser.parseNmeaSentence(sentence("GPGSV,1,1,1,04,40,100,42,8"));
        parser.parseNmeaSentence(sentence("GPGSA,A,3,04,,,,,,,,,,,,1.8,1.0,1.5"));

        List<SkyViewSatellite> satellites =
                SkyViewSatellite.fromSatellites(parser.getSatellitesInView());

        assertEquals(2, satellites.size());
        SkyViewSatellite gps = satellites.get(0);
        assertEquals("G4", gps.getLabel());
        assertEquals(Integer.valueOf(42), gps.getSignalStrengthDbHz());
        assertTrue(gps.isUsedInFix());

        SkyViewSatellite glonass = satellites.get(1);
        assertEquals("R70", glonass.getLabel());
        assertFalse(glonass.isUsedInFix());
    }

    @Test
    public void keepsSatellitesWithoutPositionOrSignal() {
        parser.parseNmeaSentence(sentence("GPGSV,1,1,1,05,,,"));

        List<SkyViewSatellite> satellites =
                SkyViewSatellite.fromSatellites(parser.getSatellitesInView());

        assertEquals(1, satellites.size());
        assertFalse(satellites.get(0).hasPosition());
        assertNull(satellites.get(0).getSignalStrengthDbHz());
    }

    private void assertPoint(float x, float y) {
        assertEquals(x, point[0], DELTA);
        assertEquals(y, point[1], DELTA);
    }

    private String sentence(String body) {
        return String.format(Locale.US, "$%s*%02X\r\n", body,
                parser.computeChecksum(body) & 0xff);
    }
}
