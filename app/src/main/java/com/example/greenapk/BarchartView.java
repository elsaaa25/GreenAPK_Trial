package com.example.greenapk;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

/**
 * BarChartView - Custom View untuk grafik batang sensor Planti.
 * Letakkan file ini di folder: java/com/example/greenapk/BarChartView.java
 */
public class BarchartView extends View {

    private float[] values;
    private String[] labels;
    private String barColorHex = "#1565C0";

    private Paint barPaint;
    private Paint highlightPaint;
    private Paint textPaint;
    private Paint valuePaint;
    private Paint gridPaint;

    private static final float MAX_VALUE = 100f;
    private static final int   GRID_LINES = 4;

    public BarchartView(Context context) {
        super(context);
        init();
    }

    public BarchartView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public BarchartView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        barPaint.setStyle(Paint.Style.FILL);
        barPaint.setColor(Color.parseColor("#1565C0"));

        highlightPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        highlightPaint.setStyle(Paint.Style.FILL);

        textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(Color.parseColor("#9E9E9E"));
        textPaint.setTextSize(28f);
        textPaint.setTextAlign(Paint.Align.CENTER);

        valuePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        valuePaint.setColor(Color.parseColor("#424242"));
        valuePaint.setTextSize(24f);
        valuePaint.setTextAlign(Paint.Align.CENTER);
        valuePaint.setFakeBoldText(true);

        gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        gridPaint.setColor(Color.parseColor("#EEEEEE"));
        gridPaint.setStrokeWidth(1.5f);
        gridPaint.setStyle(Paint.Style.STROKE);
    }

    /**
     * Set data bar chart.
     * @param values     nilai array (0–100)
     * @param labels     label hari (sumbu X)
     * @param colorHex   warna bar, contoh "#1565C0"
     */
    public void setData(float[] values, String[] labels, String colorHex) {
        this.values = values;
        this.labels = labels;
        this.barColorHex = colorHex;
        barPaint.setColor(Color.parseColor(colorHex));
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (values == null || labels == null || values.length == 0) return;

        int w = getWidth();
        int h = getHeight();

        float paddingLeft   = 60f;
        float paddingRight  = 20f;
        float paddingTop    = 30f;
        float paddingBottom = 50f;

        float chartWidth  = w - paddingLeft - paddingRight;
        float chartHeight = h - paddingTop - paddingBottom;

        // Garis grid Y
        for (int i = 0; i <= GRID_LINES; i++) {
            float yVal = (MAX_VALUE / GRID_LINES) * i;
            float yPos = paddingTop + chartHeight - (yVal / MAX_VALUE) * chartHeight;
            canvas.drawLine(paddingLeft, yPos, w - paddingRight, yPos, gridPaint);
            textPaint.setTextAlign(Paint.Align.RIGHT);
            canvas.drawText(String.valueOf((int) yVal), paddingLeft - 8f, yPos + 9f, textPaint);
        }

        // Cari nilai max untuk highlight
        int maxIdx = 0;
        float maxVal = values[0];
        for (int i = 1; i < values.length; i++) {
            if (values[i] > maxVal) { maxVal = values[i]; maxIdx = i; }
        }

        // Gambar batang
        int count = values.length;
        float barGroupWidth = chartWidth / count;
        float barWidth      = barGroupWidth * 0.55f;

        for (int i = 0; i < count; i++) {
            float barHeight = (values[i] / MAX_VALUE) * chartHeight;
            float left   = paddingLeft + i * barGroupWidth + (barGroupWidth - barWidth) / 2f;
            float right  = left + barWidth;
            float top    = paddingTop + chartHeight - barHeight;
            float bottom = paddingTop + chartHeight;

            RectF rect = new RectF(left, top, right, bottom);

            Paint usePaint;
            if (i == maxIdx) {
                highlightPaint.setColor(Color.parseColor(barColorHex));
                highlightPaint.setAlpha(255);
                usePaint = highlightPaint;
            } else {
                barPaint.setAlpha(190);
                usePaint = barPaint;
            }
            canvas.drawRoundRect(rect, 10f, 10f, usePaint);

            // Value di atas batang
            valuePaint.setColor(i == maxIdx
                    ? Color.parseColor(barColorHex)
                    : Color.parseColor("#757575"));
            canvas.drawText(formatValue(values[i]), left + barWidth / 2f, top - 8f, valuePaint);

            // Label hari di bawah
            textPaint.setTextAlign(Paint.Align.CENTER);
            canvas.drawText(labels[i], left + barWidth / 2f,
                    paddingTop + chartHeight + paddingBottom * 0.75f, textPaint);
        }
    }

    private String formatValue(float val) {
        return (val == (int) val) ? String.valueOf((int) val) : String.format("%.1f", val);
    }
}