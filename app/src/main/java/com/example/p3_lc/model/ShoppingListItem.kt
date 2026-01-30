package com.example.p3_lc.model

import android.annotation.SuppressLint

//used to create a shopping list item
@SuppressLint("DefaultLocale")
class ShoppingListItem(
    var id: Int?,
    var pantryId: Int?,
    var name: String?,
    var quantityNeeded: Double?,
    var quantityUnits: String?,
    var storeName: String?,
    var groceryAisle: String?
) {
    override fun toString(): String {
        return "id: $id, pantryId: $pantryId, name: $name, quantity: $quantityNeeded $quantityUnits, store: $storeName, aisle: $groceryAisle"
    }
}
