package com.rianda.praktikum05;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class CatatanActivity extends AppCompatActivity {

    private EditText etJudul, etIsi;
    private Button btnSimpan, btnLogout;
    private RecyclerView rvCatatan;

    private DatabaseReference ref;
    private FirebaseAuth auth;
    private List<Catatan> daftarCatatan;
    private CatatanAdapter adapter;

    // Variabel instance listener agar bisa dilepas saat onDestroy (7.2.9)
    private ValueEventListener catatanListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_catatan);

        // Ambil UID pengguna yang sedang login (Langkah 7.2.3)
        // CatatanActivity hanya bisa dibuka dari MainActivity setelah login,
        // sehingga getCurrentUser() dijamin tidak null di sini.
        auth = FirebaseAuth.getInstance();
        String uid = auth.getCurrentUser().getUid();

        // Set referensi database mengarah ke catatan/{uid} (Langkah 7.2.4)
        ref = FirebaseDatabase.getInstance().getReference("catatan").child(uid);

        etJudul    = findViewById(R.id.etJudul);
        etIsi      = findViewById(R.id.etIsi);
        btnSimpan  = findViewById(R.id.btnSimpan);
        btnLogout  = findViewById(R.id.btnLogout);
        rvCatatan  = findViewById(R.id.rvCatatan);

        daftarCatatan = new ArrayList<>();
        adapter = new CatatanAdapter(daftarCatatan, this, ref);
        rvCatatan.setLayoutManager(new LinearLayoutManager(this));
        rvCatatan.setAdapter(adapter);

        btnSimpan.setOnClickListener(v -> tambahCatatan());

        // Tombol Logout: lepas listener, signOut, lalu kembali ke LoginActivity (7.1.7)
        btnLogout.setOnClickListener(v -> {
            if (ref != null && catatanListener != null) {
                ref.removeEventListener(catatanListener);
            }
            auth.signOut();
            Intent intent = new Intent(CatatanActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        // Inisialisasi ValueEventListener (Langkah 7.2.9)
        catatanListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                daftarCatatan.clear();
                for (DataSnapshot d : snapshot.getChildren()) {
                    Catatan c = d.getValue(Catatan.class);
                    if (c != null) {
                        c.setId(d.getKey());
                        daftarCatatan.add(c);
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(CatatanActivity.this,
                        "Gagal mengambil data: " + error.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        };

        // Pasang listener ke node catatan/{uid}
        ref.addValueEventListener(catatanListener);
    }

    private void tambahCatatan() {
        String judul = etJudul.getText().toString().trim();
        String isi   = etIsi.getText().toString().trim();

        if (TextUtils.isEmpty(judul) || TextUtils.isEmpty(isi)) {
            Toast.makeText(this, "Judul dan isi tidak boleh kosong", Toast.LENGTH_SHORT).show();
            return;
        }

        String id = ref.push().getKey();
        // Buat objek Catatan tanpa field 'id' (id dikecualikan dari Firebase via @Exclude)
        Catatan catatan = new Catatan(judul, isi);

        if (id != null) {
            ref.child(id).setValue(catatan).addOnSuccessListener(aVoid -> {
                Toast.makeText(CatatanActivity.this, "Catatan berhasil disimpan", Toast.LENGTH_SHORT).show();
                etJudul.setText("");
                etIsi.setText("");
            }).addOnFailureListener(e ->
                    Toast.makeText(CatatanActivity.this,
                            "Gagal menyimpan: " + e.getMessage(),
                            Toast.LENGTH_SHORT).show());
        }
    }

    // Lepas listener saat activity dihancurkan untuk mencegah memory leak (Langkah 7.1.7 & 7.2.9)
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (ref != null && catatanListener != null) {
            ref.removeEventListener(catatanListener);
        }
    }
}
