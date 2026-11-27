package com.rianda.mtani;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.tabs.TabLayout;

public class SecurityAdminActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_security_admin);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        TabLayout tabLayout = findViewById(R.id.tab_layout_security);
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                Toast.makeText(SecurityAdminActivity.this, "Halaman: " + tab.getText(), Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });

        findViewById(R.id.btn_add_user).setOnClickListener(v -> showAddUserDialog());

        findViewById(R.id.btn_export_audit).setOnClickListener(v -> 
            Toast.makeText(this, "Audit Log diekspor ke format Excel (.xlsx)", Toast.LENGTH_SHORT).show()
        );
    }

    private void showAddUserDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Tambah Pengguna Baru (RBAC)");

        View viewInflated = LayoutInflater.from(this).inflate(android.R.layout.select_dialog_item, null);
        final EditText inputEmail = new EditText(this);
        inputEmail.setHint("Email Pengguna");
        builder.setView(inputEmail);

        builder.setPositiveButton("Lanjut ke Pengaturan Role", (dialog, which) -> {
            String email = inputEmail.getText().toString();
            if (email.isEmpty()) {
                Toast.makeText(this, "Email wajib diisi!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Link aktivasi & password sementara dikirim ke " + email, Toast.LENGTH_LONG).show();
            }
        });
        builder.setNegativeButton("Batal", (dialog, which) -> dialog.cancel());

        builder.show();
    }
}
