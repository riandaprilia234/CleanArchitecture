package com.rianda.teh_kota.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "tbl_detail_transaksi")
public class DetailTransaksiEntity {

    @PrimaryKey(autoGenerate = true)
    private Long id_detail;

    private Long id_transaksi;
    private Long id_produk;
    private String nama_produk; // Helper cache for easier reporting & receipt generation
    private String catatan_topping; // Contoh: Less Sugar, Extra Boba/Jelly
    private int qty;
    private double harga_satuan;
    private double subtotal;

    public DetailTransaksiEntity() {
    }

    public DetailTransaksiEntity(Long id_transaksi, Long id_produk, String nama_produk, String catatan_topping, int qty, double harga_satuan, double subtotal) {
        this.id_transaksi = id_transaksi;
        this.id_produk = id_produk;
        this.nama_produk = nama_produk;
        this.catatan_topping = catatan_topping;
        this.qty = qty;
        this.harga_satuan = harga_satuan;
        this.subtotal = subtotal;
    }

    public Long getId_detail() {
        return id_detail;
    }

    public void setId_detail(Long id_detail) {
        this.id_detail = id_detail;
    }

    public Long getId_transaksi() {
        return id_transaksi;
    }

    public void setId_transaksi(Long id_transaksi) {
        this.id_transaksi = id_transaksi;
    }

    public Long getId_produk() {
        return id_produk;
    }

    public void setId_produk(Long id_produk) {
        this.id_produk = id_produk;
    }

    public String getNama_produk() {
        return nama_produk;
    }

    public void setNama_produk(String nama_produk) {
        this.nama_produk = nama_produk;
    }

    public String getCatatan_topping() {
        return catatan_topping;
    }

    public void setCatatan_topping(String catatan_topping) {
        this.catatan_topping = catatan_topping;
    }

    public int getQty() {
        return qty;
    }

    public void setQty(int qty) {
        this.qty = qty;
    }

    public double getHarga_satuan() {
        return harga_satuan;
    }

    public void setHarga_satuan(double harga_satuan) {
        this.harga_satuan = harga_satuan;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }
}
