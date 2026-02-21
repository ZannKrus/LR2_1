package com.example.lr2_1;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class RecipeDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LocaleHelper.setLocale(this, LocaleHelper.getLanguage(this));

        setContentView(R.layout.activity_recipe_detail);

        int titleId = getIntent().getIntExtra("TITLE_ID", 0);
        int ingredientsId = getIntent().getIntExtra("INGREDIENTS_ID", 0);
        int stepsId = getIntent().getIntExtra("STEPS_ID", 0);

        TextView title = findViewById(R.id.detailTitle);
        TextView ingredients = findViewById(R.id.detailIngredients);
        TextView steps = findViewById(R.id.detailSteps);
        TextView labelIngredients = findViewById(R.id.detailLabelIngredients);
        TextView labelSteps = findViewById(R.id.detailLabelSteps);
        Button btnBack = findViewById(R.id.btnBack);

        if (titleId != 0) title.setText(titleId);
        if (ingredientsId != 0) ingredients.setText(ingredientsId);
        if (stepsId != 0) steps.setText(stepsId);

        labelIngredients.setText(R.string.ingredients_label);
        labelSteps.setText(R.string.steps_label);

        btnBack.setOnClickListener(v -> finish());
    }
}