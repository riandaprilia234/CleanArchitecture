package com.rianda.teh_kota.ui;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.FrameLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.textfield.TextInputEditText;
import com.rianda.teh_kota.R;
import com.rianda.teh_kota.data.entity.DetailTransaksiEntity;
import com.rianda.teh_kota.data.entity.MenuEntity;
import com.rianda.teh_kota.data.entity.TransaksiEntity;
import com.rianda.teh_kota.data.entity.UserEntity;
import com.rianda.teh_kota.ui.adapter.MenuManagementAdapter;
import com.rianda.teh_kota.ui.adapter.TransaksiHistoryAdapter;
import com.rianda.teh_kota.util.FormatHelper;
import com.rianda.teh_kota.util.PdfReceiptHelper;
import com.rianda.teh_kota.util.SessionManager;
import com.rianda.teh_kota.viewmodel.OwnerViewModel;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class OwnerActivity extends AppCompatActivity {

    private OwnerViewModel ownerViewModel;
    private SessionManager sessionManager;
    private UserEntity currentUser;

    private TextView tvOwnerInfo;
    private MaterialButton btnOwnerLogout;
    private TabLayout tabLayoutOwner;

    // Tab 1: Closing & Rekapitulasi
    private ScrollView layoutDashboardClosing;
    private TextView tvDateHeader;
    private TextView tvTotalOmzet;
    private TextView tvOmzetTunai;
    private TextView tvOmzetQRIS;
    private TextView tvTotalTrxCount;
    private RecyclerView rvTransaksiClosing;
    private TextView tvEmptyTransaksi;
    private TransaksiHistoryAdapter transaksiAdapter;

    // Tab 2: Manajemen Menu
    private FrameLayout layoutCatalogManagement;
    private RecyclerView rvMenuManagement;
    private TextView tvEmptyMenuMgmt;
    private ExtendedFloatingActionButton fabAddMenu;
    private MenuManagementAdapter menuManagementAdapter;

    private final String[] KATEGORI_OPTIONS = {
            "Tea Series",
            "Yakult Series",
            "Blend Series",
            "Coffee Series"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_owner);

        // Dynamic System Status Bar Insets Handling (Mencegah Tabrakan dengan Jam HP)
        View mainView = findViewById(R.id.mainOwner);
        if (mainView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(0, systemBars.top, 0, 0);
                return insets;
            });
        }

        sessionManager = new SessionManager(this);
        currentUser = sessionManager.getCurrentUser();

        if (currentUser == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        ownerViewModel = new ViewModelProvider(this).get(OwnerViewModel.class);

        initViews();
        setupRecyclerViews();
        setupObservers();
        setupListeners();
    }

    private void initViews() {
        tvOwnerInfo = findViewById(R.id.tvOwnerInfo);
        btnOwnerLogout = findViewById(R.id.btnOwnerLogout);
        tabLayoutOwner = findViewById(R.id.tabLayoutOwner);

        // Tab 1 Views
        layoutDashboardClosing = findViewById(R.id.layoutDashboardClosing);
        tvDateHeader = findViewById(R.id.tvDateHeader);
        tvTotalOmzet = findViewById(R.id.tvTotalOmzet);
        tvOmzetTunai = findViewById(R.id.tvOmzetTunai);
        tvOmzetQRIS = findViewById(R.id.tvOmzetQRIS);
        tvTotalTrxCount = findViewById(R.id.tvTotalTrxCount);
        rvTransaksiClosing = findViewById(R.id.rvTransaksiClosing);
        tvEmptyTransaksi = findViewById(R.id.tvEmptyTransaksi);

        // Tab 2 Views
        layoutCatalogManagement = findViewById(R.id.layoutCatalogManagement);
        rvMenuManagement = findViewById(R.id.rvMenuManagement);
        tvEmptyMenuMgmt = findViewById(R.id.tvEmptyMenuMgmt);
        fabAddMenu = findViewById(R.id.fabAddMenu);

        String outlet = currentUser.getId_outlet() != null ? currentUser.getId_outlet() : "OUTLET-01";
        tvOwnerInfo.setText(currentUser.getNama() + " (" + currentUser.getRole() + ") • " + outlet);
        tvDateHeader.setText(FormatHelper.formatDateOnly(System.currentTimeMillis()));
    }

    private void setupRecyclerViews() {
        // Tab 1: Transaksi Closing List
        rvTransaksiClosing.setLayoutManager(new LinearLayoutManager(this));
        transaksiAdapter = new TransaksiHistoryAdapter(this::showDetailTransaksiDialog);
        rvTransaksiClosing.setAdapter(transaksiAdapter);

        // Tab 2: Menu Catalog Management List
        rvMenuManagement.setLayoutManager(new LinearLayoutManager(this));
        menuManagementAdapter = new MenuManagementAdapter(new MenuManagementAdapter.OnMenuActionListener() {
            @Override
            public void onEdit(MenuEntity menu) {
                showMenuFormDialog(menu);
            }

            @Override
            public void onDelete(MenuEntity menu) {
                confirmDeleteMenu(menu);
            }
        });
        rvMenuManagement.setAdapter(menuManagementAdapter);
    }

    private void setupObservers() {
        // SQL Aggregation Observers for Closing / Rekapitulasi Harian
        ownerViewModel.getTotalOmzet().observe(this, total -> {
            double amount = total != null ? total : 0.0;
            tvTotalOmzet.setText(FormatHelper.formatRupiah(amount));
        });

        ownerViewModel.getOmzetTunai().observe(this, tunai -> {
            double amount = tunai != null ? tunai : 0.0;
            tvOmzetTunai.setText(FormatHelper.formatRupiah(amount));
        });

        ownerViewModel.getOmzetQRIS().observe(this, qris -> {
            double amount = qris != null ? qris : 0.0;
            tvOmzetQRIS.setText(FormatHelper.formatRupiah(amount));
        });

        ownerViewModel.getTransaksiCount().observe(this, count -> {
            int totalCount = count != null ? count : 0;
            tvTotalTrxCount.setText(totalCount + " Transaksi Selesai");
        });

        ownerViewModel.getTransaksiList().observe(this, list -> {
            transaksiAdapter.setTransaksiList(list);
            if (list == null || list.isEmpty()) {
                tvEmptyTransaksi.setVisibility(View.VISIBLE);
                rvTransaksiClosing.setVisibility(View.GONE);
            } else {
                tvEmptyTransaksi.setVisibility(View.GONE);
                rvTransaksiClosing.setVisibility(View.VISIBLE);
            }
        });

        // Menu CRUD Observer
        ownerViewModel.getAllMenu().observe(this, menus -> {
            menuManagementAdapter.setMenuList(menus);
            if (menus == null || menus.isEmpty()) {
                tvEmptyMenuMgmt.setVisibility(View.VISIBLE);
            } else {
                tvEmptyMenuMgmt.setVisibility(View.GONE);
            }
        });
    }

    private void setupListeners() {
        btnOwnerLogout.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Konfirmasi Keluar")
                    .setMessage("Apakah Anda yakin ingin keluar dari akun Owner?")
                    .setPositiveButton("Ya, Keluar", (dialog, which) -> {
                        sessionManager.logout();
                        startActivity(new Intent(OwnerActivity.this, LoginActivity.class));
                        finish();
                    })
                    .setNegativeButton("Batal", null)
                    .show();
        });

        tabLayoutOwner.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (tab.getPosition() == 0) {
                    layoutDashboardClosing.setVisibility(View.VISIBLE);
                    layoutCatalogManagement.setVisibility(View.GONE);
                } else {
                    layoutDashboardClosing.setVisibility(View.GONE);
                    layoutCatalogManagement.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });

        fabAddMenu.setOnClickListener(v -> showMenuFormDialog(null));
    }

    // =========================================================================
    // DIALOG: DETAIL TRANSAKSI CLOSING & SHARE STRUK
    // =========================================================================
    private void showDetailTransaksiDialog(TransaksiEntity transaksi) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_detail_transaksi, null);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        TextView tvHeader = dialogView.findViewById(R.id.tvDetailTrxHeader);
        TextView tvMeta = dialogView.findViewById(R.id.tvDetailTrxMeta);
        TextView tvItemsList = dialogView.findViewById(R.id.tvDetailItemsList);
        TextView tvTotal = dialogView.findViewById(R.id.tvDetailTotalTagihan);
        MaterialButton btnPrintPdf = dialogView.findViewById(R.id.btnSharePdfOwner);
        MaterialButton btnClose = dialogView.findViewById(R.id.btnDetailTrxClose);

        tvHeader.setText("Detail Transaksi #" + transaksi.getId_transaksi());
        tvMeta.setText(FormatHelper.formatDateTime(transaksi.getWaktu_transaksi()) + " • Metode: " + transaksi.getMetode_bayar());
        tvTotal.setText(FormatHelper.formatRupiah(transaksi.getTotal_tagihan()));

        final List<DetailTransaksiEntity>[] detailsHolder = new List[]{new ArrayList<>()};

        ownerViewModel.getDetailTransaksi(transaksi.getId_transaksi()).observe(this, details -> {
            if (details != null && !details.isEmpty()) {
                detailsHolder[0] = details;
                StringBuilder sb = new StringBuilder();
                for (DetailTransaksiEntity d : details) {
                    sb.append("• ").append(d.getNama_produk())
                            .append(" (x").append(d.getQty()).append(") - ")
                            .append(FormatHelper.formatRupiah(d.getSubtotal()));
                    if (d.getCatatan_topping() != null && !d.getCatatan_topping().equalsIgnoreCase("Normal")) {
                        sb.append(" [").append(d.getCatatan_topping()).append("]");
                    }
                    sb.append("\n");
                }
                tvItemsList.setText(sb.toString().trim());
            } else {
                tvItemsList.setText("Tidak ada detail item.");
            }
        });

        btnPrintPdf.setOnClickListener(v -> {
            File pdfFile = PdfReceiptHelper.generateReceiptPdf(this, transaksi, detailsHolder[0], currentUser);
            if (pdfFile != null && pdfFile.exists()) {
                PdfReceiptHelper.printReceiptPdf(this, pdfFile, transaksi);
            } else {
                Toast.makeText(this, "Gagal membuat dokumen struk", Toast.LENGTH_SHORT).show();
            }
        });

        btnClose.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    // =========================================================================
    // DIALOG: FORM TAMBAH / EDIT MENU (KATALOG CRUD)
    // =========================================================================
    private void showMenuFormDialog(MenuEntity menuToEdit) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_form_menu, null);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        TextView tvTitle = dialogView.findViewById(R.id.tvFormMenuTitle);
        TextInputEditText etNama = dialogView.findViewById(R.id.etMenuNama);
        Spinner spinnerKategori = dialogView.findViewById(R.id.spinnerMenuKategori);
        TextInputEditText etHarga = dialogView.findViewById(R.id.etMenuHarga);
        MaterialButton btnCancel = dialogView.findViewById(R.id.btnMenuFormCancel);
        MaterialButton btnSave = dialogView.findViewById(R.id.btnMenuFormSave);

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                KATEGORI_OPTIONS
        );
        spinnerKategori.setAdapter(spinnerAdapter);

        boolean isEdit = (menuToEdit != null);
        if (isEdit) {
            tvTitle.setText("Edit Menu Teh Kota");
            etNama.setText(menuToEdit.getNama_menu());
            etHarga.setText(String.valueOf((long) menuToEdit.getHarga()));

            for (int i = 0; i < KATEGORI_OPTIONS.length; i++) {
                if (KATEGORI_OPTIONS[i].equalsIgnoreCase(menuToEdit.getKategori())) {
                    spinnerKategori.setSelection(i);
                    break;
                }
            }
        } else {
            tvTitle.setText("Tambah Menu Baru");
        }

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnSave.setOnClickListener(v -> {
            String nama = etNama.getText() != null ? etNama.getText().toString().trim() : "";
            String hargaStr = etHarga.getText() != null ? etHarga.getText().toString().trim() : "";
            String kategori = spinnerKategori.getSelectedItem().toString();

            if (nama.isEmpty()) {
                etNama.setError("Nama menu wajib diisi");
                return;
            }

            if (hargaStr.isEmpty()) {
                etHarga.setError("Harga menu wajib diisi");
                return;
            }

            double harga;
            try {
                harga = Double.parseDouble(hargaStr);
            } catch (NumberFormatException e) {
                etHarga.setError("Harga harus berupa angka");
                return;
            }

            if (isEdit) {
                menuToEdit.setNama_menu(nama);
                menuToEdit.setKategori(kategori);
                menuToEdit.setHarga(harga);
                ownerViewModel.updateMenu(menuToEdit);
                Toast.makeText(OwnerActivity.this, "Menu berhasil diperbarui", Toast.LENGTH_SHORT).show();
            } else {
                MenuEntity newMenu = new MenuEntity(nama, kategori, harga);
                ownerViewModel.addMenu(newMenu);
                Toast.makeText(OwnerActivity.this, "Menu baru berhasil ditambahkan", Toast.LENGTH_SHORT).show();
            }

            dialog.dismiss();
        });

        dialog.show();
    }

    private void confirmDeleteMenu(MenuEntity menu) {
        new AlertDialog.Builder(this)
                .setTitle("Hapus Menu")
                .setMessage("Apakah Anda yakin ingin menghapus \"" + menu.getNama_menu() + "\"?")
                .setPositiveButton("Hapus", (dialog, which) -> {
                    ownerViewModel.deleteMenu(menu);
                    Toast.makeText(OwnerActivity.this, "Menu berhasil dihapus", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Batal", null)
                .show();
    }
}
