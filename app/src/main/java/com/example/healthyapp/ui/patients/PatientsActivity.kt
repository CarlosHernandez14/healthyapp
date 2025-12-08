package com.example.healthyapp.ui.patients

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.healthyapp.R

import android.view.View
import android.widget.ProgressBar
import android.widget.EditText
import android.widget.Spinner
import android.widget.Button
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.healthyapp.ui.citas.CitasActivity
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class PatientsActivity : ComponentActivity() {

    private val vm: PatientsViewModel by viewModels()
    private val adapter = PatientsAdapter { patient ->
        val i = Intent(this, CitasActivity::class.java)
        i.putExtra("paciente_id", patient.id)
        startActivity(i)
    }
    private val scope = MainScope()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_patients)

        val rv = findViewById<RecyclerView>(R.id.rvPatients)
        val progress = findViewById<ProgressBar>(R.id.progress)
        val etSearch = findViewById<EditText>(R.id.etSearch)
        val spOrdering = findViewById<Spinner>(R.id.spOrdering)
        val btnApply = findViewById<Button>(R.id.btnApply)

        val orderingOptions = listOf(
            "ID (por defecto)" to null,
            "Nombre ASC" to "nombre",
            "Nombre DESC" to "-nombre",
            "Apellido ASC" to "apellido",
            "Apellido DESC" to "-apellido"
        )
        val orderingLabels = orderingOptions.map { it.first }
        val orderingAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, orderingLabels)
        spOrdering.adapter = orderingAdapter

        btnApply.setOnClickListener {
            val search = etSearch.text?.toString()?.trim()?.takeIf { it.isNotEmpty() }
            val ordering = orderingOptions[spOrdering.selectedItemPosition].second
            vm.loadPage(1, search, ordering)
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
                    Toast.makeText(
                        this@PatientsActivity,
                        "Cargando página ${vm.state.value.page + 1}",
                        Toast.LENGTH_LONG
                    ).show()
                    vm.loadPage(
                        vm.state.value.page + 1,
                        vm.state.value.search,
                        vm.state.value.ordering
                    )
                }
            }
        })

        scope.launch {
            vm.state.collectLatest { s ->
                progress.visibility = if (s.isLoading && s.items.isEmpty()) View.VISIBLE else View.GONE
                adapter.submitList(s.items)
                s.error?.let { err ->
                    Toast.makeText(this@PatientsActivity, err, Toast.LENGTH_SHORT).show()
                }
            }
        }

        vm.loadPage(1, null, null)
    }
}
