package com.example.p3_lc

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class RecipeNav : AppCompatActivity() {
    lateinit var recipeNavBackBtn: Button
    lateinit var myRecipesBtn: Button
    lateinit var customRecipesBtn: Button
    lateinit var browseRecipesBtn: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.recipe_nav)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        myRecipesBtn = findViewById(R.id.saved_recipes_btn)
        customRecipesBtn = findViewById(R.id.custom_recipe_btn)
        browseRecipesBtn = findViewById(R.id.browse_recipes_btn)
        recipeNavBackBtn = findViewById(R.id.recipe_nav_back_btn)

        recipeNavBackBtn.setOnClickListener { backToHome() }
        browseRecipesBtn.setOnClickListener { goToBrowse() }
        myRecipesBtn.setOnClickListener { goToSaved() }
        customRecipesBtn.setOnClickListener { goToCreate() }
    }

    //navigates back to home screen
    fun backToHome() {
        finish()
    }

    //goes to saved recipe screen
    fun goToSaved() {
        Log.i("CS3680", "Clicked on Saved Recipes Button")
        val intent = Intent(this@RecipeNav, SavedRecipes::class.java)
        startActivity(intent)
    }

    //goes to browse recipe screen
    fun goToBrowse() {
        Log.i("CS3680", "Clicked on Browse Recipes Button")
        val intent = Intent(this@RecipeNav, BrowseRecipes::class.java)
        startActivity(intent)
    }

    //go to custom recipe creation page
    fun goToCreate() {
        Log.i("CS3680", "Clicked on Add Custom Recipe Button")
        val intent = Intent(this@RecipeNav, AddCustomRecipe::class.java)
        startActivity(intent)
    }

}