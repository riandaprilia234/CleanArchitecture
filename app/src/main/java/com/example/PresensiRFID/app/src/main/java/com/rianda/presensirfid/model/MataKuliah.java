package com.rianda.presensirfid.model;

public class MataKuliah {

    public final String kode;   // dipakai sebagai ID sekaligus kode gabung
    public final String nama;
    public final String ruangan;

    public MataKuliah(String kode, String nama, String ruangan) {
        this.kode = kode;
        this.nama = nama;
        this.ruangan = ruangan;
    }

    public static MataKuliah dariSnapshot(DataSnapshot s) {
        return new MataKuliah(
                s.getKey(),
                Helper.nz(s.child("nama").getValue(String.class)),
                Helper.nz(s.child("ruangan").getValue(String.class)));
    }
}
