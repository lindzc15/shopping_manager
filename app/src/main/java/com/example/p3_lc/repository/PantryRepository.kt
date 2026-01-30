package com.example.p3_lc.repository

import android.database.sqlite.SQLiteDatabase
import android.icu.text.SimpleDateFormat
import android.text.format.DateFormat
import com.example.p3_lc.model.GroceryDbHelper
import com.example.p3_lc.model.PantryItem
import com.example.p3_lc.model.ShoppingListItem
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

//handles data retrieval for pantry items
class PantryRepository(val dbHelper: GroceryDbHelper, val db: SQLiteDatabase) {
    //gets all pantry items
    fun getAllPantryItems(): MutableList<PantryItem>{
        val items = dbHelper.getAllPantryItems(db)
        return items
    }

    //adds new item to pantry
    fun addPantryItem(name: String?, quantity: Double?, units: String?, category: String?, expiration: String?){
        dbHelper.addPantryItem(db, name, quantity, units, category, expiration )
    }

    //remove pantry list
    fun deletePantryList(items: MutableList<PantryItem>) {
        for (item in items) {
            deletePantryItem(item.id.toString())
        }
    }

    //deletes pantry item by id
    fun deletePantryItem(id: String?) {
        dbHelper.deletePantryItem(db, id)
    }

    //update pantry item by id
    fun updatePantryItem(id: String?, name: String?, quantity: Double?, units: String?, category: String?, expiration: String?) {
        dbHelper.updatePantryItem(db, id, name, quantity, units, category, expiration)
    }

    //gets current data, then retrieves any pantry items with expirations past the date
    fun getExpiredPantryItems(): MutableList<PantryItem> {
        val now = LocalDateTime.now()
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        val items = dbHelper.getExpiredPantryItems(db, now.format(formatter))
        return items
    }

    //gets pantry items with quantity less than 1
    fun getLowPantryItems(): MutableList<PantryItem> {
        val items = dbHelper.getLowQuantityPantryItems(db)
        return items
    }

    fun populatePantry() {
        dbHelper.insertPantryRecords(db)
    }
}