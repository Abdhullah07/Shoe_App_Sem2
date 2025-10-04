package com.example.shoeapp.data

import android.content.Context
import com.example.shoeapp.R
import com.example.shoeapp.model.Shoe
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

// Small data class used only for JSON parsing
private data class JsonShoe(
    val name: String,
    val image: String,
    val price: String,
    val description: String
)

// -------------------- Load offline JSON from assets --------------------
fun loadShoesFromAssets(context: Context, fileName: String = "shoes.json"): List<Shoe> {
    return try {
        val json = context.assets.open(fileName).bufferedReader().use { it.readText() }
        val gson = Gson()
        val listType = object : TypeToken<List<JsonShoe>>() {}.type
        val jsonShoes: List<JsonShoe> = gson.fromJson(json, listType)

        jsonShoes.map { js ->
            val drawableId = getDrawableId(context, js.image)
            Shoe(js.name, drawableId, js.price, js.description)
        }
    } catch (e: Exception) {
        e.printStackTrace()
        emptyList()
    }
}

// -------------------- Load “external” JSON from raw resources --------------------
fun loadShoesFromRaw(context: Context, rawResId: Int): List<Shoe> {
    return try {
        val json = context.resources.openRawResource(rawResId).bufferedReader().use { it.readText() }
        val gson = Gson()
        val listType = object : TypeToken<List<JsonShoe>>() {}.type
        val jsonShoes: List<JsonShoe> = gson.fromJson(json, listType)

        jsonShoes.map { js ->
            val drawableId = getDrawableId(context, js.image)
            Shoe(js.name, drawableId, js.price, js.description)
        }
    } catch (e: Exception) {
        e.printStackTrace()
        emptyList()
    }
}

// -------------------- Helper for mapping filename -> drawable resource --------------------
fun getDrawableId(context: Context, fileName: String): Int {
    val name = fileName.substringBeforeLast(".") // "shoe1.jpg" -> "shoe1"
    val id = context.resources.getIdentifier(name, "drawable", context.packageName)
    return if (id != 0) id else R.drawable.shoe1
}
