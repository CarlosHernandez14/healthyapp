package com.example.healthyapp.ui.citas

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.healthyapp.R
import com.example.healthyapp.data.remote.dto.Appointment

class CitasAdapter(private val onClick: (Appointment) -> Unit) : ListAdapter<Appointment, CitasAdapter.VH>(DIFF) {
    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Appointment>() {
            override fun areItemsTheSame(oldItem: Appointment, newItem: Appointment): Boolean =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: Appointment, newItem: Appointment): Boolean =
                oldItem == newItem
        }
    }

    class VH(v: View, val onClick: (Appointment) -> Unit) : RecyclerView.ViewHolder(v) {
        private val tvPaciente: TextView = v.findViewById(R.id.tvPaciente)
        private val tvFH: TextView = v.findViewById(R.id.tvFechaHora)
        private val tvMotivo: TextView = v.findViewById(R.id.tvMotivo)
        private val tvMeta: TextView = v.findViewById(R.id.tvMeta)

        fun bind(a: Appointment) {
            val nombreCompleto = listOfNotNull(a.paciente_nombre, a.paciente_apellido).joinToString(" ").trim()
            if (nombreCompleto.isNotEmpty()) {
                tvPaciente.visibility = View.VISIBLE
                tvPaciente.text = nombreCompleto
            } else {
                tvPaciente.visibility = View.GONE
            }
            tvFH.text = "${a.fecha} · ${a.hora}"
            tvMotivo.text = a.motivo

            val resumen = when {
                !a.plan_resumen.isNullOrBlank() -> a.plan_resumen
                else -> {
                    val parts = mutableListOf<String>()
                    if (!a.enfoque_nutricional.isNullOrBlank()) {
                        parts.add("Enfoque: ${a.enfoque_nutricional}")
                    }
                    if (!a.objetivo_nutricional.isNullOrBlank()) {
                        val obj = if (a.objetivo_nutricional.length > 60) {
                            a.objetivo_nutricional.take(60) + "…"
                        } else {
                            a.objetivo_nutricional
                        }
                        parts.add("Objetivo: $obj")
                    }
                    if (!a.plan_alimentacion.isNullOrBlank()) {
                        parts.add("Plan: ${a.plan_alimentacion}")
                    }
                    if (!a.recomendaciones.isNullOrBlank()) {
                        parts.add("Recs: ${a.recomendaciones}")
                    }
                    if (parts.isEmpty()) {
                        "Tipo: ${a.tipo} · Estado: ${a.estado}"
                    } else {
                        parts.joinToString(" · ")
                    }
                }
            }

            tvMeta.text = resumen
            itemView.setOnClickListener { onClick(a) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_cita, parent, false), onClick)

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))
}
