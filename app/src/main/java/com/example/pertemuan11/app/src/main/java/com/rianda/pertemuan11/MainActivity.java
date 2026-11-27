package com.rianda.pertemuan11;

import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    EditText etName;
    Button btnChooseImage, btnSave;
    ImageView imageView;
    Uri selectedImageUri; 
    private static final int PICK_IMAGE = 100;
    DBHelper dbHelper;
    RecyclerView recyclerViewisi;
    List<Item> itemList;
    ItemAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        etName = findViewById(R.id.etName);
        btnChooseImage = findViewById(R.id.btnChooseImage);
        btnSave = findViewById(R.id.btnSave);
        imageView = findViewById(R.id.imageView);
        recyclerViewisi = findViewById(R.id.isidata);
        recyclerViewisi.setLayoutManager(new LinearLayoutManager(this));
        
        dbHelper = new DBHelper(this);

        // Ambil data dari SQLite
        loadData();

        btnChooseImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Gunakan Photo Picker modern untuk Android 13+
                pickMedia.launch(new PickVisualMediaRequest.Builder()
                        .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                        .build());
            }
        });

        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            if (!name.isEmpty() && selectedImageUri != null) {
                String imagePath = selectedImageUri.toString();
                if (dbHelper.insertData(name, imagePath)) {
                    Toast.makeText(MainActivity.this, "Data Saved", Toast.LENGTH_SHORT).show();
                    loadData();
                    etName.setText("");
                    imageView.setImageResource(0);
                    selectedImageUri = null;
                }
            } else {
                Toast.makeText(MainActivity.this, "Isi nama dan gambar", Toast.LENGTH_SHORT).show();
            }
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    // Launcher untuk memilih gambar (Cara Modern untuk Android 13+)
    ActivityResultLauncher<PickVisualMediaRequest> pickMedia =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) {
                    selectedImageUri = uri;
                    imageView.setImageURI(uri);
                    
                    // Memberikan izin permanen agar gambar tetap muncul setelah aplikasi ditutup
                    try {
                        getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    } catch (Exception e) {
                        Log.e("URI", "Error taking permission", e);
                    }
                }
            });

    private void loadData() {
        itemList = dbHelper.getAllData();
        adapter = new ItemAdapter(itemList, this);
        recyclerViewisi.setAdapter(adapter);
    }
}
