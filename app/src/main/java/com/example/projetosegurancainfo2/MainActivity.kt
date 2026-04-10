package com.example.projetosegurancainfo2

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.content.edit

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
        val hasRootPrivilege = isRooted(context = this)
        val btnArmazenar = findViewById<Button>(R.id.btnArmazenar)
        val btnRecuperar = findViewById<Button>(R.id.btnRecuperar)
        val txtNome = findViewById<TextView>(R.id.txtNome)
        val txtMatricula = findViewById<TextView>(R.id.txtMatricula)
        val txtNomeRecuperado = findViewById<TextView>(R.id.txtNomeRecuperado)
        val txtMatriculaRecuperado = findViewById<TextView>(R.id.txtMatriculaRecuperado)

        val prefs = SecurePrefs.get(context = this)

        btnArmazenar.setOnClickListener {
            val nameEncrypted = SecurePrefs.encrypt(txtNome.text.toString())
            val matriculaEncrypted = SecurePrefs.encrypt(txtMatricula.text.toString())
            prefs.edit { putString("nome", nameEncrypted) }
            prefs.edit { putString("matricula", matriculaEncrypted) }
            txtNomeRecuperado.text = "SharedPreferences"
            txtMatriculaRecuperado.text = "SharedPreferences"
        }

        btnRecuperar.setOnClickListener {

            prefs.getString("nome", null)?.let {
                txtNomeRecuperado.text = SecurePrefs.decrypt(it)
            }
            prefs.getString("matricula", null)?.let {
                txtMatriculaRecuperado.text = SecurePrefs.decrypt(it)
            }
        }

    }
}