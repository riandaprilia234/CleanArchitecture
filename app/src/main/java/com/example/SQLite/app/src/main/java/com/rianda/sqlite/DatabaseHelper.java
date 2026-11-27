package com.rianda.sqlite;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import androidx.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    public DatabaseHelper(@Nullable Context context) {
        super(context, "toko.db", null, 2); // Versi dinaikkan ke 2 untuk mereset tabel
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("create table if not exists karyawan " +
                "(kode varchar(50), nama varchar(100), satuan varchar(50), harga varchar(50))");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("drop table if exists karyawan");
        onCreate(db);
    }

    public void tambahKaryawan(Karyawan x) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues isix = new ContentValues();
        isix.put("kode", x.getKode());
        isix.put("nama", x.getNama());
        isix.put("satuan", x.getSatuan());
        isix.put("harga", x.getHarga());
        db.insert("karyawan", null, isix);
        db.close();
    }

    public List<Karyawan> tampilKaryawan() {
        List<Karyawan> list = new ArrayList<Karyawan>();
        SQLiteDatabase db = this.getReadableDatabase();
        android.database.Cursor c = db.rawQuery("select * from karyawan", null);

        if (c.moveToFirst()) {
            do {
                Karyawan y = new Karyawan();
                y.setKode(c.getString(0));
                y.setNama(c.getString(1));
                y.setSatuan(c.getString(2));
                y.setHarga(c.getString(3));
                list.add(y);
            } while (c.moveToNext());
        }
        c.close();
        return list;
    }
}
