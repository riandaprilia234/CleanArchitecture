package com.rianda.uas;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "product_db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_PRODUCTS = "products";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_KODE = "kode";
    private static final String COLUMN_NAMA = "nama";
    private static final String COLUMN_SATUAN = "satuan";
    private static final String COLUMN_HARGA = "harga";
    private static final String COLUMN_GUDANG = "gudang";
    private static final String COLUMN_DISKON = "diskon";
    private static final String COLUMN_GAMBAR = "gambar";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_TABLE = "CREATE TABLE " + TABLE_PRODUCTS + "("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_KODE + " TEXT,"
                + COLUMN_NAMA + " TEXT,"
                + COLUMN_SATUAN + " TEXT,"
                + COLUMN_HARGA + " REAL,"
                + COLUMN_GUDANG + " TEXT,"
                + COLUMN_DISKON + " REAL,"
                + COLUMN_GAMBAR + " TEXT" + ")";
        db.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRODUCTS);
        onCreate(db);
    }

    public long addProduct(Product product) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_KODE, product.getKode());
        values.put(COLUMN_NAMA, product.getNama());
        values.put(COLUMN_SATUAN, product.getSatuan());
        values.put(COLUMN_HARGA, product.getHarga());
        values.put(COLUMN_GUDANG, product.getGudang());
        values.put(COLUMN_DISKON, product.getDiskon());
        values.put(COLUMN_GAMBAR, product.getGambar());
        long id = db.insert(TABLE_PRODUCTS, null, values);
        db.close();
        return id;
    }

    public int updateProduct(Product product) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_KODE, product.getKode());
        values.put(COLUMN_NAMA, product.getNama());
        values.put(COLUMN_SATUAN, product.getSatuan());
        values.put(COLUMN_HARGA, product.getHarga());
        values.put(COLUMN_GUDANG, product.getGudang());
        values.put(COLUMN_DISKON, product.getDiskon());
        values.put(COLUMN_GAMBAR, product.getGambar());
        return db.update(TABLE_PRODUCTS, values, COLUMN_ID + " = ?",
                new String[]{String.valueOf(product.getId())});
    }

    public void deleteProduct(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_PRODUCTS, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    public List<Product> getAllProducts() {
        List<Product> productList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_PRODUCTS;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);
        if (cursor.moveToFirst()) {
            do {
                Product product = new Product();
                product.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                product.setKode(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_KODE)));
                product.setNama(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAMA)));
                product.setSatuan(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SATUAN)));
                product.setHarga(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_HARGA)));
                product.setGudang(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_GUDANG)));
                product.setDiskon(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_DISKON)));
                product.setGambar(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_GAMBAR)));
                productList.add(product);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return productList;
    }
}
