package com.example.cocina;

import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class SeguimientoActivity extends AppCompatActivity {

    private int currentStep = 0; // 0: Recibido, 1: Cocina, 2: Camino, 3: Entregado
    private ImageView imgRecibido, imgCocina, imgCamino, imgEntregado;
    private View line1, line2, line3;
    private TextView txtStatusTitle, txtStatusDesc;
    
    private Handler autoAdvanceHandler = new Handler(Looper.getMainLooper());
    private Runnable autoAdvanceRunnable;
    private static final long DELAY_MS = 120000; // 2 minutos (120,000 ms)

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seguimiento);

        imgRecibido = findViewById(R.id.imgRecibido);
        imgCocina = findViewById(R.id.imgCocina);
        imgCamino = findViewById(R.id.imgCamino);
        imgEntregado = findViewById(R.id.imgEntregado);
        line1 = findViewById(R.id.line1);
        line2 = findViewById(R.id.line2);
        line3 = findViewById(R.id.line3);
        txtStatusTitle = findViewById(R.id.txtStatusTitle);
        txtStatusDesc = findViewById(R.id.txtStatusDesc);

        findViewById(R.id.btnBackSeguimiento).setOnClickListener(v -> finish());

        Button btnSimular = findViewById(R.id.btnSimular);
        btnSimular.setOnClickListener(v -> {
            avanzarPaso();
        });

        updateUI();

        // Verificar si debe avanzar automáticamente
        boolean autoAdvance = getIntent().getBooleanExtra("auto_advance", false);
        if (autoAdvance) {
            iniciarAvanceAutomatico();
        }
    }

    private void avanzarPaso() {
        if (currentStep < 3) {
            currentStep++;
            updateUI();
        } else {
            // Ya llegó al final, detener avance automático
            detenerAvanceAutomatico();
        }
    }

    private void iniciarAvanceAutomatico() {
        autoAdvanceRunnable = new Runnable() {
            @Override
            public void run() {
                if (currentStep < 3) {
                    avanzarPaso();
                    autoAdvanceHandler.postDelayed(this, DELAY_MS);
                }
            }
        };
        autoAdvanceHandler.postDelayed(autoAdvanceRunnable, DELAY_MS);
    }

    private void detenerAvanceAutomatico() {
        if (autoAdvanceHandler != null && autoAdvanceRunnable != null) {
            autoAdvanceHandler.removeCallbacks(autoAdvanceRunnable);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        detenerAvanceAutomatico();
    }

    private void updateUI() {
        int inactiveColor = Color.parseColor("#333333");
        int activeColor = Color.parseColor("#FF9800");

        imgRecibido.setColorFilter(inactiveColor);
        imgCocina.setColorFilter(inactiveColor);
        imgCamino.setColorFilter(inactiveColor);
        imgEntregado.setColorFilter(inactiveColor);
        line1.setBackgroundColor(inactiveColor);
        line2.setBackgroundColor(inactiveColor);
        line3.setBackgroundColor(inactiveColor);

        switch (currentStep) {
            case 0:
                imgRecibido.setColorFilter(activeColor);
                txtStatusTitle.setText("Pedido Recibido");
                txtStatusDesc.setText("Tu pedido ha sido recibido y está en espera de ser procesado.");
                break;
            case 1:
                imgRecibido.setColorFilter(activeColor);
                line1.setBackgroundColor(activeColor);
                imgCocina.setColorFilter(activeColor);
                txtStatusTitle.setText("En Cocina");
                txtStatusDesc.setText("Nuestros chefs están preparando tus platillos con los mejores ingredientes.");
                break;
            case 2:
                imgRecibido.setColorFilter(activeColor);
                line1.setBackgroundColor(activeColor);
                imgCocina.setColorFilter(activeColor);
                line2.setBackgroundColor(activeColor);
                imgCamino.setColorFilter(activeColor);
                txtStatusTitle.setText("En Camino");
                txtStatusDesc.setText("¡Tu comida va volando! El repartidor está cerca de tu ubicación.");
                break;
            case 3:
                imgRecibido.setColorFilter(activeColor);
                line1.setBackgroundColor(activeColor);
                imgCocina.setColorFilter(activeColor);
                line2.setBackgroundColor(activeColor);
                imgCamino.setColorFilter(activeColor);
                line3.setBackgroundColor(activeColor);
                imgEntregado.setColorFilter(activeColor);
                txtStatusTitle.setText("¡Entregado!");
                txtStatusDesc.setText("¡Buen provecho! Esperamos que disfrutes tu comida.");
                detenerAvanceAutomatico();
                break;
        }
    }
}
