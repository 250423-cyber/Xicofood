package com.example.xicofood.ui.vendedor

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.xicofood.databinding.FragmentPedidosVendedorBinding
import com.example.xicofood.db.XicoFudDbHelper
import com.example.xicofood.ui.adapter.PedidoVendedorAdapter
import com.example.xicofood.util.SessionManager

class PedidosVendedorFragment : Fragment() {

    private var _binding: FragmentPedidosVendedorBinding? = null
    private val binding get() = _binding!!
    private lateinit var dbHelper: XicoFudDbHelper
    private lateinit var sessionManager: SessionManager
    private lateinit var adapter: PedidoVendedorAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPedidosVendedorBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val context = requireContext()
        dbHelper = XicoFudDbHelper(context)
        sessionManager = SessionManager(context)

        adapter = PedidoVendedorAdapter(emptyList(), dbHelper) { pedido, nuevoEstado ->
            val exito = dbHelper.actualizarEstadoPedido(pedido.id, nuevoEstado, sessionManager.getUserId())
            if (exito) {
                Toast.makeText(requireContext(), "Estado del Pedido #${pedido.id} actualizado a $nuevoEstado", Toast.LENGTH_SHORT).show()
                cargarPedidos()
            } else {
                Toast.makeText(requireContext(), "Error al actualizar estado del pedido", Toast.LENGTH_SHORT).show()
            }
        }

        binding.rvPedidosVendedor.layoutManager = LinearLayoutManager(requireContext())
        binding.rvPedidosVendedor.adapter = adapter

        cargarPedidos()
    }

    override fun onResume() {
        super.onResume()
        cargarPedidos()
    }

    private fun cargarPedidos() {
        val vendedorId = sessionManager.getUserId()
        val listaPedidos = dbHelper.obtenerPedidosPorVendedor(vendedorId)

        if (listaPedidos.isEmpty()) {
            binding.tvNoPedidosVendedor.visibility = View.VISIBLE
            binding.rvPedidosVendedor.visibility = View.GONE
        } else {
            binding.tvNoPedidosVendedor.visibility = View.GONE
            binding.rvPedidosVendedor.visibility = View.VISIBLE
            adapter.actualizarLista(listaPedidos)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
