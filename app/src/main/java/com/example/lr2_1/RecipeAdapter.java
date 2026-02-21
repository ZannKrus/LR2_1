package com.example.lr2_1;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import android.media.MediaPlayer;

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
        holder.labelIngredients.setText(context.getString(R.string.ingredients_label));

        holder.itemView.setOnClickListener(v -> {
            MediaPlayer transitionPlayer = MediaPlayer.create(context, R.raw.transition_sound);
            if (transitionPlayer != null) {
                transitionPlayer.setOnCompletionListener(MediaPlayer::release);
                transitionPlayer.start();
            }

            Intent intent = new Intent(context, RecipeDetailActivity.class);
            intent.putExtra("RECIPE_ID", recipe.id); // Передаем ID
            intent.putExtra("TITLE_ID", recipe.nameResId);
            intent.putExtra("INGREDIENTS_ID", recipe.ingredientsResId);
            intent.putExtra("STEPS_ID", recipe.stepsResId);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() { return recipes.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView title, ingredients, labelIngredients;

        public ViewHolder(View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.textTitle);
            ingredients = itemView.findViewById(R.id.textIngredients);
            labelIngredients = itemView.findViewById(R.id.labelIngredients);
        }
    }
}