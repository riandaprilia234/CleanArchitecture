package com.rianda.praktikum05;

import com.google.firebase.database.Exclude;

/**
 * Model class untuk data catatan di Firebase Realtime Database.
 * Field yang disimpan ke Firebase: judul, isi.
 * Field 'id' hanya digunakan secara lokal (dikecualikan dari Firebase dengan @Exclude).
 */
public class Catatan {

    @Exclude
    private String id;
    private String judul;
    private String isi;

    // Konstruktor kosong wajib ada untuk Firebase (deserialisasi)
    public Catatan() {}

    public Catatan(String judul, String isi) {
        this.judul = judul;
        this.isi = isi;
    }

    @Exclude
    public String getId()          { return id; }
    @Exclude
    public void setId(String id)   { this.id = id; }

    public String getJudul()           { return judul; }
    public void setJudul(String judul) { this.judul = judul; }

    public String getIsi()         { return isi; }
    public void setIsi(String isi) { this.isi = isi; }
}
