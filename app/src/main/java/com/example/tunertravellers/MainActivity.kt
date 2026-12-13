package com.example.tunertravellers

import android.os.Bundle
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.core.view.MenuProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.drawerlayout.widget.DrawerLayout
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavOptions
import androidx.navigation.fragment.NavHostFragment
import com.example.tunertravellers.databinding.ActivityMainBinding
import com.example.tunertravellers.viewmodels.ListViewModel
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController

    // Mismo ViewModel que usan ListFragment y FavFragment
    private val viewModel: ListViewModel by viewModels()

    private var toolbarMenu: Menu? = null
    private var destinoActual = 0
    private var pestanaActual = 0

    // Pantallas que muestran la estructura Scaffold (el resto: portada, login, registro...)
    private val destinosScaffold = setOf(R.id.tabFragment, R.id.contactFragment, R.id.preferencesFragment)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        configurarInsets()

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController

        configurarDrawer()
        configurarMenuInferior()
        configurarMenuSuperior()
        configurarBotonAtras()

        // Cada vez que cambia el fragment mostrado, ajustamos los menús
        navController.addOnDestinationChangedListener { _, destination, _ ->
            destinoActual = destination.id
            binding.bottomNavigation.menu.findItem(destination.id)?.isChecked = true
            binding.navigationView.setCheckedItem(destination.id)
            actualizarScaffold()
        }

        // El botón flotante solo se ve en la pestaña de la lista
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.pestanaActual.collect { pestana ->
                    pestanaActual = pestana
                    actualizarScaffold()
                }
            }
        }
    }

    /* La barra de estado y la de navegación no se mezclan con el Scaffold */
    private fun configurarInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.drawerLayout) { _, insets ->
            val barras = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            val conTeclado = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
                        or WindowInsetsCompat.Type.ime()
            )

            // Contenido: debajo de la barra de estado y encima de la barra del sistema
            binding.contenido.setPadding(barras.left, barras.top, barras.right, conTeclado.bottom)

            // Menú lateral: al abrirse no tapa la barra de estado
            val params = binding.navigationView.layoutParams as ViewGroup.MarginLayoutParams
            params.topMargin = barras.top
            params.bottomMargin = barras.bottom
            binding.navigationView.layoutParams = params

            WindowInsetsCompat.CONSUMED
        }
    }

    /* DRAWER MENU */
    private fun configurarDrawer() {
        /* Establece la MaterialToolbar como nueva ActionBar */
        setSupportActionBar(binding.toolbar)

        /* Manejo del botón hamburguesa de la barra superior */
        val toggle = ActionBarDrawerToggle(
            this, binding.drawerLayout, binding.toolbar,
            R.string.navigation_drawer_open,
            R.string.navigation_drawer_close
        )

        binding.drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        binding.navigationView.setNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.tabFragment, R.id.contactFragment, R.id.preferencesFragment -> {
                    navegarA(item.itemId)
                }

                R.id.menu_logout -> {
                    // Cerrar sesión: vuelve al login y vacía la pila de pantallas
                    navController.navigate(R.id.action_global_to_inicioSesion)
                }
            }
            binding.drawerLayout.closeDrawers()
            true
        }
    }

    /* BOTTOM NAVIGATION MENU */
    private fun configurarMenuInferior() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.tabFragment, R.id.contactFragment, R.id.preferencesFragment -> {
                    navegarA(item.itemId)
                    true
                }

                else -> false
            }
        }
    }

    /* TOOLBAR */
    private fun configurarMenuSuperior() {
        addMenuProvider(object : MenuProvider {

            /* Infla la vista del menú */
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.toolbar, menu)
                toolbarMenu = menu
                actualizarScaffold()

                val searchView = menu.findItem(R.id.action_search).actionView as SearchView
                searchView.queryHint = getString(R.string.buscar_hint)

                // Escucha cambios en el texto
                searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
                    override fun onQueryTextSubmit(query: String?): Boolean {
                        return false
                    }

                    override fun onQueryTextChange(newText: String?): Boolean {
                        if (newText != null)
                            viewModel.filteredCoches(newText)

                        return true
                    }
                })
            }

            /* Gestiona evento onClick */
            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return when (menuItem.itemId) {
                    R.id.action_sort -> {
                        viewModel.ordenarCoches()
                        true
                    }

                    else -> false
                }
            }
        })
    }

    /* Si el menú lateral está abierto, el botón atrás lo cierra */
    private fun configurarBotonAtras() {
        val cerrarDrawer = object : OnBackPressedCallback(false) {
            override fun handleOnBackPressed() {
                binding.drawerLayout.closeDrawers()
            }
        }
        onBackPressedDispatcher.addCallback(this, cerrarDrawer)

        binding.drawerLayout.addDrawerListener(object : DrawerLayout.SimpleDrawerListener() {
            override fun onDrawerOpened(drawerView: android.view.View) {
                cerrarDrawer.isEnabled = true
            }

            override fun onDrawerClosed(drawerView: android.view.View) {
                cerrarDrawer.isEnabled = false
            }
        })
    }

    /* Carga en el FragmentContainerView el fragment del menú pulsado */
    private fun navegarA(destino: Int) {
        if (navController.currentDestination?.id == destino) return

        val opciones = NavOptions.Builder()
            .setLaunchSingleTop(true)
            .setPopUpTo(R.id.tabFragment, false)
            .build()

        navController.navigate(destino, null, opciones)
    }

    /* Decide qué partes del Scaffold se ven en cada pantalla */
    private fun actualizarScaffold() {
        val enScaffold = destinoActual in destinosScaffold
        val enTabs = destinoActual == R.id.tabFragment

        // Menús ocultos en portada, login, registro y recuperación de contraseña
        binding.appBarLayout.isVisible = enScaffold
        binding.bottomNavigation.isVisible = enScaffold
        binding.drawerLayout.setDrawerLockMode(
            if (enScaffold) DrawerLayout.LOCK_MODE_UNLOCKED else DrawerLayout.LOCK_MODE_LOCKED_CLOSED
        )

        // Lupa y ordenación: solo en el TabFragment (lista y favoritos)
        toolbarMenu?.findItem(R.id.action_search)?.isVisible = enTabs
        toolbarMenu?.findItem(R.id.action_sort)?.isVisible = enTabs

        // Botón flotante: solo en la lista
        binding.floatingActionButton.isVisible = enTabs && pestanaActual == 0
    }
}
