package com.example.xicofood.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.xicofood.databinding.ItemPedidoRepartidorBinding
import com.example.xicofood.db.XicoFudDbHelper
import com.example.xicofood.model.Pedido

class PedidoRepartidorAdapter(
    private var lista: List<Pedido>,
    private val dbHelper: XicoFudDbHelper,
    private val onAceptarEntrega: (Pedido) -> Unit
) : RecyclerView.Adapter<PedidoRepartidorAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemPedidoRepartidorBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemPedidoRepartidorBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val pedido = lista[position]
        val rest = dbHelper.obtenerRestaurantePorId(pedido.restauranteId)

        with(holder.binding) {
            tvRestauranteOrigen.text = "Recoger en: ${rest?.nombre ?: "Restaurante"}"
            tvDireccionEntrega.text = "Entregar en: ${pedido.direccionEntrega}"
            tvTotalCobrar.text = "Total a Cobrar: $${String.format("%.2f", pedido.total)}"

            btnAceptarEntrega.setOnClickListener {
                onAceptarEntrega(pedido)
            }
        }
    }

    override fun getItemCount(): Int = lista.size

    fun actualizarLista(nuevaLista: List<Pedido>) {
        lista = nuevaLista
        notifyDataSetChanged()
    }
}
