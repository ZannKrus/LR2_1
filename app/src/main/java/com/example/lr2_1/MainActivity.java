package com.example.lr2_1;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import android.media.MediaPlayer;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private RecipeAdapter adapter;
    private List<Recipe> allRecipes;
    private String currentCategory = "all";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LocaleHelper.setLocale(this, LocaleHelper.getLanguage(this));
        setContentView(R.layout.activity_main);

        MediaPlayer startupPlayer = MediaPlayer.create(this, R.raw.startup_sound);
        if (startupPlayer != null) {
            startupPlayer.setOnCompletionListener(MediaPlayer::release);
            startupPlayer.start();
        }

        allRecipes = new ArrayList<>();
        allRecipes.add(new Recipe("dish1", R.string.dish1_name, R.string.dish1_ingredients, R.string.dish1_steps, "breakfast"));
        allRecipes.add(new Recipe("dish2", R.string.dish2_name, R.string.dish2_ingredients, R.string.dish2_steps, "lunch"));
        allRecipes.add(new Recipe("dish3", R.string.dish3_name, R.string.dish3_ingredients, R.string.dish3_steps, "dinner"));

        recyclerView = findViewById(R.id.recyclerViewRecipes);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RecipeAdapter(allRecipes);
        recyclerView.setAdapter(adapter);

        setupLanguageButtons();
        setupFilterButtons();

        updateUIStrings();
    }

    private void setupLanguageButtons() {
        findViewById(R.id.btnLangRu).setOnClickListener(v -> changeLanguage("ru"));
        findViewById(R.id.btnLangEn).setOnClickListener(v -> changeLanguage("en"));
        findViewById(R.id.btnLangDe).setOnClickListener(v -> changeLanguage("de"));
    }

    private void changeLanguage(String langCode) {
        LocaleHelper.setLocale(this, langCode);
        updateUIStrings();
        adapter.notifyDataSetChanged();
    }

    private void updateUIStrings() {
        setTitle(R.string.app_name);

        ((Button) findViewById(R.id.btnFilterAll)).setText(R.string.filter_all);
        ((Button) findViewById(R.id.btnFilterBreakfast)).setText(R.string.filter_breakfast);
        ((Button) findViewById(R.id.btnFilterLunch)).setText(R.string.filter_lunch);
        ((Button) findViewById(R.id.btnFilterDinner)).setText(R.string.filter_dinner);

        ((TextView) findViewById(R.id.studentInfo)).setText(R.string.student_info);
    }

    private void setupFilterButtons() {
        findViewById(R.id.btnFilterAll).setOnClickListener(v -> filterRecipes("all"));
        findViewById(R.id.btnFilterBreakfast).setOnClickListener(v -> filterRecipes("breakfast"));
        findViewById(R.id.btnFilterLunch).setOnClickListener(v -> filterRecipes("lunch"));
        findViewById(R.id.btnFilterDinner).setOnClickListener(v -> filterRecipes("dinner"));
    }

    private void filterRecipes(String category) {
        currentCategory = category;
        List<Recipe> filtered = new ArrayList<>();

        if (category.equals("all")) {
            filtered.addAll(allRecipes);
        } else {
            for (Recipe r : allRecipes) {
                if (r.category.equals(category)) filtered.add(r);
            }
        }
        adapter.setRecipes(filtered);
    }
}