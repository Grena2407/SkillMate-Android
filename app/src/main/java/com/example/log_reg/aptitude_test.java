// Aptitude Test Activity
package com.example.log_reg;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class aptitude_test extends AppCompatActivity {

    private TextView textQuestion, textCorrectAnswer, textDescription;
    private Button btnOption1, btnOption2, btnOption3, btnOption4;
    private Button btnNextQuestion;
    private LinearLayout layoutDescription;

    private String currentCorrectAnswer;
    private RequestQueue requestQueue;

    private final List<JSONObject> allQuestions = new ArrayList<>();
    private int currentQuestionIndex = 0;
    private final String myJsonUrl = "https://gist.githubusercontent.com/Sujal1834/f9ef7426d83c44e36f5124a051086e8c/raw/d2b905481019c199d7a6e7014e318da2ced60a8a/questions.json";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_aptitude_test);

        textQuestion = findViewById(R.id.text_question);
        textCorrectAnswer = findViewById(R.id.text_correct_answer);
        textDescription = findViewById(R.id.text_description);

        btnOption1 = findViewById(R.id.btn_option1);
        btnOption2 = findViewById(R.id.btn_option2);
        btnOption3 = findViewById(R.id.btn_option3);
        btnOption4 = findViewById(R.id.btn_option4);

        btnNextQuestion = findViewById(R.id.btn_next_question);
        layoutDescription = findViewById(R.id.layout_description);

        requestQueue = Volley.newRequestQueue(this);

        fetchQuestion(); 

        View.OnClickListener optionListener = v -> checkAnswer((Button) v);

        btnOption1.setOnClickListener(optionListener);
        btnOption2.setOnClickListener(optionListener);
        btnOption3.setOnClickListener(optionListener);
        btnOption4.setOnClickListener(optionListener);

        btnNextQuestion.setOnClickListener(v -> {
            resetUI();
            fetchQuestion();
        });
    }

    private void fetchQuestion() {
        if (!allQuestions.isEmpty()) {
            showNextLocalQuestion();
            return;
        }

        textQuestion.setText("Loading questions...");
        setOptionsEnabled(false);

        JsonArrayRequest jsonArrayRequest = new JsonArrayRequest(
                Request.Method.GET, myJsonUrl, null,
                response -> {
                    try {
                        allQuestions.clear();
                        String targetCategory = getIntent().getStringExtra("CATEGORY_ID"); 
                        if (targetCategory == null) targetCategory = "19";

                        for (int i = 0; i < response.length(); i++) {
                            JSONObject q = response.getJSONObject(i);
                            if (q.getString("category").equals(targetCategory)) {
                                allQuestions.add(q);
                            }
                        }

                        Collections.shuffle(allQuestions);

                        if (!allQuestions.isEmpty()) {
                            showNextLocalQuestion();
                        } else {
                            textQuestion.setText("No questions found for this category.");
                        }

                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> textQuestion.setText("Failed to load data.")
        );
        requestQueue.add(jsonArrayRequest);
    }

    private void showNextLocalQuestion() {
        if (currentQuestionIndex >= allQuestions.size()) {
            currentQuestionIndex = 0; 
        }

        try {
            JSONObject q = allQuestions.get(currentQuestionIndex);
            textQuestion.setText(q.getString("question"));
            currentCorrectAnswer = q.getString("correct_answer");
            JSONArray opts = q.getJSONArray("options");

            btnOption1.setText(opts.getString(0));
            btnOption2.setText(opts.getString(1));
            btnOption3.setText(opts.getString(2));
            btnOption4.setText(opts.getString(3));

            textDescription.setText(q.getString("description"));
            setOptionsEnabled(true);
            currentQuestionIndex++; 

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void checkAnswer(Button selectedButton) {
        String selectedAnswer = selectedButton.getText().toString();

        if (selectedAnswer.equals(currentCorrectAnswer)) {
            selectedButton.setBackgroundColor(Color.GREEN);
            Toast.makeText(this, "Correct!", Toast.LENGTH_SHORT).show();
        } else {
            selectedButton.setBackgroundColor(Color.RED);
            Toast.makeText(this, "Wrong Answer", Toast.LENGTH_SHORT).show();
            highlightCorrectAnswer();
        }
        showSolution();
    }

    private void highlightCorrectAnswer() {
        if (btnOption1.getText().toString().equals(currentCorrectAnswer)) btnOption1.setBackgroundColor(Color.GREEN);
        if (btnOption2.getText().toString().equals(currentCorrectAnswer)) btnOption2.setBackgroundColor(Color.GREEN);
        if (btnOption3.getText().toString().equals(currentCorrectAnswer)) btnOption3.setBackgroundColor(Color.GREEN);
        if (btnOption4.getText().toString().equals(currentCorrectAnswer)) btnOption4.setBackgroundColor(Color.GREEN);
    }

    private void showSolution() {
        layoutDescription.setVisibility(View.VISIBLE);
        textCorrectAnswer.setText("Correct Answer: " + currentCorrectAnswer);
        highlightCorrectAnswer();
    }

    private void resetUI() {
        layoutDescription.setVisibility(View.GONE);
        int defaultColor = Color.parseColor("#E0E0E0");
        btnOption1.setBackgroundColor(defaultColor);
        btnOption2.setBackgroundColor(defaultColor);
        btnOption3.setBackgroundColor(defaultColor);
        btnOption4.setBackgroundColor(defaultColor);
    }

    private void setOptionsEnabled(boolean enabled) {
        btnOption1.setEnabled(enabled);
        btnOption2.setEnabled(enabled);
        btnOption3.setEnabled(enabled);
        btnOption4.setEnabled(enabled);
    }
}
