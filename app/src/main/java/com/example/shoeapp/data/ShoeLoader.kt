package com.example.shoeapp.data


import android.content.Context
import com.example.shoeapp.model.Shoe
import org.json.JSONArray

fun loadArrivingShoesFromRaw(context: Context, rawResId: Int): List<Shoe> {
    val json = context.resources.openRawResource(rawResId).bufferedReader().use { it.readText() }
    val jsonArray = JSONArray(json)
    val shoeList = mutableListOf<Shoe>()

    for (i in 0 until jsonArray.length()) {
        val obj = jsonArray.getJSONObject(i)
        val name = obj.getString("name")
        val image = getDrawableId(context, obj.getString("image"))
        val price = obj.optString("price", null)
        val desc = obj.getString("description")
        shoeList.add(Shoe(name, image, price, desc))
    }
    return shoeList
}
