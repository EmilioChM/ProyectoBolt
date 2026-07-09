package com.example.controlbpt;
// Librerias
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;
import java.util.ArrayList;
import java.util.List;

public class CustomPieChart extends View {
    //Clase para graficar el pie chart
    public static class PieData {
        public String name;
        public float value;
        public PieData(String name, float value) {
            this.name = name;
            this.value = value;
        }
    }
    //Variables globales
    private List<PieData> dataList;

    public CustomPieChart(Context context) {
        super(context);
    }

    public CustomPieChart(Context context, AttributeSet attrs) {
        super(context, attrs);
    }
    //Metodo para establecer los datos del pie chart
    public void setData(List<PieData> dataList) {
        this.dataList = agruparPequenos(dataList, 0.05f);
        invalidate();
    }
    // Metodo para agrupar los datos pequeños
    private List<PieData> agruparPequenos(List<PieData> lista, float umbral) {
        if (lista == null || lista.isEmpty()) return null;
        float total = 0;
        for (PieData d : lista) total += d.value;

        List<PieData> nueva = new ArrayList<>();
        float otros = 0;

        for (PieData d : lista) {
            if (d.value / total < umbral) {
                otros += d.value;
            } else {
                nueva.add(d);
            }
        }
        if (otros > 0) nueva.add(new PieData("Otros", otros));

        return nueva;
    }
    //Metodo para dibujar el pie chart
    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        if (dataList == null || dataList.isEmpty()) return;

        float total = 0;
        for (PieData d : dataList) total += d.value;
        if (total == 0) return;

        int width = getWidth();
        int height = getHeight();
        int radius = Math.min(width, height) / 3;

        float startAngle = 0;
        Paint paint = new Paint();
        paint.setAntiAlias(true);

        Paint textPaint = new Paint();
        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(30f);
        textPaint.setFakeBoldText(true);
        textPaint.setTextAlign(Paint.Align.CENTER);

        int[] colors = {
                Color.CYAN, Color.MAGENTA, Color.GREEN, Color.YELLOW, Color.BLUE, Color.RED, Color.LTGRAY
        };

        int i = 0;
        for (PieData d : dataList) {
            if (d.value <= 0) continue;

            float sweepAngle = (d.value / total) * 360;

            paint.setColor(colors[i % colors.length]);
            canvas.drawArc(
                    width / 2 - radius, height / 2 - radius,
                    width / 2 + radius, height / 2 + radius,
                    startAngle, sweepAngle, true, paint);

            float angle = (float) Math.toRadians(startAngle + sweepAngle / 2);
            float x = (float) (width / 2 + (radius + 60) * Math.cos(angle));
            float y = (float) (height / 2 + (radius + 60) * Math.sin(angle));

            String label = d.name + " " + Math.round((d.value / total) * 100) + "%";
            canvas.drawText(label, x, y, textPaint);

            startAngle += sweepAngle;
            i++;
        }
    }
}




