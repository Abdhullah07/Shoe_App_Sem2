package com.example.shoeapp.model

// This matches your external JSON structure
data class ApiShoe(
    val name: String,
    val image: String,      // this will be a URL (string) from the JSON
    val price: String,
    val description: String
)
