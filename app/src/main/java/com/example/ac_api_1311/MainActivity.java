package com.example.ac_api_1311;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.GET;
import retrofit2.http.Query;

public class MainActivity extends AppCompatActivity {

    private ImageView imgDuck;
    private TextView txtMessage;
    private Button btnNewDuck;

    private DuckApi duckApi;

    interface DuckApi {
        @GET("random")
        Call<DuckResponse> getRandomDuck(@Query("type") String type);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        imgDuck = findViewById(R.id.imgDuck);
        txtMessage = findViewById(R.id.txtMessage);
        btnNewDuck = findViewById(R.id.btnNewDuck);

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://random-d.uk/api/v2/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        duckApi = retrofit.create(DuckApi.class);

        loadDuck();

        btnNewDuck.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loadDuck();
            }
        });
    }

    private void loadDuck() {
        txtMessage.setText("Cargando pato...");

        Call<DuckResponse> call = duckApi.getRandomDuck("jpg");

        call.enqueue(new Callback<DuckResponse>() {
            @Override
            public void onResponse(Call<DuckResponse> call, Response<DuckResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    DuckResponse duck = response.body();

                    String imageUrl = duck.getUrl();
                    if (imageUrl != null && imageUrl.startsWith("http://")) {
                        imageUrl = imageUrl.replace("http://", "https://");
                    }

                    txtMessage.setText(duck.getMessage());

                    Glide.with(MainActivity.this)
                            .load(imageUrl)
                            .into(imgDuck);
                } else {
                    txtMessage.setText("Error en respuesta: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<DuckResponse> call, Throwable t) {
                txtMessage.setText("Fallo en petición: " + t.getMessage());
            }
        });
    }


}
