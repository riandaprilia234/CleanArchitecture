package com.rianda.kecerdasanbisnis;

class FactPenjualan {
    String transaksiId;
    String dateKey;
    String cabangKey;
    String produkKey;
    String pelangganKey;
    int qty;
    double hargaJual;
    double hargaModal;
    double omzetBersih;
    double profit;

    public FactPenjualan(String transaksiId, String dateKey, String cabangKey, String produkKey, String pelangganKey, int qty, double hargaJual, double hargaModal, double omzetBersih, double profit) {
        this.transaksiId = transaksiId;
        this.dateKey = dateKey;
        this.cabangKey = cabangKey;
        this.produkKey = produkKey;
        this.pelangganKey = pelangganKey;
        this.qty = qty;
        this.hargaJual = hargaJual;
        this.hargaModal = hargaModal;
        this.omzetBersih = omzetBersih;
        this.profit = profit;
    }
}

class DimTanggal {
    String dateKey;
    String bulan;
    int tahun;

    public DimTanggal(String dateKey, String bulan, int tahun) {
        this.dateKey = dateKey;
        this.bulan = bulan;
        this.tahun = tahun;
    }
}

class DimCabang {
    String cabangKey;
    String namaCabang;
    String kota;

    public DimCabang(String cabangKey, String namaCabang, String kota) {
        this.cabangKey = cabangKey;
        this.namaCabang = namaCabang;
        this.kota = kota;
    }
}

class DimProduk {
    String produkKey;
    String kategori;
    String namaProduk;

    public DimProduk(String produkKey, String kategori, String namaProduk) {
        this.produkKey = produkKey;
        this.kategori = kategori;
        this.namaProduk = namaProduk;
    }
}

class DimPelanggan {
    String pelangganKey;
    String membership;

    public DimPelanggan(String pelangganKey, String membership) {
        this.pelangganKey = pelangganKey;
        this.membership = membership;
    }
}
