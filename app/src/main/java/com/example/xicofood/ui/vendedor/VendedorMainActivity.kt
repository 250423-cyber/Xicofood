package com.example.xicofood.ui.vendedor

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.xicofood.R
import com.example.xicofood.databinding.ActivityVendedorMainBinding
import com.example.xicofood.ui.common.PerfilFragment

class VendedorMainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityVendedorMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVendedorMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            replaceFragment(PedidosVendedorFragment())
        }

        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_pedidos_entrantes -> replaceFragment(PedidosVendedorFragment())
                R.id.nav_mi_menu -> replaceFragment(MenuVendedorFragment())
                R.id.nav_perfil -> replaceFragment(PerfilFragment())
            }
            true
        }
    }

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }
}
