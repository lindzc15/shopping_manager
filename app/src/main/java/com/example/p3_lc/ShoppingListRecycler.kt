package com.example.p3_lc
import android.content.Intent
import com.example.p3_lc.model.ShoppingListItem
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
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
import com.example.p3_lc.repository.PantryRepository
import com.example.p3_lc.repository.ShoppingRepository


class ShoppingListRecycler : AppCompatActivity() {
    lateinit var recyclerView: RecyclerView
    lateinit var rvAdapter: RVAdapter
    lateinit var addBtn: Button
    lateinit var backBtn: Button
    lateinit var deleteAllBtn: Button
    lateinit var addAllToPantryBtn: Button
    lateinit var repository: ShoppingRepository
    lateinit var pantryRepo: PantryRepository
    var shoppingList = mutableListOf<ShoppingListItem>()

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
                        val indexChanged = shoppingList.indexOfFirst { it.id == id?.toInt() }
                        val pantryID = it.data?.getStringExtra("pantry_id")?.toInt()
                        val name = it.data?.getStringExtra("name")
                        val quantity = it.data?.getStringExtra("quantity")?.toDouble()
                        val units = it.data?.getStringExtra("units")
                        val store = it.data?.getStringExtra("store")
                        val aisle = it.data?.getStringExtra("aisle")

                        //set item info
                        repository.updateShoppingItem(id, pantryID, name, quantity, units, store, aisle )

                        //update shopping list in memory
                        shoppingList = repository.getGroceryItems()

                        //notify that an item changed in the view
                        rvAdapter.notifyItemChanged(indexChanged)



                        val toast = Toast.makeText(this, "Item updated!", Toast.LENGTH_SHORT)
                        toast.show()
                    }
                    "delete" -> {
                        Log.i("CS3680", "Delete button Pressed")
                        //delete item with that id
                        val id = it.data?.getStringExtra("id")
                        val indexDeleted = shoppingList.indexOfFirst { it.id == id?.toInt() }
                        repository.deleteShoppingItem(id)

                        //reset shoppingList in memory for recycler view to update
                        shoppingList = repository.getGroceryItems()

                        //notify that item removed, causing item index changes
                        rvAdapter.notifyItemRemoved(indexDeleted)
                        rvAdapter.notifyItemRangeChanged(indexDeleted, rvAdapter.itemCount - indexDeleted)


                        val toast = Toast.makeText(this, "Item deleted!", Toast.LENGTH_SHORT)
                        toast.show()
                    }
                    "pantry" -> {
                        Log.i("CS3680", "Add item to pantry button Pressed")
                        //get info returned from activity
                        val id = it.data?.getStringExtra("id")
                        val indexChanged = shoppingList.indexOfFirst { it.id == id?.toInt() }
                        val pantryID = it.data?.getIntExtra("pantry_id", - 1)
                        val name = it.data?.getStringExtra("name")
                        val quantity = it.data?.getStringExtra("quantity")?.toDouble()
                        val units = it.data?.getStringExtra("units")

                        //add item to pantry
                        repository.addItemToPantry(pantryID, name, quantity, units, null, null)
                        repository.deleteShoppingItem(id)

                        //update shopping list in memory
                        shoppingList = repository.getGroceryItems()

                        //notify that an item changed in the view
                        rvAdapter.notifyDataSetChanged()

                        val toast = Toast.makeText(this, "Item added to pantry!", Toast.LENGTH_SHORT)
                        toast.show()
                    }

                    "add" -> {
                        Log.i("CS3680", "Add button Pressed")
                        //get item info sent back
                        val name = it.data?.getStringExtra("name")
                        val quantity = it.data?.getStringExtra("quantity")?.toDouble()
                        val units = it.data?.getStringExtra("units")
                        val store = it.data?.getStringExtra("store")
                        val aisle = it.data?.getStringExtra("aisle")

                        //add item to shopping list
                        repository.addShoppingItem(null, name, quantity, units, store, aisle)

                        //reset shoppingList in memory for recycler view to update
                        shoppingList = repository.getGroceryItems()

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
        setContentView(R.layout.shopping_list_recycler)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        //get shopping repository, put shopping list in mem
        repository = (application as MyApplication).container.shoppingRepository
        shoppingList = repository.getGroceryItems()

        pantryRepo = (application as MyApplication).container.pantryRepository

        //create recycler view
        recyclerView = findViewById(R.id.recycler_view)
        recyclerView.setHasFixedSize(true)
        recyclerView.layoutManager = LinearLayoutManager(this)
        rvAdapter = RVAdapter()
        recyclerView.adapter = rvAdapter

        //add button functionalities
        addBtn = findViewById(R.id.add_btn)
        addBtn.setOnClickListener { goToAdd() }

        backBtn = findViewById(R.id.recycler_back_btn)
        backBtn.setOnClickListener { finish() }

        deleteAllBtn = findViewById(R.id.delete_all_btn)
        deleteAllBtn.setOnClickListener { deleteList() }

        addAllToPantryBtn = findViewById(R.id.add_to_pantry_btn)
        addAllToPantryBtn.setOnClickListener { addAllToPantry() }

    }

    //adds all shopping items to the pantry
    fun addAllToPantry() {
        repository.addShoppingListToPantry(shoppingList)
        shoppingList.clear()
        rvAdapter.notifyDataSetChanged()
        val toast = Toast.makeText(this, "List added to pantry!", Toast.LENGTH_SHORT)
        toast.show()
    }


    //clears entire shopping list
    fun deleteList() {
        repository.clearShoppingList()
        shoppingList.clear()
        rvAdapter.notifyDataSetChanged()
        val toast = Toast.makeText(this, "List Deleted!", Toast.LENGTH_SHORT)
        toast.show()
    }

    //navigate to add item screen
    fun goToAdd() {
        Log.i("CS3680", "Clicked on Add New Item button")
        val intent = Intent(this@ShoppingListRecycler, AddShoppingItem::class.java)
        getResult.launch(intent)
    }

    inner class RVAdapter : Adapter<RVAdapter.ItemHolder>() {
        inner class ItemHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            var itemTextView: TextView = itemView.findViewById(R.id.recipeText)
            var index: Int = 0


            //when item is clicked, open details activity, sending item info to details activity to display
            fun goToDetails(item: ShoppingListItem) {
                val intent = Intent(this@ShoppingListRecycler, ShoppingItemDetails::class.java)
                intent.putExtra("id", item.id)
                intent.putExtra("pantry_id", item.pantryId)
                intent.putExtra("name", item.name)
                intent.putExtra("quantity", item.quantityNeeded)
                intent.putExtra("units", item.quantityUnits)
                intent.putExtra("store", item.storeName)
                intent.putExtra("aisle", item.groceryAisle)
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
            val item = shoppingList[position]
            holder.itemTextView.text = item.name
            holder.index = position
            holder.itemView.setOnClickListener { holder.goToDetails(item) }
        }

        override fun getItemCount(): Int {
            return shoppingList.size
        }
    }
}


