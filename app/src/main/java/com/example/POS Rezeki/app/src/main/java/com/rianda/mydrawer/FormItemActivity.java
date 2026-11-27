package com.rianda.mydrawer;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.io.ByteArrayOutputStream;

public class FormItemActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "extra_id";
    public static final String EXTRA_TABLE = "extra_table";
    public static final String EXTRA_FRAGMENT_NO = "extra_fragment_no";

    private EditText etKode, etNama, etSatuan, etHarga, etDiskon, etGudang;
    private ImageView imgForm;
    private Button btnSave, btnDelete, btnCancel;
    private String tableName;
    private int itemId = -1;
    private int fragmentNo = 0;
    private ItemModel item;
    private DbHelper dbHelper;

    private final ActivityResultLauncher<String> galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    imgForm.setImageURI(uri);
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_form_item);

        dbHelper = new DbHelper(this);
        tableName = getIntent().getStringExtra(EXTRA_TABLE);
        itemId = getIntent().getIntExtra(EXTRA_ID, -1);
        fragmentNo = getIntent().getIntExtra(EXTRA_FRAGMENT_NO, 0);

        if (itemId != -1) {
            loadItemFromDb();
        }

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            if (itemId != -1) {
                getSupportActionBar().setTitle("Edit Item");
            } else {
                getSupportActionBar().setTitle("Tambah Item");
            }
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        etKode = findViewById(R.id.et_kode);
        etNama = findViewById(R.id.et_nama);
        etSatuan = findViewById(R.id.et_satuan);
        etHarga = findViewById(R.id.et_harga);
        etDiskon = findViewById(R.id.et_diskon);
        etGudang = findViewById(R.id.et_gudang);
        imgForm = findViewById(R.id.img_form);
        btnSave = findViewById(R.id.btn_save);
        btnDelete = findViewById(R.id.btn_delete);
        btnCancel = findViewById(R.id.btn_close);

        if (DbHelper.TABLE_BELI.equals(tableName)) {
            imgForm.setVisibility(View.GONE);
            etHarga.setHint("Harga Beli");
            etDiskon.setVisibility(View.VISIBLE);
            etGudang.setVisibility(View.VISIBLE);
        } else {
            imgForm.setVisibility(View.VISIBLE);
            etHarga.setHint("Harga Jual");
            etDiskon.setVisibility(View.GONE);
            etGudang.setVisibility(View.GONE);
        }

        if (item != null) {
            etKode.setText(item.getKode());
            etNama.setText(item.getNama());
            etSatuan.setText(item.getSatuan());
            etHarga.setText(new java.text.DecimalFormat("#.##").format(item.getHarga()));
            if (DbHelper.TABLE_BELI.equals(tableName)) {
                etDiskon.setText(String.valueOf(item.getDiskon()));
                etGudang.setText(item.getGudang());
            }
            if (item.getImage() != null) {
                imgForm.setImageBitmap(BitmapFactory.decodeByteArray(item.getImage(), 0, item.getImage().length));
            }
            btnDelete.setVisibility(View.VISIBLE);
            btnDelete.setEnabled(true);
        } else {
            btnDelete.setVisibility(View.VISIBLE);
            btnDelete.setEnabled(false);
        }

        imgForm.setOnClickListener(v -> galleryLauncher.launch("image/*"));

        btnSave.setOnClickListener(v -> saveData());
        btnDelete.setOnClickListener(v -> deleteData());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void loadItemFromDb() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(tableName, null, DbHelper.COL_ID + "=?", 
                new String[]{String.valueOf(itemId)}, null, null, null);
        
        if (cursor != null && cursor.moveToFirst()) {
            item = new ItemModel(
                    cursor.getInt(cursor.getColumnIndexOrThrow(DbHelper.COL_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(DbHelper.COL_KODE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(DbHelper.COL_NAMA)),
                    cursor.getString(cursor.getColumnIndexOrThrow(DbHelper.COL_SATUAN)),
                    cursor.getDouble(cursor.getColumnIndexOrThrow(DbHelper.COL_HARGA)),
                    DbHelper.TABLE_JUAL.equals(tableName) ? cursor.getBlob(cursor.getColumnIndexOrThrow(DbHelper.COL_IMAGE)) : null,
                    DbHelper.TABLE_BELI.equals(tableName) ? cursor.getInt(cursor.getColumnIndexOrThrow(DbHelper.COL_FRAGMENT)) : 0
            );
            if (DbHelper.TABLE_BELI.equals(tableName)) {
                item.setDiskon(cursor.getDouble(cursor.getColumnIndexOrThrow(DbHelper.COL_DISKON)));
                item.setGudang(cursor.getString(cursor.getColumnIndexOrThrow(DbHelper.COL_GUDANG)));
            }
            cursor.close();
        }
    }

    private void saveData() {
        String kode = etKode.getText().toString();
        String nama = etNama.getText().toString();
        String satuan = etSatuan.getText().toString();
        String hargaStr = etHarga.getText().toString();

        if (kode.isEmpty() || nama.isEmpty()) {
            Toast.makeText(this, "Isi Kode dan Nama", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(DbHelper.COL_KODE, kode);
        cv.put(DbHelper.COL_NAMA, nama);
        cv.put(DbHelper.COL_SATUAN, satuan);
        cv.put(DbHelper.COL_HARGA, hargaStr.isEmpty() ? 0 : Double.parseDouble(hargaStr));

        if (DbHelper.TABLE_JUAL.equals(tableName)) {
            Bitmap bitmap = getBitmapFromDrawable(imgForm.getDrawable());
            if (bitmap != null) {
                ByteArrayOutputStream stream = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
                cv.put(DbHelper.COL_IMAGE, stream.toByteArray());
            }
        } else {
            String diskonStr = etDiskon.getText().toString();
            cv.put(DbHelper.COL_DISKON, diskonStr.isEmpty() ? 0 : Double.parseDouble(diskonStr));
            cv.put(DbHelper.COL_GUDANG, etGudang.getText().toString());
            cv.put(DbHelper.COL_FRAGMENT, fragmentNo);
        }

        if (itemId == -1) {
            db.insert(tableName, null, cv);
        } else {
            db.update(tableName, cv, DbHelper.COL_ID + "=?", new String[]{String.valueOf(itemId)});
        }
        setResult(RESULT_OK);
        finish();
    }

    private void deleteData() {
        if (item != null) {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            db.delete(tableName, DbHelper.COL_ID + "=?", new String[]{String.valueOf(item.getId())});
            setResult(RESULT_OK);
            finish();
        }
    }

    private Bitmap getBitmapFromDrawable(Drawable drawable) {
        if (drawable == null) return null;
        if (drawable instanceof BitmapDrawable) {
            return ((BitmapDrawable) drawable).getBitmap();
        }
        Bitmap bitmap = Bitmap.createBitmap(drawable.getIntrinsicWidth(), drawable.getIntrinsicHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
        drawable.draw(canvas);
        return bitmap;
    }
}