package com.example.cookbook.presentation.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.cookbook.R;
import com.example.cookbook.models.Recipe;
import java.util.ArrayList;
import java.util.List;

public class RecipeAdapter extends RecyclerView.Adapter<RecipeAdapter.RecipeViewHolder> {

    private List<Recipe> recipes = new ArrayList<>();
    private final OnRecipeClickListener listener;

    // Interface to handle clicks back in the Activity/Controller
    public interface OnRecipeClickListener {
        void onRecipeClick(int recipeId);
    }

    public RecipeAdapter(OnRecipeClickListener listener) {
        this.listener = listener;
    }

    public void setRecipes(List<Recipe> newRecipes) {
        this.recipes = (newRecipes != null) ? new ArrayList<>(newRecipes) : new ArrayList<>();
        notifyDataSetChanged(); // Refreshes the list efficiently
    }

    @NonNull
    @Override
    public RecipeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate the XML layout we created
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_recipe, parent, false);
        return new RecipeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecipeViewHolder holder, int position) {
        Recipe recipe = recipes.get(position);
        holder.bind(recipe, listener);
    }

    @Override
    public int getItemCount() {
        return recipes.size();
    }

    // ViewHolder holds references to the views to avoid repeated findViewById calls
    static class RecipeViewHolder extends RecyclerView.ViewHolder {
        private final TextView name, prepTime, servings;

        public RecipeViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.tv_recipe_name);
            prepTime = itemView.findViewById(R.id.tv_prep_time);
            servings = itemView.findViewById(R.id.tv_servings);
        }

        public void bind(Recipe recipe, OnRecipeClickListener listener) {
            name.setText(recipe.getName());
            prepTime.setText("Prep: " + recipe.getCookingTime() + " mins");
            servings.setText("Serves " + recipe.getServings());

            itemView.setOnClickListener(v -> listener.onRecipeClick(recipe.getId()));
        }
    }
}
