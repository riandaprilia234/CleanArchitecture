package com.rianda.mtani;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class VendorProcurementActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vendor_procurement);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        findViewById(R.id.btn_create_po).setOnClickListener(v -> showCreatePODialog());

        findViewById(R.id.btn_generate_si).setOnClickListener(v -> 
            Toast.makeText(this, "Standing Instruction (SI) Berhasil Digenerate", Toast.LENGTH_LONG).show()
        );

        findViewById(R.id.btn_upload_invoice).setOnClickListener(v -> 
            Toast.makeText(this, "Membuka Galeri/File untuk Upload Invoice", Toast.LENGTH_SHORT).show()
        );

        findViewById(R.id.btn_retur).setOnClickListener(v -> 
            Toast.makeText(this, "Membuka Form Retur Barang", Toast.LENGTH_SHORT).show()
        );

        findViewById(R.id.btn_serah_terima).setOnClickListener(v -> 
            Toast.makeText(this, "Membuka Form Serah Terima & Digital Signature", Toast.LENGTH_SHORT).show()
        );
    }

    private void showCreatePODialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Buat Purchase Order (PO) Baru");

        View viewInflated = LayoutInflater.from(this).inflate(android.R.layout.select_dialog_item, null);
        final EditText inputVendor = new EditText(this);
        inputVendor.setHint("Pilih/Input Vendor");
        builder.setView(inputVendor);

        builder.setPositiveButton("Lanjut ke Tambah Item", (dialog, which) -> {
            String vendor = inputVendor.getText().toString();
            if (vendor.isEmpty()) {
                Toast.makeText(this, "Vendor wajib diisi!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "PO untuk " + vendor + " dibuat sebagai Draft", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Batal", (dialog, which) -> dialog.cancel());

        builder.show();
    }
}
