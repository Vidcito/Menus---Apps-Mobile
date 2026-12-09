package com.example.interfaces

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        // recuperar la vista
        val correo= findViewById<EditText>(R.id.txt_email)
        val telefono =findViewById<EditText>(R.id.txt_phone)
        val botonincio =findViewById<Button>(R.id.btn_login)


        botonincio.setOnClickListener {
            val mensaje = "E-mail: ${correo.text}, Phone: ${telefono.text}"
            //Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
            val intent = Intent(this, FirstActivity::class.java)
            intent.putExtra("clave", correo.text.toString())
            intent.putExtra("telefono", telefono.text.toString())
            startActivity(intent)




        }
    }
}