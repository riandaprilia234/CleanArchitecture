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

public class UpdateDeleteFragment extends Fragment {

    private EditText etKode, etNama, etSatuan, etHarga, etGudang, etDiskon;
    private ImageView ivProduct;
    private DatabaseHelper dbHelper;
    private Product product;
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
        View view = inflater.inflate(R.layout.fragment_update_delete, container, false);

        dbHelper = new DatabaseHelper(getContext());

        ivProduct = view.findViewById(R.id.iv_product);
        etKode = view.findViewById(R.id.et_kode);
        etNama = view.findViewById(R.id.et_nama);
        etSatuan = view.findViewById(R.id.et_satuan);
        etHarga = view.findViewById(R.id.et_harga);
        etGudang = view.findViewById(R.id.et_gudang);
        etDiskon = view.findViewById(R.id.et_diskon);

        if (getArguments() != null) {
            product = (Product) getArguments().getSerializable("product");
            if (product != null) {
                etKode.setText(product.getKode());
                etNama.setText(product.getNama());
                etSatuan.setText(product.getSatuan());
                etHarga.setText(String.valueOf(product.getHarga()));
                etGudang.setText(product.getGudang());
                etDiskon.setText(String.valueOf(product.getDiskon()));
                if (product.getGambar() != null && !product.getGambar().isEmpty()) {
                    imageUri = Uri.parse(product.getGambar());
                    ivProduct.setImageURI(imageUri);
                }
            }
        }

        view.findViewById(R.id.btn_pick_image).setOnClickListener(v -> pickImage.launch("image/*"));

        view.findViewById(R.id.btn_update).setOnClickListener(v -> {
            product.setKode(etKode.getText().toString());
            product.setNama(etNama.getText().toString());
            product.setSatuan(etSatuan.getText().toString());
            product.setHarga(Double.parseDouble(etHarga.getText().toString()));
            product.setGudang(etGudang.getText().toString());
            product.setDiskon(Double.parseDouble(etDiskon.getText().toString()));
            product.setGambar(imageUri != null ? imageUri.toString() : "");

            dbHelper.updateProduct(product);
            Toast.makeText(getContext(), "Product updated", Toast.LENGTH_SHORT).show();
            getParentFragmentManager().popBackStack();
        });

        view.findViewById(R.id.btn_delete).setOnClickListener(v -> {
            dbHelper.deleteProduct(product.getId());
            Toast.makeText(getContext(), "Product deleted", Toast.LENGTH_SHORT).show();
            getParentFragmentManager().popBackStack();
        });

        return view;
    }
}
