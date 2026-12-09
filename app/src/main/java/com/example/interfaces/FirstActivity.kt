package com.example.interfaces

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.GravityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.navigation.NavigationView

class FirstActivity : AppCompatActivity() {

    private lateinit var drawer: DrawerLayout
    private lateinit var navView: NavigationView
    private lateinit var bottomNav: BottomNavigationView
    private lateinit var tvTitulo: TextView
    private lateinit var tvCuerpo: TextView
    private var correo = ""
    private var telefono = ""
    private var seleccion = R.id.nav_home

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        setContentView(R.layout.activity_first)

        // vistas
        drawer = findViewById(R.id.main)
        navView = findViewById(R.id.nav_view)
        bottomNav = findViewById(R.id.bottom_navigation)
        tvTitulo = findViewById(R.id.content_title)
        tvCuerpo = findViewById(R.id.content_body)

        // La barra superior e inferior pintan bajo los system bars
        val appbar = findViewById<android.view.View>(R.id.appbar)
        val body = findViewById<android.view.View>(R.id.body)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.content_root)) { _, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            appbar.setPadding(bars.left, bars.top, bars.right, 0)
            body.setPadding(bars.left + 24, 24, bars.right + 24, 24)
            bottomNav.setPadding(bars.left, 0, bars.right, bars.bottom)
            insets
        }

        //recuperar datos
        correo = intent.getStringExtra("clave") ?: ""
        telefono = intent.getStringExtra("telefono") ?: ""

        // header del menú con los datos del login
        val header = navView.getHeaderView(0)
        header.findViewById<TextView>(R.id.nav_email).text = correo
        header.findViewById<TextView>(R.id.nav_phone).text = telefono

        // toolbar + botón hamburguesa
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        val toggle = ActionBarDrawerToggle(
            this, drawer, toolbar, R.string.drawer_abrir, R.string.drawer_cerrar
        )
        toggle.drawerArrowDrawable.color = Color.WHITE
        drawer.addDrawerListener(toggle)
        toggle.syncState()

        // botón atrás cierra el menú si está abierto
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START)
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })

        navView.setNavigationItemSelectedListener { item ->
            drawer.closeDrawer(GravityCompat.START)
            when (item.itemId) {
                R.id.nav_home, R.id.nav_perfil, R.id.nav_acerca -> {
                    mostrar(item.itemId)
                    true
                }
                R.id.nav_tema -> {
                    cambiarTema()
                    false
                }
                R.id.nav_logout -> {
                    confirmarSalida()
                    false
                }
                else -> false
            }
        }

        bottomNav.setOnItemSelectedListener { item ->
            if (seleccion != item.itemId) {
                mostrar(item.itemId)
            }
            true
        }

        seleccion = savedInstanceState?.getInt("seleccion") ?: R.id.nav_home
        mostrar(seleccion)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("seleccion", seleccion)
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.options_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_search -> {
                Toast.makeText(this, "Buscar seleccionado", Toast.LENGTH_SHORT).show()
                true
            }
            R.id.action_share -> {
                val intentCompartir = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, "Usuario: $correo | Teléfono: $telefono")
                }
                startActivity(Intent.createChooser(intentCompartir, "Compartir información"))
                true
            }
            R.id.action_refresh -> {
                Toast.makeText(this, "Datos actualizados", Toast.LENGTH_SHORT).show()
                true
            }
            R.id.action_settings -> {
                Toast.makeText(this, "Configuración seleccionada", Toast.LENGTH_SHORT).show()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun mostrar(id: Int) {
        seleccion = id
        navView.setCheckedItem(id)
        if (bottomNav.selectedItemId != id) {
            bottomNav.selectedItemId = id
        }
        when (id) {
            R.id.nav_home -> {
                tvTitulo.text = "Inicio"
                tvCuerpo.text = "¡Bienvenido!\n$correo"
            }
            R.id.nav_perfil -> {
                tvTitulo.text = "Perfil"
                tvCuerpo.text = "Correo: $correo\nTeléfono: $telefono"
            }
            R.id.nav_acerca -> {
                tvTitulo.text = "Acerca de"
                tvCuerpo.text = "Tarea 05 · Menús"
            }
        }
        supportActionBar?.title = tvTitulo.text
    }

    private fun cambiarTema() {
        val esOscuro = (resources.configuration.uiMode and
                android.content.res.Configuration.UI_MODE_NIGHT_MASK) ==
                android.content.res.Configuration.UI_MODE_NIGHT_YES
        AppCompatDelegate.setDefaultNightMode(
            if (esOscuro) AppCompatDelegate.MODE_NIGHT_NO else AppCompatDelegate.MODE_NIGHT_YES
        )
    }

    private fun confirmarSalida() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Cerrar sesión")
            .setMessage("¿Seguro que quieres salir?")
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Salir") { _, _ -> finish() }
            .show()
    }
}
