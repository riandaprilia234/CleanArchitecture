package com.rianda.uas;

import java.io.Serializable;

public class Product implements Serializable {
    private int id;
    private String kode;
    private String nama;
    private String satuan;
    private double harga;
    private String gudang;
    private double diskon;
    private String gambar; // URI or Path

    public Product() {}

    public Product(int id, String kode, String nama, String satuan, double harga, String gudang, double diskon, String gambar) {
        this.id = id;
        this.kode = kode;
        this.nama = nama;
        this.satuan = satuan;
        this.harga = harga;
        this.gudang = gudang;
        this.diskon = diskon;
        this.gambar = gambar;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getKode() { return kode; }
    public void setKode(String kode) { this.kode = kode; }

    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    public String getSatuan() { return satuan; }
    public void setSatuan(String satuan) { this.satuan = satuan; }

    public double getHarga() { return harga; }
    public void setHarga(double harga) { this.harga = harga; }

    public String getGudang() { return gudang; }
    public void setGudang(String gudang) { this.gudang = gudang; }

    public double getDiskon() { return diskon; }
    public void setDiskon(double diskon) { this.diskon = diskon; }

    public String getGambar() { return gambar; }
    public void setGambar(String gambar) { this.gambar = gambar; }
}
