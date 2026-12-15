package com.example.xicofood.ui.repartidor

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.xicofood.R
import com.example.xicofood.databinding.ActivityRepartidorMainBinding
import com.example.xicofood.ui.common.PerfilFragment

class RepartidorMainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRepartidorMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRepartidorMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            replaceFragment(EntregasDisponiblesFragment())
        }

        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_entregas_disponibles -> replaceFragment(EntregasDisponiblesFragment())
                R.id.nav_entrega_activa -> replaceFragment(EntregaActivaFragment())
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
