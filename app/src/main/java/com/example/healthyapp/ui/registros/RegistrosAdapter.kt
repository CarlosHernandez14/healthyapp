package com.example.healthyapp.ui.registros

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.healthyapp.R
import com.example.healthyapp.data.remote.dto.Registro

class RegistrosAdapter : ListAdapter<Registro, RegistrosAdapter.VH>(DIFF) {

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Registro>() {
            override fun areItemsTheSame(o: Registro, n: Registro) = o.id == n.id
            override fun areContentsTheSame(o: Registro, n: Registro) = o == n
        }
    }

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        private val tvFecha: TextView = v.findViewById(R.id.tvFecha)
        private val chkCumplio: CheckBox = v.findViewById(R.id.chkCumplio)
        private val tvObs: TextView = v.findViewById(R.id.tvObs)

        // Métricas opcionales
        private val metricsRow: View = v.findViewById(R.id.metricsRow)
        private val tvCalorias: TextView = v.findViewById(R.id.tvCalorias)
        private val tvAgua: TextView = v.findViewById(R.id.tvAgua)
        private val tvActividad: TextView = v.findViewById(R.id.tvActividad)
        private val tvPeso: TextView = v.findViewById(R.id.tvPeso)
        private val tvAdherencia: TextView = v.findViewById(R.id.tvAdherencia)

        fun bind(r: Registro) {
            tvFecha.text = r.fecha
            chkCumplio.isChecked = r.cumplio
            tvObs.text = r.observaciones ?: ""

            val hasCal = r.calorias != null
            val hasAgua = r.agua_ml != null
            val hasAct = r.actividad_min != null
            val hasPeso = !r.peso_kg.isNullOrBlank()
            val hasAdh = r.adherencia != null

            if (!hasCal && !hasAgua && !hasAct && !hasPeso && !hasAdh) {
                metricsRow.visibility = View.GONE
            } else {
                metricsRow.visibility = View.VISIBLE
                tvCalorias.text = if (hasCal) "Cal: ${r.calorias}" else "Cal: -"
                tvAgua.text = if (hasAgua) "Agua: ${r.agua_ml} ml" else "Agua: -"
                tvActividad.text = if (hasAct) "Act: ${r.actividad_min} min" else "Act: -"
                tvPeso.text = if (hasPeso) "Peso: ${r.peso_kg} kg" else "Peso: -"
                tvAdherencia.text = if (hasAdh) "Adh: ${r.adherencia}%" else "Adh: -"
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_registro, parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))
}
