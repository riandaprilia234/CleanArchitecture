package com.rianda.presensirfid.util;
public final class Ref {

    public static final String DEVICE_ID = "esp01";

    private Ref() {}

    private static DatabaseReference root() {
        return FirebaseDatabase.getInstance().getReference();
    }

    public static DatabaseReference user(String uid)                      { return root().child("users").child(uid); }
    public static DatabaseReference kartu(String uidKartu)                { return root().child("kartu").child(uidKartu); }
    public static DatabaseReference mataKuliah()                          { return root().child("mata_kuliah"); }
    public static DatabaseReference mataKuliah(String kode)               { return mataKuliah().child(kode); }
    public static DatabaseReference peserta(String kode, String uid)      { return root().child("peserta").child(kode).child(uid); }
    public static DatabaseReference sesiBaru()                            { return root().child("sesi").push(); }
    public static DatabaseReference sesi(String id)                       { return root().child("sesi").child(id); }
    public static DatabaseReference sesiRahasia(String id)                { return root().child("sesi_rahasia").child(id); }
    public static DatabaseReference presensiSesi(String sesiId)           { return root().child("presensi").child(sesiId); }
    public static DatabaseReference presensi(String sesiId, String uid)   { return presensiSesi(sesiId).child(uid); }
    public static DatabaseReference verifikasi(String sesiId, String uid) { return root().child("verifikasi").child(sesiId).child(uid); }
    public static DatabaseReference perangkat()                           { return root().child("perangkat").child(DEVICE_ID); }
    public static DatabaseReference logAktivitas()                        { return root().child("log_aktivitas"); }