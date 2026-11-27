package com.example.mydb1;

public class Contact {
    private int id;
    private String nama;
    private String telp;

    public Contact(int id, String nama, String telp) {
        this.id = id;
        this.nama = nama;
        this.telp = telp;
    }
    public Contact(String nama, String telp) {
        //this.id = id;
        this.nama = nama;
        this.telp = telp;
    }
    public Contact(){
        this.nama="";
        this.telp="9999";
    }
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getTelp() {
        return telp;
    }

    public void setTelp(String telp) {
        this.telp = telp;
    }
}
