package com.example.healthyapp.ui.citas

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import com.google.android.material.chip.Chip
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.healthyapp.R
import com.example.healthyapp.data.remote.dto.Appointment

class CitasAdapter(
    private val onOpen: (Appointment) -> Unit,
    private val onCancelar: (Appointment) -> Unit,
    private val onAsistir: (Appointment) -> Unit
) : ListAdapter<Appointment, CitasAdapter.VH>(DIFF) {
    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Appointment>() {
            override fun areItemsTheSame(oldItem: Appointment, newItem: Appointment): Boolean =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: Appointment, newItem: Appointment): Boolean =
                oldItem == newItem
        }
    }

    class VH(v: View, val onOpen: (Appointment) -> Unit, val onCancelar: (Appointment) -> Unit, val onAsistir: (Appointment) -> Unit) : RecyclerView.ViewHolder(v) {
        private val tvFH: TextView = v.findViewById(R.id.tvFechaHora)
        private val tvMotivo: TextView = v.findViewById(R.id.tvMotivo)
        private val tvMeta: TextView = v.findViewById(R.id.tvMeta)
        private val btnCancelar: Button = v.findViewById(R.id.btnCancelar)
        private val btnAsistir: Button = v.findViewById(R.id.btnAsistir)
        private val chipEstado: Chip = v.findViewById(R.id.chipEstado)
        private val chipTipo: Chip = v.findViewById(R.id.chipTipo)

        fun bind(a: Appointment) {
            tvFH.text = "${a.fecha} · ${a.hora}"
            tvMotivo.text = a.motivo

            val parts = mutableListOf<String>()
            if (!a.enfoque_terapeutico.isNullOrBlank()) {
                parts.add("Enfoque: ${a.enfoque_terapeutico}")
            }
            if (!a.objetivo_terapeutico.isNullOrBlank()) {
                val obj = if (a.objetivo_terapeutico.length > 60) {
                    a.objetivo_terapeutico.take(60) + "…"
                } else {
                    a.objetivo_terapeutico
                }
                parts.add("Objetivo: $obj")
            }

            tvMeta.text = if (parts.isEmpty()) {
                "Tipo: ${a.tipo} · Estado: ${a.estado}"
            } else {
                parts.joinToString(" · ")
            }

            // Chips
            chipEstado.text = a.estado.replaceFirstChar { it.uppercase() }
            chipTipo.text = a.tipo.replaceFirstChar { it.uppercase() }

            itemView.setOnClickListener { onOpen(a) }

            // Mostrar acciones solo cuando la cita está pendiente
            if (a.estado == "pendiente") {
                btnCancelar.visibility = View.VISIBLE
                btnAsistir.visibility = View.VISIBLE
            } else {
                btnCancelar.visibility = View.GONE
                btnAsistir.visibility = View.GONE
            }

            btnCancelar.setOnClickListener { onCancelar(a) }
            btnAsistir.setOnClickListener { onAsistir(a) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(
            LayoutInflater.from(parent.context).inflate(R.layout.item_cita, parent, false),
            onOpen,
            onCancelar,
            onAsistir
        )

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))
}
