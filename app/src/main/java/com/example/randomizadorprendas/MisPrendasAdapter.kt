package com.example.randomizadorprendas

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.randomizadorprendas.data.PrendaEntity

class MisPrendasAdapter(
    private val onEdit: (PrendaEntity) -> Unit,
    private val onDelete: (PrendaEntity) -> Unit
) : RecyclerView.Adapter<MisPrendasAdapter.PrendaViewHolder>() {

    private val items = mutableListOf<PrendaEntity>()

    fun setItems(newItems: List<PrendaEntity>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PrendaViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_prenda, parent, false)
        return PrendaViewHolder(view)
    }

    override fun onBindViewHolder(holder: PrendaViewHolder, position: Int) {
        val prenda = items[position]
        holder.bind(prenda, onEdit, onDelete)
    }

    override fun getItemCount(): Int = items.size

    class PrendaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvNombre: TextView = itemView.findViewById(R.id.tv_nombre)
        private val tvTipo: TextView = itemView.findViewById(R.id.tv_tipo)
        private val tvDescripcion: TextView = itemView.findViewById(R.id.tv_descripcion)
        private val btnEditar: ImageButton = itemView.findViewById(R.id.btn_editar)
        private val btnEliminar: ImageButton = itemView.findViewById(R.id.btn_eliminar)

        fun bind(
            prenda: PrendaEntity,
            onEdit: (PrendaEntity) -> Unit,
            onDelete: (PrendaEntity) -> Unit
        ) {
            tvNombre.text = prenda.nombre
            tvTipo.text = prenda.tipo
            tvDescripcion.text = prenda.descripcion ?: ""

            btnEditar.setOnClickListener { onEdit(prenda) }
            btnEliminar.setOnClickListener { onDelete(prenda) }
        }
    }
}
