package com.example.shoeapp.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shoeapp.model.Quote
import com.example.shoeapp.network.RetrofitInstance
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class QuoteViewModel : ViewModel() {
    private val _quote = MutableStateFlow<Quote?>(null)
    val quote: StateFlow<Quote?> = _quote

    fun fetchQuote() {
        viewModelScope.launch {
            try {
                val response = RetrofitInstance.api.getRandomQuote()
                Log.d("QuoteViewModel", "Quote fetched: $response")
                if (response.isNotEmpty()) {
                    _quote.value = response[0] // ✅ Use first quote in list
                } else {
                    _quote.value = Quote("Stay motivated, even offline!", "")
                }
            } catch (e: Exception) {
                Log.e("QuoteViewModel", "Error fetching quote: ${e.message}")
                _quote.value = Quote("Stay motivated, even offline!", "")
            }
        }
    }
}
