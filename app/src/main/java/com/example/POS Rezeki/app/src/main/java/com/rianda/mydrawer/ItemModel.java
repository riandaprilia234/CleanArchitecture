package com.rianda.mydrawer;

import java.io.Serializable;

public class ItemModel implements Serializable {
    private int id;
    private String kode;
    private String nama;
    private String satuan;
    private double harga;
    private byte[] image;
    private int fragmentNo;
    private double diskon;
    private String gudang;

    public ItemModel(int id, String kode, String nama, String satuan, double harga, byte[] image) {
        this(id, kode, nama, satuan, harga, image, 0);
    }

    public ItemModel(int id, String kode, String nama, String satuan, double harga, byte[] image, int fragmentNo) {
        this.id = id;
        this.kode = kode;
        this.nama = nama;
        this.satuan = satuan;
        this.harga = harga;
        this.image = image;
        this.fragmentNo = fragmentNo;
    }

    public int getId() { return id; }
    public String getKode() { return kode; }
    public String getNama() { return nama; }
    public String getSatuan() { return satuan; }
    public double getHarga() { return harga; }
    public byte[] getImage() { return image; }
    public int getFragmentNo() { return fragmentNo; }

    public double getDiskon() { return diskon; }
    public void setDiskon(double diskon) { this.diskon = diskon; }

    public String getGudang() { return gudang; }
    public void setGudang(String gudang) { this.gudang = gudang; }
}