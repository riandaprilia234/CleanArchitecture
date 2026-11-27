package com.rianda.model_mvvm;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.rianda.model_mvvm.viewmodels.UserViewModel;

public class MainActivity extends AppCompatActivity {

    private UserViewModel userViewModel;
    private TextView tvUserId;
    private TextView tvUserName;
    private TextView tvUserEmail;
    private Button btnFetchUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tvUserId = findViewById(R.id.tvUserId);
        tvUserName = findViewById(R.id.tvUserName);
        tvUserEmail = findViewById(R.id.tvUserEmail);
        btnFetchUser = findViewById(R.id.btnFetchUser);

        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);

        userViewModel.getUser().observe(this, user -> {
            if (user != null) {
                tvUserId.setText("ID: " + user.getId());
                tvUserName.setText("Nama: " + user.getName());
                tvUserEmail.setText("Email: " + user.getEmail());
            }
        });

        btnFetchUser.setOnClickListener(v -> userViewModel.fetchUser());

        // Load data otomatis
        userViewModel.fetchUser();
    }
}