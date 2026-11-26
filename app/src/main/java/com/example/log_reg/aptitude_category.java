package com.example.log_reg;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class aptitude_category extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_aptitude_category);

        setupButton(R.id.btn_verbal, "20");    // Category 20 is Myth/Verbal-like in OpenTDB
        setupButton(R.id.btn_technical, "18"); // Category 18 is Computers
        setupButton(R.id.btn_logical, "9");    // Category 9 is General Knowledge/Logical
        setupButton(R.id.btn_numerical, "19"); // Category 19 is Mathematics
    }

    private void setupButton(int btnId, String categoryId) {
        Button btn = findViewById(btnId);
        btn.setOnClickListener(v -> {
            Intent intent = new Intent(aptitude_category.this, aptitude_test.class);
            // Pass the selected category ID to the next activity
            intent.putExtra("CATEGORY_ID", categoryId);
            startActivity(intent);
        });
    }
}
