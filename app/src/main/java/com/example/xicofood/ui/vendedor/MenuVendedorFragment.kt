package com.example.xicofood.ui.vendedor

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import android.widget.ArrayAdapter
import android.widget.AdapterView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.xicofood.databinding.DialogEditarPlatilloBinding
import com.example.xicofood.databinding.DialogNuevoPlatilloBinding
import com.example.xicofood.databinding.FragmentMenuVendedorBinding
import com.example.xicofood.db.XicoFudDbHelper
import com.example.xicofood.model.Platillo
import com.example.xicofood.ui.adapter.PlatilloAdapter
import com.example.xicofood.util.SessionManager

class MenuVendedorFragment : Fragment() {

    private var _binding: FragmentMenuVendedorBinding? = null
    private val binding get() = _binding!!
    private lateinit var dbHelper: XicoFudDbHelper
    private lateinit var sessionManager: SessionManager
    private lateinit var adapter: PlatilloAdapter
    private var restauranteId: Long = -1

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMenuVendedorBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val context = requireContext()
        dbHelper = XicoFudDbHelper(context)
        sessionManager = SessionManager(context)

        val negocios = dbHelper.obtenerRestaurantesDelVendedor(sessionManager.getUserId())
        restauranteId = negocios.firstOrNull()?.id ?: -1L
        binding.spNegocio.adapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, negocios.map { it.nombre })
        binding.spNegocio.isEnabled = negocios.size > 1
        binding.spNegocio.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: AdapterView<*>) = Unit
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                restauranteId = negocios[position].id
                cargarPlatillos()
            }
        }

        adapter = PlatilloAdapter(
            lista = emptyList(),
            onItemClick = { platillo ->
                mostrarDialogEditarPlatillo(platillo)
            }
        )

        binding.rvMenuVendedor.layoutManager = LinearLayoutManager(requireContext())
        binding.rvMenuVendedor.adapter = adapter

        binding.fabAgregarPlatillo.setOnClickListener {
            mostrarDialogNuevoPlatillo()
        }

        cargarPlatillos()
    }

    override fun onResume() {
        super.onResume()
        cargarPlatillos()
    }

    private fun cargarPlatillos() {
        if (_binding == null || !::adapter.isInitialized) return
        val platillos = dbHelper.obtenerPlatillosPorRestaurante(restauranteId)
        adapter.actualizarLista(platillos)
        if (platillos.isEmpty()) {
            binding.tvNoPlatillos.visibility = View.VISIBLE
            binding.rvMenuVendedor.visibility = View.GONE
        } else {
            binding.tvNoPlatillos.visibility = View.GONE
            binding.rvMenuVendedor.visibility = View.VISIBLE
        }
    }

    private fun mostrarDialogNuevoPlatillo() {
        if (restauranteId <= 0) {
            Toast.makeText(requireContext(), "No se encontró restaurante asociado", Toast.LENGTH_SHORT).show()
            return
        }

        val dialogBinding = DialogNuevoPlatilloBinding.inflate(layoutInflater)
        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogBinding.root)
            .create()

        dialogBinding.btnGuardarPlatillo.setOnClickListener {
            val nombre = dialogBinding.etNombre.text.toString().trim()
            val descripcion = dialogBinding.etDescripcion.text.toString().trim()
            val precioStr = dialogBinding.etPrecio.text.toString().trim()

            if (nombre.isEmpty() || descripcion.isEmpty() || precioStr.isEmpty()) {
                Toast.makeText(requireContext(), "Completa todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val precio = precioStr.replace(',', '.').toDoubleOrNull()
            if (precio == null || !precio.isFinite() || precio <= 0) {
                Toast.makeText(requireContext(), "Precio inválido", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val nuevoPlatillo = Platillo(
                restauranteId = restauranteId,
                nombre = nombre,
                descripcion = descripcion,
                precio = precio,
                disponible = true
            )

            val idGenerado = dbHelper.insertarPlatillo(nuevoPlatillo)
            if (idGenerado > 0) {
                Toast.makeText(requireContext(), "¡Platillo registrado!", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
                cargarPlatillos()
            } else {
                Toast.makeText(requireContext(), "Error al registrar el platillo", Toast.LENGTH_SHORT).show()
            }
        }

        dialog.show()
    }

    private fun mostrarDialogEditarPlatillo(platillo: Platillo) {
        val dialogBinding = DialogEditarPlatilloBinding.inflate(layoutInflater)
        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogBinding.root)
            .create()

        dialogBinding.etNombre.setText(platillo.nombre)
        dialogBinding.etDescripcion.setText(platillo.descripcion)
        dialogBinding.etPrecio.setText(platillo.precio.toString())
        dialogBinding.switchDisponible.isChecked = platillo.disponible

        dialogBinding.btnGuardarPlatillo.setOnClickListener {
            val nombre = dialogBinding.etNombre.text.toString().trim()
            val descripcion = dialogBinding.etDescripcion.text.toString().trim()
            val precioStr = dialogBinding.etPrecio.text.toString().trim()
            val disponible = dialogBinding.switchDisponible.isChecked

            if (nombre.isEmpty() || descripcion.isEmpty() || precioStr.isEmpty()) {
                Toast.makeText(requireContext(), "Completa todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val precio = precioStr.replace(',', '.').toDoubleOrNull()
            if (precio == null || !precio.isFinite() || precio <= 0) {
                Toast.makeText(requireContext(), "Precio inválido", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val platilloActualizado = platillo.copy(
                nombre = nombre,
                descripcion = descripcion,
                precio = precio,
                disponible = disponible
            )

            val exito = dbHelper.actualizarPlatillo(platilloActualizado)
            if (exito) {
                Toast.makeText(requireContext(), "¡Platillo actualizado!", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
                cargarPlatillos()
            } else {
                Toast.makeText(requireContext(), "Error al actualizar platillo", Toast.LENGTH_SHORT).show()
            }
        }

        dialogBinding.btnEliminarPlatillo.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Eliminar Platillo")
                .setMessage("¿Deseas eliminar '${platillo.nombre}' del menú?")
                .setPositiveButton("Eliminar") { _, _ ->
                    val exito = dbHelper.eliminarPlatillo(platillo.id)
                    if (exito) {
                        Toast.makeText(requireContext(), "Platillo eliminado", Toast.LENGTH_SHORT).show()
                        dialog.dismiss()
                        cargarPlatillos()
                    } else {
                        Toast.makeText(requireContext(), "Error al eliminar platillo", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }

        dialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
