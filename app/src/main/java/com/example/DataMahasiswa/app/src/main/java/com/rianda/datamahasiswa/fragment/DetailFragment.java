package com.rianda.datamahasiswa.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.rianda.datamahasiswa.R;

public class DetailFragment extends Fragment {

    private static final String ARG_NAMA = "nama";
    private static final String ARG_NIM = "nim";
    private static final String ARG_KELAS = "kelas";

    public static DetailFragment newInstance(String nama, String nim, String kelas) {
        DetailFragment fragment = new DetailFragment();
        Bundle args = new Bundle();
        args.putString(ARG_NAMA, nama);
        args.putString(ARG_NIM, nim);
        args.putString(ARG_KELAS, kelas);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextView tvDetailNama = view.findViewById(R.id.tvDetailNama);
        TextView tvDetailNim = view.findViewById(R.id.tvDetailNim);
        TextView tvDetailKelas = view.findViewById(R.id.tvDetailKelas);

        if (getArguments() != null) {
            tvDetailNama.setText(getArguments().getString(ARG_NAMA));
            tvDetailNim.setText("NIM: " + getArguments().getString(ARG_NIM));
            tvDetailKelas.setText("Kelas: " + getArguments().getString(ARG_KELAS));
        }
    }
}
