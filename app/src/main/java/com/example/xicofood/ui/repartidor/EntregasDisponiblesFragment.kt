package com.example.xicofood.ui.repartidor

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.xicofood.databinding.FragmentEntregasDisponiblesBinding
import com.example.xicofood.db.XicoFudDbHelper
import com.example.xicofood.ui.adapter.PedidoRepartidorAdapter
import com.example.xicofood.util.SessionManager
import java.util.Locale

class EntregasDisponiblesFragment : Fragment() {

    private var _binding: FragmentEntregasDisponiblesBinding? = null
    private val binding get() = _binding!!
    private lateinit var dbHelper: XicoFudDbHelper
    private lateinit var sessionManager: SessionManager
    private lateinit var adapter: PedidoRepartidorAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEntregasDisponiblesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val context = requireContext()
        dbHelper = XicoFudDbHelper(context)
        sessionManager = SessionManager(context)

        adapter = PedidoRepartidorAdapter(emptyList(), dbHelper) { pedido ->
            val repartidorId = sessionManager.getUserId()
            val exito = dbHelper.asignarRepartidorAPedido(pedido.id, repartidorId)
            if (exito) {
                Toast.makeText(requireContext(), "¡Entrega del Pedido #${pedido.id} aceptada!", Toast.LENGTH_SHORT).show()
                cargarEntregasDisponibles()
            } else {
                Toast.makeText(requireContext(), "Error al aceptar la entrega", Toast.LENGTH_SHORT).show()
            }
        }

        binding.rvEntregasDisponibles.layoutManager = LinearLayoutManager(requireContext())
        binding.rvEntregasDisponibles.adapter = adapter

        cargarEntregasDisponibles()
    }

    override fun onResume() {
        super.onResume()
        cargarEntregasDisponibles()
    }

    private fun cargarEntregasDisponibles() {
        val repartidorId = sessionManager.getUserId()
        val ganancias = dbHelper.obtenerGananciasRepartidor(repartidorId)
        binding.tvGananciasTotal.text = "$${String.format(Locale.getDefault(), "%.2f", ganancias)}"

        val lista = dbHelper.obtenerPedidosDisponiblesRepartidor()
        if (lista.isEmpty()) {
            binding.tvNoEntregas.visibility = View.VISIBLE
            binding.rvEntregasDisponibles.visibility = View.GONE
        } else {
            binding.tvNoEntregas.visibility = View.GONE
            binding.rvEntregasDisponibles.visibility = View.VISIBLE
            adapter.actualizarLista(lista)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
