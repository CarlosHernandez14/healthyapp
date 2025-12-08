package com.example.healthyapp.ui.registros

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.healthyapp.R

import android.widget.Button
import android.widget.Toast
import android.app.AlertDialog
import android.widget.EditText
import android.widget.CheckBox
import android.widget.LinearLayout
import android.app.DatePickerDialog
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

    private var desdeFilter: String? = null
    private var hastaFilter: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registros)

        val citaId = intent.getIntExtra("cita_id", -1)
        val rv = findViewById<RecyclerView>(R.id.rvRegistros)
        val btnNuevo = findViewById<Button>(R.id.btnNuevo)
        val btnDesde = findViewById<Button>(R.id.btnDesde)
        val btnHasta = findViewById<Button>(R.id.btnHasta)
        val btnAplicar = findViewById<Button>(R.id.btnAplicarFiltros)

        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        btnDesde.setOnClickListener {
            val cal = java.util.Calendar.getInstance()
            DatePickerDialog(this, { _, y, m, d ->
                desdeFilter = String.format("%04d-%02d-%02d", y, m + 1, d)
                btnDesde.text = "Desde: $desdeFilter"
            }, cal.get(java.util.Calendar.YEAR), cal.get(java.util.Calendar.MONTH), cal.get(java.util.Calendar.DAY_OF_MONTH)).show()
        }
        btnHasta.setOnClickListener {
            val cal = java.util.Calendar.getInstance()
            DatePickerDialog(this, { _, y, m, d ->
                hastaFilter = String.format("%04d-%02d-%02d", y, m + 1, d)
                btnHasta.text = "Hasta: $hastaFilter"
            }, cal.get(java.util.Calendar.YEAR), cal.get(java.util.Calendar.MONTH), cal.get(java.util.Calendar.DAY_OF_MONTH)).show()
        }
        btnAplicar.setOnClickListener {
            vm.cargar(citaId, desdeFilter, hastaFilter, 1)
        }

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

        vm.cargar(citaId, desdeFilter, hastaFilter, 1)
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
