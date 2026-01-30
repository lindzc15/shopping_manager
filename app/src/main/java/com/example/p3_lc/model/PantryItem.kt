package com.example.p3_lc.model

import android.annotation.SuppressLint

//used to create a pantry list item
@SuppressLint("DefaultLocale")
class PantryItem(
    var id: Int?,
    var name: String?,
    var category: String?,
    var quantity: Double?,
    var quantityUnits: String?,
    var expirationDate: String?
) {
    override fun toString(): String {
        return "id: $id, name: $name, category: $category, quantity: $quantity $quantityUnits, expiration: $expirationDate"
    }
}
