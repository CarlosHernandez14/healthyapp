package com.example.healthyapp.ui.patients

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.healthyapp.data.remote.dto.Patient
import com.example.healthyapp.R

class PatientsAdapter(private val onClick: (Patient) -> Unit) : ListAdapter<Patient, PatientsAdapter.VH>(DIFF) {

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Patient>() {
            override fun areItemsTheSame(old: Patient, new: Patient): Boolean = old.id == new.id
            override fun areContentsTheSame(old: Patient, new: Patient): Boolean = old == new
        }
    }

    class VH(view: View, val onClick: (Patient) -> Unit) : RecyclerView.ViewHolder(view) {
        private val tvName: TextView = view.findViewById(R.id.tvName)
        private val tvMeta: TextView = view.findViewById(R.id.tvMeta)

        fun bind(item: Patient) {
            tvName.text = "${item.nombre} ${item.apellido}"
            tvMeta.text = "Edad: ${item.edad ?: "-"} · Género: ${item.genero ?: "-"}"
            itemView.setOnClickListener { onClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_patient, parent, false)
        return VH(v, onClick)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(getItem(position))
    }
}
