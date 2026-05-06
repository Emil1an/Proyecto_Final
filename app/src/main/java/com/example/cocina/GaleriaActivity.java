package com.example.cocina;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;

public class GaleriaActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_galeria);

        ImageButton btnBack = findViewById(R.id.btnBackGaleria);
        btnBack.setOnClickListener(v -> onBackPressed());

        // Configurar clics en las imágenes para verlas en grande
        configurarImagen(R.id.img1, R.drawable.interior);
        configurarImagen(R.id.img2, R.drawable.bar);
        configurarImagen(R.id.img3, R.drawable.terraza);
        configurarImagen(R.id.img4, R.drawable.banos);
        configurarImagen(R.id.img5, R.drawable.venta);
        configurarImagen(R.id.img6, R.drawable.interiors);
    }

    private void configurarImagen(int idView, int resId) {
        ImageView img = findViewById(idView);
        img.setOnClickListener(v -> {
            Intent intent = new Intent(this, FullImageActivity.class);
            intent.putExtra("imageResId", resId);
            startActivity(intent);
        });
    }
}