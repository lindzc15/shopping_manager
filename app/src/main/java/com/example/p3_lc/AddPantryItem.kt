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

class AddPantryItem : AppCompatActivity() {

    lateinit var itemInput: EditText
    lateinit var quantityInput: EditText
    lateinit var quantityUnitsInput: EditText

    lateinit var categoryInput: EditText
    lateinit var expirationInput: EditText

    lateinit var addBtn: Button
    lateinit var backBtn: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.add_pantry_item)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        //grab all GUI elements
        backBtn = findViewById(R.id.pantry_add_back)
        addBtn = findViewById(R.id.pantry_add_add_btn)

        itemInput = findViewById(R.id.pantry_add_item_input)
        quantityInput = findViewById(R.id.pantry_add_quantity_input)
        quantityUnitsInput = findViewById(R.id.pantry_add_units_input)
        categoryInput = findViewById(R.id.pantry_add_category_input)
        expirationInput = findViewById(R.id.pantry_add_expiration_input)

        backBtn.setOnClickListener { back() }
        addBtn.setOnClickListener {
            add(
                itemInput.text.toString(),
                quantityInput.text.toString(),
                quantityUnitsInput.text.toString(),
                categoryInput.text.toString(),
                expirationInput.text.toString()

            )
        }
    }

    //navigates back to pantry, making no changes
    fun back() {
        val intent = Intent()
        intent.putExtra("btnPressed", "back")
        setResult(RESULT_OK, intent)
        finish()
    }

    //navigates back to pantry, returns fields for new item
    fun add(name: String, quantity: String, units: String, category: String, expiration: String) {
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
            intent.putExtra("category", category)
            intent.putExtra("expiration", expiration)
            setResult(RESULT_OK, intent)
            finish()
        }
    }
}