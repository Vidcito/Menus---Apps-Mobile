package com.example.interfaces

import android.graphics.Color
import android.os.Bundle
import android.widget.TextView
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
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.navigation.NavigationView

class FirstActivity : AppCompatActivity() {

    private lateinit var drawer: DrawerLayout
    private lateinit var navView: NavigationView
    private lateinit var tvTitulo: TextView
    private lateinit var tvCuerpo: TextView
    private var correo = ""
    private var telefono = ""
    private var seleccion = R.id.nav_home

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        setContentView(R.layout.activity_first)

        // La barra superior pinta bajo el status bar
        val appbar = findViewById<android.view.View>(R.id.appbar)
        val body = findViewById<android.view.View>(R.id.body)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.content_root)) { _, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            appbar.setPadding(bars.left, bars.top, bars.right, 0)
            body.setPadding(bars.left + 24, 24, bars.right + 24, bars.bottom + 24)
            insets
        }

        //recuperar datos
        correo = intent.getStringExtra("clave") ?: ""
        telefono = intent.getStringExtra("telefono") ?: ""

        // vistas
        drawer = findViewById(R.id.main)
        navView = findViewById(R.id.nav_view)
        tvTitulo = findViewById(R.id.content_title)
        tvCuerpo = findViewById(R.id.content_body)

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

        seleccion = savedInstanceState?.getInt("seleccion") ?: R.id.nav_home
        mostrar(seleccion)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("seleccion", seleccion)
    }

    private fun mostrar(id: Int) {
        seleccion = id
        navView.setCheckedItem(id)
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
