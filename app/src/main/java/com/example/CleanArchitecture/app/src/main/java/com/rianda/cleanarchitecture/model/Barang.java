package com.rianda.cleanarchitecture.model;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.io.Serializable;

@Entity(tableName = "barang")
public class Barang implements Serializable {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    private int id;
// kolom nama barang
    @ColumnInfo(name = "nama_barang")
    private String namaBarang;
//kolom harga
    @ColumnInfo(name = "harga")
    private double harga;

    @ColumnInfo(name = "stok")
    private int stok;

    // Konstruktor default tanpa argumen (wajib untuk refleksi Room)
    public Barang() {
    }

    // Konstruktor pembantu untuk insert data baru (tanpa id)
    public Barang(String namaBarang, double harga, int stok) {
        this.namaBarang = namaBarang;
        this.harga = harga;
        this.stok = stok;
    }

    // Getter dan Setter
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNamaBarang() { return namaBarang; }
    public void setNamaBarang(String namaBarang) { this.namaBarang = namaBarang; }

    public double getHarga() { return harga; }
    public void setHarga(double harga) { this.harga = harga; }

    public int getStok() { return stok; }
    public void setStok(int stok) { this.stok = stok; }
}