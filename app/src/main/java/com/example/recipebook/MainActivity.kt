package com.example.recipebook

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private lateinit var adapter: RecipeAdapter
    private lateinit var items: MutableList<ListItem>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val rv = findViewById<RecyclerView>(R.id.rvRecipes)
        val etTitle = findViewById<EditText>(R.id.etTitle)
        val etDescription = findViewById<EditText>(R.id.etDescription)
        val btnSavory = findViewById<Button>(R.id.btnAddSavory)
        val btnSweet = findViewById<Button>(R.id.btnAddSweet)

        // start with headers in order: Savory then Sweet (matches sample)
        items = mutableListOf(
            ListItem.Header(Flavor.SAVORY),
            ListItem.Header(Flavor.SWEET)
        )

        adapter = RecipeAdapter(items) { recipe ->
            showRecipeDialog(recipe)
        }

        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        btnSavory.setOnClickListener {
            val title = etTitle.text.toString().trim()
            val desc = etDescription.text.toString().trim()
            if (title.isEmpty()) {
                etTitle.error = "Please enter a title"
                return@setOnClickListener
            }
            val r = Recipe(title, desc, Flavor.SAVORY)
            adapter.addRecipe(r)
            etTitle.text.clear()
            etDescription.text.clear()
            rv.scrollToPosition(0) // optional: scroll to top
        }

        btnSweet.setOnClickListener {
            val title = etTitle.text.toString().trim()
            val desc = etDescription.text.toString().trim()
            if (title.isEmpty()) {
                etTitle.error = "Please enter a title"
                return@setOnClickListener
            }
            val r = Recipe(title, desc, Flavor.SWEET)
            adapter.addRecipe(r)
            etTitle.text.clear()
            etDescription.text.clear()
            rv.scrollToPosition(0)
        }

        // Swipe to delete (left or right). Only allow swiping recipe items.
        val touchHelper = ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val pos = viewHolder.bindingAdapterPosition
                if (adapter.isRecipe(pos)) {
                    val removed = adapter.removeAt(pos)
                    removed?.let {
                        Toast.makeText(this@MainActivity, "Removed \"${it.title}\"", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    // header swiped, restore it
                    adapter.notifyItemChanged(pos)
                }
            }

            // Optional: prevent swipe for headers visually
            override fun getSwipeDirs(recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder): Int {
                val pos = viewHolder.bindingAdapterPosition
                return if (adapter.isRecipe(pos)) super.getSwipeDirs(recyclerView, viewHolder) else 0
            }
        })

        touchHelper.attachToRecyclerView(rv)
    }

    private fun showRecipeDialog(recipe: Recipe) {
        AlertDialog.Builder(this)
            .setTitle(recipe.title)
            .setMessage(recipe.description.ifEmpty { "No description" })
            .setPositiveButton("OK", null)
            .show()
    }
}
