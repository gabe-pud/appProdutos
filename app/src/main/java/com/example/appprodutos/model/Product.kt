package com.example.appprodutos.model

import com.google.firebase.Timestamp

data class Product(
    val id: String = "", // Document ID in Firestore
    val codigo: Int = 0,
    val data_registro: Timestamp = Timestamp.now(),
    val nome: String = "",
    val preco: Double = 0.0,
    val userId: String = ""
)
