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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_citas)

        val pacienteId = intent.getIntExtra("paciente_id", -1)
        require(pacienteId != -1)

        val rv = findViewById<RecyclerView>(R.id.rvCitas)
        val progress = findViewById<ProgressBar>(R.id.progress)
        val btnNueva = findViewById<Button>(R.id.btnNueva)

        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        rv.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(rv: RecyclerView, dx: Int, dy: Int) {
                val lm = rv.layoutManager as LinearLayoutManager
                val visible = lm.childCount
                val total = lm.itemCount
                val first = lm.findFirstVisibleItemPosition()
                if (dy > 0 && first + visible >= total - 4 && vm.state.value.hasNext) {
                    vm.load(pacienteId, vm.state.value.page + 1)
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

        vm.load(pacienteId, 1)
    }

    private fun construirDetallePlan(cita: Appointment): String {
        return buildString {
            appendLine("Motivo: ${cita.motivo}")
            appendLine("Fecha: ${cita.fecha}")
            appendLine()
            appendLine("Enfoque terapéutico: ${cita.enfoque_terapeutico ?: "-"}")
            appendLine("Objetivo terapéutico: ${cita.objetivo_terapeutico ?: "-"}")
            appendLine("Plan de intervención: ${cita.plan_intervencion ?: "-"}")
            appendLine("Tareas iniciales: ${cita.tareas_iniciales ?: "-"}")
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
                val etObj = v.findViewById<EditText>(R.id.etObjetivoTerapeutico)
                val etEnfoque = v.findViewById<EditText>(R.id.etEnfoqueTerapeutico)
                val etPlan = v.findViewById<EditText>(R.id.etPlanIntervencion)
                val etTareas = v.findViewById<EditText>(R.id.etTareasIniciales)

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
                            objetivo_terapeutico = etObj.text.toString().trim().ifBlank { null },
                            enfoque_terapeutico = etEnfoque.text.toString().trim().ifBlank { null },
                            plan_intervencion = etPlan.text.toString().trim().ifBlank { null },
                            tareas_iniciales = etTareas.text.toString().trim().ifBlank { null }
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
