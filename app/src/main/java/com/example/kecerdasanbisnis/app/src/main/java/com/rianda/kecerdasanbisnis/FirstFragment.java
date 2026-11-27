package com.rianda.kecerdasanbisnis;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.CombinedChart;
import com.github.mikephil.charting.charts.HorizontalBarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.CombinedData;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.rianda.kecerdasanbisnis.databinding.FragmentFirstBinding;
import androidx.navigation.fragment.NavHostFragment;

import com.github.mikephil.charting.highlight.Highlight;
import com.github.mikephil.charting.listener.OnChartValueSelectedListener;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public class FirstFragment extends Fragment {

    private FragmentFirstBinding binding;

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState
    ) {

        binding = FragmentFirstBinding.inflate(inflater, container, false);
        return binding.getRoot();

    }

    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        setupKpiCards();
        setupCharts();

        binding.buttonNext.setOnClickListener(v ->
                NavHostFragment.findNavController(FirstFragment.this)
                        .navigate(R.id.action_FirstFragment_to_SecondFragment)
        );
    }

    private void setupCharts() {
        setupMonthlyTrendChart();
        setupTopCategoryChart();
        setupBranchPerformanceChart();
        setupMembershipChart();
        setupMarginByCategoryChart();
    }

    private void setupMarginByCategoryChart() {
        HorizontalBarChart chart = binding.horizontalBarChartMargin;
        chart.getDescription().setEnabled(false);
        chart.setDrawGridBackground(false);
        chart.setTouchEnabled(true);
        chart.setDragEnabled(false);
        chart.setScaleEnabled(false);
        chart.setPinchZoom(false);

        String[] categories = new String[]{"Elektronik", "Komputer", "Mobile"};
        
        ArrayList<BarEntry> entries = new ArrayList<>();
        entries.add(new BarEntry(0, 28.1f));
        entries.add(new BarEntry(1, 29.2f));
        entries.add(new BarEntry(2, 44.5f));
        
        BarDataSet set = new BarDataSet(entries, "Profit Margin %");
        set.setColors(new int[]{
                Color.parseColor("#1565C0"), // Elektronik: Dark Blue
                Color.parseColor("#512DA8"), // Komputer: Dark Purple
                Color.parseColor("#388E3C")  // Mobile: Dark Green
        });
        set.setValueTextSize(10f);
        set.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return value + "%";
            }
        });
        
        BarData data = new BarData(set);
        data.setBarWidth(0.6f);
        chart.setData(data);
        
        XAxis xAxis = chart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setValueFormatter(new IndexAxisValueFormatter(categories));
        xAxis.setGranularity(1f);
        xAxis.setDrawGridLines(false);
        
        YAxis yAxis = chart.getAxisLeft();
        yAxis.setAxisMinimum(0f);
        yAxis.setAxisMaximum(60f);
        yAxis.setLabelCount(7);
        yAxis.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return (int)value + "%";
            }
        });
        
        chart.getAxisRight().setEnabled(false);
        chart.animateY(1200);

        CustomMarkerView marker = new CustomMarkerView(getContext(), R.layout.custom_marker_view, categories, true);
        marker.setChartView(chart);
        chart.setMarker(marker);

        chart.invalidate();
    }

    private void setupMonthlyTrendChart() {
        CombinedChart chart = binding.combinedChart;
        chart.getDescription().setEnabled(false);
        chart.setDrawGridBackground(false);
        chart.setDrawBarShadow(false);
        chart.setHighlightFullBarEnabled(false);
        chart.setTouchEnabled(true);
        chart.setDragEnabled(false);
        chart.setScaleEnabled(false);
        chart.setPinchZoom(false);

        String[] months = new String[]{"Jan", "Feb", "Mar", "Apr", "Mei", "Jun"};
        
        CustomMarkerView marker = new CustomMarkerView(getContext(), R.layout.custom_marker_view, months, false);
        marker.setChartView(chart);
        chart.setMarker(marker);

        CombinedData data = new CombinedData();
        
        // 1. Bar Data (Omzet Bersih) - Light Blue
        ArrayList<BarEntry> barEntries = new ArrayList<>();
        barEntries.add(new BarEntry(0, 12.0f));
        barEntries.add(new BarEntry(1, 14.0f));
        barEntries.add(new BarEntry(2, 14.5f));
        barEntries.add(new BarEntry(3, 18.2f));
        barEntries.add(new BarEntry(4, 16.4f));
        barEntries.add(new BarEntry(5, 17.8f));
        
        BarDataSet barSet = new BarDataSet(barEntries, "Omzet Bersih (Rp)");
        barSet.setColor(Color.parseColor("#BBDEFB")); // Light Blue
        barSet.setBarBorderColor(Color.parseColor("#2196F3"));
        barSet.setBarBorderWidth(1f);
        barSet.setDrawValues(false);
        
        // 2. Line Data (Profit) - Green
        ArrayList<Entry> profitEntries = new ArrayList<>();
        profitEntries.add(new Entry(0, 3.5f));
        profitEntries.add(new Entry(1, 4.3f));
        profitEntries.add(new Entry(2, 4.6f));
        profitEntries.add(new Entry(3, 5.4f));
        profitEntries.add(new Entry(4, 5.0f));
        profitEntries.add(new Entry(5, 5.3f));
        
        LineDataSet profitSet = new LineDataSet(profitEntries, "Profit");
        profitSet.setColor(Color.parseColor("#43A047")); // Dark Green
        profitSet.setLineWidth(2.5f);
        profitSet.setCircleColor(Color.parseColor("#43A047"));
        profitSet.setCircleRadius(5f);
        profitSet.setDrawCircleHole(false);
        profitSet.setDrawValues(false);
        
        // 3. Line Data (Jml Transaksi) - Brown Dashed
        ArrayList<Entry> trxEntries = new ArrayList<>();
        trxEntries.add(new Entry(0, 31f));
        trxEntries.add(new Entry(1, 34f));
        trxEntries.add(new Entry(2, 37f));
        trxEntries.add(new Entry(3, 40f));
        trxEntries.add(new Entry(4, 43f));
        trxEntries.add(new Entry(5, 46f));
        
        LineDataSet trxSet = new LineDataSet(trxEntries, "Jml Transaksi");
        trxSet.setColor(Color.parseColor("#795548")); // Brown
        trxSet.setLineWidth(2f);
        trxSet.setCircleColor(Color.parseColor("#795548"));
        trxSet.setCircleRadius(4f);
        trxSet.enableDashedLine(10f, 5f, 0f);
        trxSet.setAxisDependency(YAxis.AxisDependency.RIGHT);
        trxSet.setDrawValues(false);
        
        data.setData(new BarData(barSet));
        LineData lineData = new LineData();
        lineData.addDataSet(profitSet);
        lineData.addDataSet(trxSet);
        data.setData(lineData);
        
        // Axis Styling
        XAxis xAxis = chart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setValueFormatter(new IndexAxisValueFormatter(months));
        xAxis.setDrawGridLines(false);
        
        YAxis leftAxis = chart.getAxisLeft();
        leftAxis.setAxisMinimum(0f);
        leftAxis.setAxisMaximum(20f);
        leftAxis.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return "Rp" + value + "Jt";
            }
        });
        
        YAxis rightAxis = chart.getAxisRight();
        rightAxis.setAxisMinimum(0f);
        rightAxis.setAxisMaximum(50f);
        rightAxis.setDrawGridLines(false);
        rightAxis.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return (int)value + " trx";
            }
        });
        
        chart.setData(data);
        chart.invalidate();
    }

    private void setupTopCategoryChart() {
        HorizontalBarChart chart = binding.horizontalBarChart;
        chart.getDescription().setEnabled(false);
        chart.setDrawGridBackground(false);
        chart.setTouchEnabled(true);
        chart.setDragEnabled(false);
        chart.setScaleEnabled(false);
        chart.setPinchZoom(false);

        String[] categories = new String[]{"Elektronik", "Komputer", "Mobile"};
        
        CustomMarkerView marker = new CustomMarkerView(getContext(), R.layout.custom_marker_view, categories, false);
        marker.setChartView(chart);
        chart.setMarker(marker);

        // Bar Data: Profit (Dark) & Omzet (Light)
        ArrayList<BarEntry> profitEntries = new ArrayList<>();
        profitEntries.add(new BarEntry(0, 15f));
        profitEntries.add(new BarEntry(1, 8f));
        profitEntries.add(new BarEntry(2, 5f));
        
        ArrayList<BarEntry> omzetEntries = new ArrayList<>();
        omzetEntries.add(new BarEntry(0, 58f));
        omzetEntries.add(new BarEntry(1, 25f));
        omzetEntries.add(new BarEntry(2, 10f));
        
        BarDataSet profitSet = new BarDataSet(profitEntries, "Profit");
        profitSet.setColors(new int[]{
                Color.parseColor("#1565C0"), // Dark Blue
                Color.parseColor("#512DA8"), // Dark Purple
                Color.parseColor("#8D6E63")  // Brown
        });
        profitSet.setDrawValues(false);

        BarDataSet omzetSet = new BarDataSet(omzetEntries, "Omzet Bersih");
        omzetSet.setColors(new int[]{
                Color.parseColor("#BBDEFB"), // Light Blue
                Color.parseColor("#D1C4E9"), // Light Purple
                Color.parseColor("#F8BBD0")  // Light Brown/Pink
        });
        omzetSet.setDrawValues(false);
        
        BarData data = new BarData(profitSet, omzetSet);
        data.setBarWidth(0.35f);
        
        chart.setData(data);
        
        // Grouping bars
        chart.groupBars(-0.5f, 0.3f, 0.05f); 
        
        XAxis xAxis = chart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setValueFormatter(new IndexAxisValueFormatter(categories));
        xAxis.setGranularity(1f);
        xAxis.setCenterAxisLabels(true);
        xAxis.setDrawGridLines(false);
        xAxis.setAxisMinimum(-0.5f);
        xAxis.setAxisMaximum(2.5f);
        
        YAxis yAxis = chart.getAxisLeft();
        yAxis.setAxisMinimum(0f);
        yAxis.setAxisMaximum(60f);
        yAxis.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return (int)value + "Jt";
            }
        });
        chart.getAxisRight().setEnabled(false);
        
        chart.animateY(1000);
        chart.invalidate();
    }

    private void setupBranchPerformanceChart() {
        BarChart chart = binding.barChart;
        chart.getDescription().setEnabled(false);
        chart.setDrawGridBackground(false);
        chart.setTouchEnabled(true);
        chart.setDragEnabled(false);
        chart.setScaleEnabled(false);
        chart.setPinchZoom(false);
        
        String[] branches = new String[]{"Sby Barat", "Sby Timur", "Malang", "Gresik", "Sidoarjo"};
        
        CustomMarkerView marker = new CustomMarkerView(getContext(), R.layout.custom_marker_view, branches, false);
        marker.setChartView(chart);
        chart.setMarker(marker);

        // Mall Data (Darker bars)
        ArrayList<BarEntry> mallEntries = new ArrayList<>();
        mallEntries.add(new BarEntry(0, 25.5f));
        mallEntries.add(new BarEntry(1, 24.0f));
        mallEntries.add(new BarEntry(2, 15.0f));
        mallEntries.add(new BarEntry(3, 14.2f));
        mallEntries.add(new BarEntry(4, 13.5f));
        
        // Street Data (Lighter bars)
        ArrayList<BarEntry> streetEntries = new ArrayList<>();
        streetEntries.add(new BarEntry(0, 7.5f));
        streetEntries.add(new BarEntry(1, 6.5f));
        streetEntries.add(new BarEntry(2, 4.8f));
        streetEntries.add(new BarEntry(3, 4.2f));
        streetEntries.add(new BarEntry(4, 4.5f));
        
        BarDataSet mallSet = new BarDataSet(mallEntries, "Mall");
        mallSet.setColors(new int[]{
                Color.parseColor("#1565C0"), // Sby Barat: Dark Blue
                Color.parseColor("#795548"), // Sby Timur: Dark Brown
                Color.parseColor("#795548"), // Malang: Dark Brown
                Color.parseColor("#795548"), // Gresik: Dark Brown
                Color.parseColor("#1565C0")  // Sidoarjo: Dark Blue
        });
        mallSet.setDrawValues(false);

        BarDataSet streetSet = new BarDataSet(streetEntries, "Street");
        streetSet.setColors(new int[]{
                Color.parseColor("#BBDEFB"), // Sby Barat: Light Blue
                Color.parseColor("#FFCC80"), // Sby Timur: Light Orange
                Color.parseColor("#FFCC80"), // Malang: Light Orange
                Color.parseColor("#FFCC80"), // Gresik: Light Orange
                Color.parseColor("#BBDEFB")  // Sidoarjo: Light Blue
        });
        streetSet.setDrawValues(false);
        
        BarData data = new BarData(mallSet, streetSet);
        data.setBarWidth(0.35f);
        chart.setData(data);
        
        chart.groupBars(-0.5f, 0.2f, 0.05f);
        
        XAxis xAxis = chart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setCenterAxisLabels(true);
        xAxis.setValueFormatter(new IndexAxisValueFormatter(branches));
        xAxis.setDrawGridLines(false);
        xAxis.setAxisMinimum(-0.5f);
        xAxis.setAxisMaximum(4.5f);
        
        YAxis leftAxis = chart.getAxisLeft();
        leftAxis.setAxisMinimum(0f);
        leftAxis.setAxisMaximum(30f);
        leftAxis.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return (int)value + "Jt";
            }
        });
        
        chart.getAxisRight().setEnabled(false);
        chart.invalidate();
    }

    private void setupMembershipChart() {
        PieChart chart = binding.pieChart;
        chart.getDescription().setEnabled(false);
        chart.setUsePercentValues(true);
        chart.setHoleRadius(60f);
        chart.setTransparentCircleRadius(65f);
        chart.setDrawHoleEnabled(true);
        chart.setHoleColor(Color.WHITE);
        chart.setTouchEnabled(true);
        chart.setRotationEnabled(false);
        
        CustomMarkerView marker = new CustomMarkerView(getContext(), R.layout.custom_marker_view, null, true);
        marker.setChartView(chart);
        chart.setMarker(marker);

        ArrayList<PieEntry> entries = new ArrayList<>();
        entries.add(new PieEntry(37f, "Member Gold"));
        entries.add(new PieEntry(33f, "Member Silver"));
        entries.add(new PieEntry(30f, "Non Member"));
        
        PieDataSet set = new PieDataSet(entries, "");
        set.setColors(new int[]{
                Color.parseColor("#1565C0"), // Dark Blue
                Color.parseColor("#512DA8"), // Purple
                Color.parseColor("#9E9E9E")  // Grey
        });
        set.setSliceSpace(2f);
        set.setDrawValues(false);
        
        PieData data = new PieData(set);
        chart.setData(data);
        
        chart.getLegend().setEnabled(true);
        chart.setDrawEntryLabels(false); // Labels in legend
        
        chart.animateY(1400);
        chart.invalidate();
    }

    private void setupKpiCards() {
        int colorOmzet = ContextCompat.getColor(requireContext(), R.color.kpi_omzet);
        int colorProfit = ContextCompat.getColor(requireContext(), R.color.kpi_profit);
        int colorMargin = ContextCompat.getColor(requireContext(), R.color.kpi_margin);
        int colorTransaksi = ContextCompat.getColor(requireContext(), R.color.kpi_transaksi);
        int colorBasket = ContextCompat.getColor(requireContext(), R.color.kpi_basket);

        // Omzet
        binding.cardOmzet.tvKpiTitle.setText("Total Omzet Bersih");
        binding.cardOmzet.tvKpiValue.setText("Rp 93,23 Jt");
        binding.cardOmzet.tvKpiValue.setTextColor(colorOmzet);
        binding.cardOmzet.vTopLine.setBackgroundColor(colorOmzet);
        binding.cardOmzet.tvKpiTrend.setText("Tren naik +2.5%");

        // Profit
        binding.cardProfit.tvKpiTitle.setText("Total Profit");
        binding.cardProfit.tvKpiValue.setText("Rp 28,05 Jt");
        binding.cardProfit.tvKpiValue.setTextColor(colorProfit);
        binding.cardProfit.vTopLine.setBackgroundColor(colorProfit);
        binding.cardProfit.tvKpiTrend.setText("Jan-Jun kenaikan");

        // Margin
        binding.cardMargin.tvKpiTitle.setText("Profit Margin");
        binding.cardMargin.tvKpiValue.setText("30,08%");
        binding.cardMargin.tvKpiValue.setTextColor(colorMargin);
        binding.cardMargin.vTopLine.setBackgroundColor(colorMargin);
        binding.cardMargin.tvKpiTrend.setText("Melalui 44,5% tertinggi");

        // Transaksi
        binding.cardTransaksi.tvKpiTitle.setText("Total Transaksi");
        binding.cardTransaksi.tvKpiValue.setText("231 Trx");
        binding.cardTransaksi.tvKpiValue.setTextColor(colorTransaksi);
        binding.cardTransaksi.vTopLine.setBackgroundColor(colorTransaksi);
        binding.cardTransaksi.tvKpiTrend.setText("▲ 10-15 bln (+28%)");

        // Avg Basket
        binding.cardAvgBasket.tvKpiTitle.setText("Avg Basket Size");
        binding.cardAvgBasket.tvKpiValue.setText("Rp 403.592");
        binding.cardAvgBasket.tvKpiValue.setTextColor(colorBasket);
        binding.cardAvgBasket.vTopLine.setBackgroundColor(colorBasket);
        binding.cardAvgBasket.tvKpiTrend.setText("per transaksi");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

}