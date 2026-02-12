package com.example.cookbook.presentation;

import android.os.Bundle;
import android.widget.ImageButton;
import androidx.appcompat.app.AppCompatActivity;
import com.example.cookbook.R;

public class UnderConstructionActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_under_construction);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        ImageButton backBtn = findViewById(R.id.btn_back_placeholder);
        backBtn.setOnClickListener(v -> finish());
    }
}