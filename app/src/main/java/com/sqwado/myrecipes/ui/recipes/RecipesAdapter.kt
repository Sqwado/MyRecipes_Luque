package com.sqwado.myrecipes.ui.recipes

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.sqwado.myrecipes.data.model.MealSummary
import com.sqwado.myrecipes.databinding.ItemRecipeBinding
import com.sqwado.myrecipes.util.ThumbLoader

class RecipesAdapter(
    private val onRecipeClick: (MealSummary) -> Unit,
) : ListAdapter<MealSummary, RecipesAdapter.RecipeViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecipeViewHolder {
        val binding = ItemRecipeBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false,
        )
        return RecipeViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RecipeViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    override fun onViewRecycled(holder: RecipeViewHolder) {
        ThumbLoader.clear(holder.binding.imageThumb)
        super.onViewRecycled(holder)
    }

    inner class RecipeViewHolder(
        val binding: ItemRecipeBinding,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(meal: MealSummary) {
            binding.textName.text = meal.name
            ThumbLoader.load(binding.imageThumb, meal.thumbUrl)
            binding.root.setOnClickListener {
                onRecipeClick(meal)
            }
        }
    }

    private companion object DiffCallback : DiffUtil.ItemCallback<MealSummary>() {
        override fun areItemsTheSame(oldItem: MealSummary, newItem: MealSummary): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: MealSummary, newItem: MealSummary): Boolean =
            oldItem == newItem
    }
}
