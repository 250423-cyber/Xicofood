package com.example.xicofood.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.xicofood.databinding.ItemCartItemBinding
import com.example.xicofood.util.CartItem

class CartItemAdapter(
    private var lista: List<CartItem>,
    private val onPlusClick: (CartItem) -> Unit,
    private val onMinusClick: (CartItem) -> Unit
) : RecyclerView.Adapter<CartItemAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemCartItemBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCartItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = lista[position]
        with(holder.binding) {
            tvNombreItem.text = item.platillo.nombre
            tvCantidad.text = item.cantidad.toString()
            val subtotal = item.platillo.precio * item.cantidad
            tvSubtotal.text = "$${String.format("%.2f", subtotal)}"

            btnPlus.setOnClickListener { onPlusClick(item) }
            btnMinus.setOnClickListener { onMinusClick(item) }
        }
    }

    override fun getItemCount(): Int = lista.size

    fun actualizarLista(nuevaLista: List<CartItem>) {
        lista = nuevaLista
        notifyDataSetChanged()
    }
}
