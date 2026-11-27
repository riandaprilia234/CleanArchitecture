package com.rianda.datamahasiswa.model;

import java.util.ArrayList;
import java.util.List;

public class DataMahasiswaStore {
    private static final List<Mahasiswa> daftarMahasiswa = new ArrayList<>();

    public static void tambah(Mahasiswa mahasiswa) {
        daftarMahasiswa.add(mahasiswa);
    }

    public static List<Mahasiswa> getSemua() {
        return daftarMahasiswa;
    }
}
