package com.rianda.praktikum05;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MainActivity extends AppCompatActivity {

    private TextView tvEmail;
    private Button btnLogout;
    private Button btnBukaCatatan;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        auth           = FirebaseAuth.getInstance();
        tvEmail        = findViewById(R.id.tvEmail);
        btnLogout      = findViewById(R.id.btnLogout);
        btnBukaCatatan = findViewById(R.id.btnBukaCatatan);

        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            // Pengguna belum login → kembali ke LoginActivity
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
            return;
        }

        tvEmail.setText("Login sebagai: " + user.getEmail());

        // Langkah 7.2.1: Navigasi ke CatatanActivity
        // CatatanActivity hanya bisa dibuka setelah login berhasil, sehingga
        // getCurrentUser() di CatatanActivity dijamin tidak null.
        btnBukaCatatan.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, CatatanActivity.class)));

        // Langkah 5.2.7: Logout
        btnLogout.setOnClickListener(v -> {
            auth.signOut();
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        // Cek ulang saat activity kembali ke foreground
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
        }
    }
}
