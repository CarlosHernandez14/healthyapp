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
        private val tvFH: TextView = v.findViewById(R.id.tvFechaHora)
        private val tvMotivo: TextView = v.findViewById(R.id.tvMotivo)
        private val tvMeta: TextView = v.findViewById(R.id.tvMeta)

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

            itemView.setOnClickListener { onClick(a) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_cita, parent, false), onClick)

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))
}
