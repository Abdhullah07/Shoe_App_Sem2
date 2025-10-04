package com.example.shoeapp.screens

import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.shoeapp.R
import com.example.shoeapp.components.NetworkStatusBanner
import com.example.shoeapp.model.Shoe
import com.example.shoeapp.viewmodel.QuoteViewModel

@Composable
fun ShoeProductCard(
    product: Shoe,
    onAddToCart: () -> Unit,
    onViewDetails: () -> Unit
) {
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (isLandscape) 280.dp else 300.dp),
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(if (isLandscape) 8.dp else 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (isLandscape) 160.dp else 140.dp)
                    .clip(MaterialTheme.shapes.medium),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = product.image),
                    contentDescription = product.name,
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(4.dp),
                    contentScale = ContentScale.Fit
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    product.name,
                    fontSize = if (isLandscape) 14.sp else 16.sp,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = if (isLandscape) 1 else 2
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "$${product.price}",
                    fontSize = if (isLandscape) 12.sp else 14.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Button(
                    onClick = onViewDetails,
                    modifier = Modifier
                        .fillMaxWidth(if (isLandscape) 0.8f else 0.6f)
                        .height(if (isLandscape) 36.dp else 40.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF3E5A9E),
                        contentColor = Color.White
                    )
                ) {
                    Text(text = "View", fontSize = if (isLandscape) 11.sp else 12.sp)
                }
            }
        }
    }
}

@Composable
fun HomeScreen(navController: NavController, quoteViewModel: QuoteViewModel = viewModel()) {
    val quote by quoteViewModel.quote.collectAsState()

    // Fetch quote when HomeScreen opens
    LaunchedEffect(Unit) {
        quoteViewModel.fetchQuote()
    }

    val newArrivals = listOf(
        Shoe("Averin Runner", R.drawable.shoe5, "129.99", "Designed for speed and all-day comfort"),
        Shoe("Averin Flow", R.drawable.shoe6, "149.99", "Maximum cushioning with a sleek build"),
        Shoe("Averin Glide", R.drawable.shoe7, "89.99", "Lightweight, breathable, and urban-ready"),
        Shoe("Averin Core", R.drawable.shoe8, "109.99", "Bold styling with stable performance")
    )

    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(if (isLandscape) 8.dp else 16.dp)
    ) {
        val screenWidth = this.maxWidth
        val columns = when {
            screenWidth > 900.dp -> if (isLandscape) 5 else 4
            screenWidth > 600.dp -> if (isLandscape) 4 else 3
            else -> if (isLandscape) 3 else 2
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            val logoSize = if (isLandscape) 190.dp else 200.dp
            val headerSpacing = if (isLandscape) 8.dp else 32.dp

            // ✅ Network Banner at the top
            NetworkStatusBanner()

            // Header section
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = if (isLandscape) 2.dp else 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                        painter = painterResource(id = R.drawable.logo),
                        contentDescription = "Logo",
                        modifier = Modifier
                            .size(logoSize)
                            .clip(MaterialTheme.shapes.medium),
                        contentScale = ContentScale.Fit
                    )
                    Text(
                        text = "Where Comfort Meets Confidence",
                        fontSize = if (isLandscape) 18.sp else 19.sp,
                        modifier = Modifier.offset(y = if (isLandscape) (-8).dp else (-16).dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            Spacer(modifier = Modifier.height(if (isLandscape) 16.dp else 24.dp))

            // ❇️ Quote Card Section
            quote?.let {
                QuoteCard(quote = it.q, author = it.a)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Visit your nearest Averin store",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = if (isLandscape) 18.sp else 22.sp
                )
            }

            val storeColor = Color(0xFF3E5A9E)
            val context = LocalContext.current

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, top = 4.dp)
            ) {
                listOf(
                    "New York Store" to "767+5th+Ave,+New+York,+NY+10153",
                    "Los Angeles Store" to "6801+Hollywood+Blvd,+Los+Angeles,+CA+90028",
                    "Chicago Store" to "835+N+Michigan+Ave,+Chicago,+IL+60611"
                ).forEach { (name, query) ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clickable {
                                val uri = Uri.parse("https://www.google.com/maps/search/?api=1&query=$query")
                                val intent = Intent(Intent.ACTION_VIEW, uri)
                                intent.setPackage("com.google.android.apps.maps")
                                context.startActivity(intent)
                            },
                        colors = CardDefaults.cardColors(containerColor = storeColor),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "\uD83D\uDCCD $name",
                            modifier = Modifier.padding(12.dp),
                            color = Color(0xFFFFFFFF),
                            fontSize = if (isLandscape) 16.sp else 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(headerSpacing))

            Text(
                text = "New Arrivals",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 8.dp),
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = if (isLandscape) 18.sp else 22.sp
            )

            Spacer(modifier = Modifier.height(if (isLandscape) 8.dp else 12.dp))

            val gridHeight = if (isLandscape) {
                400.dp
            } else {
                val rows = (newArrivals.size + columns - 1) / columns
                (rows * 300 + (rows - 1) * 16).dp
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                verticalArrangement = Arrangement.spacedBy(if (isLandscape) 12.dp else 16.dp),
                horizontalArrangement = Arrangement.spacedBy(if (isLandscape) 8.dp else 16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(gridHeight)
            ) {
                items(newArrivals) { product ->
                    ShoeProductCard(
                        product = product,
                        onAddToCart = { /* Optional */ },
                        onViewDetails = {
                            navController.navigate(
                                "details/${product.name}/${product.image}/${product.price}/${product.description}"
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun QuoteCard(quote: String, author: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF3E5A9E)),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "\"$quote\"",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "- $author",
                style = MaterialTheme.typography.bodyMedium,
                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                color = Color(0xFFE0E0E0),
                fontSize = 14.sp
            )
        }
    }
}