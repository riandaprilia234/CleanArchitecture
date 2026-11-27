package com.rianda.presensirfid.dosen;

public class DashboardDosenActivity extends AppCompatActivity {

    private final List<MataKuliah> daftarMk = new ArrayList<>();
    private MataKuliahAdapter adapter;
    private Query queryMk;
    private ValueEventListener listenerMk;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard_dosen);

        RecyclerView rv = findViewById(R.id.rvMk);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MataKuliahAdapter(daftarMk, new MataKuliahAdapter.Listener() {
            @Override public void onKlik(MataKuliah mk) {
                Intent i = new Intent(DashboardDosenActivity.this, SesiActivity.class);
                i.putExtra("mk_kode", mk.kode);
                i.putExtra("mk_nama", mk.nama);
                startActivity(i);
            }
            @Override public void onEdit(MataKuliah mk) { dialogForm(mk); }
            @Override public void onHapus(MataKuliah mk) { konfirmasiHapus(mk); }
        });
        rv.setAdapter(adapter);

        findViewById(R.id.btnTambahMk).setOnClickListener(v -> dialogForm(null));
        findViewById(R.id.btnLog).setOnClickListener(v -> startActivity(new Intent(this, LogActivity.class)));
        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Helper.pindahKe(this, LoginActivity.class);
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        listenerMk = new ValueEventListener() {
            @Override public void onDataChange(@NonNull DataSnapshot snap) {
                daftarM

                Maaf, jawaban sebelumnya terpotong di tengah onStart() pada DashboardDosenActivity. Saya lanjutkan dari sana. Bagian ini dipecah menjadi beberapa bagian supaya tidak terpotong lagi.

                Status bagian:

                Bagian 2 (ini): sisa DashboardDosenActivity, MataKuliahAdapter, dan SesiActivity
                Bagian 3: LogActivity, serta tiga kelas mahasiswa
                Bagian 4: semua layout XML
                Bagian 5: urutan uji coba, troubleshooting, dan keterbatasan sistem
                5.6 dosen/DashboardDosenActivity.java (lanjutan)

                Blok onStart() di bawah menggantikan versi yang terpotong. Setelahnya, lanjutkan dengan method lainnya sampai akhir file.

                java
                @Override
                protected void onStart() {
                    super.onStart();
                    listenerMk = new ValueEventListener() {
                        @Override public void onDataChange(@NonNull DataSnapshot snap) {
                            daftarMk.clear();
                            for (DataSnapshot c : snap.getChildren()) {
                                daftarMk.add(MataKuliah.dariSnapshot(c));
                            }
                            adapter.notifyDataSetChanged();
                        }
                        @Override public void onCancelled(@NonNull DatabaseError e) {
                            Helper.toast(DashboardDosenActivity.this, "Gagal memuat: " + e.getMessage());
                        }
                    };
                    // Hanya mata kuliah milik dosen yang sedang login
                    queryMk = Ref.mataKuliah().orderByChild("dosen_uid").equalTo(Helper.uid());
                    queryMk.addValueEventListener(listenerMk);
                }

                @Override
                protected void onStop() {
                    super.onStop();
                    if (queryMk != null) queryMk.removeEventListener(listenerMk);
                }

                private void dialogForm(@Nullable MataKuliah edit) {
                    View v = LayoutInflater.from(this).inflate(R.layout.dialog_matakuliah, null);
                    EditText etNama = v.findViewById(R.id.etNamaMk);
                    EditText etRuangan = v.findViewById(R.id.etRuangan);
                    if (edit != null) {
                        etNama.setText(edit.nama);
                        etRuangan.setText(edit.ruangan);
                    }
                    new AlertDialog.Builder(this)
                            .setTitle(edit == null ? "Tambah Mata Kuliah" : "Edit Mata Kuliah")
                            .setView(v)
                            .setPositiveButton("Simpan", (d, w) -> simpanMk(edit,
                                    etNama.getText().toString().trim(),
                                    etRuangan.getText().toString().trim()))
                            .setNegativeButton("Batal", null)
                            .show();
                }

                private void simpanMk(@Nullable MataKuliah edit, String nama, String ruangan) {
                    if (nama.isEmpty()) {
                        Helper.toast(this, "Nama mata kuliah wajib diisi");
                        return;
                    }
                    Map<String, Object> data = new HashMap<>();
                    data.put("nama", nama);
                    data.put("ruangan", ruangan);

                    if (edit == null) {
                        // Kode 6 karakter dipakai sebagai ID sekaligus kode gabung untuk mahasiswa
                        String kode = Helper.buatKodeMk();
                        data.put("dosen_uid", Helper.uid());
                        data.put("dibuat", ServerValue.TIMESTAMP);
                        Ref.mataKuliah(kode).setValue(data)
                                .addOnSuccessListener(x -> {
                                    Helper.catatLog("MK_DIBUAT", nama + " (" + kode + ")");
                                    Helper.toast(this, "Dibuat. Kode gabung: " + kode);
                                })
                                .addOnFailureListener(e -> Helper.toast(this, "Gagal: " + e.getMessage()));
                    } else {
                        Ref.mataKuliah(edit.kode).updateChildren(data)
                                .addOnSuccessListener(x -> Helper.toast(this, "Perubahan tersimpan"))
                                .addOnFailureListener(e -> Helper.toast(this, "Gagal: " + e.getMessage()));
                    }
                }

                private void konfirmasiHapus(MataKuliah mk) {
                    new AlertDialog.Builder(this)
                            .setTitle("Hapus " + mk.nama + "?")
                            .setMessage("Kode gabung tidak akan berlaku lagi. Riwayat sesi dan presensi tetap tersimpan.")
                            .setPositiveButton("Hapus", (d, w) -> Ref.mataKuliah(mk.kode).removeValue())
                            .setNegativeButton("Batal", null)
                            .show();
                }