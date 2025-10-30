package com.example.invernadero

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class MainActivity : AppCompatActivity() {

    private lateinit var etUser: EditText
    private lateinit var etPass: EditText
    private lateinit var cbRemember: CheckBox
    private lateinit var prefs: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etUser = findViewById(R.id.etUser)
        etPass = findViewById(R.id.etPass)
        cbRemember = findViewById(R.id.cbRemember)
        prefs = getSharedPreferences("login", MODE_PRIVATE)

        // Autorelleno si estaba guardado
        val savedUser = prefs.getString("user", null)
        if (!savedUser.isNullOrBlank()) {
            etUser.setText(savedUser)
            cbRemember.isChecked = true
        }

        findViewById<MaterialButton>(R.id.btnLogin).setOnClickListener {
            val u = etUser.text.toString().trim().lowercase()
            val p = etPass.text.toString()

            if ((u == "admin" || u == "usuario") && p == "123") {
                if (cbRemember.isChecked) {
                    prefs.edit().putString("user", u).apply()
                } else {
                    prefs.edit().remove("user").apply()
                }

                if (u == "admin") {
                    startActivity(Intent(this, AdminActivity::class.java))
                } else {
                    startActivity(Intent(this, UserActivity::class.java))
                }
            } else {
                Toast.makeText(this, "Usuario o contraseña incorrectos", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
