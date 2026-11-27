package com.rianda.myfragment02;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DBHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "mydb.db";
    private static final int DATABASE_VERSION = 1;

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE Items(" +
                "kode TEXT PRIMARY KEY , " +
                "nama TEXT, " +
                "satuan TEXT, " +
                "harga Double)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS Items");
        onCreate(db);
    }

    public boolean insertData(String kode, String nama, String satuan, Double harga) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("kode", kode);
        cv.put("nama", nama);
        cv.put("satuan", satuan);
        cv.put("harga", harga);
        long result = db.insert("Items", null, cv);
        return result != -1;
    }

    public ArrayList<item> readData() {
        ArrayList<item> itemList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM Items", null);

        if (cursor.moveToFirst()) {
            do {
                String kode = cursor.getString(cursor.getColumnIndexOrThrow("kode"));
                String nama = cursor.getString(cursor.getColumnIndexOrThrow("nama"));
                String satuan = cursor.getString(cursor.getColumnIndexOrThrow("satuan"));
                double harga = cursor.getDouble(cursor.getColumnIndexOrThrow("harga"));

                item itemx = new item(kode, nama, satuan, harga);
                itemList.add(itemx);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return itemList;
    }

    public boolean updateData(String kode, String nama, String satuan, Double harga) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("nama", nama);
        cv.put("satuan", satuan);
        cv.put("harga", harga);
        int result = db.update("Items", cv, "kode=?", new String[]{kode});
        return result > 0;
    }

    public boolean deleteData(String kode) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete("Items", "kode=?", new String[]{kode});
        return result > 0;
    }

}
