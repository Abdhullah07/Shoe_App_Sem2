package com.example.shoeapp.network

import com.example.shoeapp.model.Quote
import retrofit2.http.GET

interface QuoteApiService {
    @GET("random")
    suspend fun getRandomQuote(): List<Quote>
}