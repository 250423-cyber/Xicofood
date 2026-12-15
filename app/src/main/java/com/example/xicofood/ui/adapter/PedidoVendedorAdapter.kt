package com.example.xicofood.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.xicofood.databinding.ItemPedidoVendedorBinding
import com.example.xicofood.db.XicoFudDbHelper
import com.example.xicofood.model.Pedido

class PedidoVendedorAdapter(
    private var lista: List<Pedido>,
    private val dbHelper: XicoFudDbHelper,
    private val onCambiarEstado: (Pedido, String) -> Unit
) : RecyclerView.Adapter<PedidoVendedorAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemPedidoVendedorBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemPedidoVendedorBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val pedido = lista[position]
        val cliente = dbHelper.obtenerUsuarioPorId(pedido.clienteId)

        with(holder.binding) {
            tvPedidoId.text = "Pedido #${pedido.id}"
            tvEstadoBadge.text = pedido.estado
            tvClienteInfo.text = "Cliente: ${cliente?.nombre ?: "Anónimo"} (${pedido.direccionEntrega})"
            tvTotalPedido.text = "Total: $${String.format("%.2f", pedido.total)}"

            val detalles = dbHelper.obtenerDetallesPorPedido(pedido.id)
            val resumen = detalles.joinToString(", ") { det ->
                val platillo = dbHelper.obtenerPlatilloPorId(det.platilloId)
                "${det.cantidad}x ${det.nombrePlatillo.ifEmpty { platillo?.nombre ?: "Platillo" }}"
            }
            tvDetalleItems.text = if (resumen.isNotEmpty()) resumen else "Sin detalles"

            btnAccionEstado.isEnabled = true
            when (pedido.estado) {
                Pedido.ESTADO_PENDIENTE -> {
                    btnAccionEstado.text = "👨‍🍳 Aceptar y Preparar"
                    btnAccionEstado.setOnClickListener {
                        onCambiarEstado(pedido, Pedido.ESTADO_PREPARANDO)
                    }
                }
                Pedido.ESTADO_PREPARANDO -> {
                    btnAccionEstado.text = "🛵 Listo (Buscando Repartidor)"
                    btnAccionEstado.setOnClickListener {
                        onCambiarEstado(pedido, Pedido.ESTADO_LISTO)
                    }
                }
                else -> {
                    btnAccionEstado.text = "En Progreso (${pedido.estado})"
                    btnAccionEstado.isEnabled = false
                }
            }
        }
    }

    override fun getItemCount(): Int = lista.size

    fun actualizarLista(nuevaLista: List<Pedido>) {
        lista = nuevaLista
        notifyDataSetChanged()
    }
}
