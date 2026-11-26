package com.example.log_reg;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class activity_correct_answer extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_correct_answer);

        TextView tvCongrats = findViewById(R.id.tv_congrats_message);
        Button btnBack = findViewById(R.id.btn_back_to_list);

        String questionTitle = getIntent().getStringExtra("QUESTION_TITLE");
        tvCongrats.setText("Congratulations!\nYou correctly solved:\n'" + questionTitle + "'");

        btnBack.setOnClickListener(v -> {
            finish(); // Closes this screen and goes back to the question list
        });
    }
}
