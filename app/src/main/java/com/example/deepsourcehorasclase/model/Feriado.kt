package com.example.deepsourcehorasclase.model

//Este es el bloque del feriado que entrega la API externa date.nager.at
data class Feriado(
    val date: String,
    val localName: String,
    val global: Boolean
)
