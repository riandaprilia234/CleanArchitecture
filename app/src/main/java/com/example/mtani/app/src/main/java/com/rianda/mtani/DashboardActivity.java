package com.rianda.mtani;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.google.android.material.navigation.NavigationView;

import java.util.ArrayList;
import java.util.List;

public class DashboardActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        drawerLayout = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar,
                R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        findViewById(R.id.btn_notification).setOnClickListener(v -> 
            Toast.makeText(this, "Tidak ada notifikasi baru", Toast.LENGTH_SHORT).show()
        );

        setupCharts();

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    private void setupCharts() {
        // Line Chart (Budidaya)
        LineChart lineChart = findViewById(R.id.lineChart);
        List<Entry> lineEntries = new ArrayList<>();
        lineEntries.add(new Entry(1, 20));
        lineEntries.add(new Entry(2, 45));
        lineEntries.add(new Entry(3, 35));
        lineEntries.add(new Entry(4, 80));

        LineDataSet lineDataSet = new LineDataSet(lineEntries, "Progres");
        lineDataSet.setColor(getResources().getColor(android.R.color.holo_green_dark));
        lineDataSet.setCircleColor(getResources().getColor(android.R.color.holo_green_dark));
        
        LineData lineData = new LineData(lineDataSet);
        lineChart.setData(lineData);
        lineChart.getDescription().setEnabled(false);
        lineChart.invalidate();

        // Bar Chart (Transaksi)
        BarChart barChart = findViewById(R.id.barChart);
        List<BarEntry> barEntries = new ArrayList<>();
        barEntries.add(new BarEntry(1, 10));
        barEntries.add(new BarEntry(2, 25));
        barEntries.add(new BarEntry(3, 40));
        barEntries.add(new BarEntry(4, 30));

        BarDataSet barDataSet = new BarDataSet(barEntries, "Transaksi (M)");
        barDataSet.setColor(getResources().getColor(android.R.color.holo_blue_dark));
        
        BarData barData = new BarData(barDataSet);
        barChart.setData(barData);
        barChart.getDescription().setEnabled(false);
        barChart.invalidate();
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        
        if (id == R.id.nav_logout) {
            finish();
        } else if (id == R.id.nav_petani) {
            startActivity(new Intent(this, RegistrasiPetaniActivity.class));
        } else if (id == R.id.nav_budidaya) {
            startActivity(new Intent(this, MonitoringBudidayaActivity.class));
        } else if (id == R.id.nav_prakredit) {
            startActivity(new Intent(this, PraKreditActivity.class));
        } else if (id == R.id.nav_procurement) {
            startActivity(new Intent(this, VendorProcurementActivity.class));
        } else if (id == R.id.nav_pembayaran) {
            startActivity(new Intent(this, PembayaranActivity.class));
        } else if (id == R.id.nav_panen) {
            startActivity(new Intent(this, PanenPelunasanActivity.class));
        } else if (id == R.id.nav_security) {
            startActivity(new Intent(this, SecurityAdminActivity.class));
        } else {
            Toast.makeText(this, item.getTitle() + " terpilih", Toast.LENGTH_SHORT).show();
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }
}
