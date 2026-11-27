package com.rianda.mydrawer;

import java.io.Serializable;

public class DetailTransaksiModel implements Serializable {
    private String kodeTr;
    private String kodeItem;
    private String namaItem;
    private String satuan;
    private int qty;
    private double harga;
    private double subtotal;

    public DetailTransaksiModel(String kodeTr, String kodeItem, String namaItem, String satuan, int qty, double harga, double subtotal) {
        this.kodeTr = kodeTr;
        this.kodeItem = kodeItem;
        this.namaItem = namaItem;
        this.satuan = satuan;
        this.qty = qty;
        this.harga = harga;
        this.subtotal = subtotal;
    }

    public String getKodeTr() { return kodeTr; }
    public String getKodeItem() { return kodeItem; }
    public String getNamaItem() { return namaItem; }
    public String getSatuan() { return satuan; }
    public int getQty() { return qty; }
    public void setQty(int qty) { this.qty = qty; this.subtotal = qty * harga; }
    public double getHarga() { return harga; }
    public double getSubtotal() { return subtotal; }
}