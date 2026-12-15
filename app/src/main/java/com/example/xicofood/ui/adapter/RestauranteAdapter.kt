package com.example.xicofood.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.xicofood.databinding.ItemRestauranteBinding
import com.example.xicofood.model.Restaurante
import java.util.Locale

class RestauranteAdapter(
    private var lista: List<Restaurante>,
    private val onClick: (Restaurante) -> Unit
) : RecyclerView.Adapter<RestauranteAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemRestauranteBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemRestauranteBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = lista[position]
        with(holder.binding) {
            ivFotoRestaurante.mostrarFoto(fotoRestaurante(item.categoria))
            tvNombreRestaurante.text = item.nombre
            tvCategoria.text = item.categoria
            tvDescripcion.text = item.descripcion
            tvTiempo.text = "⏱ ${item.tiempoEntrega}"
            tvCostoEnvio.text = "🛵 Envío: $${String.format(Locale.getDefault(), "%.2f", item.costoEnvio)}"

            if (item.verificado) {
                tvVerificado.visibility = android.view.View.VISIBLE
            } else {
                tvVerificado.visibility = android.view.View.GONE
            }

            root.setOnClickListener { onClick(item) }
        }
    }

    override fun getItemCount(): Int = lista.size

    fun actualizarLista(nuevaLista: List<Restaurante>) {
        lista = nuevaLista
        notifyDataSetChanged()
    }
}
