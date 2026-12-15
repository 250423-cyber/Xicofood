package com.example.xicofood.ui.cliente

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.appcompat.app.AlertDialog
import android.widget.EditText
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.xicofood.R
import com.example.xicofood.databinding.FragmentPedidosClienteBinding
import com.example.xicofood.db.XicoFudDbHelper
import com.example.xicofood.model.DetallePedido
import com.example.xicofood.model.Pedido
import com.example.xicofood.ui.adapter.CartItemAdapter
import com.example.xicofood.util.CarritoManager
import com.example.xicofood.util.SessionManager
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PedidosClienteFragment : Fragment() {

    private var _binding: FragmentPedidosClienteBinding? = null
    private val binding get() = _binding!!
    private lateinit var dbHelper: XicoFudDbHelper
    private lateinit var sessionManager: SessionManager
    private lateinit var cartAdapter: CartItemAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPedidosClienteBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val context = requireContext()
        dbHelper = XicoFudDbHelper(context)
        sessionManager = SessionManager(context)

        val user = dbHelper.obtenerUsuarioPorId(sessionManager.getUserId())
        if (user != null && binding.etDireccionEntrega.text.isNullOrEmpty()) {
            binding.etDireccionEntrega.setText(user.direccion)
        }

        binding.btnHistorial.setOnClickListener { mostrarHistorial() }
        setupCartRecyclerView()
        setupMetodoPagoListeners()

        binding.btnConfirmarPedido.setOnClickListener {
            confirmarPedido()
        }

        actualizarUI()
    }

    override fun onResume() {
        super.onResume()
        actualizarUI()
    }

    private fun setupCartRecyclerView() {
        cartAdapter = CartItemAdapter(
            lista = CarritoManager.obtenerItems(),
            onPlusClick = { item ->
                CarritoManager.agregarPlatillo(item.platillo)
                actualizarUI()
            },
            onMinusClick = { item ->
                CarritoManager.decrementarPlatillo(item.platillo.id)
                actualizarUI()
            }
        )
        binding.rvCartItems.layoutManager = LinearLayoutManager(requireContext())
        binding.rvCartItems.adapter = cartAdapter
    }

    private fun setupMetodoPagoListeners() {
        binding.rgMetodoPago.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId == R.id.rbEfectivo) {
                binding.layoutPagoEfectivo.visibility = View.VISIBLE
                binding.layoutPagoTarjeta.visibility = View.GONE
            } else {
                binding.layoutPagoEfectivo.visibility = View.GONE
                binding.layoutPagoTarjeta.visibility = View.VISIBLE
            }
        }

        binding.etPagoCon.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                calcularCambioEfectivo()
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun calcularCambioEfectivo() {
        val pagoStr = binding.etPagoCon.text.toString().trim()
        val restId = CarritoManager.obtenerRestauranteId()
        val rest = if (restId != null) dbHelper.obtenerRestaurantePorId(restId) else null
        val total = CarritoManager.obtenerSubtotal() + (rest?.costoEnvio ?: 0.0)

        val pagoCon = pagoStr.toDoubleOrNull()
        if (pagoCon != null && pagoCon >= total && total > 0) {
            val cambio = pagoCon - total
            binding.tvCambioCalculado.visibility = View.VISIBLE
            binding.tvCambioCalculado.text = "Tu cambio estimado: $${String.format(Locale.getDefault(), "%.2f", cambio)}"
        } else {
            binding.tvCambioCalculado.visibility = View.GONE
        }
    }

    private fun actualizarUI() {
        // 1. Carrito
        val items = CarritoManager.obtenerItems()
        cartAdapter.actualizarLista(items)

        val restId = CarritoManager.obtenerRestauranteId()
        val rest = if (restId != null) dbHelper.obtenerRestaurantePorId(restId) else null
        val costoEnvio = rest?.costoEnvio ?: 0.0
        val subtotal = CarritoManager.obtenerSubtotal()
        val total = subtotal + (if (items.isNotEmpty()) costoEnvio else 0.0)

        if (items.isEmpty()) {
            binding.rvCartItems.visibility = View.GONE
            binding.tvEmptyCart.visibility = View.VISIBLE
            binding.tvTotalCalculado.text = "$0.00"
            binding.btnConfirmarPedido.isEnabled = false
        } else {
            binding.rvCartItems.visibility = View.VISIBLE
            binding.tvEmptyCart.visibility = View.GONE
            binding.tvTotalCalculado.text = "$${String.format(Locale.getDefault(), "%.2f", total)} (Envío: $${String.format(Locale.getDefault(), "%.2f", costoEnvio)})"
            binding.btnConfirmarPedido.isEnabled = true
        }

        calcularCambioEfectivo()

        // 2. Pedido Activo Ilustrado
        cargarPedidoActivo()
    }

    private fun confirmarPedido() {
        val items = CarritoManager.obtenerItems()
        if (items.isEmpty()) return

        val direccion = binding.etDireccionEntrega.text.toString().trim()
        if (direccion.isEmpty()) {
            Toast.makeText(requireContext(), "Por favor ingresa la dirección de entrega", Toast.LENGTH_SHORT).show()
            return
        }

        val restId = CarritoManager.obtenerRestauranteId() ?: return
        val rest = dbHelper.obtenerRestaurantePorId(restId) ?: return

        val subtotal = CarritoManager.obtenerSubtotal()
        val total = subtotal + rest.costoEnvio

        val esEfectivo = binding.rbEfectivo.isChecked
        val metodoPago = if (esEfectivo) Pedido.METODO_EFECTIVO else Pedido.METODO_TARJETA
        val pagoCon = if (esEfectivo) binding.etPagoCon.text.toString().trim().toDoubleOrNull() else null

        if (esEfectivo && pagoCon != null && pagoCon < total) {
            Toast.makeText(requireContext(), "El monto con el que pagas debe ser mayor o igual al total ($${String.format(Locale.getDefault(), "%.2f", total)})", Toast.LENGTH_SHORT).show()
            return
        }

        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        val fecha = sdf.format(Date())

        val pedido = Pedido(
            clienteId = sessionManager.getUserId(),
            restauranteId = restId,
            total = total,
            estado = Pedido.ESTADO_PENDIENTE,
            direccionEntrega = direccion,
            fecha = fecha,
            metodoPago = metodoPago,
            pagoCon = pagoCon
        )

        val detalles = items.map { cartItem ->
            DetallePedido(
                pedidoId = 0,
                platilloId = cartItem.platillo.id,
                cantidad = cartItem.cantidad,
                subtotal = cartItem.platillo.precio * cartItem.cantidad
            )
        }

        val pedidoId = dbHelper.insertarPedido(pedido, detalles)
        if (pedidoId > 0) {
            Toast.makeText(requireContext(), "¡Pedido #${pedidoId} confirmado exitosamente!", Toast.LENGTH_SHORT).show()
            CarritoManager.limpiarCarrito()
            actualizarUI()
        } else {
            Toast.makeText(requireContext(), "No se pudo registrar. Revisa si cambió el menú o el precio y vuelve a agregar los productos.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun mostrarHistorial() {
        val cliente = sessionManager.getUserId()
        val pedidos = dbHelper.pedidosDelCliente(cliente)
        if (pedidos.isEmpty()) {
            AlertDialog.Builder(requireContext()).setTitle("Mis pedidos").setMessage("Aún no tienes pedidos.")
                .setPositiveButton("Cerrar", null).show()
            return
        }
        val opciones = pedidos.map { "#${it.id} · ${it.estado} · ${it.fecha}" }
        AlertDialog.Builder(requireContext()).setTitle("Mis pedidos").setItems(opciones.toTypedArray()) { _, index ->
            mostrarPedido(pedidos[index], cliente)
        }.show()
    }

    private fun mostrarPedido(pedido: Pedido, cliente: Long) {
        val detalles = dbHelper.obtenerDetallesPorPedido(pedido.id).joinToString("\n") {
            "${it.cantidad} × ${it.nombrePlatillo.ifEmpty { "Platillo" }}"
        }
        val dialogo = AlertDialog.Builder(requireContext()).setTitle("Pedido #${pedido.id} · ${pedido.estado}")
            .setMessage("${pedido.direccionEntrega}\n\n$detalles\n\nTotal: $${"%.2f".format(pedido.total)}")
            .setNegativeButton("Cerrar", null)
        if (pedido.estado == Pedido.ESTADO_PENDIENTE) {
            dialogo.setNeutralButton("Editar dirección") { _, _ ->
                val input = EditText(requireContext()).apply { setText(pedido.direccionEntrega) }
                AlertDialog.Builder(requireContext()).setTitle("Dirección de entrega").setView(input)
                    .setNegativeButton("Volver", null).setPositiveButton("Guardar") { _, _ ->
                        resultadoCambio(dbHelper.editarDireccionPedido(pedido.id, cliente, input.text.toString().trim()))
                    }.show()
            }
            dialogo.setPositiveButton("Cancelar pedido") { _, _ ->
                confirmarCambio("¿Cancelar el pedido?") { dbHelper.cancelarPedido(pedido.id, cliente) }
            }
        }
        if (pedido.estado == Pedido.ESTADO_CANCELADO) {
            dialogo.setPositiveButton("Eliminar") { _, _ ->
                confirmarCambio("¿Eliminar el pedido cancelado?") { dbHelper.eliminarPedidoCancelado(pedido.id, cliente) }
            }
        }
        dialogo.show()
    }

    private fun confirmarCambio(titulo: String, cambiar: () -> Boolean) {
        AlertDialog.Builder(requireContext()).setTitle(titulo).setNegativeButton("Volver", null)
            .setPositiveButton("Confirmar") { _, _ -> resultadoCambio(cambiar()) }.show()
    }

    private fun resultadoCambio(exito: Boolean) {
        Toast.makeText(requireContext(), if (exito) "Pedido actualizado" else "Revisa los datos y el estado del pedido", Toast.LENGTH_SHORT).show()
        actualizarUI()
        mostrarHistorial()
    }

    private fun cargarPedidoActivo() {
        val clienteId = sessionManager.getUserId()
        val pedidoActivo = dbHelper.obtenerPedidoActivoCliente(clienteId)

        if (pedidoActivo != null) {
            binding.tvNoPedidoActivo.visibility = View.GONE
            binding.layoutPedidoActivoInfo.visibility = View.VISIBLE

            binding.tvEstadoActualHeader.text = "Estado del Pedido #${pedidoActivo.id}: ${pedidoActivo.estado}"

            when (pedidoActivo.estado) {
                Pedido.ESTADO_PENDIENTE -> {
                    binding.pbRastreo.progress = 25
                    binding.tvIconoRepartidor.text = "👨‍🍳"
                }
                Pedido.ESTADO_PREPARANDO -> {
                    binding.pbRastreo.progress = 50
                    binding.tvIconoRepartidor.text = "🍲"
                }
                Pedido.ESTADO_LISTO -> {
                    binding.pbRastreo.progress = 60
                    binding.tvIconoRepartidor.text = "🍽️"
                }
                Pedido.ESTADO_EN_CAMINO -> {
                    binding.pbRastreo.progress = 75
                    binding.tvIconoRepartidor.text = "🛵"
                }
                else -> {
                    binding.pbRastreo.progress = 100
                    binding.tvIconoRepartidor.text = "🏠"
                }
            }

            val rest = dbHelper.obtenerRestaurantePorId(pedidoActivo.restauranteId)
            val detalles = dbHelper.obtenerDetallesPorPedido(pedidoActivo.id)
            val platillosTexto = detalles.joinToString(", ") { det ->
                val p = dbHelper.obtenerPlatilloPorId(det.platilloId)
                "${det.cantidad}x ${det.nombrePlatillo.ifEmpty { p?.nombre ?: "Platillo" }}"
            }

            val infoPago = if (pedidoActivo.metodoPago == Pedido.METODO_EFECTIVO) {
                if (pedidoActivo.pagoCon != null) {
                    val cambio = pedidoActivo.pagoCon - pedidoActivo.total
                    "Efectivo (Paga con $${String.format(Locale.getDefault(), "%.2f", pedidoActivo.pagoCon)} - Cambio: $${String.format(Locale.getDefault(), "%.2f", cambio)})"
                } else {
                    "Efectivo"
                }
            } else {
                "Tarjeta (simulación)"
            }

            binding.tvDetallesPedidoActivo.text = "Restaurante: ${rest?.nombre ?: "XicoFud"}\nItems: $platillosTexto\nMétodo de Pago: $infoPago\nTotal: $${String.format(Locale.getDefault(), "%.2f", pedidoActivo.total)}\nFecha: ${pedidoActivo.fecha}"
        } else {
            binding.tvNoPedidoActivo.visibility = View.VISIBLE
            binding.layoutPedidoActivoInfo.visibility = View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
