package com.rianda.kecerdasanbisnis;

import android.content.Context;
import android.widget.TextView;

import com.github.mikephil.charting.components.MarkerView;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.highlight.Highlight;
import com.github.mikephil.charting.utils.MPPointF;
import java.util.Locale;

public class CustomMarkerView extends MarkerView {

    private final TextView tvContent;
    private final String[] labels;
    private final boolean isPercentage;

    public CustomMarkerView(Context context, int layoutResource, String[] labels, boolean isPercentage) {
        super(context, layoutResource);
        tvContent = findViewById(R.id.tvContent);
        this.labels = labels;
        this.isPercentage = isPercentage;
    }

    @Override
    public void refreshContent(Entry e, Highlight highlight) {
        if (e instanceof PieEntry) {
            tvContent.setText(((PieEntry) e).getLabel() + ": " + (int) e.getY() + "%");
        } else {
            int index = (int) e.getX();
            String header = "";
            if (labels != null && index >= 0 && index < labels.length) {
                header = labels[index];
            }
            
            String labelName = "";
            if (highlight.getDataSetIndex() == 0) labelName = "Omzet Bersih";
            else if (highlight.getDataSetIndex() == 1) labelName = "Profit";
            else labelName = "Lainnya";

            String value = String.format(Locale.getDefault(), "%,.0f", e.getY() * 1000000);
            if (isPercentage) value = String.format(Locale.getDefault(), "%.1f%%", e.getY());
            
            tvContent.setText(header + "\n" + labelName + ": " + value);
        }

        super.refreshContent(e, highlight);
    }

    @Override
    public MPPointF getOffset() {
        return new MPPointF(-(getWidth() / 2f), -getHeight());
    }
}