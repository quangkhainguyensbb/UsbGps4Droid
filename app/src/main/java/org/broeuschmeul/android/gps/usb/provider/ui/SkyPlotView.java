package org.broeuschmeul.android.gps.usb.provider.ui;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;

import androidx.core.content.ContextCompat;

import org.broeuschmeul.android.gps.usb.provider.R;

import java.util.Collections;
import java.util.List;

/**
 * Polar sky plot: the zenith is in the centre, the horizon is the outer ring, north is up and
 * east is right. Each satellite is drawn in its constellation colour, filled when it is used
 * in the fix.
 */
public class SkyPlotView extends View {
    private static final int[] ELEVATION_RINGS = {0, 30, 60};
    private static final int NO_SIGNAL_ALPHA = 110;
    private static final int UNUSED_FILL_ALPHA = 70;

    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint compassPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ringLabelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint markerFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint markerStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float[] point = new float[2];

    private float markerRadius;
    private float spacing;
    private String[] compassLabels;
    private List<SkyViewSatellite> satellites = Collections.emptyList();

    public SkyPlotView(Context context) {
        super(context);
        init(context);
    }

    public SkyPlotView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public SkyPlotView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        int primary = themeColor(context, android.R.attr.textColorPrimary);
        int secondary = themeColor(context, android.R.attr.textColorSecondary);

        markerRadius = dp(9);
        spacing = dp(4);

        gridPaint.setStyle(Paint.Style.STROKE);
        gridPaint.setStrokeWidth(dp(1));
        gridPaint.setColor(secondary);
        gridPaint.setAlpha(120);

        compassPaint.setColor(primary);
        compassPaint.setTextSize(sp(14));
        compassPaint.setTextAlign(Paint.Align.CENTER);
        compassPaint.setFakeBoldText(true);

        ringLabelPaint.setColor(secondary);
        ringLabelPaint.setTextSize(sp(10));

        markerStrokePaint.setStyle(Paint.Style.STROKE);
        markerStrokePaint.setStrokeWidth(dp(2));
        markerFillPaint.setStyle(Paint.Style.FILL);

        labelPaint.setColor(primary);
        labelPaint.setTextSize(sp(10));
        labelPaint.setTextAlign(Paint.Align.CENTER);

        compassLabels = new String[]{
                context.getString(R.string.sky_view_north),
                context.getString(R.string.sky_view_east),
                context.getString(R.string.sky_view_south),
                context.getString(R.string.sky_view_west)
        };
    }

    public void setSatellites(List<SkyViewSatellite> satellites) {
        this.satellites = satellites;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float width = getWidth() - getPaddingLeft() - getPaddingRight();
        float height = getHeight() - getPaddingTop() - getPaddingBottom();
        float centerX = getPaddingLeft() + width / 2f;
        float centerY = getPaddingTop() + height / 2f;
        float compassSpace = compassPaint.getTextSize() + spacing * 2;
        float radius = Math.min(width, height) / 2f - compassSpace;
        if (radius <= markerRadius) {
            return;
        }

        drawGrid(canvas, centerX, centerY, radius);
        drawCompass(canvas, centerX, centerY, radius);

        // Satellites used in the fix are drawn last, on top of the others
        for (int pass = 0; pass < 2; pass++) {
            boolean drawUsed = pass == 1;
            for (SkyViewSatellite satellite : satellites) {
                if (satellite.hasPosition() && satellite.isUsedInFix() == drawUsed) {
                    drawSatellite(canvas, satellite, centerX, centerY, radius);
                }
            }
        }
    }

    private void drawGrid(Canvas canvas, float centerX, float centerY, float radius) {
        for (int elevation : ELEVATION_RINGS) {
            float ringRadius = radius * (90 - elevation) / 90f;
            canvas.drawCircle(centerX, centerY, ringRadius, gridPaint);
            if (elevation > 0) {
                canvas.drawText(elevation + "\u00B0", centerX + spacing,
                        centerY - ringRadius + ringLabelPaint.getTextSize() + spacing / 2,
                        ringLabelPaint);
            }
        }
        canvas.drawLine(centerX - radius, centerY, centerX + radius, centerY, gridPaint);
        canvas.drawLine(centerX, centerY - radius, centerX, centerY + radius, gridPaint);
    }

    private void drawCompass(Canvas canvas, float centerX, float centerY, float radius) {
        float textCenterOffset = -(compassPaint.ascent() + compassPaint.descent()) / 2f;
        float distance = radius + spacing + compassPaint.getTextSize() / 2f;
        for (int i = 0; i < compassLabels.length; i++) {
            SkyViewSatellite.project(i * 90, 0, distance, point);
            canvas.drawText(compassLabels[i], centerX + point[0],
                    centerY + point[1] + textCenterOffset, compassPaint);
        }
    }

    private void drawSatellite(Canvas canvas, SkyViewSatellite satellite,
                               float centerX, float centerY, float radius) {
        SkyViewSatellite.project(satellite.getAzimuthDegrees(),
                satellite.getElevationDegrees(), radius, point);
        float x = centerX + point[0];
        float y = centerY + point[1];

        styleMarker(getContext(), satellite, markerFillPaint, markerStrokePaint);
        canvas.drawCircle(x, y, markerRadius, markerFillPaint);
        canvas.drawCircle(x, y, markerRadius, markerStrokePaint);
        canvas.drawText(satellite.getLabel(), x, y - markerRadius - spacing, labelPaint);
    }

    /**
     * Shared marker style of the sky plot and the signal bars: filled when used in the fix,
     * outlined otherwise, and faded when no signal is received.
     */
    static void styleMarker(Context context, SkyViewSatellite satellite,
                            Paint fillPaint, Paint strokePaint) {
        int color = ContextCompat.getColor(context,
                SkyViewSatellite.getSystemColorRes(satellite.getSystemId()));
        Integer signal = satellite.getSignalStrengthDbHz();
        int alpha = signal == null || signal == 0 ? NO_SIGNAL_ALPHA : 255;

        strokePaint.setColor(color);
        strokePaint.setAlpha(alpha);
        fillPaint.setColor(color);
        fillPaint.setAlpha(satellite.isUsedInFix() ? alpha : UNUSED_FILL_ALPHA * alpha / 255);
    }

    static int themeColor(Context context, int attribute) {
        TypedArray attributes = context.obtainStyledAttributes(new int[]{attribute});
        try {
            return attributes.getColor(0, Color.GRAY);
        } finally {
            attributes.recycle();
        }
    }

    private float dp(float value) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                getResources().getDisplayMetrics());
    }

    private float sp(float value) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, value,
                getResources().getDisplayMetrics());
    }
}
