package com.example.p3_lc

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class ShoppingItemDetails : AppCompatActivity() {
    lateinit var backBtn: Button
    lateinit var editBtn: Button
    lateinit var saveBtn: Button
    lateinit var deleteBtn: Button

    lateinit var itemInput: EditText
    lateinit var quantityInput: EditText
    lateinit var quantityUnitsInput: EditText
    lateinit var storeInput: EditText
    lateinit var aisleInput: EditText
    lateinit var addToPantryBtn: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.shopping_item_details)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        //grab values sent by main activity
        val id = intent.getIntExtra("id", -1)
        val pantryID = intent.getIntExtra("pantry_id", -1)
        val name = intent.getStringExtra("name")
        val quantity = intent.getDoubleExtra("quantity", 0.0)
        val units = intent.getStringExtra("units")
        val store = intent.getStringExtra("store")
        val aisle = intent.getStringExtra("aisle")


        //grab gui items
        backBtn = findViewById(R.id.back_btn)
        editBtn = findViewById(R.id.edit_btn)
        saveBtn = findViewById(R.id.save_btn)
        deleteBtn = findViewById(R.id.delete_btn)

        itemInput = findViewById(R.id.item_input)
        quantityInput = findViewById(R.id.quantity_input)
        quantityUnitsInput = findViewById(R.id.units_input)
        storeInput = findViewById(R.id.store_input)
        aisleInput = findViewById(R.id.aisle_input)


        //set text of the input fields to current value for the item
        itemInput.setText(name)
        quantityInput.setText(quantity.toString())
        quantityUnitsInput.setText(units)
        storeInput.setText(store)
        aisleInput.setText(aisle)


        //add listeners for each button
        backBtn.setOnClickListener { back() }
        editBtn.setOnClickListener { edit() }
        saveBtn.setOnClickListener {
            save(
                id.toString(),
                pantryID,
                itemInput.text.toString(),
                quantityInput.text.toString(),
                quantityUnitsInput.text.toString(),
                storeInput.text.toString(),
                aisleInput.text.toString()
            )
        }
        deleteBtn.setOnClickListener { delete(id.toString()) }

        addToPantryBtn = findViewById(R.id.add_item_to_pantry_btn)
        addToPantryBtn.setOnClickListener { addItemToPantry(id.toString(), pantryID,
            itemInput.text.toString(),
            quantityInput.text.toString(),
            quantityUnitsInput.text.toString(), ) }
    }

    //navigates back to shopping list, making no changes
    fun back() {
        val intent = Intent()
        intent.putExtra("btnPressed", "back")
        setResult(RESULT_OK, intent)
        finish()
    }

    //enables save btn, enables input fields, disables edit btn, allowing user to edit item
    fun edit() {
        saveBtn.isEnabled = true
        itemInput.isEnabled = true
        quantityInput.isEnabled = true
        quantityUnitsInput.isEnabled = true
        storeInput.isEnabled = true
        aisleInput.isEnabled = true
        editBtn.isEnabled = false
    }

    //navigates back to shopping list, returning new values
    fun save(id: String?, pantryID: Int, name: String, quantity: String, units: String, store: String, aisle: String) {
        //require all fields to be filled before saving the item
        if (name.isBlank() || quantity.isBlank() || units.isBlank()) {
            val toast =
                Toast.makeText(this, "Item name, quantity, and units are required", Toast.LENGTH_SHORT)
            toast.show()
        } else {
            val intent = Intent()
            intent.putExtra("btnPressed", "save")
            intent.putExtra("id", id)
            intent.putExtra("pantry_id", pantryID)
            intent.putExtra("name", name)
            intent.putExtra("quantity", quantity)
            intent.putExtra("units", units)
            intent.putExtra("store", store)
            intent.putExtra("aisle", aisle)


            setResult(RESULT_OK, intent)
            finish()
        }
    }

    //adds the current item to the pantry, removing it from grocery list
    fun addItemToPantry(id: String?, pantryID: Int, name: String?, quantity: String?, units: String?) {
        val intent = Intent()
        intent.putExtra("btnPressed", "pantry")
        intent.putExtra("id", id)
        intent.putExtra("pantry_id", pantryID)
        intent.putExtra("name", name)
        intent.putExtra("quantity", quantity)
        intent.putExtra("units", units)
        setResult(RESULT_OK, intent)
        finish()
    }

    //navigates back to shopping list, send back id of item to be deleted
    fun delete(id: String?) {
        val intent = Intent()
        intent.putExtra("btnPressed", "delete")
        intent.putExtra("id", id)
        setResult(RESULT_OK, intent)
        finish()
    }
}
