package com.example.xicofood.ui.common

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import com.example.xicofood.databinding.FragmentPerfilBinding
import com.example.xicofood.db.XicoFudDbHelper
import com.example.xicofood.model.Usuario
import com.example.xicofood.ui.auth.LoginActivity
import com.example.xicofood.ui.vendedor.RegistrarNegocioActivity
import com.example.xicofood.util.CarritoManager
import com.example.xicofood.util.SessionManager

class PerfilFragment : Fragment() {

    private var _binding: FragmentPerfilBinding? = null
    private val binding get() = _binding!!
    private lateinit var sessionManager: SessionManager
    private lateinit var dbHelper: XicoFudDbHelper
    private var usuarioActual: Usuario? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPerfilBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val context = requireContext()
        sessionManager = SessionManager(context)
        dbHelper = XicoFudDbHelper(context)

        cargarDatosUsuario()
        setupListeners()
    }

    private fun cargarDatosUsuario() {
        val userId = sessionManager.getUserId()
        usuarioActual = dbHelper.obtenerUsuarioPorId(userId)

        val u = usuarioActual
        if (u != null) {
            binding.tvNombreHeader.text = u.nombre
            binding.tvRolBadge.text = "ROL: ${u.rol}"

            binding.etNombre.setText(u.nombre)
            binding.etTelefono.setText(u.telefono)
            binding.etDireccion.setText(u.direccion)
            binding.etPassword.hint = "Nueva contraseña (opcional)"
            binding.btnGestionarNegocio.visibility = if (u.rol == Usuario.ROL_VENDEDOR) View.VISIBLE else View.GONE

            if (u.rol == Usuario.ROL_VENDEDOR) {
                cargarDatosVendedor(u.id)
            } else {
                binding.cardNegocioVendedor.visibility = View.GONE
            }
        }
    }

    private fun cargarDatosVendedor(vendedorId: Long) {
        val rest = dbHelper.obtenerRestaurantePorVendedor(vendedorId)
        if (rest != null) {
            binding.cardNegocioVendedor.visibility = View.VISIBLE
            binding.tvNombreNegocio.text = rest.nombre
            binding.tvCategoriaNegocio.text = "Categoría: ${rest.categoria}"
            binding.tvDireccionNegocio.text = "📍 ${if (rest.direccion.isNotEmpty()) rest.direccion else "Sin dirección registrada"}"

            if (rest.verificado) {
                binding.tvVerificadoBadge.visibility = View.VISIBLE
                binding.tvVerificadoBadge.text = "✔ Negocio Verificado"
            } else {
                binding.tvVerificadoBadge.visibility = View.GONE
            }
        } else {
            binding.cardNegocioVendedor.visibility = View.GONE
        }
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null && ::dbHelper.isInitialized && usuarioActual?.rol == Usuario.ROL_VENDEDOR) {
            cargarDatosVendedor(sessionManager.getUserId())
        }
    }

    private fun setupListeners() {
        binding.btnGestionarNegocio.setOnClickListener {
            val negocios = dbHelper.obtenerRestaurantesDelVendedor(sessionManager.getUserId())
            val opciones = negocios.map { it.nombre } + "Registrar otro negocio"
            AlertDialog.Builder(requireContext()).setTitle("Mis negocios").setItems(opciones.toTypedArray()) { _, index ->
                val intent = Intent(requireContext(), RegistrarNegocioActivity::class.java)
                negocios.getOrNull(index)?.let { intent.putExtra("negocio", it.id) }
                startActivity(intent)
            }.show()
        }
        // Guardar Cambios CRUD
        binding.btnGuardarCambios.setOnClickListener {
            val u = usuarioActual ?: return@setOnClickListener
            val nombre = binding.etNombre.text.toString().trim()
            val telefono = binding.etTelefono.text.toString().trim()
            val direccion = binding.etDireccion.text.toString().trim()
            val password = binding.etPassword.text.toString()

            if (nombre.isEmpty() || telefono.isEmpty() || direccion.isEmpty()) {
                Toast.makeText(requireContext(), "Por favor completa todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val usuarioActualizado = u.copy(
                nombre = nombre,
                telefono = telefono,
                direccion = direccion,
                password = password.ifEmpty { u.password }
            )

            val exito = dbHelper.actualizarUsuario(usuarioActualizado)
            if (exito) {
                binding.etPassword.text?.clear()
                usuarioActual = usuarioActualizado
                sessionManager.saveUserSession(u.id, u.rol, nombre, u.correo)
                binding.tvNombreHeader.text = nombre
                Toast.makeText(requireContext(), "¡Perfil actualizado con éxito!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(requireContext(), "Error al actualizar perfil", Toast.LENGTH_SHORT).show()
            }
        }

        // Modo Oscuro
        binding.switchModoOscuro.isChecked = (AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_YES)
        binding.switchModoOscuro.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            }
        }

        val preferencias = requireContext().getSharedPreferences("perfil_xico", 0)
        val clave = "notificaciones_${sessionManager.getUserId()}"
        binding.switchNotificaciones.isChecked = preferencias.getBoolean(clave, true)
        binding.switchNotificaciones.setOnCheckedChangeListener { _, isChecked ->
            preferencias.edit().putBoolean(clave, isChecked).apply()
        }

        // Cerrar Sesión
        binding.btnLogout.setOnClickListener {
            sessionManager.clearSession()
            CarritoManager.limpiarCarrito()
            val intent = Intent(requireActivity(), LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            requireActivity().finish()
        }

        // Eliminar Cuenta
        binding.btnEliminarCuenta.setOnClickListener {
            mostrarDialogEliminarCuenta()
        }
    }

    private fun mostrarDialogEliminarCuenta() {
        val u = usuarioActual ?: return
        AlertDialog.Builder(requireContext())
            .setTitle("⚠️ Eliminar Cuenta")
            .setMessage("¿Estás seguro de que deseas eliminar tu cuenta permanentemente (${u.correo})? Se retirarán tus negocios y se cancelarán tus pedidos abiertos. Los pedidos concluidos permanecen en el historial.")
            .setPositiveButton("Eliminar") { _, _ ->
                val exito = dbHelper.eliminarUsuario(u.id)
                if (exito) {
                    sessionManager.clearSession()
                    CarritoManager.limpiarCarrito()
                    Toast.makeText(requireContext(), "Tu cuenta ha sido eliminada", Toast.LENGTH_LONG).show()

                    val intent = Intent(requireActivity(), LoginActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    requireActivity().finish()
                } else {
                    Toast.makeText(requireContext(), "Error al eliminar la cuenta", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
