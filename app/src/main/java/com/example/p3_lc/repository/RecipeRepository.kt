package com.example.p3_lc.repository

import android.database.sqlite.SQLiteDatabase
import android.util.Log
import com.example.p3_lc.model.GroceryDbHelper
import com.example.p3_lc.model.Meals
import com.example.p3_lc.model.Meal
import com.example.p3_lc.model.RecipeBasic
import com.example.p3_lc.model.RecipeDetails
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.net.URL

@Serializable
data class RecipeBasic (
    val food: String
)

//handles saving and retrieval of recipes
class RecipeRepository (val dbHelper: GroceryDbHelper, val db: SQLiteDatabase)
{

    //gets the basics of a recipe by category
    fun getRecipeBasicByCategory(category: String): MutableList<RecipeBasic>? {
        try {
            val response = URL("https://www.themealdb.com/api/json/v1/1/filter.php?c=${category}").readText()
            val meals: Meals = Json.decodeFromString<Meals>(response)
            Log.i("CS3680", "Meals retrieved! : $meals")
            return meals.meals
        }
        catch (e: Exception) {
            Log.i("CS3680", "Something bad happened: $e")
        }
        return null
    }

    //gets all recipe details by id, whether from api or database
    fun getRecipeDetailsByID(id: String?): RecipeDetails? {
        try {
            Log.i("CS3680", "Meal by id retrieved: $id")
            if (!id.isNullOrEmpty()) {
                //custom meal, get info from database
                if (id.startsWith("C")) {
                    Log.i("CS3680", "Starts with C")
                    val numID = id.drop(1)
                    val recipes = dbHelper.getCustomRecipeDetails(db, numID)
                    Log.i("CS3680", "Meals retrieved! : $recipes")
                    return recipes[0]
                }
                //web meal, get details from api
                else {
                    val response = URL("https://www.themealdb.com/api/json/v1/1/lookup.php?i=${id}").readText()
                    val meal: Meal = Json.decodeFromString<Meal>(response)
                    Log.i("CS3680", "Meal by id retrieved: ${meal.meals?.get(0)}")
                    return meal.meals?.get(0)
                }
            }
        }
        catch (e: Exception){
            Log.i("CS3680", "Something bad happened: $e")
        }
        return null
    }

    //adds custom recipe
    fun addCustomRecipe(strMeal: String, strMealThumb: String, instructions: String, ingredients: MutableList<String>, measurements: MutableList<String>) {
        dbHelper.addCustomRecipe(db, strMeal, strMealThumb, instructions, ingredients, measurements)
    }

    //saves web recipe
    fun saveWebRecipe(strMeal: String, strMealThumb: String, idMeal: String?) {
        dbHelper.addSavedRecipe(db, strMeal, strMealThumb, idMeal )
    }

    //gets all saved recipe basics
    fun getSavedRecipes(): MutableList<RecipeBasic>? {
        val recipes = dbHelper.getAllSavedRecipeBasics(db)
        val customRecipes = dbHelper.getAllSavedCustomRecipeBasics(db)
        recipes.addAll(customRecipes)
        return recipes
    }

    //deletes a saved recipe
    fun deleteSavedRecipe(idMeal: String?) {
        if (!idMeal.isNullOrEmpty()) {
            //if prefixed with C, it's custom, so delete from that table
            if(idMeal.startsWith("C")) {
                val numID = idMeal.drop(1)
                dbHelper.deleteCustomRecipe(db, numID)
            }
            //not custom recipe, delete from other table
            else{
                dbHelper.deleteRecipe(db, idMeal)
            }
        }
    }

}
