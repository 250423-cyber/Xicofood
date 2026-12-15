package com.example.xicofood.ui.repartidor

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.xicofood.databinding.FragmentEntregaActivaBinding
import com.example.xicofood.db.XicoFudDbHelper
import com.example.xicofood.model.Pedido
import com.example.xicofood.util.SessionManager
import java.util.Locale

class EntregaActivaFragment : Fragment() {

    private var _binding: FragmentEntregaActivaBinding? = null
    private val binding get() = _binding!!
    private lateinit var dbHelper: XicoFudDbHelper
    private lateinit var sessionManager: SessionManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEntregaActivaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val context = requireContext()
        dbHelper = XicoFudDbHelper(context)
        sessionManager = SessionManager(context)

        cargarEntregaActiva()
    }

    override fun onResume() {
        super.onResume()
        cargarEntregaActiva()
    }

    private fun cargarEntregaActiva() {
        val repartidorId = sessionManager.getUserId()

        val ganancias = dbHelper.obtenerGananciasRepartidor(repartidorId)
        binding.tvGananciasTotalActiva.text = "$${String.format(Locale.getDefault(), "%.2f", ganancias)}"

        val pedido = dbHelper.obtenerPedidoActivoRepartidor(repartidorId)

        if (pedido != null) {
            binding.tvNoEntregaActiva.visibility = View.GONE
            binding.cardEntregaActiva.visibility = View.VISIBLE

            binding.tvPedidoIdActivo.text = "Pedido #${pedido.id}"

            val rest = dbHelper.obtenerRestaurantePorId(pedido.restauranteId)
            val cliente = dbHelper.obtenerUsuarioPorId(pedido.clienteId)

            binding.tvRestauranteInfo.text = "${rest?.nombre ?: "Restaurante"} (${if (rest?.direccion.isNullOrEmpty()) rest?.descripcion ?: "" else rest?.direccion})"
            binding.tvClienteInfoActiva.text = "${cliente?.nombre ?: "Cliente"} — ${pedido.direccionEntrega} (Tel: ${cliente?.telefono ?: "N/A"})"
            binding.tvTotalCobrarActivo.text = "$${String.format(Locale.getDefault(), "%.2f", pedido.total)}"

            val origen = rest?.nombre ?: "Restaurante"
            binding.tvRutaSimulada.text = "📍 Recoger en: $origen ➔ 📍 Entregar en: ${pedido.direccionEntrega}"

            binding.btnAbrirGoogleMaps.setOnClickListener {
                abrirGoogleMaps(pedido.direccionEntrega)
            }

            binding.btnMarcarEntregado.setOnClickListener {
                val exito = dbHelper.actualizarEstadoPedido(pedido.id, Pedido.ESTADO_ENTREGADO, sessionManager.getUserId())
                if (exito) {
                    Toast.makeText(requireContext(), "¡Pedido #${pedido.id} entregado con éxito!", Toast.LENGTH_SHORT).show()
                    cargarEntregaActiva()
                } else {
                    Toast.makeText(requireContext(), "Error al actualizar estado", Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            binding.tvNoEntregaActiva.visibility = View.VISIBLE
            binding.cardEntregaActiva.visibility = View.GONE
        }
    }

    private fun abrirGoogleMaps(direccion: String) {
        val uriStr = "https://www.google.com/maps/search/?api=1&query=" + Uri.encode(direccion + ", Xico, Veracruz")
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uriStr))
        try {
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "No se pudo abrir la aplicación de mapas", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
