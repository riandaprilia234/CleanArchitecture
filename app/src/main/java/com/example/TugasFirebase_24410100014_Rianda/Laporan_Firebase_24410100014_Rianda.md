# LAPORAN PRAKTIKUM PEMROGRAMAN MOBILE ANDROID
## INTEGRASI FIREBASE: AUTENTIKASI DAN CLOUD REALTIME DATABASE (CRUD)

---

### **DATA MAHASISWA**
- **Judul Tugas**: Tugas Praktikum Integrasi Firebase (Autentikasi & Realtime Database CRUD)
- **Nama Lengkap**: Rianda
- **NIM**: 24410100014
- **Program Studi**: S1 Sistem Informasi / Informatika
- **Mata Kuliah**: Pemrograman Mobile Android (Java)

---

## BAB 1 — LANGKAH PERSIAPAN & KONFIGURASI

### 1.1 Persiapan Proyek Android Studio
1. Proyek dikembangkan menggunakan Android Studio dengan konfigurasi:
   - **Bahasa Pemrograman**: Java
   - **Minimum SDK**: API 24 (Android 7.0 Nougat)
   - **Target SDK / Compile SDK**: API 35
   - **Package Name / Namespace**: `com.rianda.tugasfirebase_24410100014_rianda`
   - **Application ID**: `com.rianda.tugasfirebase_24410100014_rianda`

### 1.2 Konfigurasi Firebase Console
1. Membuka console Firebase di [https://console.firebase.google.com/](https://console.firebase.google.com/).
2. Membuat project baru bernama `TugasFirebase-24410100014-Rianda`.
3. Menambahkan aplikasi Android ke project dengan memasukkan Package Name: `com.rianda.tugasfirebase_24410100014_rianda`.
4. Mengunduh file konfigurasi `google-services.json` dan menyalinnya ke direktori direktori root modul aplikasi: `app/google-services.json`.
5. Mengaktifkan layanan **Firebase Authentication**:
   - Memilih tab **Sign-in method** > Mengaktifkan penyedia **Email/Password**.
6. Mengaktifkan layanan **Firebase Realtime Database**:
   - Memilih lokasi database (Asia Tenggara / `asia-southeast1`).
   - Memulai dalam mode uji (*Test Mode*) kemudian memperbarui aturan keamanan (*Security Rules*).

### 1.3 Pengaturan Dependensi Gradle
Proyek menggunakan Gradle Version Catalog (`libs.versions.toml`) dan Firebase Bill of Materials (BoM) untuk memastikan kompatibilitas versi pustaka Firebase.

**`gradle/libs.versions.toml`:**
```toml
[versions]
firebaseBom = "33.7.0"
googleServices = "4.4.2"

[libraries]
firebase-bom = { group = "com.google.firebase", name = "firebase-bom", version.ref = "firebaseBom" }
firebase-auth = { group = "com.google.firebase", name = "firebase-auth" }
firebase-database = { group = "com.google.firebase", name = "firebase-database" }

[plugins]
google-services = { id = "com.google.gms.google-services", version.ref = "googleServices" }
```

**`build.gradle.kts` (Project Level):**
```kotlin
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.google.services) apply false
}
```

**`app/build.gradle.kts` (App Level):**
```kotlin
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.google.services)
}

android {
    namespace = "com.rianda.tugasfirebase_24410100014_rianda"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.rianda.tugasfirebase_24410100014_rianda"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }
    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.firebase.database)
}
```

---

## BAB 2 — IMPLEMENTASI KODE PROGRAM

Aplikasi yang dibangun adalah **"Aplikasi Catatan Mahasiswa"** (*Student Notes App*). Aplikasi ini memiliki 2 pilar fungsionalitas utama:

### 2.1 Model Data (`Catatan.java`)
Model data Java sederhana dengan constructor default (wajib untuk serialisasi/deserialisasi Firebase):
```java
public class Catatan {
    private String id;
    private String judul;
    private String isi;
    private String mataKuliah;
    private long timestamp;

    public Catatan() {} // Diperlukan oleh DataSnapshot.getValue(Catatan.class)

    public Catatan(String id, String judul, String isi, String mataKuliah, long timestamp) {
        this.id = id;
        this.judul = judul;
        this.isi = isi;
        this.mataKuliah = mataKuliah;
        this.timestamp = timestamp;
    }
    // Getter dan Setter...
}
```

### 2.2 Fitur Autentikasi Pengguna (Firebase Auth)
#### A. Pendaftaran Akun (`RegisterActivity.java`)
Menggunakan `FirebaseAuth.createUserWithEmailAndPassword(email, password)`:
```java
mAuth.createUserWithEmailAndPassword(email, password)
    .addOnSuccessListener(authResult -> {
        progressBar.setVisibility(View.GONE);
        Toast.makeText(RegisterActivity.this, "Registrasi berhasil! Silakan login.", Toast.LENGTH_SHORT).show();
        startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
        finish();
    })
    .addOnFailureListener(e -> {
        progressBar.setVisibility(View.GONE);
        btnRegister.setEnabled(true);
        Toast.makeText(RegisterActivity.this, "Registrasi gagal: " + e.getMessage(), Toast.LENGTH_LONG).show();
    });
```

#### B. Masuk / Login (`LoginActivity.java`)
Menggunakan `FirebaseAuth.signInWithEmailAndPassword(email, password)` serta pengecekan sesi aktif pada `onStart()`:
```java
@Override
protected void onStart() {
    super.onStart();
    FirebaseUser currentUser = mAuth.getCurrentUser();
    if (currentUser != null) {
        goToHome(); // Langsung masuk jika user sebelumnya sudah login
    }
}
```

### 2.3 Fitur Manajemen Data Cloud CRUD (`HomeActivity.java` & `AddEditCatatanActivity.java`)
Data disimpan terisolasi di bawah simpul UID pengguna: `/catatan/{userId}/{catatanId}` untuk menjamin privasi dan keamanan data multi-user.

#### A. CREATE (Tambah Catatan)
```java
DatabaseReference dbRef = FirebaseDatabase.getInstance().getReference("catatan").child(userId);
String newId = dbRef.push().getKey();
Catatan catatan = new Catatan(newId, judul, isi, mataKuliah, System.currentTimeMillis());

dbRef.child(newId).setValue(catatan)
    .addOnSuccessListener(unused -> Toast.makeText(this, "Catatan berhasil ditambahkan!", Toast.LENGTH_SHORT).show())
    .addOnFailureListener(e -> Toast.makeText(this, "Gagal menyimpan: " + e.getMessage(), Toast.LENGTH_SHORT).show());
```

#### B. READ (Tampil Data Real-time dengan RecyclerView)
Menggunakan `ValueEventListener` yang secara otomatis memperbarui tampilan saat ada perubahan di database:
```java
dbRef.addValueEventListener(new ValueEventListener() {
    @Override
    public void onDataChange(@NonNull DataSnapshot snapshot) {
        catatanList.clear();
        for (DataSnapshot ds : snapshot.getChildren()) {
            Catatan catatan = ds.getValue(Catatan.class);
            if (catatan != null) {
                catatan.setId(ds.getKey());
                catatanList.add(0, catatan); // Catatan terbaru di posisi paling atas
            }
        }
        adapter.updateList(catatanList);
    }

    @Override
    public void onCancelled(@NonNull DatabaseError error) {
        Toast.makeText(HomeActivity.this, "Gagal memuat: " + error.getMessage(), Toast.LENGTH_SHORT).show();
    }
});
```

#### C. UPDATE (Ubah Catatan)
Memperbarui node catatan spesifik berdasarkan ID:
```java
Catatan catatan = new Catatan(catatanId, judul, isi, mataKuliah, System.currentTimeMillis());
dbRef.child(catatanId).setValue(catatan)
    .addOnSuccessListener(unused -> Toast.makeText(this, "Catatan berhasil diperbarui!", Toast.LENGTH_SHORT).show());
```

#### D. DELETE (Hapus Catatan)
Menghapus node catatan dengan konfirmasi dialog:
```java
dbRef.child(catatan.getId()).removeValue()
    .addOnSuccessListener(unused -> Toast.makeText(HomeActivity.this, "Catatan berhasil dihapus", Toast.LENGTH_SHORT).show());
```

### 2.4 Aturan Keamanan Database (Firebase Security Rules - Nilai Tambah)
Aturan keamanan diterapkan agar hanya pengguna yang telah login yang dapat membaca dan memodifikasi datanya sendiri:
```json
{
  "rules": {
    "catatan": {
      "$uid": {
        ".read": "$uid === auth.uid",
        ".write": "$uid === auth.uid"
      }
    }
  }
}
```

---

## BAB 3 — HASIL UJI COBA & ANALISIS

### 3.1 Hasil Uji Coba Fungsionalitas
1. **Registrasi Akun Baru**: Pengguna menginputkan email valid dan password minimal 6 karakter. Sistem melakukan validasi, membuat akun di Firebase Auth, dan menampilkan Toast konfirmasi.
2. **Login Akun**: Sistem memverifikasi kredensial ke server Firebase. Jika cocok, pengguna dialihkan ke `HomeActivity`.
3. **Penyimpanan Catatan (Create)**: Input judul, mata kuliah, dan catatan disimpan ke Firebase Realtime Database.
4. **Pembaruan Real-time (Read)**: Data yang baru ditambahkan langsung muncul pada `RecyclerView` tanpa perlu me-refresh halaman berkat `ValueEventListener`.
5. **Perubahan Catatan (Update)**: Data yang diedit berhasil tersinkronisasi ke server.
6. **Penghapusan Catatan (Delete)**: Data dihapus dari database seketika dan item hilang dari daftar.
7. **Logout**: Sesi dihapus melalui `mAuth.signOut()` dan aplikasi kembali ke `LoginActivity`.

*(Lampirkan tangkapan layar / screenshot aplikasi pada bagian ini saat menyusun PDF).*

### 3.2 Analisis Kendala & Solusi
| No | Kendala / Masalah | Penyebab | Solusi |
|---|---|---|---|
| 1 | `Default constructor not found` pada model | Firebase Realtime Database memerlukan constructor tanpa argumen untuk deserialisasi. | Ditambahkan `public Catatan() {}` pada kelas `Catatan.java`. |
| 2 | Ketergantungan plugin Google Services | Plugin gagal mendeteksi konfigurasi tanpa file `google-services.json`. | Mengunduh file dari Firebase Console dan menaruhnya tepat di folder `app/`. |
| 3 | Perbedaan UID data antar user | Data sebelumnya rawan tertimpa atau dibaca user lain. | Struktur node database diatur bersarang berdasarkan `user.getUid()`. |

---

## BAB 4 — KESIMPULAN

1. Integrasi Firebase SDK pada aplikasi Android Java berhasil diimplementasikan dengan memanfaatkan Firebase BoM untuk menjaga konsistensi versi dependensi.
2. Fitur autentikasi email & password menggunakan Firebase Authentication berjalan dengan baik, dilengkapi validasi input dan penanganan exception melalui listener asinkron (`addOnSuccessListener` dan `addOnFailureListener`).
3. Operasi CRUD pada Firebase Realtime Database berhasil bekerja secara asinkron dan reaktif secara real-time melalui `ValueEventListener`.
4. Penerapan aturan keamanan (*Security Rules*) berbasis UID pengguna menjamin integritas dan privasi data masing-masing pengguna.
