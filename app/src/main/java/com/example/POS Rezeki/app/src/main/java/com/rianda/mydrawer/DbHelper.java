package com.rianda.mydrawer;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

public class DbHelper extends SQLiteOpenHelper {
    public static final String DATABASE_NAME = "sweet_crumbs.db";
    public static final int DATABASE_VERSION = 6;

    public static final String TABLE_JUAL = "item_jual";
    public static final String TABLE_BELI = "item_beli";
    public static final String TABLE_TRANSAKSI = "transaksi";
    public static final String TABLE_DETAIL = "detailtransaksi";
    
    // Tabel Transaksi Beli (Baru)
    public static final String TABLE_TR_BELI = "transaksi_beli";
    public static final String TABLE_DT_BELI = "detail_transaksi_beli";

    public static final String COL_ID = "id";
    public static final String COL_KODE = "kode";
    public static final String COL_NAMA = "nama";
    public static final String COL_SATUAN = "satuan";
    public static final String COL_HARGA = "harga";
    public static final String COL_IMAGE = "image";
    public static final String COL_DISKON = "diskon";
    public static final String COL_GUDANG = "gudang";
    public static final String COL_FRAGMENT = "fragment_no";
    
    public static final String COL_KODETR = "kodetr";
    public static final String COL_TANGGAL = "tanggal";
    public static final String COL_GRANDTOTAL = "grandtotal";
    public static final String COL_QTY = "qty";
    public static final String COL_SUBTOTAL = "subtotal";

    public DbHelper(@Nullable Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Master Jual
        db.execSQL("CREATE TABLE " + TABLE_JUAL + " (" + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " + COL_KODE + " TEXT, " + COL_NAMA + " TEXT, " + COL_SATUAN + " TEXT, " + COL_HARGA + " REAL, " + COL_IMAGE + " BLOB)");
        
        // Master Beli (Tambah Diskon & Gudang)
        db.execSQL("CREATE TABLE " + TABLE_BELI + " (" + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " + COL_KODE + " TEXT, " + COL_NAMA + " TEXT, " + COL_SATUAN + " TEXT, " + COL_HARGA + " REAL, " + COL_DISKON + " REAL, " + COL_GUDANG + " TEXT, " + COL_FRAGMENT + " INTEGER)");

        // Penjualan
        db.execSQL("CREATE TABLE " + TABLE_TRANSAKSI + " (" + COL_KODETR + " TEXT PRIMARY KEY, " + COL_TANGGAL + " TEXT, " + COL_GRANDTOTAL + " DOUBLE)");
        db.execSQL("CREATE TABLE " + TABLE_DETAIL + " (" + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " + COL_KODETR + " TEXT, " + COL_KODE + " TEXT, nama_item TEXT, satuan_item TEXT, " + COL_QTY + " INTEGER, " + COL_HARGA + " DOUBLE, " + COL_SUBTOTAL + " DOUBLE)");

        // Pembelian (Baru)
        db.execSQL("CREATE TABLE " + TABLE_TR_BELI + " (" + COL_KODETR + " TEXT PRIMARY KEY, " + COL_TANGGAL + " TEXT, " + COL_GRANDTOTAL + " DOUBLE)");
        db.execSQL("CREATE TABLE " + TABLE_DT_BELI + " (" + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " + COL_KODETR + " TEXT, " + COL_KODE + " TEXT, nama_item TEXT, " + COL_QTY + " INTEGER, " + COL_HARGA + " DOUBLE, " + COL_DISKON + " REAL, " + COL_GUDANG + " TEXT, " + COL_SUBTOTAL + " DOUBLE)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_JUAL);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BELI);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TRANSAKSI);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_DETAIL);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TR_BELI);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_DT_BELI);
        onCreate(db);
    }

    public List<ItemModel> getAllItemsJual() {
        List<ItemModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_JUAL, null, null, null, null, null, null);
        while (cursor.moveToNext()) {
            list.add(new ItemModel(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)), cursor.getString(cursor.getColumnIndexOrThrow(COL_KODE)), cursor.getString(cursor.getColumnIndexOrThrow(COL_NAMA)), cursor.getString(cursor.getColumnIndexOrThrow(COL_SATUAN)), cursor.getDouble(cursor.getColumnIndexOrThrow(COL_HARGA)), cursor.getBlob(cursor.getColumnIndexOrThrow(COL_IMAGE))));
        }
        cursor.close();
        return list;
    }

    public List<ItemModel> getAllItemsBeli() {
        List<ItemModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_BELI, null, null, null, null, null, null);
        while (cursor.moveToNext()) {
            ItemModel item = new ItemModel(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)), cursor.getString(cursor.getColumnIndexOrThrow(COL_KODE)), cursor.getString(cursor.getColumnIndexOrThrow(COL_NAMA)), cursor.getString(cursor.getColumnIndexOrThrow(COL_SATUAN)), cursor.getDouble(cursor.getColumnIndexOrThrow(COL_HARGA)), null);
            item.setDiskon(cursor.getDouble(cursor.getColumnIndexOrThrow(COL_DISKON)));
            item.setGudang(cursor.getString(cursor.getColumnIndexOrThrow(COL_GUDANG)));
            list.add(item);
        }
        cursor.close();
        return list;
    }

    public List<TransaksiModel> getAllTransaksiBeli() {
        List<TransaksiModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_TR_BELI, null, null, null, null, null, COL_TANGGAL + " DESC");
        while (cursor.moveToNext()) {
            list.add(new TransaksiModel(cursor.getString(cursor.getColumnIndexOrThrow(COL_KODETR)), cursor.getString(cursor.getColumnIndexOrThrow(COL_TANGGAL)), cursor.getDouble(cursor.getColumnIndexOrThrow(COL_GRANDTOTAL))));
        }
        cursor.close();
        return list;
    }

    public List<DetailTransaksiModel> getDetailTransaksiBeli(String kodetr) {
        List<DetailTransaksiModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_DT_BELI, null, COL_KODETR + "=?", new String[]{kodetr}, null, null, null);
        while (cursor.moveToNext()) {
            DetailTransaksiModel det = new DetailTransaksiModel(cursor.getString(cursor.getColumnIndexOrThrow(COL_KODETR)), cursor.getString(cursor.getColumnIndexOrThrow(COL_KODE)), cursor.getString(cursor.getColumnIndexOrThrow("nama_item")), "", cursor.getInt(cursor.getColumnIndexOrThrow(COL_QTY)), cursor.getDouble(cursor.getColumnIndexOrThrow(COL_HARGA)), cursor.getDouble(cursor.getColumnIndexOrThrow(COL_SUBTOTAL)));
            list.add(det);
        }
        cursor.close();
        return list;
    }

    public boolean insertTransaksiBeli(String kodetr, String tanggal, double grandtotal, List<DetailTransaksiModel> details) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues cvTr = new ContentValues();
            cvTr.put(COL_KODETR, kodetr);
            cvTr.put(COL_TANGGAL, tanggal);
            cvTr.put(COL_GRANDTOTAL, grandtotal);
            db.insert(TABLE_TR_BELI, null, cvTr);
            for (DetailTransaksiModel d : details) {
                ContentValues cvDt = new ContentValues();
                cvDt.put(COL_KODETR, kodetr);
                cvDt.put(COL_KODE, d.getKodeItem());
                cvDt.put("nama_item", d.getNamaItem());
                cvDt.put(COL_QTY, d.getQty());
                cvDt.put(COL_HARGA, d.getHarga());
                cvDt.put(COL_DISKON, 0); 
                cvDt.put(COL_GUDANG, ""); 
                cvDt.put(COL_SUBTOTAL, d.getSubtotal());
                db.insert(TABLE_DT_BELI, null, cvDt);
            }
            db.setTransactionSuccessful();
            return true;
        } catch (Exception e) { return false; } finally { db.endTransaction(); }
    }

    public boolean insertTransaksi(String kodetr, String tanggal, double grandtotal, List<DetailTransaksiModel> details) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues cvTr = new ContentValues();
            cvTr.put(COL_KODETR, kodetr);
            cvTr.put(COL_TANGGAL, tanggal);
            cvTr.put(COL_GRANDTOTAL, grandtotal);
            db.insert(TABLE_TRANSAKSI, null, cvTr);
            for (DetailTransaksiModel d : details) {
                ContentValues cvDt = new ContentValues();
                cvDt.put(COL_KODETR, kodetr);
                cvDt.put(COL_KODE, d.getKodeItem());
                cvDt.put("nama_item", d.getNamaItem());
                cvDt.put("satuan_item", d.getSatuan());
                cvDt.put(COL_QTY, d.getQty());
                cvDt.put(COL_HARGA, d.getHarga());
                cvDt.put(COL_SUBTOTAL, d.getSubtotal());
                db.insert(TABLE_DETAIL, null, cvDt);
            }
            db.setTransactionSuccessful();
            return true;
        } catch (Exception e) { return false; } finally { db.endTransaction(); }
    }

    public List<TransaksiModel> getAllTransaksi() {
        List<TransaksiModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_TRANSAKSI, null, null, null, null, null, COL_TANGGAL + " DESC");
        while (cursor.moveToNext()) {
            list.add(new TransaksiModel(cursor.getString(cursor.getColumnIndexOrThrow(COL_KODETR)), cursor.getString(cursor.getColumnIndexOrThrow(COL_TANGGAL)), cursor.getDouble(cursor.getColumnIndexOrThrow(COL_GRANDTOTAL))));
        }
        cursor.close();
        return list;
    }

    public List<DetailTransaksiModel> getDetailTransaksi(String kodetr) {
        List<DetailTransaksiModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_DETAIL, null, COL_KODETR + "=?", new String[]{kodetr}, null, null, null);
        while (cursor.moveToNext()) {
            list.add(new DetailTransaksiModel(cursor.getString(cursor.getColumnIndexOrThrow(COL_KODETR)), cursor.getString(cursor.getColumnIndexOrThrow(COL_KODE)), cursor.getString(cursor.getColumnIndexOrThrow("nama_item")), cursor.getString(cursor.getColumnIndexOrThrow("satuan_item")), cursor.getInt(cursor.getColumnIndexOrThrow(COL_QTY)), cursor.getDouble(cursor.getColumnIndexOrThrow(COL_HARGA)), cursor.getDouble(cursor.getColumnIndexOrThrow(COL_SUBTOTAL))));
        }
        cursor.close();
        return list;
    }
}