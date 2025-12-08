package com.example.healthyapp.ui.citas

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.healthyapp.R
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.view.View
import android.widget.*
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.healthyapp.data.remote.dto.Appointment
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.*
import android.content.Intent
import com.example.healthyapp.ui.registros.RegistroPacienteActivity
import android.app.AlertDialog

class CitasActivity : ComponentActivity() {
    private val vm: CitasViewModel by viewModels()
    private val adapter = CitasAdapter { a ->
        val detallePlan = construirDetallePlan(a)
        val i = Intent(this, RegistroPacienteActivity::class.java)
        i.putExtra("cita_id", a.id)
        i.putExtra("detalle_plan", detallePlan)
        startActivity(i)
    }
    private val scope = MainScope()

    // Filtros actuales
    private var estadoFilter: String? = null
    private var desdeFilter: String? = null
    private var hastaFilter: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_citas)

        val pacienteId = intent.getIntExtra("paciente_id", -1)
        require(pacienteId != -1)

        val rv = findViewById<RecyclerView>(R.id.rvCitas)
        val progress = findViewById<ProgressBar>(R.id.progress)
        val btnNueva = findViewById<Button>(R.id.btnNueva)

        // Filtros UI
        val spEstado = findViewById<Spinner>(R.id.spEstado)
        val btnDesde = findViewById<Button>(R.id.btnDesde)
        val btnHasta = findViewById<Button>(R.id.btnHasta)
        val btnAplicar = findViewById<Button>(R.id.btnAplicarFiltros)

        val estados = listOf("Todos", "pendiente", "asistida", "cancelada")
        val estadoAdapter = android.widget.ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, estados)
        spEstado.adapter = estadoAdapter

        btnDesde.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(this, { _, y, m, d ->
                desdeFilter = String.format("%04d-%02d-%02d", y, m + 1, d)
                btnDesde.text = "Desde: $desdeFilter"
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }
        btnHasta.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(this, { _, y, m, d ->
                hastaFilter = String.format("%04d-%02d-%02d", y, m + 1, d)
                btnHasta.text = "Hasta: $hastaFilter"
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }
        btnAplicar.setOnClickListener {
            val idx = spEstado.selectedItemPosition
            estadoFilter = if (idx == 0) null else estados[idx]
            vm.load(pacienteId, 1, estadoFilter, desdeFilter, hastaFilter)
        }

        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        rv.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(rv: RecyclerView, dx: Int, dy: Int) {
                val lm = rv.layoutManager as LinearLayoutManager
                val visible = lm.childCount
                val total = lm.itemCount
                val first = lm.findFirstVisibleItemPosition()
                if (dy > 0 && first + visible >= total - 4 && vm.state.value.hasNext) {
                    vm.load(pacienteId, vm.state.value.page + 1, estadoFilter, desdeFilter, hastaFilter)
                }
            }
        })

        btnNueva.setOnClickListener { mostrarDialogoNueva(pacienteId) }

        scope.launch {
            vm.state.collectLatest { s ->
                progress.visibility = if (s.isLoading && s.items.isEmpty()) View.VISIBLE else View.GONE
                adapter.submitList(s.items)
                s.error?.let {
                    Toast.makeText(this@CitasActivity, it, Toast.LENGTH_SHORT).show()
                }
            }
        }

        vm.load(pacienteId, 1, estadoFilter, desdeFilter, hastaFilter)
    }

    private fun construirDetallePlan(cita: Appointment): String {
        if (!cita.plan_resumen.isNullOrBlank()) return cita.plan_resumen!!
        return buildString {
            appendLine("Motivo: ${cita.motivo}")
            appendLine("Fecha: ${cita.fecha}")
            appendLine()
            appendLine("Enfoque nutricional: ${cita.enfoque_nutricional ?: "-"}")
            appendLine("Objetivo nutricional: ${cita.objetivo_nutricional ?: "-"}")
            appendLine("Plan de alimentación: ${cita.plan_alimentacion ?: "-"}")
            appendLine("Recomendaciones: ${cita.recomendaciones ?: "-"}")
        }
    }

    private fun mostrarDialogoNueva(pacienteId: Int) {
        val cal = Calendar.getInstance()

        DatePickerDialog(this, { _, y, m, d ->
            val fecha = String.format("%04d-%02d-%02d", y, m + 1, d)
            TimePickerDialog(this, { _, hh, mm ->
                val hora = String.format("%02d:%02d:00", hh, mm)

                val v = layoutInflater.inflate(R.layout.dialog_nueva_cita_psicologo, null)
                val etMotivo = v.findViewById<EditText>(R.id.etMotivo)
                val etObj = v.findViewById<EditText>(R.id.etObjetivoNutricional)
                val etEnfoque = v.findViewById<EditText>(R.id.etEnfoqueNutricional)
                val etPlan = v.findViewById<EditText>(R.id.etPlanAlimentacion)
                val etRecs = v.findViewById<EditText>(R.id.etRecomendaciones)

                AlertDialog.Builder(this)
                    .setTitle("Nueva cita · $fecha $hora")
                    .setView(v)
                    .setPositiveButton("Crear") { dlg, _ ->
                        val motivoTxt = etMotivo.text.toString().trim()
                        if (motivoTxt.isEmpty()) {
                            Toast.makeText(this, "Motivo es requerido", Toast.LENGTH_SHORT).show()
                            return@setPositiveButton
                        }
                        val nueva = Appointment(
                            id = 0,
                            paciente = pacienteId,
                            fecha = fecha,
                            hora = hora,
                            motivo = motivoTxt,
                            tipo = "primera",
                            estado = "pendiente",
                            objetivo_nutricional = etObj.text.toString().trim().ifBlank { null },
                            enfoque_nutricional = etEnfoque.text.toString().trim().ifBlank { null },
                            plan_alimentacion = etPlan.text.toString().trim().ifBlank { null },
                            recomendaciones = etRecs.text.toString().trim().ifBlank { null }
                        )
                        vm.crearCita(nueva) {
                            Toast.makeText(this, "Cita creada", Toast.LENGTH_SHORT).show()
                        }
                        dlg.dismiss()
                    }
                    .setNegativeButton("Cancelar", null)
                    .show()

            }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show()
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
    }
}
