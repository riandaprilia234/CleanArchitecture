package com.rianda.myfragment02;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

public class Fragment01 extends Fragment {
    private Button buttontambah;
    DBHelper dbHelper;
    RecyclerView recyclerViewisi;
    Adapteritem adapteritem;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_01, container, false);
        buttontambah = view.findViewById(R.id.button1);
        recyclerViewisi = view.findViewById(R.id.recycleviewisi);
        recyclerViewisi.setLayoutManager(new LinearLayoutManager(view.getContext()));
        dbHelper = new DBHelper(getContext());

        adapteritem = new Adapteritem(dbHelper.readData(), getContext());
        recyclerViewisi.setAdapter(adapteritem);

        buttontambah.setOnClickListener(v -> {
            Fragment02 fragment02 = new Fragment02();
            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentisi, fragment02)
                    .addToBackStack(null)
                    .commit();
        });
        return view;
    }
}
