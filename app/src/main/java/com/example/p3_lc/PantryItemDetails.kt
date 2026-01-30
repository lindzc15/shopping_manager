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

class PantryItemDetails : AppCompatActivity() {
    lateinit var backBtn: Button
    lateinit var editBtn: Button
    lateinit var saveBtn: Button
    lateinit var deleteBtn: Button

    lateinit var itemInput: EditText
    lateinit var quantityInput: EditText
    lateinit var quantityUnitsInput: EditText
    lateinit var expirationInput: EditText
    lateinit var categoryInput: EditText
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.pantry_item_details)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        //grab values sent by main activity
        val id = intent.getIntExtra("id", -1)
        val name = intent.getStringExtra("name")
        val quantity = intent.getDoubleExtra("quantity", 0.0)
        val units = intent.getStringExtra("units")
        val category = intent.getStringExtra("category")
        val expiration = intent.getStringExtra("expiration")


        //grab gui items
        backBtn = findViewById(R.id.pantry_detail_back_btn)
        editBtn = findViewById(R.id.pantry_edit_btn)
        saveBtn = findViewById(R.id.pantry_save_btn)
        deleteBtn = findViewById(R.id.pantry_delete_btn)

        itemInput = findViewById(R.id.pantry_item_input)
        quantityInput = findViewById(R.id.pantry_quantity_input)
        quantityUnitsInput = findViewById(R.id.pantry_units_input)
        expirationInput = findViewById(R.id.pantry_expiration_input)
        categoryInput = findViewById(R.id.pantry_category_input)


        //set text of the input fields to current value for the item
        itemInput.setText(name)
        quantityInput.setText(quantity.toString())
        quantityUnitsInput.setText(units)
        expirationInput.setText(expiration)
        categoryInput.setText(category)

        //add listeners for each button
        backBtn.setOnClickListener { back() }
        editBtn.setOnClickListener { edit() }
        saveBtn.setOnClickListener {
            save(
                id.toString(),
                itemInput.text.toString(),
                quantityInput.text.toString(),
                quantityUnitsInput.text.toString(),
                categoryInput.text.toString(),
                expirationInput.text.toString(),
            )
        }
        deleteBtn.setOnClickListener { delete(id.toString()) }
    }

    //navigates back to pantry, making no changes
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
        expirationInput.isEnabled = true
        categoryInput.isEnabled = true
        editBtn.isEnabled = false
    }

    //navigates back to pantry, returning new values
    fun save(id: String?, name: String, quantity: String, units: String, category: String, expiration: String) {
        //require all fields to be filled before saving the item
        if (name.isBlank() || quantity.isBlank() || units.isBlank()) {
            val toast =
                Toast.makeText(this, "Item name, quantity, and units are required", Toast.LENGTH_SHORT)
            toast.show()
        } else {
            val intent = Intent()
            intent.putExtra("btnPressed", "save")
            intent.putExtra("id", id)
            intent.putExtra("name", name)
            intent.putExtra("quantity", quantity)
            intent.putExtra("units", units)
            intent.putExtra("category", category)
            intent.putExtra("expiration", expiration)


            setResult(RESULT_OK, intent)
            finish()
        }
    }

    //navigates back to pantry, send back id of item to be deleted
    fun delete(id: String?) {
        val intent = Intent()
        intent.putExtra("btnPressed", "delete")
        intent.putExtra("id", id)
        setResult(RESULT_OK, intent)
        finish()
    }
}