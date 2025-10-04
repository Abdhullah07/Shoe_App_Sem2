package com.example.shoeapp.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shoeapp.viewmodel.QuoteViewModel

@Composable
fun MotivationBanner(viewModel: QuoteViewModel = viewModel()) {
    val quote by viewModel.quote.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchQuote()
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF3E5A9E))
                .padding(16.dp)
        ) {
            Text(
                text = quote?.q ?: "Loading motivation...",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "- ${quote?.a ?: ""}",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.8f)
            )
        }
    }
}
