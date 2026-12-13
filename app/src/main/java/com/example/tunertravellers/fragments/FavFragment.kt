package com.example.tunertravellers.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.tunertravellers.databinding.FragmentFavBinding
import com.example.tunertravellers.recycler.CocheAdapter
import com.example.tunertravellers.viewmodels.ListViewModel
import kotlinx.coroutines.launch

class FavFragment : Fragment() {

    private var _binding: FragmentFavBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ListViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFavBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = CocheAdapter(emptyList()) { coche ->
            viewModel.cambiarFav(coche.id)
        }
        binding.rvCoches.adapter = adapter
        binding.rvCoches.layoutManager = LinearLayoutManager(requireContext())

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.filteredCoches.collect { coches ->
                    // Solo los coches marcados como favoritos
                    val favoritos = coches.filter { it.fav }
                    adapter.items = favoritos
                    adapter.notifyDataSetChanged()
                    binding.tvSinFavoritos.isVisible = favoritos.isEmpty()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
