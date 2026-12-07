package org.broeuschmeul.android.gps.usb.provider.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;

import java.util.Collections;
import java.util.List;

/**
 * Bar chart of the signal strength (dB-Hz) of each satellite, using the sky plot's colours.
 */
public class SignalStrengthView extends View {
    private static final int MAX_SIGNAL_DB_HZ = 50;
    private static final int GRID_STEP_DB_HZ = 10;
    private static final float MIN_LABEL_SCALE = 0.6f;

    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint axisLabelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint barFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint barStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private float labelTextSize;
    private float spacing;
    private float maxBarWidth;
    private List<SkyViewSatellite> satellites = Collections.emptyList();

    public SignalStrengthView(Context context) {
        super(context);
        init(context);
    }

    public SignalStrengthView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public SignalStrengthView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        int primary = SkyPlotView.themeColor(context, android.R.attr.textColorPrimary);
        int secondary = SkyPlotView.themeColor(context, android.R.attr.textColorSecondary);

        spacing = dp(4);
        maxBarWidth = dp(24);
        labelTextSize = sp(10);

        gridPaint.setStyle(Paint.Style.STROKE);
        gridPaint.setStrokeWidth(dp(1));
        gridPaint.setColor(secondary);
        gridPaint.setAlpha(90);

        axisLabelPaint.setColor(secondary);
        axisLabelPaint.setTextSize(sp(9));
        axisLabelPaint.setTextAlign(Paint.Align.RIGHT);

        barFillPaint.setStyle(Paint.Style.FILL);
        barStrokePaint.setStyle(Paint.Style.STROKE);
        barStrokePaint.setStrokeWidth(dp(1.5f));

        labelPaint.setColor(primary);
        labelPaint.setTextAlign(Paint.Align.CENTER);
    }

    public void setSatellites(List<SkyViewSatellite> satellites) {
        this.satellites = satellites;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float axisWidth = axisLabelPaint.measureText(String.valueOf(MAX_SIGNAL_DB_HZ)) + spacing;
        float left = getPaddingLeft() + axisWidth;
        float right = getWidth() - getPaddingRight();
        float top = getPaddingTop() + labelTextSize;
        float bottom = getHeight() - getPaddingBottom() - labelTextSize - spacing;
        if (right <= left || bottom <= top) {
            return;
        }

        float axisTextOffset = -(axisLabelPaint.ascent() + axisLabelPaint.descent()) / 2f;
        for (int signal = 0; signal <= MAX_SIGNAL_DB_HZ; signal += GRID_STEP_DB_HZ) {
            float y = bottom - (bottom - top) * signal / MAX_SIGNAL_DB_HZ;
            canvas.drawLine(left, y, right, y, gridPaint);
            canvas.drawText(String.valueOf(signal), left - spacing / 2, y + axisTextOffset,
                    axisLabelPaint);
        }

        int count = satellites.size();
        if (count == 0) {
            return;
        }

        float slot = (right - left) / count;
        float barWidth = Math.min(slot * 0.7f, maxBarWidth);
        boolean showLabels = fitLabels(slot);

        for (int i = 0; i < count; i++) {
            SkyViewSatellite satellite = satellites.get(i);
            float centerX = left + slot * (i + 0.5f);
            Integer signal = satellite.getSignalStrengthDbHz();
            float value = signal == null ? 0 : Math.min(signal, MAX_SIGNAL_DB_HZ);
            float barTop = bottom - (bottom - top) * value / MAX_SIGNAL_DB_HZ;

            if (value > 0) {
                SkyPlotView.styleMarker(getContext(), satellite, barFillPaint, barStrokePaint);
                canvas.drawRect(centerX - barWidth / 2, barTop, centerX + barWidth / 2, bottom,
                        barFillPaint);
                canvas.drawRect(centerX - barWidth / 2, barTop, centerX + barWidth / 2, bottom,
                        barStrokePaint);
            }

            if (showLabels) {
                if (signal != null) {
                    canvas.drawText(String.valueOf(signal), centerX, barTop - spacing / 2,
                            labelPaint);
                }
                canvas.drawText(satellite.getLabel(), centerX,
                        bottom + spacing - labelPaint.ascent(), labelPaint);
            }
        }
    }

    /**
     * Shrinks the labels to fit the bar slots, and returns false if they would become too small.
     */
    private boolean fitLabels(float slot) {
        labelPaint.setTextSize(labelTextSize);
        float widest = 0;
        for (SkyViewSatellite satellite : satellites) {
            widest = Math.max(widest, labelPaint.measureText(satellite.getLabel()));
        }
        float scale = widest == 0 ? 1 : Math.min(1, slot * 0.95f / widest);
        labelPaint.setTextSize(labelTextSize * scale);
        return scale >= MIN_LABEL_SCALE;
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
