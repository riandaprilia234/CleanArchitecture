package com.example.mydb1;

import android.os.Bundle;
import android.util.Log;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.List;


public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        ContactHelper contactHandler=new ContactHelper(MainActivity.this);
        Log.d("add","Tambah Data");
        contactHandler.addContact(new Contact("John","+628899999"));
        contactHandler.addContact(new Contact("Sekar Mirah","+6285678788"));
        contactHandler.addContact(new Contact("Rara Wulan","+6285678799"));
        contactHandler.addContact(new Contact("Riela Lia","+62852406212"));
        contactHandler.addContact(new Contact("Awa Harrys","+6285678799"));
        contactHandler.addContact(new Contact("Rara Wulan","+6285678799"));
        contactHandler.addContact(new Contact("Rara Wulan","+6285678799"));
        contactHandler.addContact(new Contact("Rara Wulan","+6285678799"));
        contactHandler.addContact(new Contact("Rara Wulan","+6285678799"));
        contactHandler.addContact(new Contact("Pandan Wangi","+62856787111"));
        //tampilkan data
        Log.d("view","Tampilkan data contact");
        List<Contact> daftarKontak=contactHandler.getAllContacts();
        for(Contact kontak:daftarKontak){
            String baris=kontak.getId()+"-"+kontak.getNama()+"-"+kontak.getTelp();
            Log.d("DataKontak:",baris);
        }

    }
}