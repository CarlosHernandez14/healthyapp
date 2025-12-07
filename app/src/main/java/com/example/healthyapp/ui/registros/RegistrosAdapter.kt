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

        fun bind(r: Registro) {
            tvFecha.text = r.fecha
            chkCumplio.isChecked = r.cumplio
            tvObs.text = r.observaciones ?: ""
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_registro, parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))
}
