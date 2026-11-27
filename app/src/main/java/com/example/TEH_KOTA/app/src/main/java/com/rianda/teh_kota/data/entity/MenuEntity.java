package com.rianda.teh_kota.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "tbl_menu")
public class MenuEntity {

    @PrimaryKey(autoGenerate = true)
    private Long id_produk;

    private String nama_menu;
    private String kategori; // "Tea Series", "Yakult Series", "Blend Series", "Coffee Series"
    private double harga;

    public MenuEntity() {
    }

    public MenuEntity(String nama_menu, String kategori, double harga) {
        this.nama_menu = nama_menu;
        this.kategori = kategori;
        this.harga = harga;
    }

    public Long getId_produk() {
        return id_produk;
    }

    public void setId_produk(Long id_produk) {
        this.id_produk = id_produk;
    }

    public String getNama_menu() {
        return nama_menu;
    }

    public void setNama_menu(String nama_menu) {
        this.nama_menu = nama_menu;
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public double getHarga() {
        return harga;
    }

    public void setHarga(double harga) {
        this.harga = harga;
    }
}
