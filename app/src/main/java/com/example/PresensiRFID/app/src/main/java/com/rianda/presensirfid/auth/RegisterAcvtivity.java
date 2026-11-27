package com.rianda.presensirfid.auth;


public class RegisterActivity extends AppCompatActivity {

    private EditText etNama, etNim, etEmail, etPassword;
    private RadioGroup rgRole;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_register);
        auth = FirebaseAuth.getInstance();
        etNama = findViewById(R.id.etNama);
        etNim = findViewById(R.id.etNim);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        rgRole = findViewById(R.id.rgRole);

        findViewById(R.id.btnDaftar).setOnClickListener(v -> daftar());
    }

    private void daftar() {
        String nama = etNama.getText().toString().trim();
        String nim = etNim.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String pass = etPassword.getText().toString();
        boolean dosen = rgRole.getCheckedRadioButtonId() == R.id.rbDosen;
        String role = dosen ? "dosen" : "mahasiswa";

        if (nama.isEmpty() || email.isEmpty() || pass.length() < 6 || (!dosen && nim.isEmpty())) {
            Helper.toast(this, "Lengkapi data. Password minimal 6 karakter, NIM wajib untuk mahasiswa.");
            return;
        }

        auth.createUserWithEmailAndPassword(email, pass)
                .addOnSuccessListener(r -> {
                    String uid = r.getUser().getUid();
                    Map<String, Object> data = new HashMap<>();
                    data.put("nama", nama);
                    data.put("role", role);
                    data.put("email", email);
                    if (!dosen) data.put("nim", nim);

                    Ref.user(uid).setValue(data)
                            .addOnSuccessListener(x -> {
                                Helper.catatLog("DAFTAR", nama + " sebagai " + role);
                                Helper.pindahKe(this, dosen ? DashboardDosenActivity.class
                                        : DashboardMahasiswaActivity.class);
                            })
                            .addOnFailureListener(e -> Helper.toast(this, "Gagal menyimpan profil: " + e.getMessage()));
                })
                .addOnFailureListener(e -> Helper.toast(this, "Daftar gagal: " + e.getMessage()));
    }
}