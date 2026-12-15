package com.example.xicofood

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.xicofood.db.XicoFudDbHelper
import com.example.xicofood.model.DetallePedido
import com.example.xicofood.model.Pedido
import com.example.xicofood.model.Platillo
import com.example.xicofood.model.Restaurante
import com.example.xicofood.model.Usuario
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FlujoCrudTest {
    @Test
    fun restaurantesPlatillosYEstadosRespetanElHistorial() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val sufijo = System.nanoTime()
        XicoFudDbHelper(context).use { db ->
            fun cuenta(rol: String): Long {
                val correo = "${rol.lowercase()}_$sufijo@example.test"
                val id = db.insertarUsuario(Usuario(nombre = rol, correo = correo, password = "test123",
                    telefono = "1234567890", direccion = "Dirección de prueba", rol = rol))
                assertTrue(id > 0)
                assertEquals(id, db.validarLogin(correo, "test123")?.id)
                return id
            }
            val vendedor = cuenta(Usuario.ROL_VENDEDOR)
            val cliente = cuenta(Usuario.ROL_CLIENTE)
            val repartidor = cuenta(Usuario.ROL_REPARTIDOR)
            val clienteActual = requireNotNull(db.obtenerUsuarioPorId(cliente))
            assertTrue(db.actualizarUsuario(clienteActual.copy(nombre = "Cliente editado")))
            assertEquals("Cliente editado", db.obtenerUsuarioPorId(cliente)?.nombre)

            val modelo = Restaurante(vendedorId = vendedor, nombre = "Restaurante de prueba",
                categoria = "Otro", descripcion = "Comida de prueba", tiempoEntrega = "20 min", costoEnvio = 15.0)
            val restaurante = db.registrarRestaurante(modelo)
            assertTrue(restaurante > 0)
            assertTrue(db.actualizarRestaurante(modelo.copy(id = restaurante, nombre = "Restaurante editado")))
            assertEquals("Restaurante editado", db.obtenerRestaurantePorId(restaurante)?.nombre)

            val original = Platillo(restauranteId = restaurante, nombre = "Platillo de prueba",
                descripcion = "Descripción", precio = 35.0)
            val platillo = db.insertarPlatillo(original)
            assertTrue(platillo > 0)
            assertTrue(db.actualizarPlatillo(original.copy(id = platillo, nombre = "Platillo editado", precio = 45.0)))
            assertEquals(45.0, db.obtenerPlatilloPorId(platillo)!!.precio, 0.001)

            val modeloPedido = Pedido(clienteId = cliente, restauranteId = restaurante, total = 60.0,
                estado = Pedido.ESTADO_PENDIENTE, direccionEntrega = "Dirección 1", fecha = "01/01/2026 12:00")
            val detalle = DetallePedido(pedidoId = 0, platilloId = platillo, cantidad = 1, subtotal = 45.0)
            assertEquals(-1L, db.insertarPedido(modeloPedido, listOf(detalle.copy(subtotal = 35.0))))
            val pedido = db.insertarPedido(modeloPedido, listOf(detalle))
            val porCancelar = db.insertarPedido(modeloPedido, listOf(detalle))
            assertTrue(pedido > 0 && porCancelar > pedido)
            assertTrue(db.editarDireccionPedido(pedido, cliente, "Dirección 2"))
            assertEquals("Dirección 2", db.pedidosDelCliente(cliente).first { it.id == pedido }.direccionEntrega)
            assertTrue(db.cancelarPedido(porCancelar, cliente))
            assertTrue(db.eliminarPedidoCancelado(porCancelar, cliente))
            assertTrue(db.obtenerDetallesPorPedido(porCancelar).isEmpty())
            assertFalse(db.asignarRepartidorAPedido(pedido, repartidor))
            assertFalse(db.eliminarRestaurante(restaurante, vendedor))
            assertTrue(db.actualizarEstadoPedido(pedido, Pedido.ESTADO_PREPARANDO, vendedor))
            assertTrue(db.actualizarEstadoPedido(pedido, Pedido.ESTADO_LISTO, vendedor))
            assertTrue(db.obtenerPedidosDisponiblesRepartidor().any { it.id == pedido })
            assertTrue(db.asignarRepartidorAPedido(pedido, repartidor))
            assertFalse(db.asignarRepartidorAPedido(pedido, repartidor))
            assertEquals(pedido, db.obtenerPedidoActivoRepartidor(repartidor)?.id)
            assertTrue(db.actualizarEstadoPedido(pedido, Pedido.ESTADO_ENTREGADO, repartidor))
            assertEquals(Pedido.ESTADO_ENTREGADO, db.pedidosDelCliente(cliente).single().estado)

            assertTrue(db.eliminarPlatillo(platillo))
            assertTrue(db.obtenerPlatillosPorRestaurante(restaurante).isEmpty())
            assertEquals("Platillo editado", db.obtenerDetallesPorPedido(pedido).single().nombrePlatillo)
            assertTrue(db.eliminarRestaurante(restaurante, vendedor))
            assertFalse(db.obtenerRestaurantes().any { it.id == restaurante })
            assertTrue(db.eliminarUsuario(cliente))
            assertNull(db.obtenerUsuarioPorId(cliente))
            assertTrue(db.eliminarUsuario(repartidor))
            assertTrue(db.eliminarUsuario(vendedor))
        }
    }
}
