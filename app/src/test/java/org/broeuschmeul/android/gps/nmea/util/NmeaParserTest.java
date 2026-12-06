package org.broeuschmeul.android.gps.nmea.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.List;
import java.util.Locale;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE)
public class NmeaParserTest {
    private NmeaParser parser;

    @Before
    public void setUp() {
        parser = new NmeaParser(null);
    }

    @Test
    public void computesChecksumForKnownSentence() {
        assertEquals(0x47, parser.computeChecksum(
                "GPGGA,123519,4807.038,N,01131.000,E,1,08,0.9,545.4,M,46.9,M,,") & 0xff);
    }

    @Test
    public void convertsCoordinatesInBothHemispheres() {
        assertEquals(48.1173, parser.parseNmeaLatitude("4807.038", "N"), 0.000001);
        assertEquals(-48.1173, parser.parseNmeaLatitude("4807.038", "S"), 0.000001);
        assertEquals(11.5166666667, parser.parseNmeaLongitude("01131.000", "E"), 0.000001);
        assertEquals(-11.5166666667, parser.parseNmeaLongitude("01131.000", "W"), 0.000001);
    }

    @Test
    public void convertsKnotsAndKilometersPerHourToMetersPerSecond() {
        assertEquals(10.0f, parser.parseNmeaSpeed("36", "K"), 0.0001f);
        assertEquals(5.144444f, parser.parseNmeaSpeed("10", "N"), 0.0001f);
    }

    @Test
    public void handlesMissingCoordinateAndSpeedFields() {
        assertEquals(0.0, parser.parseNmeaLatitude(null, "N"), 0.0);
        assertEquals(0.0, parser.parseNmeaLongitude("01131.000", ""), 0.0);
        assertEquals(0.0f, parser.parseNmeaSpeed("", "N"), 0.0f);
    }

    @Test
    public void acceptsValidSentenceAndTracksItsTime() {
        String sentence = "$GPGLL,4916.45,N,12311.12,W,225444,A,*1D\r\n";

        assertEquals(sentence, parser.parseNmeaSentence(sentence));
        assertEquals("225444", parser.getLastSentenceTime());
    }

    @Test
    public void rejectsInvalidChecksumAndMalformedSentences() {
        assertNull(parser.parseNmeaSentence("$GPGLL,4916.45,N,12311.12,W,225444,A,*1C\r\n"));
        assertNull(parser.parseNmeaSentence("$GPGLL,4916.45,N,12311.12,W,225444,A,\r\n"));
        assertNull(parser.parseNmeaSentence("$GPGLL,4916.45,N,12311.12,W,225444,A,*1D\n"));
        assertNull(parser.parseNmeaSentence("not an NMEA sentence\r\n"));
    }

    @Test
    public void parsesSatelliteMeasurementsFromGsv() {
        String sentence = nmeaSentence(
                "GPGSV,1,1,2,04,77,123,45,05,12,045,30,1"
        );

        assertEquals(sentence, parser.parseNmeaSentence(sentence));

        List<NmeaParser.Satellite> satellites = parser.getSatellitesInView();
        assertEquals(2, satellites.size());
        assertEquals(4, satellites.get(0).getId());
        assertEquals("GP", satellites.get(0).getTalkerId());
        assertEquals(Integer.valueOf(1), satellites.get(0).getSystemId());
        assertEquals(Integer.valueOf(77), satellites.get(0).getElevationDegrees());
        assertEquals(Integer.valueOf(123), satellites.get(0).getAzimuthDegrees());
        assertEquals(Integer.valueOf(45), satellites.get(0).getSignalStrengthDbHz());
        assertEquals(Integer.valueOf(1), satellites.get(0).getSignalId());
        assertNull(satellites.get(0).getUsedInFix());
    }

    @Test
    public void publishesGsvDataOnlyAfterAllPagesArriveAndReplacesOldSet() {
        parser.parseNmeaSentence(nmeaSentence(
                "GPGSV,2,1,5,01,10,010,20,02,20,020,30,03,30,030,40,04,40,040,50"
        ));
        assertTrue(parser.getSatellitesInView().isEmpty());

        parser.parseNmeaSentence(nmeaSentence(
                "GPGSV,2,2,5,05,50,050,60"
        ));
        assertEquals(5, parser.getSatellitesInView().size());

        parser.parseNmeaSentence(nmeaSentence(
                "GPGSV,1,1,1,06,60,060,70"
        ));
        List<NmeaParser.Satellite> satellites = parser.getSatellitesInView();
        assertEquals(1, satellites.size());
        assertEquals(6, satellites.get(0).getId());
    }

    @Test
    public void associatesGsaUsageWithVisibleSatellites() {
        parser.parseNmeaSentence(nmeaSentence(
                "GPGSV,1,1,2,04,77,123,45,05,12,045,30"
        ));
        parser.parseNmeaSentence(gsaSentence("GPGSA", "04", null));

        List<NmeaParser.Satellite> satellites = parser.getSatellitesInView();
        assertEquals(Boolean.TRUE, satellites.get(0).getUsedInFix());
        assertEquals(Boolean.FALSE, satellites.get(1).getUsedInFix());
    }

    @Test
    public void matchesGnGsaSystemIdToSatelliteSystem() {
        parser.parseNmeaSentence(nmeaSentence(
                "GNGSV,1,1,1,04,77,123,45"
        ));
        parser.parseNmeaSentence(gsaSentence("GNGSA", "04", "1"));

        NmeaParser.Satellite satellite = parser.getSatellitesInView().get(0);
        assertEquals(Integer.valueOf(1), satellite.getSystemId());
        assertEquals(Boolean.TRUE, satellite.getUsedInFix());
    }

    @Test
    public void ignoresOutOfRangeGsvMeasurementsAndMalformedSatelliteIds() {
        parser.parseNmeaSentence(nmeaSentence(
                "GPGSV,1,1,2,bad,91,360,100,05,,,"
        ));

        List<NmeaParser.Satellite> satellites = parser.getSatellitesInView();
        assertEquals(1, satellites.size());
        assertEquals(5, satellites.get(0).getId());
        assertNull(satellites.get(0).getElevationDegrees());
        assertNull(satellites.get(0).getAzimuthDegrees());
        assertNull(satellites.get(0).getSignalStrengthDbHz());
        assertNull(satellites.get(0).getUsedInFix());
    }

    private String gsaSentence(String talkerAndType, String usedSatelliteId, String systemId) {
        StringBuilder body = new StringBuilder(talkerAndType).append(",A,3,")
                .append(usedSatelliteId);
        for (int i = 1; i < 12; i++) {
            body.append(',');
        }
        body.append(",1.8,1.0,1.5");
        if (systemId != null) {
            body.append(',').append(systemId);
        }
        return nmeaSentence(body.toString());
    }

    private String nmeaSentence(String body) {
        return String.format(
                Locale.US,
                "$%s*%02X\r\n",
                body,
                parser.computeChecksum(body) & 0xff
        );
    }
}
