package com.rianda.teh_kota.data.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "tbl_transaksi")
public class TransaksiEntity {

    @PrimaryKey(autoGenerate = true)
    private Long id_transaksi;

    private Long id_user;
    private Long waktu_transaksi; // Timestamp (milliseconds)
    private String metode_bayar; // "Tunai" atau "QRIS"
    private double total_tagihan;
    private double uang_diterima;
    private double kembalian;

    @ColumnInfo(name = "no_antrean")
    private int no_antrean; // Nomor Antrean Otomatis (1, 2, 3...)

    @ColumnInfo(name = "status_antrean")
    private String status_antrean; // "DIPROSES", "SIAP", "SELESAI"

    public TransaksiEntity() {
        this.status_antrean = "DIPROSES";
    }

    public TransaksiEntity(Long id_user, Long waktu_transaksi, String metode_bayar, double total_tagihan, double uang_diterima, double kembalian) {
        this.id_user = id_user;
        this.waktu_transaksi = waktu_transaksi;
        this.metode_bayar = metode_bayar;
        this.total_tagihan = total_tagihan;
        this.uang_diterima = uang_diterima;
        this.kembalian = kembalian;
        this.status_antrean = "DIPROSES";
    }

    public Long getId_transaksi() {
        return id_transaksi;
    }

    public void setId_transaksi(Long id_transaksi) {
        this.id_transaksi = id_transaksi;
    }

    public Long getId_user() {
        return id_user;
    }

    public void setId_user(Long id_user) {
        this.id_user = id_user;
    }

    public Long getWaktu_transaksi() {
        return waktu_transaksi;
    }

    public void setWaktu_transaksi(Long waktu_transaksi) {
        this.waktu_transaksi = waktu_transaksi;
    }

    public String getMetode_bayar() {
        return metode_bayar;
    }

    public void setMetode_bayar(String metode_bayar) {
        this.metode_bayar = metode_bayar;
    }

    public double getTotal_tagihan() {
        return total_tagihan;
    }

    public void setTotal_tagihan(double total_tagihan) {
        this.total_tagihan = total_tagihan;
    }

    public double getUang_diterima() {
        return uang_diterima;
    }

    public void setUang_diterima(double uang_diterima) {
        this.uang_diterima = uang_diterima;
    }

    public double getKembalian() {
        return kembalian;
    }

    public void setKembalian(double kembalian) {
        this.kembalian = kembalian;
    }

    public int getNo_antrean() {
        return no_antrean;
    }

    public void setNo_antrean(int no_antrean) {
        this.no_antrean = no_antrean;
    }

    public String getStatus_antrean() {
        return status_antrean;
    }

    public void setStatus_antrean(String status_antrean) {
        this.status_antrean = status_antrean;
    }
}
