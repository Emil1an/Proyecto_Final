package com.example.cocina

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class PlatilloAdapter(
    private val lista: List<Platillo>,
    private val onAgregarClick: (Platillo) -> Unit,
    private val onFavoritoClick: (Platillo) -> Unit,
    private val favoritos: Set<String> = emptySet()
) : RecyclerView.Adapter<PlatilloAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val nombre: TextView = view.findViewById(R.id.txtNombre)
        val descripcion: TextView = view.findViewById(R.id.txtDescripcion)
        val precio: TextView = view.findViewById(R.id.txtPrecio)
        val imagen: ImageView = view.findViewById(R.id.imgPlatillo)
        val btnAgregar: Button = view.findViewById(R.id.btnAgregar)
        val btnFavorito: ImageButton = view.findViewById(R.id.btnFavorito)
        val txtRecomendacion: TextView = view.findViewById(R.id.txtRecomendacion)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_platillo, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = lista[position]

        holder.nombre.text = item.nombre
        holder.descripcion.text = item.descripcion
        holder.precio.text = "$${item.precio}"
        holder.imagen.setImageResource(item.imagen)
        
        // Mostrar o esconder la etiqueta de Recomendación del Chef
        if (item.esRecomendacion) {
            holder.txtRecomendacion.visibility = View.VISIBLE
        } else {
            holder.txtRecomendacion.visibility = View.GONE
        }

        // Estado del botón favorito
        if (favoritos.contains(item.nombre)) {
            holder.btnFavorito.setImageResource(android.R.drawable.btn_star_big_on)
        } else {
            holder.btnFavorito.setImageResource(android.R.drawable.btn_star_big_off)
        }

        holder.btnAgregar.setOnClickListener {
            onAgregarClick(item)
        }

        holder.btnFavorito.setOnClickListener {
            onFavoritoClick(item)
        }
    }

    override fun getItemCount(): Int = lista.size
}