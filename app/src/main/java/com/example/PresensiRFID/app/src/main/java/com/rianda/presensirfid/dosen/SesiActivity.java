package com.rianda.presensirfid.dosen;

public class SesiActivity extends AppCompatActivity {

    private String mkKode, mkNama;
    private String sesiId;   // null jika tidak ada sesi aktif untuk MK ini

    private TextView tvJudul, tvStatus, tvPin, tvTimer, tvHadir;
    private EditText etPertemuan;
    private LinearLayout panelBuka;
    private Button btnTutup;
    private ArrayAdapter<String> adapterHadir;
    private final List<String> daftarHadir = new ArrayList<>();
    private ValueEventListener listenerHadir;
    private CountDownTimer countdown;
    private final Handler handler = new Handler(Looper.getMainLooper());

    // Mengganti PIN setiap 60 detik selama sesi berjalan
    private final Runnable rotasiRunnable = new Runnable() {
        @Override public void run() {
            rotasiPin();
            handler.postDelayed(this, Helper.PIN_ROTASI_MS);
        }
    };

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_sesi);
        mkKode = getIntent().getStringExtra("mk_kode");
        mkNama = getIntent().getStringExtra("mk_nama");

        tvJudul = findViewById(R.id.tvJudulSesi);
        tvStatus = findViewById(R.id.tvStatusSesi);
        tvPin = findViewById(R.id.tvPin);
        tvTimer = findViewById(R.id.tvTimer);
        tvHadir = findViewById(R.id.tvHadir);
        etPertemuan = findViewById(R.id.etPertemuan);
        panelBuka = findViewById(R.id.panelBuka);
        btnTutup = findViewById(R.id.btnTutupSesi);
        ListView lvHadir = findViewById(R.id.lvHadir);

        tvJudul.setText(mkNama + " (" + mkKode + ")");
        adapterHadir = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, daftarHadir);
        lvHadir.setAdapter(adapterHadir);

        listenerHadir = new ValueEventListener() {
            @Override public void onDataChange(@NonNull DataSnapshot snap) {
                daftarHadir.clear();
                for (DataSnapshot c : snap.getChildren()) {
                    String nama = c.child("nama").getValue(String.class);
                    String nim = c.child("nim").getValue(String.class);
                    daftarHadir.add(Helper.nz(nama) + " (" + Helper.nz(nim) + ")");
                }
                tvHadir.setText("Hadir: " + daftarHadir.size());
                adapterHadir.notifyDataSetChanged();
            }
            @Override public void onCancelled(@NonNull DatabaseError e) {
                Helper.toast(SesiActivity.this, "Gagal memuat daftar hadir: " + e.getMessage());
            }
        };

        findViewById(R.id.btnBukaSesi).setOnClickListener(v -> bukaSesi());
        btnTutup.setOnClickListener(v -> tutupSesi());
    }

    @Override
    protected void onStart() {
        super.onStart();
        cekSesiAktif();
    }

    @Override
    protected void onStop() {
        super.onStop();
        handler.removeCallbacksAndMessages(null);
        if (countdown != null) countdown.cancel();
        if (sesiId != null) Ref.presensiSesi(sesiId).removeEventListener(listenerHadir);
        sesiId = null;
    }

    // Memeriksa apakah alat sedang menjalankan sesi untuk mata kuliah ini
    private void cekSesiAktif() {
        Ref.perangkat().child("sesi_aktif").get().addOnSuccessListener(s -> {
            String id = s.getValue(String.class);
            if (id == null) {
                tampilTidakAktif();
                return;
            }
            Ref.sesi(id).get().addOnSuccessListener(sesi -> {
                boolean cocok = mkKode.equals(sesi.child("mk_id").getValue(String.class))
                        && "AKTIF".equals(sesi.child("status").getValue(String.class));
                if (cocok) {
                    sesiId = id;
                    mulaiPantau();
                } else {
                    tampilTidakAktif();
                }
            });
        });
    }

    private void bukaSesi() {
        String teks = etPertemuan.getText().toString().trim();
        if (teks.isEmpty()) {
            Helper.toast(this, "Isi nomor pertemuan");
            return;
        }
        int pertemuan = Integer.parseInt(teks);

        // Satu alat hanya boleh melayani satu sesi dalam satu waktu
        Ref.perangkat().child("sesi_aktif").get().addOnSuccessListener(s -> {
            if (s.exists()) {
                Helper.toast(this, "Masih ada sesi aktif di alat. Tutup sesi itu dulu.");
                return;
            }
            buatSesiBaru(pertemuan);
        });
    }

    private void buatSesiBaru(int pertemuan) {
        Map<String, Object> sesi = new HashMap<>();
        sesi.put("mk_id", mkKode);
        sesi.put("mk_nama", mkNama);
        sesi.put("dosen_uid", Helper.uid());
        sesi.put("pertemuan", pertemuan);
        sesi.put("status", "AKTIF");
        sesi.put("dibuka", ServerValue.TIMESTAMP);

        DatabaseReference ref = Ref.sesiBaru();
        String id = ref.getKey();
        ref.setValue(sesi).addOnSuccessListener(x -> {
            sesiId = id;
            Map<String, Object> kontrol = new HashMap<>();
            kontrol.put("sesi_aktif", id);
            kontrol.put("mode", "presensi");
            Ref.perangkat().updateChildren(kontrol);
            Helper.catatLog("SESI_DIBUKA", mkNama + " pertemuan " + pertemuan);
            mulaiPantau();
        }).addOnFailureListener(e -> Helper.toast(this, "Gagal membuka sesi: " + e.getMessage()));
    }

    private void mulaiPantau() {
        tampilAktif();
        rotasiPin();
        handler.postDelayed(rotasiRunnable, Helper.PIN_ROTASI_MS);
        Ref.presensiSesi(sesiId).addValueEventListener(listenerHadir);
    }

    // Membuat PIN baru dan menyimpannya di node rahasia. Mahasiswa tidak bisa membacanya.
    private void rotasiPin() {
        if (sesiId == null) return;
        String pin = Helper.buatPin();
        Map<String, Object> rahasia = new HashMap<>();
        rahasia.put("pin", pin);
        rahasia.put("dibuat", ServerValue.TIMESTAMP);
        Ref.sesiRahasia(sesiId).setValue(rahasia);

        tvPin.setText(pin);
        if (countdown != null) countdown.cancel();
        countdown = new CountDownTimer(Helper.PIN_ROTASI_MS, 1000) {
            @Override public void onTick(long sisa) {
                tvTimer.setText("PIN berganti dalam " + sisa / 1000 + " dtk");
            }
            @Override public void onFinish() {
                tvTimer.setText("Berganti...");
            }
        }.start();
    }

    private void tutupSesi() {
        String id = sesiId;
        if (id == null) return;

        Ref.sesi(id).child("status").setValue("DITUTUP");
        Ref.sesiRahasia(id).removeValue();
        Ref.perangkat().child("sesi_aktif").removeValue();
        Ref.perangkat().child("mode").setValue("idle");
        Helper.catatLog("SESI_DITUTUP", mkNama + " — hadir " + daftarHadir.size());

        Ref.presensiSesi(id).removeEventListener(listenerHadir);
        handler.removeCallbacksAndMessages(null);
        if (countdown != null) countdown.cancel();
        sesiId = null;
        tampilTidakAktif();
        Helper.toast(this, "Sesi ditutup");
    }

    private void tampilAktif() {
        panelBuka.setVisibility(View.GONE);
        btnTutup.setVisibility(View.VISIBLE);
        tvStatus.setText("Sesi berlangsung. Biarkan layar ini terbuka agar PIN terus berganti.");
    }

    private void tampilTidakAktif() {
        sesiId = null;
        panelBuka.setVisibility(View.VISIBLE);
        btnTutup.setVisibility(View.GONE);
        tvStatus.setText("Belum ada sesi aktif untuk mata kuliah ini.");
        tvPin.setText("------");
        tvTimer.setText("");
        daftarHadir.clear();
        adapterHadir.notifyDataSetChanged();
        tvHadir.setText("Hadir: 0");
    }
}