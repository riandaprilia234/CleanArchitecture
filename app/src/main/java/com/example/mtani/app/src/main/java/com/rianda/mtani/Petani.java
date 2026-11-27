package com.rianda.mtani;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "petani")
public class Petani {
    @PrimaryKey(autoGenerate = true)
    public int id;
    
    public String nik;
    public String nama;
    public String tempatLahir;
    public String tglLahir;
    public String alamat;
    public String nomorHp;
    public String luasLahan;
    public String satuan;
    public String komoditas;

    public Petani(String nik, String nama, String tempatLahir, String tglLahir, String alamat, String nomorHp, String luasLahan, String satuan, String komoditas) {
        this.nik = nik;
        this.nama = nama;
        this.tempatLahir = tempatLahir;
        this.tglLahir = tglLahir;
        this.alamat = alamat;
        this.nomorHp = nomorHp;
        this.luasLahan = luasLahan;
        this.satuan = satuan;
        this.komoditas = komoditas;
    }
}
