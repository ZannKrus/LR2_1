package com.example.lr2_1;

public class Recipe {
    int nameResId;
    int ingredientsResId;
    int stepsResId;
    String category;

    public Recipe(int nameResId, int ingredientsResId, int stepsResId, String category) {
        this.nameResId = nameResId;
        this.ingredientsResId = ingredientsResId;
        this.stepsResId = stepsResId;
        this.category = category;
    }
}