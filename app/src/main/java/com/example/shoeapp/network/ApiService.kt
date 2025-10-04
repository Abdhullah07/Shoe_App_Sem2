package com.example.shoeapp.network

import com.example.shoeapp.model.ApiShoe
import retrofit2.http.GET

interface ApiService {
    @GET ("shoes.json")
    suspend fun getShoes(): List<ApiShoe>
}