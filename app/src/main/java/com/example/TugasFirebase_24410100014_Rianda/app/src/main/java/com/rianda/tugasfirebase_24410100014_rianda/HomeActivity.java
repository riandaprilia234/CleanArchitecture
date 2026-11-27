package com.rianda.tugasfirebase_24410100014_rianda;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class HomeActivity extends AppCompatActivity implements CatatanAdapter.OnCatatanClickListener {

    private RecyclerView recyclerView;
    private CatatanAdapter adapter;
    private List<Catatan> catatanList;
    private ProgressBar progressBar;
    private TextView tvEmpty;
    private FloatingActionButton fabTambah;

    private FirebaseAuth mAuth;
    private DatabaseReference dbRef;
    private ValueEventListener catatanListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        mAuth = FirebaseAuth.getInstance();
        FirebaseUser user = mAuth.getCurrentUser();

        if (user == null) {
            goToLogin();
            return;
        }

        // Referensi database per user
        dbRef = FirebaseDatabase.getInstance().getReference("catatan").child(user.getUid());

        recyclerView = findViewById(R.id.recyclerView);
        progressBar = findViewById(R.id.progressBar);
        tvEmpty = findViewById(R.id.tvEmpty);
        fabTambah = findViewById(R.id.fabTambah);

        // Setup toolbar logout
        findViewById(R.id.btnLogout).setOnClickListener(v -> logout());

        // Setup RecyclerView
        catatanList = new ArrayList<>();
        adapter = new CatatanAdapter(catatanList, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        fabTambah.setOnClickListener(v -> {
            startActivity(new Intent(HomeActivity.this, AddEditCatatanActivity.class));
        });

        // Tampilkan email user
        TextView tvEmail = findViewById(R.id.tvEmail);
        tvEmail.setText("Login sebagai: " + user.getEmail());

        loadCatatan();
    }

    private void loadCatatan() {
        progressBar.setVisibility(View.VISIBLE);

        catatanListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                progressBar.setVisibility(View.GONE);
                catatanList.clear();

                for (DataSnapshot ds : snapshot.getChildren()) {
                    Catatan catatan = ds.getValue(Catatan.class);
                    if (catatan != null) {
                        catatan.setId(ds.getKey());
                        catatanList.add(0, catatan); // terbaru di atas
                    }
                }

                adapter.updateList(catatanList);

                if (catatanList.isEmpty()) {
                    tvEmpty.setVisibility(View.VISIBLE);
                    recyclerView.setVisibility(View.GONE);
                } else {
                    tvEmpty.setVisibility(View.GONE);
                    recyclerView.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(HomeActivity.this, "Gagal memuat data: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        };

        dbRef.addValueEventListener(catatanListener);
    }

    @Override
    public void onEditClick(Catatan catatan) {
        Intent intent = new Intent(HomeActivity.this, AddEditCatatanActivity.class);
        intent.putExtra("catatan_id", catatan.getId());
        intent.putExtra("catatan_judul", catatan.getJudul());
        intent.putExtra("catatan_isi", catatan.getIsi());
        intent.putExtra("catatan_matkul", catatan.getMataKuliah());
        startActivity(intent);
    }

    @Override
    public void onDeleteClick(Catatan catatan) {
        new AlertDialog.Builder(this)
                .setTitle("Hapus Catatan")
                .setMessage("Yakin ingin menghapus catatan \"" + catatan.getJudul() + "\"?")
                .setPositiveButton("Hapus", (dialog, which) -> {
                    dbRef.child(catatan.getId()).removeValue()
                            .addOnSuccessListener(unused ->
                                    Toast.makeText(HomeActivity.this, "Catatan berhasil dihapus", Toast.LENGTH_SHORT).show())
                            .addOnFailureListener(e ->
                                    Toast.makeText(HomeActivity.this, "Gagal menghapus: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void logout() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Yakin ingin keluar?")
                .setPositiveButton("Logout", (dialog, which) -> {
                    mAuth.signOut();
                    goToLogin();
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void goToLogin() {
        Intent intent = new Intent(HomeActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbRef != null && catatanListener != null) {
            dbRef.removeEventListener(catatanListener);
        }
    }
}
