package com.example.cocina

data class Platillo(
    val nombre: String,
    val descripcion: String,
    val precio: Double,
    val imagen: Int,
    val categoria: String,
    val esRecomendacion: Boolean = false,
    val ingredientes: List<String> = emptyList()
)