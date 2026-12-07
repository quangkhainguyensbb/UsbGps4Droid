package org.broeuschmeul.android.gps.usb.provider.ui;

import org.broeuschmeul.android.gps.nmea.util.NmeaParser;
import org.broeuschmeul.android.gps.usb.provider.R;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * One satellite as shown in the sky view. Receivers report each tracked signal (for example
 * L1 and L5) separately, so the signals of a satellite are merged into a single entry.
 */
public final class SkyViewSatellite {
    /** NMEA 4.10 system IDs, as reported by {@link NmeaParser.Satellite#getSystemId()}. */
    static final int SYSTEM_UNKNOWN = 0;
    static final int SYSTEM_GPS = 1;
    static final int SYSTEM_GLONASS = 2;
    static final int SYSTEM_GALILEO = 3;
    static final int SYSTEM_BEIDOU = 4;
    static final int SYSTEM_QZSS = 5;
    static final int SYSTEM_NAVIC = 6;

    private final int systemId;
    private final int id;
    private final Integer elevationDegrees;
    private final Integer azimuthDegrees;
    private final Integer signalStrengthDbHz;
    private final boolean usedInFix;

    SkyViewSatellite(int systemId, int id, Integer elevationDegrees, Integer azimuthDegrees,
                     Integer signalStrengthDbHz, boolean usedInFix) {
        this.systemId = systemId;
        this.id = id;
        this.elevationDegrees = elevationDegrees;
        this.azimuthDegrees = azimuthDegrees;
        this.signalStrengthDbHz = signalStrengthDbHz;
        this.usedInFix = usedInFix;
    }

    public int getSystemId() {
        return systemId;
    }

    public int getId() {
        return id;
    }

    public Integer getElevationDegrees() {
        return elevationDegrees;
    }

    public Integer getAzimuthDegrees() {
        return azimuthDegrees;
    }

    /** Returns the strongest signal of the satellite in dB-Hz, or null if none was reported. */
    public Integer getSignalStrengthDbHz() {
        return signalStrengthDbHz;
    }

    /** A satellite counts as used if any of its signals is used in the fix. */
    public boolean isUsedInFix() {
        return usedInFix;
    }

    public boolean hasPosition() {
        return elevationDegrees != null && azimuthDegrees != null;
    }

    /** Returns the satellite ID prefixed with its RINEX constellation letter, for example "G12". */
    public String getLabel() {
        return getSystemPrefix(systemId) + id;
    }

    /**
     * Merges the reported signals per satellite and sorts the result by constellation and ID.
     */
    public static List<SkyViewSatellite> fromSatellites(List<NmeaParser.Satellite> satellites) {
        Map<String, SkyViewSatellite> merged = new LinkedHashMap<>();
        for (NmeaParser.Satellite satellite : satellites) {
            int systemId = satellite.getSystemId() == null
                    ? SYSTEM_UNKNOWN : satellite.getSystemId();
            String key = systemId == SYSTEM_UNKNOWN
                    ? satellite.getTalkerId() + ":" + satellite.getId()
                    : systemId + ":" + satellite.getId();

            SkyViewSatellite entry = new SkyViewSatellite(
                    systemId,
                    satellite.getId(),
                    satellite.getElevationDegrees(),
                    satellite.getAzimuthDegrees(),
                    satellite.getSignalStrengthDbHz(),
                    Boolean.TRUE.equals(satellite.getUsedInFix())
            );
            SkyViewSatellite existing = merged.get(key);
            merged.put(key, existing == null ? entry : existing.merge(entry));
        }

        ArrayList<SkyViewSatellite> result = new ArrayList<>(merged.values());
        Collections.sort(result, new Comparator<SkyViewSatellite>() {
            @Override
            public int compare(SkyViewSatellite left, SkyViewSatellite right) {
                int leftOrder = left.systemId == SYSTEM_UNKNOWN ? Integer.MAX_VALUE : left.systemId;
                int rightOrder = right.systemId == SYSTEM_UNKNOWN ? Integer.MAX_VALUE : right.systemId;
                if (leftOrder != rightOrder) {
                    return leftOrder < rightOrder ? -1 : 1;
                }
                return left.id < right.id ? -1 : (left.id == right.id ? 0 : 1);
            }
        });
        return Collections.unmodifiableList(result);
    }

    private SkyViewSatellite merge(SkyViewSatellite other) {
        Integer strongest = signalStrengthDbHz;
        if (other.signalStrengthDbHz != null
                && (strongest == null || other.signalStrengthDbHz > strongest)) {
            strongest = other.signalStrengthDbHz;
        }
        return new SkyViewSatellite(
                systemId,
                id,
                elevationDegrees != null ? elevationDegrees : other.elevationDegrees,
                azimuthDegrees != null ? azimuthDegrees : other.azimuthDegrees,
                strongest,
                usedInFix || other.usedInFix
        );
    }

    /**
     * Projects a direction onto a sky plot centred on the zenith, with north up, east right and
     * the horizon at {@code radius}. Stores the offset from the centre in {@code out}.
     */
    static void project(int azimuthDegrees, int elevationDegrees, float radius, float[] out) {
        int elevation = Math.max(0, Math.min(90, elevationDegrees));
        double distance = radius * (90 - elevation) / 90.0;
        double azimuth = Math.toRadians(azimuthDegrees);
        out[0] = (float) (distance * Math.sin(azimuth));
        out[1] = (float) (-distance * Math.cos(azimuth));
    }

    static String getSystemPrefix(int systemId) {
        switch (systemId) {
            case SYSTEM_GPS:
                return "G";
            case SYSTEM_GLONASS:
                return "R";
            case SYSTEM_GALILEO:
                return "E";
            case SYSTEM_BEIDOU:
                return "C";
            case SYSTEM_QZSS:
                return "J";
            case SYSTEM_NAVIC:
                return "I";
            default:
                return "";
        }
    }

    static int getSystemColorRes(int systemId) {
        switch (systemId) {
            case SYSTEM_GPS:
                return R.color.sky_view_gps;
            case SYSTEM_GLONASS:
                return R.color.sky_view_glonass;
            case SYSTEM_GALILEO:
                return R.color.sky_view_galileo;
            case SYSTEM_BEIDOU:
                return R.color.sky_view_beidou;
            case SYSTEM_QZSS:
                return R.color.sky_view_qzss;
            case SYSTEM_NAVIC:
                return R.color.sky_view_navic;
            default:
                return R.color.sky_view_unknown;
        }
    }

    static int getSystemNameRes(int systemId) {
        switch (systemId) {
            case SYSTEM_GPS:
                return R.string.sky_view_system_gps;
            case SYSTEM_GLONASS:
                return R.string.sky_view_system_glonass;
            case SYSTEM_GALILEO:
                return R.string.sky_view_system_galileo;
            case SYSTEM_BEIDOU:
                return R.string.sky_view_system_beidou;
            case SYSTEM_QZSS:
                return R.string.sky_view_system_qzss;
            case SYSTEM_NAVIC:
                return R.string.sky_view_system_navic;
            default:
                return R.string.sky_view_system_unknown;
        }
    }
}
