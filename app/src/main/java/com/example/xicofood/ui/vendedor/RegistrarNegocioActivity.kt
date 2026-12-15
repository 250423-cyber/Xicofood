package com.example.xicofood.ui.vendedor

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.xicofood.databinding.ActivityRegistrarNegocioBinding
import com.example.xicofood.db.XicoFudDbHelper
import com.example.xicofood.model.Restaurante
import com.example.xicofood.model.Usuario
import androidx.appcompat.app.AlertDialog
import com.example.xicofood.util.SessionManager

class RegistrarNegocioActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegistrarNegocioBinding
    private lateinit var dbHelper: XicoFudDbHelper
    private lateinit var sessionManager: SessionManager

    private var negocio: Restaurante? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegistrarNegocioBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = XicoFudDbHelper(this)
        sessionManager = SessionManager(this)

        if (dbHelper.obtenerUsuarioPorId(sessionManager.getUserId())?.rol != Usuario.ROL_VENDEDOR) {
            finish()
            return
        }
        val id = intent.getLongExtra("negocio", 0L)
        if (id > 0) {
            negocio = dbHelper.obtenerRestaurantesDelVendedor(sessionManager.getUserId()).firstOrNull { it.id == id }
            if (negocio == null) { finish(); return }
        }
        setupSpinnerCategorias()
        negocio?.let {
            binding.etNombreNegocio.setText(it.nombre)
            binding.etDescripcion.setText(it.descripcion)
            binding.etDireccionLocal.setText(it.direccion)
            binding.etTiempoEntrega.setText(it.tiempoEntrega)
            binding.etCostoEnvio.setText(it.costoEnvio.toString())
        }
        binding.btnEliminarNegocio.visibility = if (negocio == null) android.view.View.GONE else android.view.View.VISIBLE
        binding.btnEliminarNegocio.setOnClickListener {
            val actual = negocio ?: return@setOnClickListener
            AlertDialog.Builder(this).setTitle("¿Retirar este negocio del catálogo?")
                .setMessage("Se conservará el historial. Primero deben concluir los pedidos en curso.")
                .setNegativeButton("Volver", null)
                .setPositiveButton("Retirar") { _, _ ->
                    if (dbHelper.eliminarRestaurante(actual.id, sessionManager.getUserId())) finish()
                    else Toast.makeText(this, "El negocio tiene pedidos en curso o ya fue retirado", Toast.LENGTH_SHORT).show()
                }.show()
        }

        binding.btnGuardarNegocio.setOnClickListener {
            guardarNegocio()
        }
    }

    private fun setupSpinnerCategorias() {
        val categorias = arrayOf(
            "Comida Típica / Antojitos",
            "Cafetería & Panadería",
            "Hamburguesas & Snacks",
            "Postres & Repostería",
            "Otro"
        )
        val opciones = (categorias.toList() + listOfNotNull(negocio?.categoria)).distinct()
        binding.spCategoria.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, opciones)
        negocio?.let { binding.spCategoria.setSelection(opciones.indexOf(it.categoria)) }
    }

    private fun guardarNegocio() {
        val nombre = binding.etNombreNegocio.text.toString().trim()
        val categoria = binding.spCategoria.selectedItem.toString()
        val descripcion = binding.etDescripcion.text.toString().trim()
        val direccion = binding.etDireccionLocal.text.toString().trim()
        val tiempo = binding.etTiempoEntrega.text.toString().trim()
        val costoStr = binding.etCostoEnvio.text.toString().trim()

        if (nombre.isEmpty() || descripcion.isEmpty() || direccion.isEmpty() || tiempo.isEmpty() || costoStr.isEmpty()) {
            Toast.makeText(this, "Por favor completa todos los datos del negocio", Toast.LENGTH_SHORT).show()
            return
        }

        val costoEnvio = costoStr.replace(',', '.').toDoubleOrNull()
        if (costoEnvio == null || !costoEnvio.isFinite() || costoEnvio < 0) {
            Toast.makeText(this, "Ingresa un costo de envío válido", Toast.LENGTH_SHORT).show()
            return
        }

        val vendedorId = sessionManager.getUserId()

        val restaurante = Restaurante(
            id = negocio?.id ?: 0L,
            vendedorId = vendedorId,
            nombre = nombre,
            categoria = categoria,
            descripcion = descripcion,
            tiempoEntrega = tiempo,
            costoEnvio = costoEnvio,
            verificado = negocio?.verificado ?: false,
            direccion = direccion
        )

        if (negocio != null) {
            if (dbHelper.actualizarRestaurante(restaurante)) finish()
            else Toast.makeText(this, "No se pudo actualizar el negocio", Toast.LENGTH_SHORT).show()
            return
        }
        val idRest = dbHelper.registrarRestaurante(restaurante)
        if (idRest > 0) {
            Toast.makeText(this, "¡Negocio registrado!", Toast.LENGTH_LONG).show()

            val intent = Intent(this, VendedorMainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        } else {
            Toast.makeText(this, "Error al registrar el negocio", Toast.LENGTH_SHORT).show()
        }
    }
}
