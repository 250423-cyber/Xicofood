package com.example.xicofood.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.xicofood.databinding.ActivityRegisterBinding
import com.example.xicofood.db.XicoFudDbHelper
import com.example.xicofood.model.Usuario
import com.example.xicofood.ui.cliente.ClienteMainActivity
import com.example.xicofood.ui.repartidor.RepartidorMainActivity
import com.example.xicofood.ui.vendedor.RegistrarNegocioActivity
import com.example.xicofood.util.SessionManager

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var dbHelper: XicoFudDbHelper
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = XicoFudDbHelper(this)
        sessionManager = SessionManager(this)

        binding.btnRegister.setOnClickListener {
            registrarUsuario()
        }

        binding.tvGoToLogin.setOnClickListener {
            finish()
        }
    }

    private fun registrarUsuario() {
        val nombre = binding.etNombre.text.toString().trim()
        val correo = binding.etCorreo.text.toString().trim()
        val password = binding.etPassword.text.toString()
        val telefono = binding.etTelefono.text.toString().trim()
        val direccion = binding.etDireccion.text.toString().trim()

        val rol = when {
            binding.rbVendedor.isChecked -> Usuario.ROL_VENDEDOR
            binding.rbRepartidor.isChecked -> Usuario.ROL_REPARTIDOR
            else -> Usuario.ROL_CLIENTE
        }

        if (nombre.isEmpty() || correo.isEmpty() || password.isEmpty() || telefono.isEmpty() || direccion.isEmpty()) {
            Toast.makeText(this, "Por favor completa todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        if (dbHelper.existeCorreo(correo)) {
            Toast.makeText(this, "Este correo ya está registrado", Toast.LENGTH_SHORT).show()
            return
        }

        val nuevoUsuario = Usuario(
            nombre = nombre,
            correo = correo,
            password = password,
            telefono = telefono,
            direccion = direccion,
            rol = rol
        )

        val idGenerado = dbHelper.insertarUsuario(nuevoUsuario)

        if (idGenerado > 0) {
            sessionManager.saveUserSession(
                userId = idGenerado,
                role = rol,
                name = nombre,
                email = correo
            )

            Toast.makeText(this, "¡Cuenta creada exitosamente!", Toast.LENGTH_SHORT).show()

            val intent = when (rol) {
                Usuario.ROL_CLIENTE -> Intent(this, ClienteMainActivity::class.java)
                Usuario.ROL_VENDEDOR -> Intent(this, RegistrarNegocioActivity::class.java)
                Usuario.ROL_REPARTIDOR -> Intent(this, RepartidorMainActivity::class.java)
                else -> Intent(this, ClienteMainActivity::class.java)
            }
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        } else {
            Toast.makeText(this, "Error al registrar el usuario", Toast.LENGTH_SHORT).show()
        }
    }
}
