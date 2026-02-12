package com.example.cookbook.presentation;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.cookbook.R;
import com.example.cookbook.business.Handler;
import com.example.cookbook.models.Recipe;
import com.example.cookbook.persistence.RecipeDataAccess;
import com.example.cookbook.persistence.StubPersistance;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private Handler handler; // Declare Handler

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Setup system-level features first
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);

        // Inflate the layout
        setContentView(R.layout.activity_main);

        // Initialize the Handler
        RecipeDataAccess db = new StubPersistance();
        handler = new Handler(db);

        // Populate the list
        LinearLayout container = findViewById(R.id.recipeListContainer);

        // Ensure the ID exists and Handler is ready
        if (container != null && handler != null) {
            loadRecipes(container);
        }

        // Apply Window Insets (Your existing code)
        android.view.View mainView = findViewById(R.id.main);
        if (mainView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        }

        // The Add Recipe Button (Plus)
        findViewById(R.id.fab_add).setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, UnderConstructionActivity.class);
            startActivity(intent);
        });

        // The Search by Tag Button
        findViewById(R.id.btn_search_tag).setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, UnderConstructionActivity.class);
            startActivity(intent);
        });
    }

    private void loadRecipes(LinearLayout container) {
        List<Recipe> recipes = handler.getAllRecipes();

        for (Recipe recipe : recipes) {
            Button recipeBtn = new Button(this);
            recipeBtn.setText(recipe.getName());

            recipeBtn.setBackgroundResource(R.drawable.recipe_button_selector);
            recipeBtn.setTextColor(Color.BLACK);
            recipeBtn.setTextSize(20);
            recipeBtn.setPadding(20, 20, 20, 20);
            recipeBtn.setTypeface(recipeBtn.getTypeface(), android.graphics.Typeface.BOLD);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(0, 0, 0, 30);
            recipeBtn.setLayoutParams(params);

            // Add click listener:
            recipeBtn.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, RecipeDetailActivity.class); // Create the Intent (From here -> To RecipeDetailActivity)
                intent.putExtra("RECIPE_ID", recipe.getId()); // Pass the ID of the recipe so the next page knows what to load
                startActivity(intent); // Start the new page
            });

            container.addView(recipeBtn);
        }
    }
}