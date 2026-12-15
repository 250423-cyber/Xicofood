package com.example.xicofood.ui

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.example.xicofood.databinding.ActivitySplashBinding
import com.example.xicofood.model.Usuario
import com.example.xicofood.ui.auth.LoginActivity
import com.example.xicofood.ui.cliente.ClienteMainActivity
import com.example.xicofood.ui.repartidor.RepartidorMainActivity
import com.example.xicofood.ui.vendedor.VendedorMainActivity
import com.example.xicofood.util.SessionManager

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)

        // Simular pequeño retardo de Splash (1.2 segundos) para verificar sesión
        Handler(Looper.getMainLooper()).postDelayed({
            verificarSesionYRedirigir()
        }, 1200)
    }

    private fun verificarSesionYRedirigir() {
        if (sessionManager.isLoggedIn()) {
            val intent = when (sessionManager.getUserRole()) {
                Usuario.ROL_CLIENTE -> Intent(this, ClienteMainActivity::class.java)
                Usuario.ROL_VENDEDOR -> Intent(this, VendedorMainActivity::class.java)
                Usuario.ROL_REPARTIDOR -> Intent(this, RepartidorMainActivity::class.java)
                else -> Intent(this, LoginActivity::class.java)
            }
            startActivity(intent)
        } else {
            startActivity(Intent(this, LoginActivity::class.java))
        }
        finish()
    }
}
