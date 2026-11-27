package com.rianda.teh_kota.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "tbl_user")
public class UserEntity {

    @PrimaryKey(autoGenerate = true)
    private Long id_user;

    private String nama;
    private String pin;
    private String role; // "Kasir" atau "Owner"
    private String id_outlet;

    public UserEntity() {
    }

    public UserEntity(String nama, String pin, String role, String id_outlet) {
        this.nama = nama;
        this.pin = pin;
        this.role = role;
        this.id_outlet = id_outlet;
    }

    public Long getId_user() {
        return id_user;
    }

    public void setId_user(Long id_user) {
        this.id_user = id_user;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getPin() {
        return pin;
    }

    public void setPin(String pin) {
        this.pin = pin;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getId_outlet() {
        return id_outlet;
    }

    public void setId_outlet(String id_outlet) {
        this.id_outlet = id_outlet;
    }
}
