package com.example.recipebook

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class RecipeAdapter(
    val items: MutableList<ListItem>,
    private val onClickRecipe: (Recipe) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val TYPE_HEADER = 0
        private const val TYPE_RECIPE = 1
    }

    inner class HeaderViewHolder(view: View): RecyclerView.ViewHolder(view) {
        val tvFlavor: TextView = view.findViewById(R.id.tvFlavor)
    }

    inner class RecipeViewHolder(view: View): RecyclerView.ViewHolder(view) {
        val tvTitle: TextView = view.findViewById(R.id.tvRecipeTitle)
        init {
            itemView.setOnClickListener {
                val pos = bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION && items[pos] is ListItem.RecipeItem) {
                    onClickRecipe((items[pos] as ListItem.RecipeItem).recipe)
                }
            }
        }
    }

    override fun getItemViewType(position: Int): Int {
        return when(items[position]) {
            is ListItem.Header -> TYPE_HEADER
            is ListItem.RecipeItem -> TYPE_RECIPE
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == TYPE_HEADER) {
            val v = LayoutInflater.from(parent.context).inflate(R.layout.item_flavor, parent, false)
            HeaderViewHolder(v)
        } else {
            val v = LayoutInflater.from(parent.context).inflate(R.layout.item_recipe, parent, false)
            RecipeViewHolder(v)
        }
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is HeaderViewHolder -> {
                val header = items[position] as ListItem.Header
                holder.tvFlavor.text = when(header.flavor) {
                    Flavor.SAVORY -> "Savory"
                    Flavor.SWEET -> "Sweet"
                }
            }
            is RecipeViewHolder -> {
                val recipe = (items[position] as ListItem.RecipeItem).recipe
                holder.tvTitle.text = recipe.title
            }
        }
    }

    // Add recipe under its header (create header if missing)
    fun addRecipe(recipe: Recipe) {
        val headerIndex = items.indexOfFirst { it is ListItem.Header && (it as ListItem.Header).flavor == recipe.flavor }
        if (headerIndex != -1) {
            // Insert after existing recipes of the same flavor
            var insertIndex = headerIndex + 1
            while (insertIndex < items.size && items[insertIndex] is ListItem.RecipeItem &&
                (items[insertIndex] as ListItem.RecipeItem).recipe.flavor == recipe.flavor) {
                insertIndex++
            }
            items.add(insertIndex, ListItem.RecipeItem(recipe))
            notifyItemInserted(insertIndex)
        } else {
            // no header — add at end (header then recipe)
            val pos = items.size
            items.add(ListItem.Header(recipe.flavor))
            items.add(ListItem.RecipeItem(recipe))
            notifyItemRangeInserted(pos, 2)
        }
    }

    // Remove an item at adapter position; if recipe's header becomes empty, remove header too.
    fun removeAt(position: Int): Recipe? {
        if (position < 0 || position >= items.size) return null
        val removed = items.removeAt(position)
        notifyItemRemoved(position)
        if (removed is ListItem.RecipeItem) {
            val flavor = removed.recipe.flavor
            // check if header still has recipes
            val headerIndex = items.indexOfFirst { it is ListItem.Header && (it as ListItem.Header).flavor == flavor }
            if (headerIndex != -1) {
                val nextPos = headerIndex + 1
                if (nextPos >= items.size || items[nextPos] is ListItem.Header) {
                    items.removeAt(headerIndex)
                    notifyItemRemoved(headerIndex)
                }
            }
            return removed.recipe
        }
        return null
    }

    // helper for swipe logic
    fun isRecipe(position: Int): Boolean {
        return position >= 0 && position < items.size && items[position] is ListItem.RecipeItem
    }
}
