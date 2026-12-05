package org.broeuschmeul.android.gps.sirf.util;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class SirfUtilsTest {
    @Test
    public void framesPayloadWithLengthAndChecksum() {
        assertEquals("A0A2000281020083B0B3", SirfUtils.createSirfCommandFromPayload("8102"));
        assertEquals("A0A20002FFFF01FEB0B3", SirfUtils.createSirfCommandFromPayload("FFFF"));
    }

    @Test
    public void preservesLeadingZeroBytesInPayload() {
        assertEquals("A0A2000200010001B0B3", SirfUtils.showSirfCommandFromPayload("0001"));
        assertArrayEquals(new byte[] {
                (byte) 0xA0, (byte) 0xA2, 0x00, 0x02, 0x00, 0x01,
                0x00, 0x01, (byte) 0xB0, (byte) 0xB3
        }, SirfUtils.genSirfCommandFromPayload("0001"));
    }
}
