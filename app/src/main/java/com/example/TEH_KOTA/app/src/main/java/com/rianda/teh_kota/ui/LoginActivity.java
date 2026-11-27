package com.rianda.teh_kota.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.rianda.teh_kota.R;
import com.rianda.teh_kota.data.entity.UserEntity;
import com.rianda.teh_kota.util.SessionManager;
import com.rianda.teh_kota.viewmodel.AuthViewModel;

public class LoginActivity extends AppCompatActivity {

    private AuthViewModel authViewModel;
    private SessionManager sessionManager;

    private TextInputEditText etPin;
    private TextView tvError;
    private ProgressBar pbLogin;
    private MaterialButton btnLogin;
    private MaterialCardView cardQuickKasir;
    private MaterialCardView cardQuickOwner;

    // Numpad Buttons
    private MaterialButton[] numButtons;
    private MaterialButton btnNumClear;
    private MaterialButton btnNumDelete;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        sessionManager = new SessionManager(this);
        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        initViews();
        setupObservers();
        setupListeners();
    }

    private void initViews() {
        etPin = findViewById(R.id.etPin);
        tvError = findViewById(R.id.tvErrorLogin);
        pbLogin = findViewById(R.id.pbLogin);
        btnLogin = findViewById(R.id.btnLogin);

        cardQuickKasir = findViewById(R.id.cardQuickKasir);
        cardQuickOwner = findViewById(R.id.cardQuickOwner);

        numButtons = new MaterialButton[10];
        numButtons[0] = findViewById(R.id.btnNum0);
        numButtons[1] = findViewById(R.id.btnNum1);
        numButtons[2] = findViewById(R.id.btnNum2);
        numButtons[3] = findViewById(R.id.btnNum3);
        numButtons[4] = findViewById(R.id.btnNum4);
        numButtons[5] = findViewById(R.id.btnNum5);
        numButtons[6] = findViewById(R.id.btnNum6);
        numButtons[7] = findViewById(R.id.btnNum7);
        numButtons[8] = findViewById(R.id.btnNum8);
        numButtons[9] = findViewById(R.id.btnNum9);

        btnNumClear = findViewById(R.id.btnNumClear);
        btnNumDelete = findViewById(R.id.btnNumDelete);
    }

    private void setupObservers() {
        authViewModel.getAuthenticatedUser().observe(this, user -> {
            if (user != null) {
                sessionManager.saveUserSession(user);
                Toast.makeText(this, "Selamat Datang, " + user.getNama() + " (" + user.getRole() + ")", Toast.LENGTH_SHORT).show();
                navigateBasedOnRole(user);
            }
        });

        authViewModel.getLoginErrorMessage().observe(this, error -> {
            if (error != null && !error.isEmpty()) {
                tvError.setVisibility(View.VISIBLE);
                tvError.setText(error);
            } else {
                tvError.setVisibility(View.GONE);
            }
        });

        authViewModel.getIsLoading().observe(this, isLoading -> {
            boolean loading = Boolean.TRUE.equals(isLoading);
            pbLogin.setVisibility(loading ? View.VISIBLE : View.GONE);
            btnLogin.setEnabled(!loading);
            if (cardQuickKasir != null) cardQuickKasir.setEnabled(!loading);
            if (cardQuickOwner != null) cardQuickOwner.setEnabled(!loading);
        });
    }

    private void setupListeners() {
        // Submit Button Click
        btnLogin.setOnClickListener(v -> performLogin());

        // One-Tap Quick Login Cards
        if (cardQuickKasir != null) {
            cardQuickKasir.setOnClickListener(v -> {
                etPin.setText("1234");
                performLogin();
            });
        }

        if (cardQuickOwner != null) {
            cardQuickOwner.setOnClickListener(v -> {
                etPin.setText("9999");
                performLogin();
            });
        }

        // On-screen Numpad Clicks
        for (int i = 0; i <= 9; i++) {
            final String digit = String.valueOf(i);
            if (numButtons[i] != null) {
                numButtons[i].setOnClickListener(v -> appendDigit(digit));
            }
        }

        if (btnNumClear != null) {
            btnNumClear.setOnClickListener(v -> {
                if (etPin != null) etPin.setText("");
                if (tvError != null) tvError.setVisibility(View.GONE);
            });
        }

        if (btnNumDelete != null) {
            btnNumDelete.setOnClickListener(v -> deleteLastDigit());
        }

        // Auto-submit saat 4 digit PIN sudah dimasukkan
        etPin.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s != null && s.length() == 4) {
                    performLogin();
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void appendDigit(String digit) {
        if (etPin == null) return;
        String currentText = etPin.getText() != null ? etPin.getText().toString() : "";
        if (currentText.length() < 4) {
            etPin.setText(currentText + digit);
            etPin.setSelection(etPin.getText().length());
        }
    }

    private void deleteLastDigit() {
        if (etPin == null) return;
        String currentText = etPin.getText() != null ? etPin.getText().toString() : "";
        if (!currentText.isEmpty()) {
            etPin.setText(currentText.substring(0, currentText.length() - 1));
            etPin.setSelection(etPin.getText().length());
        }
    }

    private void performLogin() {
        String pin = etPin.getText() != null ? etPin.getText().toString().trim() : "";
        if (pin.isEmpty()) {
            tvError.setVisibility(View.VISIBLE);
            tvError.setText("Masukkan PIN 4-digit Anda");
            return;
        }
        authViewModel.loginWithPin(pin);
    }

    private void navigateBasedOnRole(UserEntity user) {
        Intent intent;
        if ("Owner".equalsIgnoreCase(user.getRole())) {
            intent = new Intent(LoginActivity.this, OwnerActivity.class);
        } else {
            intent = new Intent(LoginActivity.this, KasirActivity.class);
        }
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }
}
