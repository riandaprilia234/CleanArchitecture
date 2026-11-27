package com.rianda.mydrawer;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class FragmentItemJual extends Fragment {

    private RecyclerView rvItem;
    private List<ItemModel> list = new ArrayList<>();
    private DbHelper dbHelper;

    private final ActivityResultLauncher<Intent> formLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK) {
                    loadData();
                }
            }
    );

    public FragmentItemJual() {}

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_item_jual, container, false);
        
        rvItem = view.findViewById(R.id.rv_item);
        ImageButton btnAdd = view.findViewById(R.id.btn_add);
        dbHelper = new DbHelper(requireContext());

        if (btnAdd != null) {
            btnAdd.setOnClickListener(v -> showForm(null));
        }

        loadData();
        return view;
    }

    private void loadData() {
        list.clear();
        try {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            Cursor cursor = db.query(DbHelper.TABLE_JUAL, null, null, null, null, null, null);

            if (cursor != null) {
                while (cursor.moveToNext()) {
                    list.add(new ItemModel(
                            cursor.getInt(cursor.getColumnIndexOrThrow(DbHelper.COL_ID)),
                            cursor.getString(cursor.getColumnIndexOrThrow(DbHelper.COL_KODE)),
                            cursor.getString(cursor.getColumnIndexOrThrow(DbHelper.COL_NAMA)),
                            cursor.getString(cursor.getColumnIndexOrThrow(DbHelper.COL_SATUAN)),
                            cursor.getDouble(cursor.getColumnIndexOrThrow(DbHelper.COL_HARGA)),
                            cursor.getBlob(cursor.getColumnIndexOrThrow(DbHelper.COL_IMAGE))
                    ));
                }
                cursor.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        ItemAdapter adapter = new ItemAdapter(list, this::showForm);
        if (rvItem != null) {
            rvItem.setAdapter(adapter);
        }
    }

    private void showForm(ItemModel item) {
        Intent intent = new Intent(requireContext(), FormItemActivity.class);
        intent.putExtra(FormItemActivity.EXTRA_TABLE, DbHelper.TABLE_JUAL);
        if (item != null) {
            intent.putExtra(FormItemActivity.EXTRA_ID, item.getId());
        }
        formLauncher.launch(intent);
    }
}