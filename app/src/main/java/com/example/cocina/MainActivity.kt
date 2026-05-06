package com.example.cocina

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.card.MaterialCardView

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val menu = findViewById<MaterialCardView>(R.id.cardMenu)
        val galeria = findViewById<MaterialCardView>(R.id.cardGaleria)
        val info = findViewById<MaterialCardView>(R.id.cardInfo)
        val perfil = findViewById<MaterialCardView>(R.id.cardPerfil)
        val seguimiento = findViewById<MaterialCardView>(R.id.cardSeguimiento)

        menu.setOnClickListener {
            startActivity(Intent(this, MenuActivity::class.java))
        }

        galeria.setOnClickListener {
            startActivity(Intent(this, GaleriaActivity::class.java))
        }

        info.setOnClickListener {
            startActivity(Intent(this, InfoActivity::class.java))
        }

        perfil.setOnClickListener {
            startActivity(Intent(this, PerfilActivity::class.java))
        }

        seguimiento.setOnClickListener {
            startActivity(Intent(this, SeguimientoActivity::class.java))
        }
    }
}