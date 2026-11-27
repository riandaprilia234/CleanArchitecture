package com.rianda.uas;

import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class InsertFragment extends Fragment {

    private EditText etKode, etNama, etSatuan, etHarga, etGudang, etDiskon;
    private ImageView ivProduct;
    private DatabaseHelper dbHelper;
    private Uri imageUri;

    private final ActivityResultLauncher<String> pickImage = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    imageUri = uri;
                    ivProduct.setImageURI(uri);
                }
            }
    );

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_insert, container, false);

        dbHelper = new DatabaseHelper(getContext());

        ivProduct = view.findViewById(R.id.iv_product);
        etKode = view.findViewById(R.id.et_kode);
        etNama = view.findViewById(R.id.et_nama);
        etSatuan = view.findViewById(R.id.et_satuan);
        etHarga = view.findViewById(R.id.et_harga);
        etGudang = view.findViewById(R.id.et_gudang);
        etDiskon = view.findViewById(R.id.et_diskon);

        view.findViewById(R.id.btn_pick_image).setOnClickListener(v -> pickImage.launch("image/*"));

        view.findViewById(R.id.btn_save).setOnClickListener(v -> {
            String kode = etKode.getText().toString();
            String nama = etNama.getText().toString();
            String satuan = etSatuan.getText().toString();
            String hargaStr = etHarga.getText().toString();
            String gudang = etGudang.getText().toString();
            String diskonStr = etDiskon.getText().toString();

            if (kode.isEmpty() || nama.isEmpty()) {
                Toast.makeText(getContext(), "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            Product product = new Product();
            product.setKode(kode);
            product.setNama(nama);
            product.setSatuan(satuan);
            product.setHarga(Double.parseDouble(hargaStr.isEmpty() ? "0" : hargaStr));
            product.setGudang(gudang);
            product.setDiskon(Double.parseDouble(diskonStr.isEmpty() ? "0" : diskonStr));
            product.setGambar(imageUri != null ? imageUri.toString() : "");

            dbHelper.addProduct(product);
            Toast.makeText(getContext(), "Product saved", Toast.LENGTH_SHORT).show();
            getParentFragmentManager().popBackStack();
        });

        view.findViewById(R.id.btn_close).setOnClickListener(v -> getParentFragmentManager().popBackStack());

        return view;
    }
}
