package com.example.p3_lc

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.Button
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
import com.example.p3_lc.model.PantryItem
import com.example.p3_lc.repository.PantryRepository
import com.example.p3_lc.repository.ShoppingRepository

class PantryRecycler : AppCompatActivity() {
    lateinit var recyclerView: RecyclerView
    lateinit var rvAdapter: RVAdapter
    lateinit var backBtn: Button
    lateinit var addBtn: Button
    lateinit var repository: PantryRepository
    lateinit var filterSpinner: Spinner
    lateinit var addToShoppingBtn: Button
    var pantryList = mutableListOf<PantryItem>()
    lateinit var shoppingRepo: ShoppingRepository

    //Receive data from details and add activity
    //Determine if edit/delete/save occurred, perform corresponding action if so
    private val getResult =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()) { it ->
            if(it.resultCode == RESULT_OK) {
                //get button pressed
                val btnPressed = it.data?.getStringExtra("btnPressed")

                when(btnPressed) {
                    "back" -> Log.i("CS3680", "Back button Pressed")
                    "save" -> {
                        Log.i("CS3680", "Save button Pressed")

                        //get updated item info that was sent back
                        val id = it.data?.getStringExtra("id")
                        val indexChanged = pantryList.indexOfFirst { it.id == id?.toInt() }
                        val name = it.data?.getStringExtra("name")
                        val quantity = it.data?.getStringExtra("quantity")?.toDouble()
                        val units = it.data?.getStringExtra("units")
                        val category = it.data?.getStringExtra("category")
                        val expiration = it.data?.getStringExtra("expiration")

                        //set item info
                        repository.updatePantryItem(id, name, quantity, units, category, expiration )

                        //update pantry in memory
                        pantryList = repository.getAllPantryItems()

                        //notify that an item changed in the view
                        rvAdapter.notifyItemChanged(indexChanged)

                        val toast = Toast.makeText(this, "Item updated!", Toast.LENGTH_SHORT)
                        toast.show()
                    }
                    "delete" -> {
                        Log.i("CS3680", "Delete button Pressed")
                        //delete item with that id
                        val id = it.data?.getStringExtra("id")
                        val indexDeleted = pantryList.indexOfFirst { it.id == id?.toInt() }
                        repository.deletePantryItem(id)

                        //reset pantry in memory for recycler view to update
                        pantryList = repository.getAllPantryItems()

                        //notify that item removed, causing item index changes
                        rvAdapter.notifyItemRemoved(indexDeleted)
                        rvAdapter.notifyItemRangeChanged(indexDeleted, rvAdapter.itemCount - indexDeleted)

                        val toast = Toast.makeText(this, "Item deleted!", Toast.LENGTH_SHORT)
                        toast.show()
                    }
                    "add" -> {
                        Log.i("CS3680", "Add button Pressed")
                        //get item info sent back
                        val name = it.data?.getStringExtra("name")
                        val quantity = it.data?.getStringExtra("quantity")?.toDouble()
                        val units = it.data?.getStringExtra("units")
                        val category = it.data?.getStringExtra("category")
                        val expiration = it.data?.getStringExtra("expiration")

                        //add item to pantry
                        repository.addPantryItem(name, quantity, units, category, expiration)

                        //reset pantry list in memory for recycler view to update
                        pantryList = repository.getAllPantryItems()

                        //notify that item has been added to list
                        rvAdapter.notifyDataSetChanged()
                        val toast = Toast.makeText(this, "Item added!", Toast.LENGTH_SHORT)
                        toast.show()
                    }
                    //no buton pressed when returning to main, some error occurred
                    else ->  {
                        Log.i("CS3680", "Error performing action")
                        val toast = Toast.makeText(this, "An error occurred", Toast.LENGTH_SHORT)
                        toast.show()
                    }
                }
            }
        }



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.pantry_recycler)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        //gets pantry repository, puts pantry list in memory
        repository = (application as MyApplication).container.pantryRepository
        pantryList = repository.getAllPantryItems()

        shoppingRepo = (application as MyApplication).container.shoppingRepository

        //creates recycler view
        recyclerView = findViewById(R.id.pantry_recycler_view)
        recyclerView.setHasFixedSize(true)
        recyclerView.layoutManager = LinearLayoutManager(this)
        rvAdapter = RVAdapter()
        recyclerView.adapter = rvAdapter

        //add button functionalities
        backBtn = findViewById(R.id.pantry_recycler_back_btn)
        backBtn.setOnClickListener { backToHome() }

        //add button functionalities
        addBtn = findViewById(R.id.add_btn)
        addBtn.setOnClickListener { goToAdd() }

        //add to grocery list button functionalities
        addToShoppingBtn = findViewById(R.id.add_to_shopping)
        addToShoppingBtn.visibility = View.INVISIBLE
        addToShoppingBtn.setOnClickListener { addToShopping() }


        //add spinner functionality
        filterSpinner = findViewById(R.id.filter_spinner)
        filterSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>,
                view: View?,
                position: Int,
                id: Long
            ) {
                val selectedValue = parent.getItemAtPosition(position).toString()
                filterPantry(selectedValue)
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                Log.e("CS3680", "Error: no filter selected")
            }
        }
    }

    //add the low/expired items to the shopping list, removing them from pantry
    fun addToShopping() {
        try {
            shoppingRepo.addShoppingListFromPantry(pantryList)
            repository.deletePantryList(pantryList)
            pantryList.clear()
            filterSpinner.setSelection(0)
            pantryList = repository.getAllPantryItems()
            rvAdapter.notifyDataSetChanged()
            val toast = Toast.makeText(this, "Add to shopping List!", Toast.LENGTH_SHORT)
            toast.show()
        }
        catch (e: Exception) {
            Log.e("PantryRecycler", "Error adding to shopping list", e)
            val toast = Toast.makeText(this, "Error adding to shopping list", Toast.LENGTH_SHORT)
            toast.show()
        }
    }

    //navigate to add item screen
    fun goToAdd() {
        Log.i("CS3680", "Clicked on Add New Item button")
        val intent = Intent(this@PantryRecycler, AddPantryItem::class.java)
        getResult.launch(intent)
    }

    //navigates back to home screen
    fun backToHome() {
        finish()
    }

    //when spinner item selected, filter pantry list if necessary
    //update recycler view based on filters
    fun filterPantry(selectedValue: String) {
        val options = resources.getStringArray(R.array.spinner_options)

        when (selectedValue) {
            //low quantity
            options[1] -> {
                pantryList = repository.getLowPantryItems()
                rvAdapter.notifyDataSetChanged()
                addToShoppingBtn.visibility = View.VISIBLE
                addBtn.visibility = View.INVISIBLE
            }
            //expired
            options[2] -> {
                pantryList = repository.getExpiredPantryItems()
                rvAdapter.notifyDataSetChanged()
                addToShoppingBtn.visibility = View.VISIBLE
                addBtn.visibility = View.INVISIBLE
            }
            //if not low or expired selected, show all
            else -> {
                pantryList = repository.getAllPantryItems()
                rvAdapter.notifyDataSetChanged()
                addToShoppingBtn.visibility = View.INVISIBLE
                addBtn.visibility = View.VISIBLE
            }
        }
    }

    fun populatePantry() {
        repository.populatePantry()
        pantryList = repository.getAllPantryItems()
        rvAdapter.notifyDataSetChanged()
    }

    inner class RVAdapter : Adapter<RVAdapter.ItemHolder>() {
        inner class ItemHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            var itemTextView: TextView = itemView.findViewById(R.id.recipeText)
            var index: Int = 0

            //when item is clicked, open details activity, sending item info to details activity to display
            fun goToDetails(item: PantryItem) {
                val intent = Intent(this@PantryRecycler, PantryItemDetails::class.java)
                intent.putExtra("id", item.id)
                intent.putExtra("name", item.name)
                intent.putExtra("quantity", item.quantity)
                intent.putExtra("units", item.quantityUnits)
                intent.putExtra("category", item.category)
                intent.putExtra("expiration", item.expirationDate)
                getResult.launch(intent)
            }
        }



        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemHolder {
            val v: View = LayoutInflater.from(parent.context)
                .inflate((R.layout.shopping_item_row), parent, false)
            val holder = ItemHolder(v)
            return holder
        }

        override fun onBindViewHolder(holder: ItemHolder, position: Int) {
            val item = pantryList[position]
            holder.itemTextView.text = item.name
            holder.index = position
            holder.itemView.setOnClickListener { holder.goToDetails(item) }
        }

        override fun getItemCount(): Int {
            return pantryList.size
        }
    }
}