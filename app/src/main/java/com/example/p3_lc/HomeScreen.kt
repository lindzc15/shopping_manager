package com.example.p3_lc

import android.app.Application
import android.content.Context
import android.content.Intent
import android.database.sqlite.SQLiteDatabase
import android.os.Bundle
import android.util.Log
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.p3_lc.model.GroceryDbHelper
import com.example.p3_lc.repository.PantryRepository
import com.example.p3_lc.repository.RecipeRepository
import com.example.p3_lc.repository.ShoppingRepository

//container to hold repos and database
class AppContainer (context: Context) {
    val dbHelper = GroceryDbHelper(context)
    val db = dbHelper.writableDatabase
    val shoppingRepository = ShoppingRepository(dbHelper, db)

    val pantryRepository = PantryRepository(dbHelper, db)
    val recipeRepository = RecipeRepository(dbHelper, db)
}

//makes container available to rest of app
class MyApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}


class HomeScreen : AppCompatActivity() {
    lateinit var viewShoppingBtn: Button
    lateinit var viewPantryBtn: Button
    lateinit var recipesBtn: Button

    lateinit var db: SQLiteDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.home_screen)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val repository = (application as MyApplication).container.shoppingRepository


        viewShoppingBtn = findViewById(R.id.home_view_shop_btn)
        viewPantryBtn = findViewById(R.id.home_view_pantry_btn)
        recipesBtn = findViewById(R.id.recipes_btn)

        viewShoppingBtn.setOnClickListener { goToShoppingList() }
        viewPantryBtn.setOnClickListener { goToPantry() }
        recipesBtn.setOnClickListener { goToRecipes() }
    }

    //go to shopping list recycler view
    fun goToShoppingList() {
        Log.i("CS3680", "Clicked on View Shopping List Button")
        val intent = Intent(this@HomeScreen, ShoppingListRecycler::class.java)
        startActivity(intent)
    }

    //go to pantry recycler view
    fun goToPantry() {
        Log.i("CS3680", "Clicked on View Pantry Inventory Button")
        val intent = Intent(this@HomeScreen, PantryRecycler::class.java)
        startActivity(intent)
    }

    //go to recipe nav page
    fun goToRecipes() {
        Log.i("CS3680", "Clicked on Recipes Button")
        val intent = Intent(this@HomeScreen, RecipeNav::class.java)
        startActivity(intent)
    }



}