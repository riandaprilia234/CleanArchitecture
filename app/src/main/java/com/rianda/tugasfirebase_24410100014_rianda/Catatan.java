package com.rianda.tugasfirebase_24410100014_rianda;

public class Catatan {
    private String id;
    private String judul;
    private String isi;
    private String mataKuliah;
    private long timestamp;

    // Constructor kosong wajib untuk Firebase
    public Catatan() {}

    public Catatan(String id, String judul, String isi, String mataKuliah, long timestamp) {
        this.id = id;
        this.judul = judul;
        this.isi = isi;
        this.mataKuliah = mataKuliah;
        this.timestamp = timestamp;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getJudul() { return judul; }
    public void setJudul(String judul) { this.judul = judul; }

    public String getIsi() { return isi; }
    public void setIsi(String isi) { this.isi = isi; }

    public String getMataKuliah() { return mataKuliah; }
    public void setMataKuliah(String mataKuliah) { this.mataKuliah = mataKuliah; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
