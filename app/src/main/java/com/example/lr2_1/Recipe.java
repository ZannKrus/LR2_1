package com.example.lr2_1;

public class Recipe {
    String id; // "dish1", "dish2" и т.д.
    int nameResId;
    int ingredientsResId;
    int stepsResId;
    String category;

    public Recipe(String id, int nameResId, int ingredientsResId, int stepsResId, String category) {
        this.id = id;
        this.nameResId = nameResId;
        this.ingredientsResId = ingredientsResId;
        this.stepsResId = stepsResId;
        this.category = category;
    }
}