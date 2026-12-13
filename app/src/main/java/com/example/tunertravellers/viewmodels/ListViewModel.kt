package com.example.tunertravellers.viewmodels

import androidx.lifecycle.ViewModel
import com.example.tunertravellers.recycler.Coche
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ListViewModel : ViewModel() {

    private val coches = mutableListOf(
        Coche(1, "Nissan Skyline GT-R R34", "280 CV | Nissan | 1999 | Deportivo de carreras.", fav = true),
        Coche(2, "Toyota Supra MK4", "280 CV | Toyota | 1993 | Deportivo de alto rendimiento.", fav = true),
        Coche(3, "Mazda RX-7 FD3S", "255 CV | Mazda | 1992 | Deportivo rotativo, ideal para drift.", fav = true),
        Coche(4, "Nissan Silvia S15", "250 CV | Nissan | 1999 | Especialista en drift."),
        Coche(5, "Mitsubishi Lancer Evolution VI", "280 CV | Mitsubishi | 1999 | Coche de rally y competición."),
        Coche(6, "Subaru Impreza WRX STI 22B", "280 CV | Subaru | 1998 | Leyenda de los rallies."),
        Coche(7, "Honda NSX", "280 CV | Honda | 1990 | Deportivo japonés de circuito."),
        Coche(8, "Toyota Chaser JZX100", "280 CV | Toyota | 1996 | Clásico japonés de drift."),
        Coche(9, "Toyota Celica GT-Four VeilSide", "242 CV | Toyota | 1994 | Deportivo japonés con kit VeilSide, estilo tuning y carreras.", fav = true)
    )

    // Estado del filtro y de la ordenación (null = sin ordenar)
    private var textoBusqueda = ""
    private var ordenAscendente: Boolean? = null

    // 1. Inicializa siempre con un valor por defecto
    private val _filteredCoches = MutableStateFlow<List<Coche>>(coches.toList())

    // 2. Variable pública StateFlow --> inmutable (solo lectura)
    val filteredCoches: StateFlow<List<Coche>> = _filteredCoches.asStateFlow()

    // Pestaña visible dentro del TabFragment (0 = lista, 1 = favoritos).
    // El MainActivity la usa para mostrar el botón flotante solo en la lista.
    private val _pestanaActual = MutableStateFlow(0)
    val pestanaActual: StateFlow<Int> = _pestanaActual.asStateFlow()

    fun filteredCoches(searchText: String)
    {
        textoBusqueda = searchText
        actualizarLista()
    }

    // Cada click cambia entre ascendente y descendente
    fun ordenarCoches()
    {
        ordenAscendente = ordenAscendente != true
        actualizarLista()
    }

    fun cambiarFav(id: Int)
    {
        val posicion = coches.indexOfFirst { it.id == id }
        if (posicion != -1)
        {
            coches[posicion] = coches[posicion].copy(fav = !coches[posicion].fav)
            actualizarLista()
        }
    }

    fun setPestanaActual(pestana: Int)
    {
        _pestanaActual.value = pestana
    }

    private fun actualizarLista()
    {
        val filtrados =
            if (textoBusqueda.isBlank())
                coches.toList()
            else
                coches.filter { it.nombre.contains(textoBusqueda, ignoreCase = true) }

        _filteredCoches.value = when (ordenAscendente)
        {
            true -> filtrados.sortedBy { it.nombre.lowercase() }
            false -> filtrados.sortedByDescending { it.nombre.lowercase() }
            null -> filtrados
        }
    }
}
