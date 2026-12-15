package com.example.xicofood.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.xicofood.databinding.ItemPlatilloBinding
import com.example.xicofood.model.Platillo
import java.util.Locale

class PlatilloAdapter(
    private var lista: List<Platillo>,
    private val onAgregarClick: ((Platillo) -> Unit)? = null,
    private val onItemClick: ((Platillo) -> Unit)? = null
) : RecyclerView.Adapter<PlatilloAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemPlatilloBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemPlatilloBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = lista[position]
        with(holder.binding) {
            ivFotoPlatillo.mostrarFoto(fotoPlatillo(item.nombre))
            tvNombrePlatillo.text = if (item.disponible) item.nombre else "${item.nombre} (Agotado)"
            tvDescripcionPlatillo.text = item.descripcion
            tvPrecio.text = "$${String.format(Locale.getDefault(), "%.2f", item.precio)}"

            if (onAgregarClick != null) {
                btnAgregar.visibility = android.view.View.VISIBLE
                btnAgregar.isEnabled = item.disponible
                btnAgregar.setOnClickListener { onAgregarClick.invoke(item) }
            } else {
                btnAgregar.visibility = android.view.View.GONE
            }

            root.setOnClickListener {
                onItemClick?.invoke(item)
            }
        }
    }

    override fun getItemCount(): Int = lista.size

    fun actualizarLista(nuevaLista: List<Platillo>) {
        lista = nuevaLista
        notifyDataSetChanged()
    }
}
