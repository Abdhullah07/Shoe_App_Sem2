package com.example.shoeapp.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.shoeapp.R
import kotlinx.coroutines.delay
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import com.example.shoeapp.components.NetworkStatusBanner
import com.example.shoeapp.data.getDrawableId
import com.example.shoeapp.utils.NetworkUtils
import com.example.shoeapp.data.loadShoesFromAssets
import com.example.shoeapp.model.Shoe
import com.example.shoeapp.network.RetrofitClient

@Composable
fun ShopScreen(
    navController: NavController,
    cartViewModel: CartViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val context = LocalContext.current
    var displayedShoes by remember { mutableStateOf(listOf<Shoe>()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        if (NetworkUtils.isNetworkAvailable(context)) {
            try {
                val apiShoes = RetrofitClient.api.getShoes()
                displayedShoes = apiShoes.map { apiShoe ->
                    Shoe(
                        name = apiShoe.name,
                        image = getDrawableId(context, apiShoe.image),
                        price = apiShoe.price,
                        description = apiShoe.description
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
                displayedShoes = loadShoesFromAssets(context) // fallback offline
            }
        } else {
            displayedShoes = loadShoesFromAssets(context) // offline mode
        }
        isLoading = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        NetworkStatusBanner()
        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = { navController.navigate("arriving_shoes") },
            modifier = Modifier
                .width(220.dp) // Set a fixed width
                .align(Alignment.CenterHorizontally) // Center it horizontally
                .padding(vertical = 8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White // Always white text
            )
        ) {
            Text("View Arriving Shoes")
        }

        if (isLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(displayedShoes) { product ->
                    ShoeCard(
                        product = product,
                        onAddToCart = { cartViewModel.addToCart(product) },
                        onClickDetail = {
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

// -------------------- ShoeCard remains unchanged --------------------
@Composable
fun ShoeCard(product: Shoe, onAddToCart: () -> Unit, onClickDetail: () -> Unit) {
    val context = LocalContext.current
    var addedToCart by remember { mutableStateOf(false) }
    var triggerAnimation by remember { mutableStateOf(false) }

    if (triggerAnimation) {
        LaunchedEffect(Unit) {
            delay(1200)
            addedToCart = false
            triggerAnimation = false
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClickDetail() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Image(
                painter = painterResource(id = product.image),
                contentDescription = product.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Fit
            )
            Spacer(modifier = Modifier.height(12.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    product.name,
                    fontSize = 20.sp,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                // ✅ Only show price if it exists
                product.price?.let {
                    Text(
                        "$$it",
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // ✅ Only show buttons if product has a price
            if (product.price != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            onAddToCart()
                            addedToCart = true
                            triggerAnimation = true

                            val mediaPlayer =
                                android.media.MediaPlayer.create(context, R.raw.add_to_cart_sound)
                            mediaPlayer.start()
                            mediaPlayer.setOnCompletionListener {
                                mediaPlayer.release()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF3E5A9E),
                            contentColor = Color.White
                        )
                    ) {
                        Text("Add to Cart")
                    }

                    AnimatedVisibility(
                        visible = addedToCart,
                        enter = fadeIn() + scaleIn(),
                        exit = fadeOut() + scaleOut()
                    ) {
                        Text("✓ Added", color = Color(0xFF3E5A9E))
                    }

                    Button(
                        onClick = { /* Buy Now click */ },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF4A4A60),
                            contentColor = Color.White
                        )
                    ) {
                        Text("Buy Now")
                    }
                }
            }
        }
    }
}
