package com.example.xicofood.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.xicofood.databinding.ActivityLoginBinding
import com.example.xicofood.db.XicoFudDbHelper
import com.example.xicofood.model.Usuario
import com.example.xicofood.ui.cliente.ClienteMainActivity
import com.example.xicofood.ui.repartidor.RepartidorMainActivity
import com.example.xicofood.ui.vendedor.VendedorMainActivity
import com.example.xicofood.util.SessionManager

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var dbHelper: XicoFudDbHelper
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = XicoFudDbHelper(this)
        sessionManager = SessionManager(this)

        binding.btnLogin.setOnClickListener {
            realizarLogin()
        }

        binding.tvGoToRegister.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }
    }

    private fun realizarLogin() {
        val correo = binding.etCorreo.text.toString().trim()
        val password = binding.etPassword.text.toString()

        if (correo.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Por favor ingresa correo y contraseña", Toast.LENGTH_SHORT).show()
            return
        }

        val usuario = dbHelper.validarLogin(correo, password)
        if (usuario != null) {
            sessionManager.saveUserSession(
                userId = usuario.id,
                role = usuario.rol,
                name = usuario.nombre,
                email = usuario.correo
            )

            Toast.makeText(this, "¡Bienvenido, ${usuario.nombre}!", Toast.LENGTH_SHORT).show()

            val intent = when (usuario.rol) {
                Usuario.ROL_CLIENTE -> Intent(this, ClienteMainActivity::class.java)
                Usuario.ROL_VENDEDOR -> Intent(this, VendedorMainActivity::class.java)
                Usuario.ROL_REPARTIDOR -> Intent(this, RepartidorMainActivity::class.java)
                else -> Intent(this, ClienteMainActivity::class.java)
            }
            startActivity(intent)
            finish()
        } else {
            Toast.makeText(this, "Correo o contraseña incorrectos", Toast.LENGTH_SHORT).show()
        }
    }
}
