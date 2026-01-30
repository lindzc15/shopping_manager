package com.example.p3_lc.model
import android.content.ContentValues


import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log


//Creates pantry item table
private val SQL_CREATE_PANTRY_ITEM =
    """
CREATE TABLE IF NOT EXISTS "PantryItem" (
"id"	INTEGER PRIMARY KEY AUTOINCREMENT,
"name"	TEXT NOT NULL,
"category"	TEXT,
"quantity"	DECIMAL(5,2) NOT NULL,
"quantity_units" TEXT NOT NULL,
"expiration_date" DATE
)
"""

//Creates grocery list table
private val SQL_CREATE_GROCERY_LIST=
    """
CREATE TABLE IF NOT EXISTS "GroceryList" (
"id"	INTEGER PRIMARY KEY AUTOINCREMENT,
"pantry_id"	INTEGER,
"name" TEXT NOT NULL,
"quantity_needed" DECIMAL(5,2) NOT NULL,
"quantity_units" TEXT NOT NULL,
"store_name" TEXT,
"grocery_aisle" TEXT,
FOREIGN KEY (pantry_id) REFERENCES PantryItem(id)
)
"""

//Creates saved recipe table
private val SQL_CREATE_SAVED_RECIPES=
    """
CREATE TABLE IF NOT EXISTS "SavedRecipes" (
"strMeal" STRING NOT NULL,
"strMealThumb"	STRING NOT NULL,
"idMeal"	STRING PRIMARY KEY
)
"""

//Creates custom recipe table
private val SQL_CREATE_CUSTOM_RECIPES=
    """
CREATE TABLE IF NOT EXISTS "CustomRecipes" (
"strMeal" STRING NOT NULL,
"strMealThumb"	STRING NOT NULL,
"idMeal"	INTEGER PRIMARY KEY AUTOINCREMENT,
"strInstructions" STRING NOT NULL,
"strIngredient1" STRING,
"strIngredient2" STRING,
"strIngredient3" STRING,
"strIngredient4" STRING,
"strIngredient5" STRING,
"strIngredient6" STRING,
"strIngredient7" STRING,
"strIngredient8" STRING,
"strIngredient9" STRING,
"strIngredient10" STRING,
"strIngredient11" STRING,
"strIngredient12" STRING,
"strIngredient13" STRING,
"strIngredient14" STRING,
"strIngredient15" STRING,
"strIngredient16" STRING,
"strIngredient17" STRING,
"strIngredient18" STRING,
"strIngredient19" STRING,
"strIngredient20" STRING,
"strMeasure1" STRING,
"strMeasure2" STRING,
"strMeasure3" STRING,
"strMeasure4" STRING,
"strMeasure5" STRING,
"strMeasure6" STRING,
"strMeasure7" STRING,
"strMeasure8" STRING,
"strMeasure9" STRING,
"strMeasure10" STRING,
"strMeasure11" STRING,
"strMeasure12" STRING,
"strMeasure13" STRING,
"strMeasure14" STRING,
"strMeasure15" STRING,
"strMeasure16" STRING,
"strMeasure17" STRING,
"strMeasure18" STRING,
"strMeasure19" STRING,
"strMeasure20" STRING)
"""


//Deletes tables/their contents
private const val SQL_DELETE_PANTRY_ITEM = "DROP TABLE IF EXISTS PANTRYITEM;"
private const val SQL_DELETE_ALL_PANTRY = "DELETE FROM PantryItem;"

private const val SQL_DELETE_GROCERY_LIST = "DROP TABLE IF EXISTS GROCERYLIST;"
private const val SQL_DELETE_ALL_GROCERY = "DELETE FROM GroceryList;"

private const val SQL_DELETE_SAVED_RECIPE = "DROP TABLE IF EXISTS SAVEDRECIPES;"
private const val SQL_DELETE_ALL_SAVED_RECIPES = "DELETE FROM SavedRecipes;"

private const val SQL_DELETE_CUSTOM_RECIPE = "DROP TABLE IF EXISTS CUSTOMRECIPES;"
private const val SQL_DELETE_ALL_CUSTOM_RECIPES = "DELETE FROM CustomRecipes;"


//starting data for pantry table
val SQL_INSERT_ALL_PANTRY =
    """
INSERT INTO "PantryItem" ("name","category","quantity","quantity_units","expiration_date") VALUES
('Eggs','Poultry',0.5,'dozen','2026-12-03'),
('Milk','Dairy',2,'gallons','2026-11-15'),
('Raspberries','Fruit',0.5,'carton','2025-11-05'),
('Bread','Bakery',2,'loaves','2026-11-07'),
('Rice','Grain',0.25,'lb','2026-06-01'),
('Yogurt','Dairy',0.5,'lb','2024-11-12'),
('Ground Beef','Meat',3,'lbs','2026-11-08'),
('Carrots','Vegetable',0.25,'lb','2025-11-20'),
('Cilantro','Herb',1,'bunch','2025-11-04'),
('Marshmallows','Baking',0.5,'lbs','2026-03-01'),
('Bananas','Fruit',8,'count','2026-11-06'),
('Lettuce','Vegetable',1,'head','2026-11-07'),
('Canned black beans','Canned Goods',1,'can','2028-01-01'),
('Croissants','Bakery',6,'count','2026-11-05');
"""

//starting data for pantry table
val SQL_INSERT_ALL_GROCERY =
    """
INSERT INTO "GroceryList" ("pantry_id","name","quantity_needed","quantity_units","store_name","grocery_aisle") VALUES
(NULL,'Almond Milk',1,'gallon','Trader Joe''s','Dairy'),
(5,'Rice',0.75,'lb','Costco','Grains'),
(NULL,'Spinach',3,'bunches','Whole Foods','Produce'),
(NULL,'Quinoa',2,'lbs','Costco',NULL),
(NULL,'Cheddar Cheese',1,'lb','Walmart','Dairy'),
(1,'Eggs',0.5,'dozen','Trader Joe''s','Dairy'),
(NULL,'Strawberries',2,'cartons','Sprouts','Produce'),
(NULL,'Olive Oil',1,'liter','Target',NULL),
(3,'Raspberries',0.5,'carton','Whole Foods','Produce'),
(NULL,'Brownie Mix',1,'box','Target','Baking'),
(NULL,'Cereal',2,'boxes','Kroger','Breakfast'),
(6,'Yogurt',0.5,'lb','Walmart','Dairy'),
(NULL,'Tomato Sauce',3,'cans','Costco','Canned Goods'),
(NULL,'Pasta',2,'lbs','Trader Joe''s','Pantry'),
(8,'Carrots',0.75,'lb','Sprouts','Produce'),
(NULL,'Peanut Butter',1,'jar','Walmart','Pantry'),
(NULL,'Apples',6,'count','Whole Foods','Produce'),
(10,'Marshmallows',0.5,'lbs','Target','Baking');
"""

//database helper containing methods for interacting with database
class GroceryDbHelper(context: Context) : SQLiteOpenHelper(
    context,
    DATABASE_NAME,
    null,
    DATABASE_VERSION
) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(SQL_CREATE_PANTRY_ITEM)
        db.execSQL(SQL_CREATE_GROCERY_LIST)
        db.execSQL(SQL_CREATE_SAVED_RECIPES)
        db.execSQL(SQL_CREATE_CUSTOM_RECIPES)
        db.execSQL(SQL_INSERT_ALL_PANTRY)
        db.execSQL(SQL_INSERT_ALL_GROCERY)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL(SQL_DELETE_PANTRY_ITEM)
        db.execSQL(SQL_DELETE_GROCERY_LIST)
        db.execSQL(SQL_DELETE_SAVED_RECIPE)
        db.execSQL(SQL_CREATE_CUSTOM_RECIPES)
        onCreate(db)
    }

    override fun onDowngrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        onUpgrade(db, oldVersion, newVersion)
    }

    //deletes tables and recreates
    fun reset(db: SQLiteDatabase) {
        db.execSQL(SQL_DELETE_PANTRY_ITEM)
        db.execSQL(SQL_DELETE_GROCERY_LIST)
        db.execSQL(SQL_DELETE_ALL_SAVED_RECIPES)
        db.execSQL(SQL_DELETE_ALL_CUSTOM_RECIPES)
        onCreate(db)
    }

    //clear all rows from pantry table
    fun deletePantry(db: SQLiteDatabase) {
        db.execSQL(SQL_DELETE_ALL_PANTRY)
    }

    //clear all rows from grocery list table
    fun deleteGrocery(db: SQLiteDatabase) {
        db.execSQL(SQL_DELETE_ALL_GROCERY)
    }


    //insert starting data into pantry table
    fun insertPantryRecords(db: SQLiteDatabase) {
        db.execSQL(SQL_INSERT_ALL_PANTRY)
    }

    //insert starting data into grocery table
    fun insertGroceryRecords(db: SQLiteDatabase) {
        db.execSQL(SQL_INSERT_ALL_GROCERY)
    }

    //gets all items from grocery table
    fun getAllShoppingItems(db: SQLiteDatabase): MutableList<ShoppingListItem> {
        val cursor = db.rawQuery("select * from GroceryList", null)
        val itemList = mutableListOf<ShoppingListItem>()
        while(cursor.moveToNext()) {
            val id = cursor.getInt(0)
            val pantryId = cursor.getInt(1)
            val name = cursor.getString(2)
            val quantity = cursor.getDouble(3)
            val units = cursor.getString(4)
            val store = cursor.getString(5)
            val aisle = cursor.getString(6)
            val item = ShoppingListItem(id, pantryId, name, quantity, units, store, aisle)

            itemList.add(item)
        }
        cursor.close()
        return itemList
    }

    //gets basic info on saved recipe
    fun getAllSavedRecipeBasics(db: SQLiteDatabase): MutableList<RecipeBasic> {
        val cursor = db.rawQuery("select * from SavedRecipes", null)
        val recipeList = mutableListOf<RecipeBasic>()
        while(cursor.moveToNext()) {
            val strMeal =  cursor.getString(0)
            val strMealThumb = cursor.getString(1)
            val idMeal = cursor.getString(2)
            val recipe = RecipeBasic(strMeal, strMealThumb, idMeal)

            recipeList.add(recipe)
        }
        cursor.close()
        return recipeList
    }

    //gets full details of a custom recipe
    fun getCustomRecipeDetails(db: SQLiteDatabase, id: String): MutableList<RecipeDetails> {
        val cursor = db.rawQuery("select * from CustomRecipes WHERE idMeal = ?", arrayOf(id))
        val recipeList = mutableListOf<RecipeDetails>()
        while(cursor.moveToNext()) {
            val strMeal =  cursor.getString(0)
            val strMealThumb = cursor.getString(1)
            val id = cursor.getInt(2)
            val idMeal = "C$id"
            Log.i("CS3680", "ids from db: $id, $idMeal")
            val strInstructions = cursor.getString(3)

            val strIngredient1 = cursor.getString(4)
            val strIngredient2 = cursor.getString(5)
            val strIngredient3 = cursor.getString(6)
            val strIngredient4 = cursor.getString(7)
            val strIngredient5 = cursor.getString(8)
            val strIngredient6 = cursor.getString(9)
            val strIngredient7 = cursor.getString(10)
            val strIngredient8 = cursor.getString(11)
            val strIngredient9 = cursor.getString(12)
            val strIngredient10 = cursor.getString(13)
            val strIngredient11 = cursor.getString(14)
            val strIngredient12 = cursor.getString(15)
            val strIngredient13 = cursor.getString(16)
            val strIngredient14 = cursor.getString(17)
            val strIngredient15 = cursor.getString(18)
            val strIngredient16 = cursor.getString(19)
            val strIngredient17 = cursor.getString(20)
            val strIngredient18 = cursor.getString(21)
            val strIngredient19 = cursor.getString(22)
            val strIngredient20 = cursor.getString(23)

            val strMeasure1 = cursor.getString(24)
            val strMeasure2 = cursor.getString(25)
            val strMeasure3 = cursor.getString(26)
            val strMeasure4 = cursor.getString(27)
            val strMeasure5 = cursor.getString(28)
            val strMeasure6 = cursor.getString(29)
            val strMeasure7 = cursor.getString(30)
            val strMeasure8 = cursor.getString(31)
            val strMeasure9 = cursor.getString(32)
            val strMeasure10 = cursor.getString(33)
            val strMeasure11 = cursor.getString(34)
            val strMeasure12 = cursor.getString(35)
            val strMeasure13 = cursor.getString(36)
            val strMeasure14 = cursor.getString(37)
            val strMeasure15 = cursor.getString(38)
            val strMeasure16 = cursor.getString(39)
            val strMeasure17 = cursor.getString(40)
            val strMeasure18 = cursor.getString(41)
            val strMeasure19 = cursor.getString(42)
            val strMeasure20 = cursor.getString(43)

            val recipe = RecipeDetails(
                idMeal = idMeal,
                strMeal = strMeal,
                strMealThumb = strMealThumb,
                strInstructions = strInstructions,

                strIngredient1 = strIngredient1,
                strIngredient2 = strIngredient2,
                strIngredient3 = strIngredient3,
                strIngredient4 = strIngredient4,
                strIngredient5 = strIngredient5,
                strIngredient6 = strIngredient6,
                strIngredient7 = strIngredient7,
                strIngredient8 = strIngredient8,
                strIngredient9 = strIngredient9,
                strIngredient10 = strIngredient10,
                strIngredient11 = strIngredient11,
                strIngredient12 = strIngredient12,
                strIngredient13 = strIngredient13,
                strIngredient14 = strIngredient14,
                strIngredient15 = strIngredient15,
                strIngredient16 = strIngredient16,
                strIngredient17 = strIngredient17,
                strIngredient18 = strIngredient18,
                strIngredient19 = strIngredient19,
                strIngredient20 = strIngredient20,

                strMeasure1 = strMeasure1,
                strMeasure2 = strMeasure2,
                strMeasure3 = strMeasure3,
                strMeasure4 = strMeasure4,
                strMeasure5 = strMeasure5,
                strMeasure6 = strMeasure6,
                strMeasure7 = strMeasure7,
                strMeasure8 = strMeasure8,
                strMeasure9 = strMeasure9,
                strMeasure10 = strMeasure10,
                strMeasure11 = strMeasure11,
                strMeasure12 = strMeasure12,
                strMeasure13 = strMeasure13,
                strMeasure14 = strMeasure14,
                strMeasure15 = strMeasure15,
                strMeasure16 = strMeasure16,
                strMeasure17 = strMeasure17,
                strMeasure18 = strMeasure18,
                strMeasure19 = strMeasure19,
                strMeasure20 = strMeasure20
            )

            Log.i("CS3680", "got meal from db: $recipe")

            recipeList.add(recipe)

        }
        return recipeList
    }

    //gets basic info on custom saved recipe
    fun getAllSavedCustomRecipeBasics(db: SQLiteDatabase): MutableList<RecipeBasic> {
        val cursor = db.rawQuery("select * from CustomRecipes", null)
        val recipeList = mutableListOf<RecipeBasic>()
        while(cursor.moveToNext()) {
            val strMeal =  cursor.getString(0)
            val strMealThumb = cursor.getString(1)
            val id = cursor.getInt(2)
            val idMeal = "C$id"
            val recipe = RecipeBasic(strMeal, strMealThumb, idMeal)

            recipeList.add(recipe)
        }
        cursor.close()
        return recipeList
    }

    //adds saved recipe
    fun addSavedRecipe(db: SQLiteDatabase, strMeal: String?, strMealThumb: String?, idMeal: String?) {
        val recipeValues = ContentValues()
        recipeValues.put("strMeal", strMeal)
        recipeValues.put("strMealThumb", strMealThumb)
        recipeValues.put("idMeal", idMeal)
        db.insert("SavedRecipes", null, recipeValues)
    }

    //adds custom recipe
    fun addCustomRecipe(db: SQLiteDatabase, strMeal: String?, strMealThumb: String?, strInstructions: String?, ingredients: MutableList<String>?, measurements: MutableList<String>?) {
        val recipeValues = ContentValues()
        recipeValues.put("strMeal", strMeal)
        recipeValues.put("strMealThumb", strMealThumb)
        recipeValues.put("strInstructions", strInstructions)
        for (i in 0 until (ingredients?.size ?: 0)){
            recipeValues.put("strIngredient${i + 1}", ingredients?.get(i))
            recipeValues.put("strMeasure${i + 1}", measurements?.get(i))
        }
        db.insert("CustomRecipes", null, recipeValues)
    }

    //deletes a single recipe
    fun deleteRecipe(db: SQLiteDatabase, idMeal: String?) {
        db.delete("SavedRecipes", "idMeal = ?", arrayOf(idMeal))
    }

    //deletes a single custom recipe
    fun deleteCustomRecipe(db: SQLiteDatabase, idMeal: String?) {
        db.delete("CustomRecipes", "idMeal = ?", arrayOf(idMeal))
    }

    //deletes a single shopping list item
    fun deleteShoppingItem(db: SQLiteDatabase, id: String?) {
        db.delete("GroceryList", "id = ?", arrayOf(id))
    }

    //deletes a single pantry item
    fun deletePantryItem(db: SQLiteDatabase, id: String?) {
        db.delete("PantryItem", "id = ?", arrayOf(id))
    }

    //updates a single shopping list item
    fun updateShoppingItem(db: SQLiteDatabase, id: String?, pantryID: Int?, name: String?, quantity: Double?, units: String?, store: String?, aisle: String?) {
        val newValues = ContentValues()
        newValues.put("name", name)
        newValues.put("pantry_id", pantryID)
        newValues.put("quantity_needed", quantity)
        newValues.put("quantity_units", units)
        newValues.put("store_name", store)
        newValues.put("grocery_aisle", aisle)
        db.update("GroceryList", newValues, "id = ?", arrayOf(id))
    }

    //updates a single pantry item
    fun updatePantryItem(db: SQLiteDatabase, id: String?, name: String?, quantity: Double?, units: String?, category: String?, expiration: String?) {
        val newValues = ContentValues()
        newValues.put("name", name)
        newValues.put("quantity", quantity)
        newValues.put("quantity_units", units)
        newValues.put("category", category)
        newValues.put("expiration_date", expiration)
        db.update("PantryItem", newValues, "id = ?", arrayOf(id))
    }

    //adds 1 new shopping list item
    fun addShoppingItem(db: SQLiteDatabase, pantryID: Int?, name: String?, quantity: Double?, units: String?, store: String?, aisle: String?) {
        val itemValues = ContentValues()
        itemValues.put("name", name)
        itemValues.put("pantry_id", pantryID)
        itemValues.put("quantity_needed", quantity)
        itemValues.put("quantity_units", units)
        itemValues.put("store_name", store)
        itemValues.put("grocery_aisle", aisle)
        db.insert("GroceryList", null, itemValues)
    }

    //adds 1 new pantry item
    fun addPantryItem(db: SQLiteDatabase, name: String?, quantity: Double?, units: String?, category: String?, expiration: String?) {
        val itemValues = ContentValues()
        itemValues.put("name", name)
        itemValues.put("quantity", quantity)
        itemValues.put("quantity_units", units)
        itemValues.put("category", category)
        itemValues.put("expiration_date", expiration)
        db.insert("PantryItem", null, itemValues)
    }


    //gets all pantry items
    fun getAllPantryItems(db: SQLiteDatabase): MutableList<PantryItem> {
        val cursor = db.rawQuery("select * from PantryItem", null)
        val itemList = mutableListOf<PantryItem>()
        while(cursor.moveToNext()) {
            val id = cursor.getInt(0)
            val name = cursor.getString(1)
            val category = cursor.getString(2)
            val quantity = cursor.getDouble(3)
            val units = cursor.getString(4)
            val expiration = cursor.getString(5)
            val item = PantryItem(id, name, category, quantity, units, expiration)

            itemList.add(item)
        }
        cursor.close()
        return itemList
    }

    //gets all pantry items past expiration date
    fun getExpiredPantryItems(db: SQLiteDatabase, currentDate: String): MutableList<PantryItem>{
        val selectQuery = "SELECT * FROM PantryItem WHERE expiration_date <= ?"
        val cursor = db.rawQuery(selectQuery, arrayOf(currentDate))
        val expiredItemList = mutableListOf<PantryItem>()
        while (cursor.moveToNext()) {
            val id = cursor.getInt(0)
            val name = cursor.getString(1)
            val category = cursor.getString(2)
            val quantity = cursor.getDouble(3)
            val units = cursor.getString(4)
            val expiration = cursor.getString(5)
            val item = PantryItem(id, name, category, quantity, units, expiration)

            expiredItemList.add(item)
        }
        cursor.close()
        return expiredItemList
    }

    //gets all pantry items with quantity less than 1
    fun getLowQuantityPantryItems(db: SQLiteDatabase): MutableList<PantryItem>  {
        val selectQuery = "SELECT * FROM PantryItem WHERE quantity < 1"
        val cursor = db.rawQuery(selectQuery, null)
        val lowItemList = mutableListOf<PantryItem>()
        while (cursor.moveToNext()) {
            val id = cursor.getInt(0)
            val name = cursor.getString(1)
            val category = cursor.getString(2)
            val quantity = cursor.getDouble(3)
            val units = cursor.getString(4)
            val expiration = cursor.getString(5)
            val item = PantryItem(id, name, category, quantity, units, expiration)

            lowItemList.add(item)
        }
        cursor.close()
        return lowItemList
    }


    companion object {
        // If you change the database schema, you must increment the database version.
        const val DATABASE_VERSION = 1
        const val DATABASE_NAME = "grocery.db"
    }
}