package com.example.p3_lc

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.Adapter
import com.bumptech.glide.Glide
import com.example.p3_lc.BrowseRecipes.RVAdapter
import com.example.p3_lc.model.RecipeBasic
import com.example.p3_lc.repository.RecipeRepository

class SavedRecipes : AppCompatActivity() {
    lateinit var recyclerView: RecyclerView
    lateinit var rvAdapter: RVAdapter
    var displayedRecipeList: MutableList<RecipeBasic>? = mutableListOf<RecipeBasic>()
    lateinit var repository: RecipeRepository
    lateinit var backBtn: Button

    private val getResult =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()) { it ->
            if(it.resultCode == RESULT_OK) {
                displayedRecipeList = repository.getSavedRecipes()
                rvAdapter.notifyDataSetChanged()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.saved_recipes)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        repository = (application as MyApplication).container.recipeRepository
        displayedRecipeList = repository.getSavedRecipes()

        //creates recycler view
        recyclerView = findViewById(R.id.saved_recipe_recycler)
        recyclerView.setHasFixedSize(true)
        recyclerView.layoutManager = LinearLayoutManager(this)
        rvAdapter = RVAdapter()
        recyclerView.adapter = rvAdapter

        backBtn = findViewById(R.id.saved_recipes_back_btn)
        backBtn.setOnClickListener { goToRecipeNav() }
    }

    //returns to the recipe nav screen
    fun goToRecipeNav() {
        finish()
    }

    //goes to the details page
    fun showDetails(id: String?) {
        val intent = Intent(this@SavedRecipes, RecipeDetailsPage::class.java)
        intent.putExtra("id", id)
        intent.putExtra("activity", "saved")
        getResult.launch(intent)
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
            holder.id = item?.idMeal.toString()
            Log.i("CS3680", "in onviewbind id ${holder.id}")

            Glide
                .with(this@SavedRecipes)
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