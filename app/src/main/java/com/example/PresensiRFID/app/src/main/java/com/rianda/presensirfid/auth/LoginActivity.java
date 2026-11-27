package com.rianda.presensirfid.auth;

public class LoginActivity extends AppCompatActivity {

    private FirebaseAuth auth;
    private EditText etEmail, etPassword;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_login);
        auth = FirebaseAuth.getInstance();
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);

        findViewById(R.id.btnLogin).setOnClickListener(v -> login());
        findViewById(R.id.tvDaftar).setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    @Override
    protected void onStart() {
        super.onStart();
        // Jika sudah login sebelumnya, langsung arahkan ke dashboard sesuai peran
        if (auth.getCurrentUser() != null) arahkan(auth.getCurrentUser().getUid());
    }

    private void login() {
        String email = etEmail.getText().toString().trim();
        String pass = etPassword.getText().toString();
        if (email.isEmpty() || pass.isEmpty()) {
            Helper.toast(this, "Email dan password wajib diisi");
            return;
        }
        auth.signInWithEmailAndPassword(email, pass)
                .addOnSuccessListener(r -> {
                    Helper.catatLog("LOGIN", "Masuk aplikasi");
                    arahkan(r.getUser().getUid());
                })
                .addOnFailureListener(e -> Helper.toast(this, "Login gagal: " + e.getMessage()));
    }

    private void arahkan(String uid) {
        Ref.user(uid).get().addOnSuccessListener(snap -> {
            String role = snap.child("role").getValue(String.class);
            if ("dosen".equals(role)) {
                Helper.pindahKe(this, DashboardDosenActivity.class);
            } else if ("mahasiswa".equals(role)) {
                Helper.pindahKe(this, DashboardMahasiswaActivity.class);
            } else {
                Helper.toast(this, "Akun ini belum punya peran (dosen/mahasiswa)");
            }
        }).addOnFailureListener(e -> Helper.toast(this, "Gagal membaca profil: " + e.getMessage()));
    }
}