package com.rianda.praktikum04;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.rianda.praktikum04.model.Post;
import com.rianda.praktikum04.network.ApiService;
import com.rianda.praktikum04.network.RetrofitClient;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {
    private Button btnAmbilData;
    private ProgressBar progressBar;
    private TextView tvHasil;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        btnAmbilData = findViewById(R.id.btnAmbilData);
        progressBar = findViewById(R.id.progressBar);
        tvHasil = findViewById(R.id.tvHasil);
        btnAmbilData.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ambilData();
            }
        });
    }
    private void ambilData() {
        progressBar.setVisibility(View.VISIBLE);
        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);
        apiService.getPosts().enqueue(new Callback<List<Post>>() {
            @Override
            public void onResponse(Call<List<Post>> call, Response<List<Post>>
                    response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    List<Post> data = response.body();
                    Toast.makeText(MainActivity.this,
                            "Data diterima: " + data.size(),
                            Toast.LENGTH_SHORT).show();
                    tvHasil.setText(data.get(0).getTitle());
                }
            }
            @Override
            public void onFailure(Call<List<Post>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Log.e("API", "Gagal: " + t.getMessage());
                Toast.makeText(MainActivity.this,
                        "Gagal mengambil data: " + t.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}