package com.example.xicofood.ui.cliente

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.xicofood.R
import com.example.xicofood.databinding.ActivityClienteMainBinding
import com.example.xicofood.ui.common.PerfilFragment

class ClienteMainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityClienteMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityClienteMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            replaceFragment(CatalogoFragment())
        }

        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_catalogo -> replaceFragment(CatalogoFragment())
                R.id.nav_pedidos -> replaceFragment(PedidosClienteFragment())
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
