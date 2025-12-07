package com.example.healthyapp.ui.registros

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.healthyapp.R

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import android.widget.Toast
import android.app.AlertDialog
import android.widget.EditText
import android.widget.CheckBox
import android.widget.LinearLayout
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.healthyapp.data.remote.dto.Registro
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class RegistrosActivity : ComponentActivity() {
    private val vm: RegistrosViewModel by viewModels()
    private val adapter = RegistrosAdapter()
    private val scope = MainScope()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registros)

        // Up navigation (back) on toolbar
        val tb = findViewById<com.google.android.material.appbar.MaterialToolbar>(R.id.topBarRegistros)
        tb.navigationIcon = androidx.core.content.ContextCompat.getDrawable(this, R.drawable.ic_back)
        tb.setNavigationOnClickListener { finish() }

        // Bottom navigation visible on all screens
        val bottom = findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottomNav)
        bottom.selectedItemId = R.id.nav_patients
        bottom.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_patients -> {
                    startActivity(android.content.Intent(this, com.example.healthyapp.ui.patients.PatientsActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_profile -> {
                    startActivity(android.content.Intent(this, com.example.healthyapp.ui.profile.ProfileActivity::class.java))
                    finish()
                    true
                }
                else -> false
            }
        }

        val citaId = intent.getIntExtra("cita_id", -1)
        val rv = findViewById<RecyclerView>(R.id.rvRegistros)
        val btnNuevo = findViewById<ExtendedFloatingActionButton>(R.id.btnNuevo)

        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        scope.launch {
            vm.state.collectLatest {
                adapter.submitList(it.items)
                it.error?.let { msg ->
                    Toast.makeText(this@RegistrosActivity, msg, Toast.LENGTH_SHORT).show()
                }
            }
        }

        btnNuevo.setOnClickListener {
            mostrarDialogoNuevo(citaId)
        }

        vm.cargar(citaId)
    }

    private fun mostrarDialogoNuevo(citaId: Int) {
        val context = this
        val layout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            val padding = (16 * resources.displayMetrics.density).toInt()
            setPadding(padding, padding, padding, padding)
        }
        val chk = CheckBox(context).apply {
            text = "¿Cumplió?"
            isChecked = true
        }
        val et = EditText(context).apply {
            hint = "Observaciones (opcional)"
        }
        layout.addView(chk)
        layout.addView(et)

        AlertDialog.Builder(context)
            .setTitle("Nuevo registro")
            .setView(layout)
            .setPositiveButton("Guardar") { _, _ ->
                vm.crearRegistro(
                    citaId = citaId,
                    cumplio = chk.isChecked,
                    observaciones = et.text?.toString()?.takeIf { it.isNotBlank() }
                ) {
                    Toast.makeText(context, "Registro creado", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}
