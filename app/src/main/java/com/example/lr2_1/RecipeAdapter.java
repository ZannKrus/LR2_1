package com.example.lr2_1;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class RecipeAdapter extends RecyclerView.Adapter<RecipeAdapter.ViewHolder> {
    private List<Recipe> recipes;

    public RecipeAdapter(List<Recipe> recipes) {
        this.recipes = recipes;
    }

    public void setRecipes(List<Recipe> recipes) {
        this.recipes = recipes;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_recipe, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Recipe recipe = recipes.get(position);
        Context context = holder.itemView.getContext();

        holder.title.setText(context.getString(recipe.nameResId));
        holder.ingredients.setText(context.getString(recipe.ingredientsResId));
        holder.steps.setText(context.getString(recipe.stepsResId));

        holder.labelIngredients.setText(context.getString(R.string.ingredients_label));
        holder.labelSteps.setText(context.getString(R.string.steps_label));
    }

    @Override
    public int getItemCount() { return recipes.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView title, ingredients, steps, labelIngredients, labelSteps;
        public ViewHolder(View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.textTitle);
            ingredients = itemView.findViewById(R.id.textIngredients);
            steps = itemView.findViewById(R.id.textSteps);
            labelIngredients = itemView.findViewById(R.id.labelIngredients);
            labelSteps = itemView.findViewById(R.id.labelSteps);
        }
    }
}