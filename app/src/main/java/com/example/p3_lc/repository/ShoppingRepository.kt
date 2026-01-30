package com.example.p3_lc.repository

import android.database.sqlite.SQLiteDatabase
import android.util.Log
import com.example.p3_lc.model.GroceryDbHelper
import com.example.p3_lc.model.PantryItem
import com.example.p3_lc.model.ShoppingListItem

//handles data retrieval/interactions for shopping list
class ShoppingRepository(val dbHelper: GroceryDbHelper, val db: SQLiteDatabase) {
    //gets all grocery items
    fun getGroceryItems():  MutableList<ShoppingListItem> {
        val items = dbHelper.getAllShoppingItems(db)
        return items
    }

    //add shopping item to pantry
    fun addItemToPantry(pantryID: Int?, name: String?, quantity: Double?, units: String?, store: String?, aisle: String?) {
        Log.i("CS3680", "adding new")
        dbHelper.addPantryItem(db, name, quantity, units, null, null)
    }

    //adds item from shopping list to the pantry
    fun addShoppingListToPantry(items: MutableList<ShoppingListItem>) {
        for (item in items) {
            addItemToPantry(item.pantryId, item.name, item.quantityNeeded, item.quantityUnits, item.storeName, item.groceryAisle)
        }
    }


    //resets entire database
    fun resetDatabase() {
        dbHelper.reset(db)
    }

    //populates entire database
    fun populateDatabase() {
        dbHelper.insertGroceryRecords(db)
        dbHelper.insertPantryRecords(db)
    }

    //adds a shopping list item from the pantry
    fun addShoppingListFromPantry(items: MutableList<PantryItem>) {
        for (item in items) {
            addShoppingItem(item.id, item.name, 1.0, item.quantityUnits, null, null)
        }
    }

    //add a new shopping item
    fun addShoppingItem(pantryID: Int?, name: String?, quantity: Double?, units: String?, store: String?, aisle: String?){
        dbHelper.addShoppingItem(db, pantryID, name, quantity, units, store, aisle )
    }

    //delete a shopping list item by id
    fun deleteShoppingItem(id: String?) {
        dbHelper.deleteShoppingItem(db, id)
    }

    //update a shopping list item by id
    fun updateShoppingItem(id: String?, pantryID: Int?, name: String?, quantity: Double?, units: String?, store: String?, aisle: String?) {
        dbHelper.updateShoppingItem(db, id, pantryID, name, quantity, units, store, aisle)
    }

    //clear entire shopping list
    fun clearShoppingList() {
        dbHelper.deleteGrocery(db)
    }
    //populates database with starting shopping data
    fun populateShoppingList() {
        dbHelper.insertGroceryRecords(db)
    }

}