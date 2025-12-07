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
import com.example.healthyapp.data.remote.dto.CitaCreateRequest
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.*
import android.content.Intent
import com.example.healthyapp.ui.registros.RegistroPacienteActivity
import android.app.AlertDialog
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton

class CitasActivity : ComponentActivity() {
    private val vm: CitasViewModel by viewModels()
    private val adapter = CitasAdapter(
        onOpen = { a ->
            val detallePlan = construirDetallePlan(a)
            val i = Intent(this, RegistroPacienteActivity::class.java)
            i.putExtra("cita_id", a.id)
            i.putExtra("detalle_plan", detallePlan)
            startActivity(i)
        },
        onCancelar = { a ->
            vm.cancelar(a.id)
            Toast.makeText(this, "Cita cancelada", Toast.LENGTH_SHORT).show()
        },
        onAsistir = { a ->
            vm.asistir(a.id)
            Toast.makeText(this, "Cita marcada como asistida", Toast.LENGTH_SHORT).show()
        }
    )
    private val scope = MainScope()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_citas)

        // Up navigation (back) on toolbar
        val tb = findViewById<com.google.android.material.appbar.MaterialToolbar>(R.id.topBarCitas)
        tb.navigationIcon = androidx.core.content.ContextCompat.getDrawable(this, R.drawable.ic_back)
        tb.setNavigationOnClickListener { finish() }

        // Bottom navigation visible on all screens
        val bottom = findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottomNav)
        bottom.selectedItemId = R.id.nav_patients
        bottom.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_patients -> {
                    startActivity(Intent(this, com.example.healthyapp.ui.patients.PatientsActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_profile -> {
                    startActivity(Intent(this, com.example.healthyapp.ui.profile.ProfileActivity::class.java))
                    finish()
                    true
                }
                else -> false
            }
        }

        val pacienteId = intent.getIntExtra("paciente_id", -1)
        require(pacienteId != -1)

        val rv = findViewById<RecyclerView>(R.id.rvCitas)
        val progress = findViewById<ProgressBar>(R.id.progress)
        val btnNueva = findViewById<ExtendedFloatingActionButton>(R.id.btnNueva)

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
        vm.loadMeta()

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
                val spTipo = v.findViewById<Spinner>(R.id.spTipo)

                // Poblar spinner de tipo usando meta del backend; fallback si no disponible
                val tiposMeta = vm.state.value.tipos
                val tipoLabels = if (tiposMeta.isNotEmpty()) tiposMeta.map { it.label } else listOf("Primera vez", "Seguimiento")
                val tipoValues = if (tiposMeta.isNotEmpty()) tiposMeta.map { it.value } else listOf("primera", "seguimiento")
                spTipo.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, tipoLabels)

                AlertDialog.Builder(this)
                    .setTitle("Nueva cita · $fecha $hora")
                    .setView(v)
                    .setPositiveButton("Crear") { dlg, _ ->
                        val motivoTxt = etMotivo.text.toString().trim()
                        if (motivoTxt.isEmpty()) {
                            Toast.makeText(this, "Motivo es requerido", Toast.LENGTH_SHORT).show()
                            return@setPositiveButton
                        }
                        val tipoSeleccionado = try { 
                            val idx = spTipo.selectedItemPosition
                            listOf("primera", "seguimiento").let { defaults ->
                                if (vm.state.value.tipos.isNotEmpty()) vm.state.value.tipos.map { it.value }[idx] else defaults[idx.coerceIn(0, defaults.lastIndex)]
                            }
                        } catch (_: Exception) { "primera" }

                        val nueva = CitaCreateRequest(
                            paciente = pacienteId,
                            fecha = fecha,
                            hora = hora,
                            motivo = motivoTxt,
                            tipo = tipoSeleccionado,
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
