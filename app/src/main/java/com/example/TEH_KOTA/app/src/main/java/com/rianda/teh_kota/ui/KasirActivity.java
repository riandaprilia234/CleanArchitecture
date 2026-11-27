package com.rianda.teh_kota.ui;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.CheckBox;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.rianda.teh_kota.R;
import com.rianda.teh_kota.data.entity.DetailTransaksiEntity;
import com.rianda.teh_kota.data.entity.MenuEntity;
import com.rianda.teh_kota.data.entity.TransaksiEntity;
import com.rianda.teh_kota.data.entity.UserEntity;
import com.rianda.teh_kota.data.model.CartItem;
import com.rianda.teh_kota.data.repository.TransaksiRepository;
import com.rianda.teh_kota.ui.adapter.CartAdapter;
import com.rianda.teh_kota.ui.adapter.MenuAdapter;
import com.rianda.teh_kota.util.FormatHelper;
import com.rianda.teh_kota.util.PdfReceiptHelper;
import com.rianda.teh_kota.util.SessionManager;
import com.rianda.teh_kota.viewmodel.KasirViewModel;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class KasirActivity extends AppCompatActivity {

    private KasirViewModel kasirViewModel;
    private SessionManager sessionManager;
    private UserEntity currentUser;

    private TextView tvKasirInfo;
    private MaterialButton btnKasirLogout;
    private TextInputEditText etSearchMenu;
    private ChipGroup chipGroupCategory;
    private RecyclerView rvMenuKasir;
    private RecyclerView rvCartItems;
    private TextView tvCartTitle;
    private TextView tvClearCart;
    private TextView tvEmptyCart;
    private TextView tvKasirTotalTagihan;
    private MaterialButton btnBayarTunai;
    private MaterialButton btnBayarQRIS;

    private MenuAdapter menuAdapter;
    private CartAdapter cartAdapter;

    private String currentSearchKeyword = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_kasir);

        // Dynamic System Status Bar Insets Handling (Mencegah Tabrakan dengan Jam HP)
        View mainView = findViewById(R.id.mainKasir);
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

        kasirViewModel = new ViewModelProvider(this).get(KasirViewModel.class);

        initViews();
        setupRecyclerViews();
        setupObservers();
        setupListeners();
    }

    private void initViews() {
        tvKasirInfo = findViewById(R.id.tvKasirInfo);
        btnKasirLogout = findViewById(R.id.btnKasirLogout);
        etSearchMenu = findViewById(R.id.etSearchMenu);
        chipGroupCategory = findViewById(R.id.chipGroupCategory);
        rvMenuKasir = findViewById(R.id.rvMenuKasir);
        rvCartItems = findViewById(R.id.rvCartItems);
        tvCartTitle = findViewById(R.id.tvCartTitle);
        tvClearCart = findViewById(R.id.btnClearCart);
        tvEmptyCart = findViewById(R.id.tvEmptyCart);
        tvKasirTotalTagihan = findViewById(R.id.tvKasirTotalTagihan);
        btnBayarTunai = findViewById(R.id.btnBayarTunai);
        btnBayarQRIS = findViewById(R.id.btnBayarQRIS);

        String outlet = currentUser.getId_outlet() != null ? currentUser.getId_outlet() : "OUTLET-01";
        tvKasirInfo.setText(currentUser.getNama() + " (" + currentUser.getRole() + ") • " + outlet);
    }

    private void setupRecyclerViews() {
        // Grid 2 Columns for Menu Catalog
        rvMenuKasir.setLayoutManager(new GridLayoutManager(this, 2));
        menuAdapter = new MenuAdapter(this::showToppingCustomizationDialog);
        rvMenuKasir.setAdapter(menuAdapter);

        // Linear list for Cart
        rvCartItems.setLayoutManager(new LinearLayoutManager(this));
        cartAdapter = new CartAdapter(new CartAdapter.CartActionListener() {
            @Override
            public void onIncrease(CartItem item) {
                kasirViewModel.increaseQty(item);
            }

            @Override
            public void onDecrease(CartItem item) {
                kasirViewModel.decreaseQty(item);
            }

            @Override
            public void onRemove(CartItem item) {
                kasirViewModel.removeFromCart(item);
            }
        });
        rvCartItems.setAdapter(cartAdapter);
    }

    private void setupObservers() {
        // Menu List Observer
        kasirViewModel.getAllMenu().observe(this, menus -> {
            applyMenuFilters(kasirViewModel.getSelectedCategory().getValue(), currentSearchKeyword, menus);
        });

        kasirViewModel.getSelectedCategory().observe(this, category -> {
            List<MenuEntity> all = kasirViewModel.getAllMenu().getValue();
            if (all != null) {
                applyMenuFilters(category, currentSearchKeyword, all);
            }
        });

        // Cart Observers (Auto-Calculate Cart)
        kasirViewModel.getCartItems().observe(this, items -> {
            cartAdapter.setCartItems(items);
            if (items == null || items.isEmpty()) {
                tvEmptyCart.setVisibility(View.VISIBLE);
                rvCartItems.setVisibility(View.GONE);
                btnBayarTunai.setEnabled(false);
                btnBayarQRIS.setEnabled(false);
            } else {
                tvEmptyCart.setVisibility(View.GONE);
                rvCartItems.setVisibility(View.VISIBLE);
                btnBayarTunai.setEnabled(true);
                btnBayarQRIS.setEnabled(true);
            }
        });

        kasirViewModel.getTotalQty().observe(this, qty -> {
            tvCartTitle.setText("🛒 Keranjang Pesanan (" + (qty != null ? qty : 0) + " item)");
        });

        kasirViewModel.getTotalTagihan().observe(this, total -> {
            tvKasirTotalTagihan.setText(FormatHelper.formatRupiah(total));
        });
    }

    private void applyMenuFilters(String category, String query, List<MenuEntity> fullList) {
        if (fullList == null) return;
        List<MenuEntity> filtered = new ArrayList<>();

        for (MenuEntity item : fullList) {
            boolean matchesCategory = (category == null || "Semua".equalsIgnoreCase(category) || "Semua Menu".equalsIgnoreCase(category) || category.equalsIgnoreCase(item.getKategori()));
            boolean matchesQuery = (query == null || query.trim().isEmpty() || item.getNama_menu().toLowerCase().contains(query.trim().toLowerCase()));

            if (matchesCategory && matchesQuery) {
                filtered.add(item);
            }
        }
        menuAdapter.setMenuList(filtered);
    }

    private void setupListeners() {
        btnKasirLogout.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Konfirmasi Keluar")
                    .setMessage("Apakah Anda yakin ingin logout dari akun kasir?")
                    .setPositiveButton("Ya, Keluar", (dialog, which) -> {
                        sessionManager.logout();
                        startActivity(new Intent(KasirActivity.this, LoginActivity.class));
                        finish();
                    })
                    .setNegativeButton("Batal", null)
                    .show();
        });

        tvClearCart.setOnClickListener(v -> kasirViewModel.clearCart());

        // Real-time Search Listener
        if (etSearchMenu != null) {
            etSearchMenu.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    currentSearchKeyword = s != null ? s.toString() : "";
                    List<MenuEntity> all = kasirViewModel.getAllMenu().getValue();
                    if (all != null) {
                        applyMenuFilters(kasirViewModel.getSelectedCategory().getValue(), currentSearchKeyword, all);
                    }
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }

        // Category Chips Listener
        chipGroupCategory.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            if (id == R.id.chipAll) {
                kasirViewModel.setSelectedCategory("Semua");
            } else if (id == R.id.chipTea) {
                kasirViewModel.setSelectedCategory("Tea Series");
            } else if (id == R.id.chipYakult) {
                kasirViewModel.setSelectedCategory("Yakult Series");
            } else if (id == R.id.chipBlend) {
                kasirViewModel.setSelectedCategory("Blend Series");
            } else if (id == R.id.chipCoffee) {
                kasirViewModel.setSelectedCategory("Coffee Series");
            }
        });

        // Kontras Checkout Action 1: Bayar Tunai
        btnBayarTunai.setOnClickListener(v -> showCashPaymentDialog());

        // Kontras Checkout Action 2: Bayar QRIS
        btnBayarQRIS.setOnClickListener(v -> showQrisPaymentDialog());
    }

    // =========================================================================
    // DIALOG 1: KUSTOMISASI TOPPING / CATATAN
    // =========================================================================
    private void showToppingCustomizationDialog(MenuEntity menu) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_topping, null);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        TextView tvTitle = dialogView.findViewById(R.id.tvToppingTitle);
        TextView tvMenuName = dialogView.findViewById(R.id.tvToppingMenuName);
        RadioGroup rgSugarIce = dialogView.findViewById(R.id.rgSugarIce);
        CheckBox cbBoba = dialogView.findViewById(R.id.cbBoba);
        CheckBox cbJelly = dialogView.findViewById(R.id.cbJelly);
        TextInputEditText etCustomNote = dialogView.findViewById(R.id.etCustomNote);
        MaterialButton btnCancel = dialogView.findViewById(R.id.btnCancelTopping);
        MaterialButton btnConfirm = dialogView.findViewById(R.id.btnConfirmTopping);

        tvTitle.setText("Kustomisasi Minuman");
        tvMenuName.setText(menu.getNama_menu() + " - " + FormatHelper.formatRupiah(menu.getHarga()));

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnConfirm.setOnClickListener(v -> {
            StringBuilder notes = new StringBuilder();

            int selectedRadioId = rgSugarIce.getCheckedRadioButtonId();
            if (selectedRadioId == R.id.rbLessSugar) {
                notes.append("Less Sugar");
            } else if (selectedRadioId == R.id.rbNoSugar) {
                notes.append("No Sugar");
            } else if (selectedRadioId == R.id.rbLessIce) {
                notes.append("Less Ice");
            } else {
                notes.append("Normal");
            }

            if (cbBoba.isChecked()) {
                notes.append(", +Boba");
            }
            if (cbJelly.isChecked()) {
                notes.append(", +Jelly");
            }

            String custom = etCustomNote.getText() != null ? etCustomNote.getText().toString().trim() : "";
            if (!custom.isEmpty()) {
                notes.append(" (").append(custom).append(")");
            }

            kasirViewModel.addToCart(menu, notes.toString());
            Toast.makeText(KasirActivity.this, menu.getNama_menu() + " ditambahkan ke keranjang", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });

        dialog.show();
    }

    // =========================================================================
    // DIALOG 2: PEMBAYARAN TUNAI (CASH CHECKOUT)
    // =========================================================================
    private void showCashPaymentDialog() {
        double totalTagihan = kasirViewModel.getTotalTagihan().getValue() != null ? kasirViewModel.getTotalTagihan().getValue() : 0.0;
        if (totalTagihan <= 0) {
            Toast.makeText(this, "Keranjang masih kosong", Toast.LENGTH_SHORT).show();
            return;
        }

        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_bayar_tunai, null);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        TextView tvTotal = dialogView.findViewById(R.id.tvCashTotalTagihan);
        TextInputEditText etCashDiterima = dialogView.findViewById(R.id.etCashDiterima);
        TextView tvKembalian = dialogView.findViewById(R.id.tvCashKembalian);

        MaterialButton btnQuickPas = dialogView.findViewById(R.id.btnQuickPas);
        MaterialButton btnQuick10k = dialogView.findViewById(R.id.btnQuick10k);
        MaterialButton btnQuick20k = dialogView.findViewById(R.id.btnQuick20k);
        MaterialButton btnQuick50k = dialogView.findViewById(R.id.btnQuick50k);
        MaterialButton btnQuick100k = dialogView.findViewById(R.id.btnQuick100k);

        MaterialButton btnCancel = dialogView.findViewById(R.id.btnCashCancel);
        MaterialButton btnConfirm = dialogView.findViewById(R.id.btnCashConfirm);

        tvTotal.setText(FormatHelper.formatRupiah(totalTagihan));

        // Real-time Kembalian Calculation
        etCashDiterima.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                try {
                    double input = Double.parseDouble(s.toString());
                    double kembalian = input - totalTagihan;
                    if (kembalian >= 0) {
                        tvKembalian.setText(FormatHelper.formatRupiah(kembalian));
                        tvKembalian.setTextColor(getResources().getColor(R.color.primary_green_dark));
                    } else {
                        tvKembalian.setText("Kurang " + FormatHelper.formatRupiah(Math.abs(kembalian)));
                        tvKembalian.setTextColor(getResources().getColor(R.color.danger_red));
                    }
                } catch (NumberFormatException e) {
                    tvKembalian.setText("Rp 0");
                    tvKembalian.setTextColor(getResources().getColor(R.color.text_primary));
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Quick amount shortcuts
        btnQuickPas.setOnClickListener(v -> etCashDiterima.setText(String.valueOf((long) totalTagihan)));
        btnQuick10k.setOnClickListener(v -> etCashDiterima.setText("10000"));
        btnQuick20k.setOnClickListener(v -> etCashDiterima.setText("20000"));
        btnQuick50k.setOnClickListener(v -> etCashDiterima.setText("50000"));
        btnQuick100k.setOnClickListener(v -> etCashDiterima.setText("100000"));

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnConfirm.setOnClickListener(v -> {
            String inputStr = etCashDiterima.getText() != null ? etCashDiterima.getText().toString().trim() : "";
            if (inputStr.isEmpty()) {
                Toast.makeText(KasirActivity.this, "Masukkan nominal uang diterima", Toast.LENGTH_SHORT).show();
                return;
            }

            double uangDiterima;
            try {
                uangDiterima = Double.parseDouble(inputStr);
            } catch (NumberFormatException e) {
                Toast.makeText(KasirActivity.this, "Nominal tidak valid", Toast.LENGTH_SHORT).show();
                return;
            }

            if (uangDiterima < totalTagihan) {
                Toast.makeText(KasirActivity.this, "Uang diterima kurang dari total tagihan!", Toast.LENGTH_SHORT).show();
                return;
            }

            btnConfirm.setEnabled(false);
            kasirViewModel.processPayment(currentUser, "Tunai", uangDiterima, new TransaksiRepository.InsertCallback() {
                @Override
                public void onSuccess(TransaksiEntity savedTransaksi, List<DetailTransaksiEntity> savedDetails) {
                    runOnUiThread(() -> {
                        dialog.dismiss();
                        kasirViewModel.clearCart();
                        showReceiptSuccessDialog(savedTransaksi, savedDetails);
                    });
                }

                @Override
                public void onError(String message) {
                    runOnUiThread(() -> {
                        btnConfirm.setEnabled(true);
                        Toast.makeText(KasirActivity.this, message, Toast.LENGTH_SHORT).show();
                    });
                }
            });
        });

        dialog.show();
    }

    // =========================================================================
    // DIALOG 3: PEMBAYARAN QRIS (STATIS OUTLET SCREEN)
    // =========================================================================
    private void showQrisPaymentDialog() {
        double totalTagihan = kasirViewModel.getTotalTagihan().getValue() != null ? kasirViewModel.getTotalTagihan().getValue() : 0.0;
        if (totalTagihan <= 0) {
            Toast.makeText(this, "Keranjang masih kosong", Toast.LENGTH_SHORT).show();
            return;
        }

        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_bayar_qris, null);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        TextView tvMerchant = dialogView.findViewById(R.id.tvQrisMerchant);
        TextView tvTotal = dialogView.findViewById(R.id.tvQrisTotalTagihan);
        MaterialButton btnCancel = dialogView.findViewById(R.id.btnQrisCancel);
        MaterialButton btnConfirm = dialogView.findViewById(R.id.btnQrisConfirm);

        String outlet = currentUser.getId_outlet() != null ? currentUser.getId_outlet() : "OUTLET-01";
        tvMerchant.setText("TEH KOTA - " + outlet);
        tvTotal.setText(FormatHelper.formatRupiah(totalTagihan));

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnConfirm.setOnClickListener(v -> {
            btnConfirm.setEnabled(false);
            kasirViewModel.processPayment(currentUser, "QRIS", totalTagihan, new TransaksiRepository.InsertCallback() {
                @Override
                public void onSuccess(TransaksiEntity savedTransaksi, List<DetailTransaksiEntity> savedDetails) {
                    runOnUiThread(() -> {
                        dialog.dismiss();
                        kasirViewModel.clearCart();
                        showReceiptSuccessDialog(savedTransaksi, savedDetails);
                    });
                }

                @Override
                public void onError(String message) {
                    runOnUiThread(() -> {
                        btnConfirm.setEnabled(true);
                        Toast.makeText(KasirActivity.this, message, Toast.LENGTH_SHORT).show();
                    });
                }
            });
        });

        dialog.show();
    }

    // =========================================================================
    // DIALOG 4: STRUK NOTA FISIK & PRINTING DOKUMEN WITH ANTREAN NUMBER
    // =========================================================================
    private void showReceiptSuccessDialog(TransaksiEntity transaksi, List<DetailTransaksiEntity> detailList) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_struk_sukses, null);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .setCancelable(false)
                .create();

        TextView tvOutletInfo = dialogView.findViewById(R.id.tvSuccessOutletInfo);
        TextView tvNoAntrean = dialogView.findViewById(R.id.tvSuccessNoAntrean);
        TextView tvTrxInfo = dialogView.findViewById(R.id.tvSuccessTrxInfo);
        TextView tvDetails = dialogView.findViewById(R.id.tvSuccessDetails);
        TextView tvTotalTagihan = dialogView.findViewById(R.id.tvSuccessTotalTagihan);
        TextView tvUangDiterima = dialogView.findViewById(R.id.tvSuccessUangDiterima);
        TextView tvKembalian = dialogView.findViewById(R.id.tvSuccessKembalian);

        MaterialButton btnPrintReceipt = dialogView.findViewById(R.id.btnPrintReceipt);
        MaterialButton btnNewTrx = dialogView.findViewById(R.id.btnNewTransaction);

        String outlet = currentUser.getId_outlet() != null ? currentUser.getId_outlet() : "OUTLET-SOLO-01";
        String kasirName = currentUser.getNama() != null ? currentUser.getNama() : "Kasir";

        // Generate Nomor Antrean Otomatis (misal: #A-01, #A-02...)
        int noAntrean = (int) (transaksi.getId_transaksi() % 100);
        if (noAntrean == 0) noAntrean = 1;
        transaksi.setNo_antrean(noAntrean);

        if (tvOutletInfo != null) {
            tvOutletInfo.setText("Outlet: " + outlet);
        }

        if (tvNoAntrean != null) {
            tvNoAntrean.setText(String.format("#A-%02d", noAntrean));
        }

        if (tvTrxInfo != null) {
            tvTrxInfo.setText("No. Struk : #" + transaksi.getId_transaksi() + "\n" +
                    "Tanggal   : " + FormatHelper.formatDateTime(transaksi.getWaktu_transaksi()) + "\n" +
                    "Kasir     : " + kasirName + "\n" +
                    "Metode    : " + transaksi.getMetode_bayar());
        }

        StringBuilder detailSummary = new StringBuilder();
        if (detailList != null) {
            for (DetailTransaksiEntity d : detailList) {
                detailSummary.append("• ").append(d.getNama_produk())
                        .append(" (x").append(d.getQty()).append(") - ")
                        .append(FormatHelper.formatRupiah(d.getSubtotal()));
                if (d.getCatatan_topping() != null && !d.getCatatan_topping().isEmpty() && !d.getCatatan_topping().equalsIgnoreCase("Normal")) {
                    detailSummary.append("\n  [").append(d.getCatatan_topping()).append("]");
                }
                detailSummary.append("\n");
            }
        }

        if (tvDetails != null) {
            tvDetails.setText(detailSummary.toString().trim());
        }

        if (tvTotalTagihan != null) {
            tvTotalTagihan.setText(FormatHelper.formatRupiah(transaksi.getTotal_tagihan()));
        }

        if (tvUangDiterima != null) {
            tvUangDiterima.setText(FormatHelper.formatRupiah(transaksi.getUang_diterima()));
        }

        if (tvKembalian != null) {
            tvKembalian.setText(FormatHelper.formatRupiah(transaksi.getKembalian()));
        }

        // Generate PDF Nota Struk di internal storage
        File pdfFile = PdfReceiptHelper.generateReceiptPdf(this, transaksi, detailList, currentUser);

        // Cetak Langsung ke Printer POS / Android Print Manager
        if (btnPrintReceipt != null) {
            btnPrintReceipt.setOnClickListener(v -> {
                if (pdfFile != null && pdfFile.exists()) {
                    PdfReceiptHelper.printReceiptPdf(KasirActivity.this, pdfFile, transaksi);
                } else {
                    Toast.makeText(KasirActivity.this, "Gagal memproses berkas nota", Toast.LENGTH_SHORT).show();
                }
            });
        }

        if (btnNewTrx != null) {
            btnNewTrx.setOnClickListener(v -> dialog.dismiss());
        }

        dialog.show();
    }
}
