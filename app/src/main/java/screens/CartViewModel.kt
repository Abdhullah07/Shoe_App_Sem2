package com.example.shoeapp.screens

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import com.example.shoeapp.model.Shoe

class CartViewModel : ViewModel() {
    val cartItems = mutableStateListOf<Shoe>()

    fun addToCart(shoe: Shoe) {
        cartItems.add(shoe)
    }

    fun removeFromCart(shoe: Shoe) {
        cartItems.remove(shoe)
    }

    fun getTotal(): Double {
        return cartItems.sumOf { it.price?.toDoubleOrNull() ?: 0.0 }
    }
}
