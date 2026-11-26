package com.example.log_reg;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class quiz_result extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz_result);

        TextView tvScore = findViewById(R.id.tv_score);
        ListView lvReport = findViewById(R.id.lv_report);

        int correct = getIntent().getIntExtra("CORRECT", 0);
        int wrong = getIntent().getIntExtra("WRONG", 0);
        ArrayList<String> report = getIntent().getStringArrayListExtra("REPORT");

        tvScore.setText("Final Score: " + correct + " / " + (correct + wrong));

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, report);
        lvReport.setAdapter(adapter);
    }
}
