package org.broeuschmeul.android.gps.nmea.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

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
}
