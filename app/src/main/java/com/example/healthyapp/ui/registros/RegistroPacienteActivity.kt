package com.example.healthyapp.ui.registros

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.healthyapp.R
import com.example.healthyapp.data.remote.dto.Registro
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class RegistroPacienteActivity : ComponentActivity() {

    private val vm: RegistrosViewModel by viewModels()
    private val adapter = RegistrosAdapter()
    private val scope = MainScope()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registro_paciente)

        // 1) Extras requeridos
        val citaId = intent.getIntExtra("cita_id", -1)
        val detallePlan = intent.getStringExtra("detalle_plan") ?: ""
        require(citaId != -1) { "cita_id es obligatorio" }

        // 2) Referencias UI
        val tvDetallePlan = findViewById<TextView>(R.id.tvDetallePlan)
        val rvRegistros = findViewById<RecyclerView>(R.id.rvRegistrosPaciente)
        val chkCumplioHoy = findViewById<CheckBox>(R.id.chkCumplioHoy)
        val etObservacionesHoy = findViewById<EditText>(R.id.etObservacionesHoy)
        val btnGuardarHoy = findViewById<Button>(R.id.btnGuardarHoy)
        val progress = findViewById<ProgressBar>(R.id.progressPaciente)

        // 3) Mostrar plan
        tvDetallePlan.text = detallePlan

        // 4) RecyclerView
        rvRegistros.layoutManager = LinearLayoutManager(this)
        rvRegistros.adapter = adapter

        // 5) Observación del estado
        scope.launch {
            vm.state.collectLatest { s ->
                progress.visibility = if (s.isLoading && s.items.isEmpty()) View.VISIBLE else View.GONE
                adapter.submitList(s.items)
                s.error?.let { msg ->
                    Toast.makeText(this@RegistroPacienteActivity, msg, Toast.LENGTH_SHORT).show()
                }
            }
        }

        // 6) Cargar historial
        vm.cargar(citaId)

        // 7) Guardar registro de hoy
        btnGuardarHoy.setOnClickListener {
            // MinSdk 24: usamos SimpleDateFormat para "YYYY-MM-DD"
            val hoy = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val cumplio = chkCumplioHoy.isChecked
            val obs = etObservacionesHoy.text?.toString()?.ifBlank { null }

            // Campos opcionales de métricas
            val etCalorias = findViewById<EditText>(R.id.etCalorias)
            val etAguaMl = findViewById<EditText>(R.id.etAguaMl)
            val etActividadMin = findViewById<EditText>(R.id.etActividadMin)
            val etPesoKg = findViewById<EditText>(R.id.etPesoKg)
            val etAdherencia = findViewById<EditText>(R.id.etAdherencia)

            val calorias = etCalorias.text?.toString()?.trim()?.toIntOrNull()
            val aguaMl = etAguaMl.text?.toString()?.trim()?.toIntOrNull()
            val actividadMin = etActividadMin.text?.toString()?.trim()?.toIntOrNull()
            // DRF puede devolver peso_kg como String, enviamos String o null
            val pesoKg = etPesoKg.text?.toString()?.trim()?.takeIf { it.isNotEmpty() }
            val adherencia = etAdherencia.text?.toString()?.trim()?.toIntOrNull()

            if (adherencia != null && (adherencia < 0 || adherencia > 100)) {
                Toast.makeText(this, "Adherencia debe estar entre 0 y 100", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val nuevo = Registro(
                id = 0,
                cita = citaId,
                fecha = hoy,
                cumplio = cumplio,
                observaciones = obs,
                calorias = calorias,
                agua_ml = aguaMl,
                actividad_min = actividadMin,
                peso_kg = pesoKg,
                adherencia = adherencia
            )
            vm.crearRegistro(nuevo) {
                Toast.makeText(
                    this,
                    "Registro de hoy guardado correctamente",
                    Toast.LENGTH_SHORT
                ).show()
                // Limpiar UI
                chkCumplioHoy.isChecked = false
                etObservacionesHoy.text?.clear()
                etCalorias.text?.clear()
                etAguaMl.text?.clear()
                etActividadMin.text?.clear()
                etPesoKg.text?.clear()
                etAdherencia.text?.clear()
            }
        }
    }
}
