package com.example.cocina
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        val btn = findViewById<Button>(R.id.btnStart)
        val progress = findViewById<ProgressBar>(R.id.progressBar)
        val mAuth = FirebaseAuth.getInstance()

        btn.setOnClickListener {
            progress.visibility = View.VISIBLE

            Handler(Looper.getMainLooper()).postDelayed({
                if (mAuth.currentUser != null) {
                    // Si ya está autenticado, va al MainActivity
                    startActivity(Intent(this, MainActivity::class.java))
                } else {
                    // Si no, va al PerfilActivity para loguearse
                    val intent = Intent(this, PerfilActivity::class.java)
                    intent.putExtra("from_splash", true)
                    startActivity(intent)
                }
                finish()
            }, 2000)
        }
    }
}