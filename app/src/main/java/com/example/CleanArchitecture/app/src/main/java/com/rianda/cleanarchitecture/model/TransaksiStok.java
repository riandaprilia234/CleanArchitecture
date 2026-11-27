package com.rianda.cleanarchitecture.model;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.io.Serializable;

/**
 * Entity TransaksiStok — menyimpan catatan stok masuk / stok keluar per barang.
 * Kolom sisa dihitung dan disimpan pada saat transaksi dikerjakan.
 */
@Entity(
    tableName = "transaksi_stok",
    foreignKeys = @ForeignKey(
        entity = Barang.class,
        parentColumns = "id",
        childColumns = "barang_id",
        onDelete = ForeignKey.CASCADE
    ),
    indices = {@Index("barang_id")}
)

public class TransaksiStok implements Serializable {

    public static final String JENIS_MASUK  = "MASUK";
    public static final String JENIS_KELUAR = "KELUAR";
    public static final String JENIS_AWAL   = "AWAL";   // stok awal saat produk dibuat

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    private int id;

    /** FK ke tabel barang */
    @ColumnInfo(name = "barang_id")
    //id barang milik nota siapa
    private int barangId;

    /** Nomor nota / referensi transaksi, misal "NOT-001" */
    @ColumnInfo(name = "no_nota")
    //no. nota
    private String noNota;

    /** Tanggal dalam format "yyyy-MM-dd" atau epoch millis (disimpan sebagai String agar mudah ditampilkan) */
    @ColumnInfo(name = "tanggal")
    private String tanggal;

    /** Keterangan singkat perubahan stok */
    @ColumnInfo(name = "keterangan")
    private String keterangan;

    /** MASUK / KELUAR / AWAL */
    @ColumnInfo(name = "jenis")
    private String jenis;

    /** Jumlah unit yang masuk (0 jika keluar) */
    @ColumnInfo(name = "jumlah_masuk")
    private int jumlahMasuk;

    /** Jumlah unit yang keluar (0 jika masuk) */
    @ColumnInfo(name = "jumlah_keluar")
    private int jumlahKeluar;

    /** Sisa stok setelah transaksi ini */
    @ColumnInfo(name = "sisa_stok")
    private int sisaStok;

    // ---- Konstruktor default (wajib Room) ----
    public TransaksiStok() {}

    // ---- Getter & Setter ----
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getBarangId() { return barangId; }
    public void setBarangId(int barangId) { this.barangId = barangId; }

    public String getNoNota() { return noNota; }
    public void setNoNota(String noNota) { this.noNota = noNota; }

    public String getTanggal() { return tanggal; }
    public void setTanggal(String tanggal) { this.tanggal = tanggal; }

    public String getKeterangan() { return keterangan; }
    public void setKeterangan(String keterangan) { this.keterangan = keterangan; }

    public String getJenis() { return jenis; }
    public void setJenis(String jenis) { this.jenis = jenis; }

    public int getJumlahMasuk() { return jumlahMasuk; }
    public void setJumlahMasuk(int jumlahMasuk) { this.jumlahMasuk = jumlahMasuk; }

    public int getJumlahKeluar() { return jumlahKeluar; }
    public void setJumlahKeluar(int jumlahKeluar) { this.jumlahKeluar = jumlahKeluar; }

    public int getSisaStok() { return sisaStok; }
    public void setSisaStok(int sisaStok) { this.sisaStok = sisaStok; }
}
