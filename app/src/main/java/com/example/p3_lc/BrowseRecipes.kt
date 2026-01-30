package com.example.p3_lc

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.Button
import android.widget.ImageView
import android.widget.Spinner
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.Adapter
import com.bumptech.glide.Glide
import com.example.p3_lc.model.RecipeBasic
import com.example.p3_lc.repository.RecipeRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers.IO
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class BrowseRecipes : AppCompatActivity() {
    lateinit var recyclerView: RecyclerView
    lateinit var rvAdapter: RVAdapter
    lateinit var categorySpinner: Spinner
    var displayedRecipeList: MutableList<RecipeBasic>? = mutableListOf<RecipeBasic>()
    lateinit var repository: RecipeRepository
    lateinit var backBtn: Button
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.browse_recipes)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        fun loadRecipes(category: String) {
            CoroutineScope(IO).launch {
                val recipes = getRecipes(category)

                withContext(kotlinx.coroutines.Dispatchers.Main) {
                    displayedRecipeList = recipes
                    rvAdapter.notifyDataSetChanged()
                    recyclerView.smoothScrollToPosition(0)
                }
            }
        }
        //get repository
        repository = (application as MyApplication).container.recipeRepository

        //default to beef category of recipes
        loadRecipes("Beef")

        //creates recycler view
        recyclerView = findViewById(R.id.browse_recipe_recycler)
        recyclerView.setHasFixedSize(true)
        recyclerView.layoutManager = LinearLayoutManager(this)
        rvAdapter = RVAdapter()
        recyclerView.adapter = rvAdapter

        //get gui elements and set listeners
        backBtn = findViewById(R.id.browse_recipes_back_btn)
        backBtn.setOnClickListener { goToRecipeNav() }

        categorySpinner = findViewById(R.id.category_spinner)
        categorySpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>,
                view: View?,
                position: Int,
                id: Long
            ) {
                val selectedValue = parent.getItemAtPosition(position).toString()
                //when spinner changes, get appropriate category of recipes to display
                loadRecipes(selectedValue)
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                Log.e("CS3680", "Error: no filter selected")
            }
        }

    }

    //gets recipes to browse
    suspend fun getRecipes(category: String): MutableList<RecipeBasic>? {
        return withContext(IO) {
            repository.getRecipeBasicByCategory(category)
        }
    }

    //returns to the recipe nav screen
    fun goToRecipeNav() {
        finish()
    }

    //go to the recipe details screen
    fun showDetails(id: String?) {
        val intent = Intent(this@BrowseRecipes, RecipeDetailsPage::class.java)
        intent.putExtra("id", id)
        intent.putExtra("activity", "browse")
        startActivity(intent)
    }

    inner class RVAdapter : Adapter<RVAdapter.ItemHolder>() {
        inner class ItemHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            var itemTextView: TextView = itemView.findViewById(R.id.recipeText)
            var itemImageView: ImageView = itemView.findViewById(R.id.recipe_image)
            var id: String? = ""
            var index: Int = 0
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemHolder {
            val v: View = LayoutInflater.from(parent.context)
                .inflate((R.layout.recipe_row), parent, false)
            val holder = ItemHolder(v)
            return holder
        }

        override fun onBindViewHolder(holder: ItemHolder, position: Int) {
            val item = displayedRecipeList?.get(position)
            holder.itemTextView.text = item?.strMeal
            holder.index = position
            holder.id = item?.idMeal

            Glide
                .with(this@BrowseRecipes)
                .load(item?.strMealThumb)
                .centerCrop()
                .into(holder.itemImageView)
            holder.itemView.setOnClickListener { showDetails(holder.id) }
        }

        override fun getItemCount(): Int {
            return displayedRecipeList?.size!!
        }
    }
}