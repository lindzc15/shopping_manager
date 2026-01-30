package com.example.p3_lc

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.example.p3_lc.model.RecipeDetails
import com.example.p3_lc.repository.RecipeRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers.IO
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RecipeDetailsPage : AppCompatActivity() {
    lateinit var recipeTitle: TextView
    lateinit var recipeImage: ImageView
    lateinit var instructionsText: TextView
    lateinit var backBtn: Button
    lateinit var saveBtn: Button
    lateinit var repository: RecipeRepository

    lateinit var recipeTitleString: String
    lateinit var recipeImageString: String
    lateinit var deleteBtn: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.recipe_details_page)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        //get repository
        repository = (application as MyApplication).container.recipeRepository

        //get the previous activity
        val recipeId = intent.getStringExtra("id")
        val activity = intent.getStringExtra("activity")

        //get gui items and set on click listener events
        recipeTitle = findViewById(R.id.recipe_details_title)
        recipeImage = findViewById(R.id.recipe_image)
        instructionsText = findViewById(R.id.instructions_text)
        backBtn = findViewById(R.id.recipe_details_back_btn)
        saveBtn = findViewById(R.id.recipe_details_save_btn)
        deleteBtn = findViewById(R.id.recipe_details_delete_btn)

        backBtn.setOnClickListener { backToBrowse() }
        saveBtn.setOnClickListener { saveRecipe(recipeId) }
        deleteBtn.setOnClickListener { deleteRecipe(recipeId) }

        //show either delete or save button, based on if viewing new or saved recipe
        if (activity == "browse") {
            deleteBtn.visibility = View.GONE
        }
        else if (activity == "saved") {
            saveBtn.visibility = View.GONE
        }


        //loads recipe details into the gui
        fun loadRecipeDetails(id: String?) {
            CoroutineScope(IO).launch {
                val recipe = getRecipe(id)

                withContext(kotlinx.coroutines.Dispatchers.Main) {
                    recipeTitle.text = recipe?.strMeal
                    instructionsText.text = recipe?.strInstructions

                    recipeImageString = recipe?.strMealThumb.toString()
                    recipeTitleString = recipe?.strMeal.toString()

                    //sets image uri
                    Glide
                        .with(this@RecipeDetailsPage)
                        .load(recipe?.strMealThumb)
                        .centerCrop()
                        .into(recipeImage)

                    val parentLayout: LinearLayout = findViewById(R.id.ingredients_container)

                    //adds appropriate number of ingredient/measurement rows to accommodate non null ingredient/measurement fields
                    for (i in 1..20) {
                        val ingredientField = recipe!!.javaClass.getDeclaredField("strIngredient$i")
                        ingredientField.isAccessible = true
                        val ingredient = ingredientField.get(recipe) as? String

                        //if null or blank, don't create display row
                        if (!ingredient.isNullOrBlank()) {
                            val measurementField = recipe.javaClass.getDeclaredField("strMeasure$i")
                            measurementField.isAccessible = true
                            val measurement = measurementField.get(recipe) as? String

                            val ingredientRow = LayoutInflater.from(this@RecipeDetailsPage)
                                .inflate(R.layout.ingredient_measurement_row, parentLayout, false)

                            ingredientRow.findViewById<TextView>(R.id.details_ingredient).text = ingredient
                            ingredientRow.findViewById<TextView>(R.id.details_measurement).text = measurement

                            parentLayout.addView(ingredientRow)
                        }
                    }

                }
            }
        }

        loadRecipeDetails(recipeId)

    }

    //gets the recipe
    suspend fun getRecipe(id: String?): RecipeDetails? {
        return withContext(IO) {
            repository.getRecipeDetailsByID(id)
        }
    }
    fun backToBrowse() {
        finish()
    }

    //saves a new recipe
    fun saveRecipe(recipeId: String?) {
        repository.saveWebRecipe(recipeTitleString, recipeImageString, recipeId)
        val toast = Toast.makeText(this, "Recipe Saved!", Toast.LENGTH_SHORT)
        toast.show()
        finish()
    }

    //deletes an already saved recipe
    fun deleteRecipe(recipeId: String?) {
        repository.deleteSavedRecipe(recipeId)
        val toast = Toast.makeText(this, "Recipe Deleted!", Toast.LENGTH_SHORT)
        toast.show()
        val intent = Intent()
        setResult(RESULT_OK, intent)
        finish()
    }

}