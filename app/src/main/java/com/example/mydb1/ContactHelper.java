package com.example.mydb1;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

public class ContactHelper extends SQLiteOpenHelper {
    private static final int DATABASE_VERSION = 2;
    private static final String DATABASE_NAME ="dbcontact.db";
    private static final String TABLE_CONTACT = "contacts";
    private static final String COL_ID ="id";
    private static final String COL_NAME ="nama";
    private static final String COL_PHONE ="telp";
    public ContactHelper(@Nullable Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE contacts (id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "nama TEXT," +
                "telp TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS contacts");
        onCreate(db);
    }

    public void addContact(Contact contact){
        SQLiteDatabase sqLiteDatabase = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_NAME, contact.getNama());
        contentValues.put(COL_PHONE, contact.getTelp());
        sqLiteDatabase.insert(TABLE_CONTACT,null,contentValues);
        sqLiteDatabase.close();
    }

    Contact getContactById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        String []kolom = {COL_ID, COL_NAME, COL_PHONE};
        String selection = "id = ?";
        String[] selectionArgs = {""+id};
        Cursor cursor = db.query(TABLE_CONTACT,
                kolom,
                selection,
                selectionArgs, null,null,null);
        if(cursor!=null)
            cursor.moveToFirst();
        Contact ct = new Contact (Integer.parseInt(cursor.getString(0)), cursor.getString(1), cursor.getString(2));
        return ct;
    }
    public List<Contact> getAllContacts() {
        List<Contact> contactList = new ArrayList<Contact>();
        String selectQuery = "SELECT  * FROM " + TABLE_CONTACT;
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);
        if (cursor.moveToFirst()) {
            do {
                Contact contact = new Contact();
                contact.setId(Integer.parseInt(cursor.getString(0)));
                contact.setNama(cursor.getString(1));
                contact.setTelp(cursor.getString(2));
                contactList.add(contact);
            } while (cursor.moveToNext());
        }
        return contactList;
    }

}
