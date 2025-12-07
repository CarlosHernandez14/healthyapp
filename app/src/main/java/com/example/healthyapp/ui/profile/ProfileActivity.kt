package com.example.healthyapp.ui.profile

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import com.google.android.material.button.MaterialButton
import com.google.android.material.bottomnavigation.BottomNavigationView
import androidx.activity.ComponentActivity
import com.example.healthyapp.MainActivity
import com.example.healthyapp.R
import com.example.healthyapp.ui.patients.PatientsActivity
import com.example.healthyapp.util.TokenStore

class ProfileActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        // Simple user info (placeholder); could be fed from a /me endpoint if available later.
        val tvName = findViewById<TextView>(R.id.tvUserName)
        val tvEmail = findViewById<TextView>(R.id.tvUserEmail)
        val username = TokenStore.getUsername(this)
        tvName.text = username ?: "Usuario"
        tvEmail.text = username ?: "—"

        // Bottom navigation
        val bottom = findViewById<BottomNavigationView>(R.id.bottomNav)
        bottom.selectedItemId = R.id.nav_profile
        bottom.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_profile -> true
                R.id.nav_patients -> {
                    startActivity(Intent(this, PatientsActivity::class.java))
                    finish()
                    true
                }
                else -> false
            }
        }

        // Logout clears tokens and returns to login
        val btnLogout = findViewById<MaterialButton>(R.id.btnLogout)
        btnLogout.setOnClickListener {
            TokenStore.clear(this)
            val i = Intent(this, MainActivity::class.java)
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            startActivity(i)
        }
    }
}
