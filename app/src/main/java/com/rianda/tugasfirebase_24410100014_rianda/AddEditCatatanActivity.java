package com.rianda.tugasfirebase_24410100014_rianda;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class AddEditCatatanActivity extends AppCompatActivity {

    private EditText etJudul, etIsi, etMataKuliah;
    private Button btnSimpan;
    private ProgressBar progressBar;

    private DatabaseReference dbRef;
    private String catatanId = null;
    private boolean isEditMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_catatan);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            finish();
            return;
        }

        dbRef = FirebaseDatabase.getInstance().getReference("catatan").child(user.getUid());

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        etJudul = findViewById(R.id.etJudul);
        etIsi = findViewById(R.id.etIsi);
        etMataKuliah = findViewById(R.id.etMataKuliah);
        btnSimpan = findViewById(R.id.btnSimpan);
        progressBar = findViewById(R.id.progressBar);

        // Cek apakah mode edit
        Bundle extras = getIntent().getExtras();
        if (extras != null && extras.containsKey("catatan_id")) {
            isEditMode = true;
            catatanId = extras.getString("catatan_id");
            etJudul.setText(extras.getString("catatan_judul"));
            etIsi.setText(extras.getString("catatan_isi"));
            etMataKuliah.setText(extras.getString("catatan_matkul"));

            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("Edit Catatan");
            }
        } else {
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("Tambah Catatan");
            }
        }

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        btnSimpan.setOnClickListener(v -> simpanCatatan());
    }

    private void simpanCatatan() {
        String judul = etJudul.getText().toString().trim();
        String isi = etIsi.getText().toString().trim();
        String mataKuliah = etMataKuliah.getText().toString().trim();

        if (TextUtils.isEmpty(judul)) {
            etJudul.setError("Judul tidak boleh kosong");
            etJudul.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(isi)) {
            etIsi.setError("Isi catatan tidak boleh kosong");
            etIsi.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(mataKuliah)) {
            etMataKuliah.setError("Mata kuliah tidak boleh kosong");
            etMataKuliah.requestFocus();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        btnSimpan.setEnabled(false);

        long timestamp = System.currentTimeMillis();

        if (isEditMode && catatanId != null) {
            // Update data yang sudah ada
            Catatan catatan = new Catatan(catatanId, judul, isi, mataKuliah, timestamp);
            dbRef.child(catatanId).setValue(catatan)
                    .addOnSuccessListener(unused -> {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(this, "Catatan berhasil diperbarui!", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        progressBar.setVisibility(View.GONE);
                        btnSimpan.setEnabled(true);
                        Toast.makeText(this, "Gagal memperbarui: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        } else {
            // Tambah data baru
            String newId = dbRef.push().getKey();
            if (newId == null) {
                Toast.makeText(this, "Gagal membuat ID catatan", Toast.LENGTH_SHORT).show();
                return;
            }
            Catatan catatan = new Catatan(newId, judul, isi, mataKuliah, timestamp);
            dbRef.child(newId).setValue(catatan)
                    .addOnSuccessListener(unused -> {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(this, "Catatan berhasil ditambahkan!", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        progressBar.setVisibility(View.GONE);
                        btnSimpan.setEnabled(true);
                        Toast.makeText(this, "Gagal menyimpan: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        }
    }
}
