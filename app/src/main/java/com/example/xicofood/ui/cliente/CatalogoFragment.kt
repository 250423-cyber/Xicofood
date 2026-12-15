package com.example.xicofood.ui.cliente

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.xicofood.R
import com.example.xicofood.databinding.DialogMenuRestauranteBinding
import com.example.xicofood.databinding.FragmentCatalogoBinding
import com.example.xicofood.db.XicoFudDbHelper
import com.example.xicofood.model.Restaurante
import com.example.xicofood.ui.adapter.PlatilloAdapter
import com.example.xicofood.ui.adapter.RestauranteAdapter
import com.example.xicofood.util.CarritoManager
import com.google.android.material.bottomsheet.BottomSheetDialog

class CatalogoFragment : Fragment() {

    private var _binding: FragmentCatalogoBinding? = null
    private val binding get() = _binding!!
    private lateinit var dbHelper: XicoFudDbHelper
    private lateinit var adapter: RestauranteAdapter
    private var listaOriginal: List<Restaurante> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCatalogoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dbHelper = XicoFudDbHelper(requireContext())

        adapter = RestauranteAdapter(emptyList()) { restaurante ->
            mostrarMenuRestaurante(restaurante)
        }

        binding.rvRestaurantes.layoutManager = LinearLayoutManager(requireContext())
        binding.rvRestaurantes.adapter = adapter

        setupSearchAndFilter()
        cargarRestaurantes()
    }

    private fun setupSearchAndFilter() {
        binding.etBuscar.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filtrarRestaurantes()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        binding.chipGroupCategorias.setOnCheckedChangeListener { _, _ ->
            filtrarRestaurantes()
        }
    }

    private fun cargarRestaurantes() {
        listaOriginal = dbHelper.obtenerRestaurantes()
        filtrarRestaurantes()
    }

    private fun filtrarRestaurantes() {
        val query = binding.etBuscar.text.toString().trim().lowercase()

        val categoriaFiltro = when (binding.chipGroupCategorias.checkedChipId) {
            R.id.chipTipica -> "Comida Típica"
            R.id.chipCafeteria -> "Cafetería"
            R.id.chipBurgers -> "Hamburguesas"
            else -> "Todos"
        }

        val listaFiltrada = listaOriginal.filter { rest ->
            val coincideTexto = query.isEmpty() ||
                    rest.nombre.lowercase().contains(query) ||
                    rest.categoria.lowercase().contains(query) ||
                    rest.descripcion.lowercase().contains(query) ||
                    dbHelper.obtenerPlatillosPorRestaurante(rest.id).any { it.nombre.contains(query, ignoreCase = true) }

            val coincideCategoria = if (categoriaFiltro == "Todos") {
                true
            } else {
                rest.categoria.lowercase().contains(categoriaFiltro.lowercase())
            }

            coincideTexto && coincideCategoria
        }

        if (listaFiltrada.isEmpty()) {
            binding.tvNoResultados.visibility = View.VISIBLE
            binding.rvRestaurantes.visibility = View.GONE
        } else {
            binding.tvNoResultados.visibility = View.GONE
            binding.rvRestaurantes.visibility = View.VISIBLE
            adapter.actualizarLista(listaFiltrada)
        }
    }

    private fun mostrarMenuRestaurante(restaurante: Restaurante) {
        val dialog = BottomSheetDialog(requireContext())
        val dialogBinding = DialogMenuRestauranteBinding.inflate(layoutInflater)
        dialog.setContentView(dialogBinding.root)

        dialogBinding.tvNombreRestauranteDialog.text = restaurante.nombre
        dialogBinding.tvDescripcionDialog.text = restaurante.descripcion

        val platillos = dbHelper.obtenerPlatillosPorRestaurante(restaurante.id)

        val platilloAdapter = PlatilloAdapter(platillos, onAgregarClick = { platillo ->
            val exito = CarritoManager.agregarPlatillo(platillo)
            if (exito) {
                Toast.makeText(requireContext(), "¡${platillo.nombre} agregado al carrito!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(requireContext(), "No puedes mezclar platillos de distintos restaurantes. Confirma o limpia tu carrito actual.", Toast.LENGTH_LONG).show()
            }
        })

        dialogBinding.rvPlatillosDialog.layoutManager = LinearLayoutManager(requireContext())
        dialogBinding.rvPlatillosDialog.adapter = platilloAdapter

        dialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}



