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

class AddShoppingItem : AppCompatActivity() {
    lateinit var itemInput: EditText
    lateinit var quantityInput: EditText
    lateinit var quantityUnitsInput: EditText

    lateinit var storeInput: EditText
    lateinit var aisleInput: EditText

    lateinit var addBtn: Button
    lateinit var backBtn: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.add_shopping_item)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        //grab all GUI elements
        backBtn = findViewById(R.id.add_back_btn)
        addBtn = findViewById(R.id.add_add_btn)

        itemInput = findViewById(R.id.add_item_input)
        quantityInput = findViewById(R.id.add_quantity_input)
        quantityUnitsInput = findViewById(R.id.add_units_input)
        storeInput = findViewById(R.id.add_store_input)
        aisleInput = findViewById(R.id.add_aisle_input)

        backBtn.setOnClickListener { back() }
        addBtn.setOnClickListener {
            add(
                itemInput.text.toString(),
                quantityInput.text.toString(),
                quantityUnitsInput.text.toString(),
                storeInput.text.toString(),
                aisleInput.text.toString()

            )
        }
    }

    //navigates back to shopping list, making no changes
    fun back() {
        val intent = Intent()
        intent.putExtra("btnPressed", "back")
        setResult(RESULT_OK, intent)
        finish()
    }

    //navigates back to shopping list, returns fields for new item
    fun add(name: String, quantity: String, units: String, store: String, aisle: String) {
        //require all fields to be filled out before adding an item
        if (name.isBlank() || quantity.isBlank() || units.isBlank()) {
            val toast =
                Toast.makeText(this, "Item name, quantity, and units are required", Toast.LENGTH_SHORT)
            toast.show()
        } else {
            val intent = Intent()
            intent.putExtra("btnPressed", "add")
            intent.putExtra("name", name)
            intent.putExtra("quantity", quantity)
            intent.putExtra("units", units)
            intent.putExtra("store", store)
            intent.putExtra("aisle", aisle)
            setResult(RESULT_OK, intent)
            finish()
        }
    }
}
