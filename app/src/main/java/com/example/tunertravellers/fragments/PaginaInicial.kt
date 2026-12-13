package com.example.tunertravellers.fragments

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.NavHostFragment
import com.example.tunertravellers.R
import com.example.tunertravellers.databinding.FragmentPaginaInicialBinding

class PaginaInicial : Fragment() {

    private var _binding: FragmentPaginaInicialBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPaginaInicialBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Botón 1: Iniciar Sesión
        binding.boton1.setOnClickListener {
            val navHostFragment = requireActivity().supportFragmentManager
                .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
            val navController = navHostFragment.navController

            // ID de acción del nav_graph.xml
            navController.navigate(R.id.action_paginaInicio_to_pantallaInicioSesion)
        }

        // Botón 2: Registrarse
        binding.boton2.setOnClickListener {
            val navHostFragment = requireActivity().supportFragmentManager
                .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
            val navController = navHostFragment.navController

            // Usamos ID de acción del nav_graph.xml
            navController.navigate(R.id.action_paginaInicio_to_pantallaRegistro)
        }

        // Acceder como invitado: directamente a la pantalla con menús
        binding.btnGuest.setOnClickListener {
            val navHostFragment = requireActivity().supportFragmentManager
                .findFragmentById(R.id.nav_host_fragment) as NavHostFragment

            navHostFragment.navController.navigate(R.id.action_paginaInicio_to_tab)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
