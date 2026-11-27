package com.rianda.mydrawer;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class FragmentTransaksiBeli extends Fragment {
    private RecyclerView rvProduk, rvCart;
    private DbHelper dbHelper;
    private List<ItemModel> produkList;
    private ProductSelectionAdapter adapterProduk;
    private CartAdapter cartAdapter;
    private final List<DetailTransaksiModel> cartList = new ArrayList<>();
    
    private EditText etTanggal;
    private TextView tvTotal;
    private Button btnSave, btnClose;
    private String currentKodeTr;
    private Calendar calendar = Calendar.getInstance();

    public FragmentTransaksiBeli() {}

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_transaksi, container, false); // Reuse layout

        dbHelper = new DbHelper(requireContext());
        
        rvProduk = view.findViewById(R.id.rv_produk);
        rvCart = view.findViewById(R.id.rv_cart);
        etTanggal = view.findViewById(R.id.et_tgl_transaksi);
        tvTotal = view.findViewById(R.id.tv_total_belanja);
        btnSave = view.findViewById(R.id.btn_save_transaksi);
        btnClose = view.findViewById(R.id.btn_close_transaksi);

        setupAwal();
        loadProduk();
        setupCart();

        if (etTanggal != null) {
            etTanggal.setFocusable(false);
            etTanggal.setOnClickListener(v -> showDatePicker());
        }

        if (btnSave != null) {
            btnSave.setOnClickListener(v -> simpanTransaksi());
        }
        if (btnClose != null) {
            btnClose.setOnClickListener(v -> getParentFragmentManager().popBackStack());
        }

        return view;
    }

    private void showDatePicker() {
        new DatePickerDialog(requireContext(), (v, year, month, dayOfMonth) -> {
            calendar.set(Calendar.YEAR, year);
            calendar.set(Calendar.MONTH, month);
            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            updateLabel();
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void updateLabel() {
        String myFormat = "dd-MM-yyyy";
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.getDefault());
        etTanggal.setText(sdf.format(calendar.getTime()));
    }

    private void setupAwal() {
        currentKodeTr = "PUR" + System.currentTimeMillis();
        updateLabel();
        cartList.clear();
        updateTotal();
    }

    private void loadProduk() {
        produkList = dbHelper.getAllItemsBeli(); // Use Beli items
        adapterProduk = new ProductSelectionAdapter(produkList, this::addToCart);
        if (rvProduk != null) {
            rvProduk.setLayoutManager(new GridLayoutManager(requireContext(), 3));
            rvProduk.setAdapter(adapterProduk);
        }
    }

    private void setupCart() {
        cartAdapter = new CartAdapter(cartList, this::removeFromCart);
        if (rvCart != null) {
            rvCart.setLayoutManager(new LinearLayoutManager(requireContext()));
            rvCart.setAdapter(cartAdapter);
        }
    }

    private void addToCart(ItemModel product) {
        boolean found = false;
        for (DetailTransaksiModel d : cartList) {
            if (d.getKodeItem().equals(product.getKode())) {
                d.setQty(d.getQty() + 1);
                found = true;
                break;
            }
        }

        if (!found) {
            cartList.add(new DetailTransaksiModel(
                    currentKodeTr,
                    product.getKode(),
                    product.getNama(),
                    product.getSatuan(),
                    1,
                    product.getHarga(),
                    product.getHarga()
            ));
        }

        if (cartAdapter != null) {
            cartAdapter.notifyDataSetChanged();
        }
        updateTotal();
    }

    private void removeFromCart(DetailTransaksiModel item) {
        if (item.getQty() > 1) {
            item.setQty(item.getQty() - 1);
        } else {
            cartList.remove(item);
        }
        if (cartAdapter != null) {
            cartAdapter.notifyDataSetChanged();
        }
        updateTotal();
    }

    private void updateTotal() {
        double grandTotal = 0;
        for (DetailTransaksiModel d : cartList) {
            grandTotal += d.getSubtotal();
        }
        if (tvTotal != null) {
            tvTotal.setText(new java.text.DecimalFormat("#.##").format(grandTotal));
        }
    }

    private void simpanTransaksi() {
        if (cartList.isEmpty()) {
            Toast.makeText(getContext(), "Keranjang kosong!", Toast.LENGTH_SHORT).show();
            return;
        }

        double grandTotal = 0;
        for (DetailTransaksiModel d : cartList) grandTotal += d.getSubtotal();

        String tglStr = etTanggal != null ? etTanggal.getText().toString() : "";
        boolean success = dbHelper.insertTransaksiBeli(currentKodeTr, tglStr, grandTotal, cartList);

        if (success) {
            Toast.makeText(getContext(), "Transaksi Pembelian Berhasil!", Toast.LENGTH_SHORT).show();
            getParentFragmentManager().popBackStack();
        } else {
            Toast.makeText(getContext(), "Gagal menyimpan!", Toast.LENGTH_SHORT).show();
        }
    }
}