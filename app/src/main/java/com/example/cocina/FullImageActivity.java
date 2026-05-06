package com.example.cocina;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;

public class FullImageActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_full_image);

        ImageView imgFull = findViewById(R.id.imgFull);
        ImageButton btnClose = findViewById(R.id.btnCloseFull);

        // Obtener el ID de la imagen pasada desde GaleriaActivity
        int imageResId = getIntent().getIntExtra("imageResId", R.drawable.ic_menu);
        imgFull.setImageResource(imageResId);

        btnClose.setOnClickListener(v -> finish());
    }
}