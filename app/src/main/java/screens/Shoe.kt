package com.example.shoeapp.model // ← or screens, based on your structure

data class Shoe(
    val name: String,
    val image: Int,
    val price: String? = null, // optional
    val description: String
)
