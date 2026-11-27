package com.rianda.kecerdasanbisnis;

import android.content.Context;
import android.widget.TextView;

import com.github.mikephil.charting.components.MarkerView;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.highlight.Highlight;
import com.github.mikephil.charting.utils.MPPointF;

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
            String label = "";
            if (labels != null && index >= 0 && index < labels.length) {
                label = labels[index];
            }
            
            String prefix = isPercentage ? "" : "Rp ";
            String suffix = isPercentage ? "%" : " Jt";
            
            tvContent.setText(label + "\n" + prefix + e.getY() + suffix);
        }

        super.refreshContent(e, highlight);
    }

    @Override
    public MPPointF getOffset() {
        return new MPPointF(-(getWidth() / 2f), -getHeight());
    }
}