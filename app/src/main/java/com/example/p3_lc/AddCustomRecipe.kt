package com.example.p3_lc

import android.app.Activity
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.net.URI
import androidx.core.net.toUri
import com.example.p3_lc.repository.RecipeRepository

class AddCustomRecipe : AppCompatActivity() {
    lateinit var backBtn: Button
    lateinit var addIngredientRowBtn: Button
    lateinit var removeIngredientRowBtn: Button
    lateinit var ingredientRows: LinearLayout

    lateinit var recipeNameInput: EditText
    lateinit var instructionsInput: EditText

    lateinit var saveRecipeBtn: Button
    lateinit var repository: RecipeRepository

  lateinit var photoURI: Uri

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.add_custom_recipe)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets


        }
        //use basic recipe image for custom recipes
        photoURI = "android.resource://$packageName/drawable/recipe_image".toUri()

        //use recipe repository
        repository = (application as MyApplication).container.recipeRepository

        //add initial ingredient/measurement row
        ingredientRows = findViewById(R.id.ingredient_rows)

        val ingredientRow = LayoutInflater.from(this@AddCustomRecipe)
            .inflate(R.layout.custom_ingredient_row, ingredientRows, false)
        ingredientRows.addView(ingredientRow)


        //get gui elements and add their listeners
        backBtn = findViewById(R.id.custom_recipe_back_btn)
        backBtn.setOnClickListener { goToRecipeNav() }

        addIngredientRowBtn = findViewById(R.id.custom_recipe_add_ingredient_btn)
        removeIngredientRowBtn = findViewById(R.id.custom_recipe_remove_ingredient_btn)

        addIngredientRowBtn.setOnClickListener { addIngredientRow(ingredientRows) }
        removeIngredientRowBtn.setOnClickListener { removeIngredientRow(ingredientRows) }

        recipeNameInput = findViewById(R.id.name_input)
        instructionsInput = findViewById(R.id.instructions_input)
        saveRecipeBtn = findViewById(R.id.custom_recipe_add_btn)

        saveRecipeBtn.setOnClickListener { saveRecipe(recipeNameInput.text.toString(), instructionsInput.text.toString(), ingredientRows, photoURI) }

    }

    //if all fields filled out, save the recipe and show success message
    fun saveRecipe(recipeName: String, instructions: String, ingredientRows: LinearLayout, photo: Uri) {
        var formValid = true
        //missing fields, don't save
        if (recipeName == "" || instructions == "") {
            val toast = Toast.makeText(this, "Name and instructions required", Toast.LENGTH_SHORT)
            toast.show()
            formValid = false
        }
        var ingredients: MutableList<String> = mutableListOf()
        var measurements: MutableList<String> = mutableListOf()
        //gets all fields from ingredient/measurement pairs in each row
        for (i in 1..ingredientRows.childCount) {
            val currRowContainer = ingredientRows.getChildAt(i - 1) as ConstraintLayout
            val currRow = currRowContainer.getChildAt(0) as LinearLayout
            val measurement = (currRow.getChildAt(0) as EditText).text.toString().trim()
            val ingredient = (currRow.getChildAt(1) as EditText).text.toString().trim()

            if (measurement == "" || ingredient == "") {
                val toast = Toast.makeText(this, "Ingredient fields need input", Toast.LENGTH_SHORT)
                toast.show()
                formValid = false
                break
            }
            else {
                ingredients.add(ingredient)
                measurements.add(measurement)
            }
        }
        //if all ingredients filled and instructions and name, save recipe
        if (formValid) {
            try {
                repository.addCustomRecipe(recipeName, photoURI.toString(), instructions, ingredients, measurements)
                val toast = Toast.makeText(this, "Recipe Saved!", Toast.LENGTH_SHORT)
                toast.show()
                finish()
            }
            catch (e: Exception){
                val toast = Toast.makeText(this, "Error creating recipe", Toast.LENGTH_SHORT)
                toast.show()
            }

        }
    }

    //adds another ingredient/measurement fields row to the form
    fun addIngredientRow(parent: LinearLayout) {
        if (parent.childCount >= 20) {
            val toast = Toast.makeText(this, "Can't have more than 20 ingredients", Toast.LENGTH_SHORT)
            toast.show()
            return
        }
        else {
            val ingredientRow = LayoutInflater.from(this@AddCustomRecipe)
                .inflate(R.layout.custom_ingredient_row, parent, false)
            parent.addView(ingredientRow)
        }
    }

    //takes out an ingredient/measurement field row from the form
    fun removeIngredientRow(parent: LinearLayout) {
        if (parent.childCount <= 1) {
            val toast = Toast.makeText(this, "Must have at least one ingredient", Toast.LENGTH_SHORT)
            toast.show()
            return
        }
        else {
            parent.removeViewAt(parent.childCount - 1)
        }
    }



    //returns to the recipe nav screen
    fun goToRecipeNav() {
        finish()
    }


}