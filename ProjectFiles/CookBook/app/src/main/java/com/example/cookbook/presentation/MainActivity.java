package com.example.cookbook.presentation;
import android.os.Bundle;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.widget.EditText;
import com.example.cookbook.R;

public class MainActivity extends AppCompatActivity
{
    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        // 1. Setup system-level features first
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);

        // 2. Inflate the layout
        setContentView(R.layout.activity_main);

        // 3. Find views and set listeners
        // Ensure android:id="@+id/main" exists in your XML root!
        android.view.View mainView = findViewById(R.id.main);

        if (mainView != null)
        {
            ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) ->
            {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        }
    }
}