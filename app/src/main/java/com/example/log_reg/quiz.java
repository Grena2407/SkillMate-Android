package com.example.log_reg;

import android.content.Intent;
import android.os.Bundle;
import android.text.Html;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest; // Changed to JsonArrayRequest for Gist
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class quiz extends AppCompatActivity {

    private TextView tvQuestion, tvQuestionNumber;
    private RadioGroup radioGroup;
    private RadioButton rb1, rb2, rb3, rb4;
    private Button btnNext, btnPrev, btnSubmit;

    private List<QuestionModel> questionList = new ArrayList<>();
    private int currentQuestionIndex = 0;
    private int[] userAnswers;

    // Variable to hold the passed URL
    private String gistUrl;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        // 1. GET THE URL PASSED FROM QUIZ SELECTION ACTIVITY
        gistUrl = getIntent().getStringExtra("GIST_URL");

        // Fallback if no URL was passed (Safety check)
        if (gistUrl == null || gistUrl.isEmpty()) {
            Toast.makeText(this, "Error: No Quiz URL found", Toast.LENGTH_SHORT).show();
            finish(); // Close activity
            return;
        }

        // Init Views
        tvQuestion = findViewById(R.id.tv_quiz_question);
        tvQuestionNumber = findViewById(R.id.tv_question_number);
        radioGroup = findViewById(R.id.radio_group);
        rb1 = findViewById(R.id.radio_option1);
        rb2 = findViewById(R.id.radio_option2);
        rb3 = findViewById(R.id.radio_option3);
        rb4 = findViewById(R.id.radio_option4);
        btnNext = findViewById(R.id.btn_next);
        btnPrev = findViewById(R.id.btn_previous);
        btnSubmit = findViewById(R.id.btn_submit_quiz);

        // Fetch questions using the passed URL
        fetchQuizQuestions();

        // Listeners
        btnNext.setOnClickListener(v -> {
            saveAnswer();
            if (currentQuestionIndex < questionList.size() - 1) {
                currentQuestionIndex++;
                loadQuestion();
            }
        });

        btnPrev.setOnClickListener(v -> {
            saveAnswer();
            if (currentQuestionIndex > 0) {
                currentQuestionIndex--;
                loadQuestion();
            }
        });

        btnSubmit.setOnClickListener(v -> {
            saveAnswer();
            submitQuiz();
        });
    }

    private void fetchQuizQuestions() {
        // Use JsonArrayRequest because Gist usually returns a raw Array [ {}, {} ]
        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, gistUrl, null,
                response -> {
                    try {
                        questionList.clear();

                        for (int i = 0; i < response.length(); i++) {
                            JSONObject obj = response.getJSONObject(i);

                            // Parse fields based on your Gist JSON structure
                            String qText = obj.getString("question");
                            String correct = obj.getString("correct_answer");
                            String description = obj.optString("description", "");
                            JSONArray optionsArr = obj.getJSONArray("options");
                            List<String> options = new ArrayList<>();

                            for (int j = 0; j < optionsArr.length(); j++) {
                                options.add(optionsArr.getString(j));
                            }

                            // Optional: Shuffle if you want random order for options
                            // Collections.shuffle(options);

                            questionList.add(new QuestionModel(qText, options,description, correct));
                        }

                        // Initialize answer array
                        userAnswers = new int[questionList.size()];
                        for(int i=0; i<userAnswers.length; i++) userAnswers[i] = -1;

                        loadQuestion();

                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "JSON Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Failed to load quiz", Toast.LENGTH_SHORT).show()
        );

        Volley.newRequestQueue(this).add(request);
    }

    // ... (The rest of your methods: loadQuestion, saveAnswer, submitQuiz stay the same) ...

    private void loadQuestion() {
        if (currentQuestionIndex == 0) btnPrev.setVisibility(View.GONE);
        else btnPrev.setVisibility(View.VISIBLE);

        if (currentQuestionIndex == questionList.size() - 1) {
            btnNext.setVisibility(View.GONE);
            btnSubmit.setVisibility(View.VISIBLE);
        } else {
            btnNext.setVisibility(View.VISIBLE);
            btnSubmit.setVisibility(View.GONE);
        }

        tvQuestionNumber.setText("Question " + (currentQuestionIndex + 1) + "/" + questionList.size());

        QuestionModel q = questionList.get(currentQuestionIndex);
        tvQuestion.setText(q.getQuestion());
        rb1.setText(q.getOptions().get(0));
        rb2.setText(q.getOptions().get(1));
        rb3.setText(q.getOptions().get(2));
        rb4.setText(q.getOptions().get(3));

        radioGroup.clearCheck();
        int selectedIndex = userAnswers[currentQuestionIndex];
        if (selectedIndex != -1) {
            ((RadioButton) radioGroup.getChildAt(selectedIndex)).setChecked(true);
        }
    }

    private void saveAnswer() {
        int selectedId = radioGroup.getCheckedRadioButtonId();
        if (selectedId != -1) {
            View radioButton = radioGroup.findViewById(selectedId);
            int idx = radioGroup.indexOfChild(radioButton);
            userAnswers[currentQuestionIndex] = idx;
        }
    }

    private void submitQuiz() {
        int correctCount = 0;
        int wrongCount = 0;
        ArrayList<String> reportList = new ArrayList<>();

        for (int i = 0; i < questionList.size(); i++) {
            QuestionModel q = questionList.get(i);
            String userSelectedAns = "";
            if (userAnswers[i] != -1) {
                userSelectedAns = q.getOptions().get(userAnswers[i]);
            } else {
                userSelectedAns = "Not Answered";
            }

            boolean isCorrect = userSelectedAns.equals(q.getCorrectAnswer());
            if (isCorrect) correctCount++;
            else wrongCount++;

            reportList.add("Q" + (i+1) + ": " + (isCorrect ? "Correct" : "Wrong") +
                    "\nYour Ans: " + userSelectedAns +
                    "\nCorrect: " + q.getCorrectAnswer());
        }

//        // --- NEW CODE: SAVE RESULT TO SHARED PREFERENCES ---// We use the gistUrl as the unique key to identify which quiz was taken
//        com.google.firebase.auth.FirebaseUser currentUser = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();
//        String uid = (currentUser != null) ? currentUser.getUid() : "guest";
//
//        android.content.SharedPreferences prefs = getSharedPreferences("QuizResults", MODE_PRIVATE);
//        android.content.SharedPreferences.Editor editor = prefs.edit();
//
//        String uniqueKey = uid + "_" + gistUrl;
//
//        // Save a flag saying this quiz is done
//        editor.putBoolean(uniqueKey + "_completed", true);
//        editor.putInt(uniqueKey + "_correct", correctCount);
//        editor.putInt(uniqueKey + "_wrong", wrongCount);
//
//        // Saving the ArrayList report is tricky in Prefs, so we join it into one big string
//        // separated by a special delimiter (like "|||")
//        StringBuilder sb = new StringBuilder();
//        for (String s : reportList) {
//            sb.append(s).append("|||");
//        }
//        editor.putString(uniqueKey + "_report", sb.toString());
//
//        editor.apply();
//        // --- END NEW CODE ---
        // --- NEW CODE: SAVE QUIZ HISTORY TO FIRESTORE ---
        com.google.firebase.auth.FirebaseUser currentUser = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();

        if (currentUser != null) {
            String userId = currentUser.getUid();
            com.google.firebase.firestore.FirebaseFirestore db = com.google.firebase.firestore.FirebaseFirestore.getInstance();

            // 1. Generate a clean Quiz ID/Name from the URL
            // Example: "quiz1.json" -> "quiz1"
            String quizName = "Unknown Quiz";
            if (gistUrl.contains("/")) {
                String fileName = gistUrl.substring(gistUrl.lastIndexOf("/") + 1);
                if (fileName.contains(".")) {
                    quizName = fileName.substring(0, fileName.lastIndexOf("."));
                } else {
                    quizName = fileName;
                }
            }

            // 2. Create map for History (Sub-collection)
            java.util.Map<String, Object> quizResult = new java.util.HashMap<>();
            quizResult.put("quizId", quizName); // Storing simple name instead of URL
            quizResult.put("score", correctCount);
            quizResult.put("totalQuestions", questionList.size());
            quizResult.put("timestamp", new java.util.Date());

            // Save to History Sub-collection
            db.collection("users").document(userId).collection("quiz_history")
                    .add(quizResult);

            // 3. AGGREGATE SCORING (Main User Document)
            // We increment 'quizzesTaken' by 1
            // We increment 'totalScore' by the correctCount of this quiz
            // We increment 'totalPossibleScore' by the total questions of this quiz
            java.util.Map<String, Object> updates = new java.util.HashMap<>();
            updates.put("quizzesTaken", com.google.firebase.firestore.FieldValue.increment(1));
            updates.put("totalScore", com.google.firebase.firestore.FieldValue.increment(correctCount));
            updates.put("totalPossibleScore", com.google.firebase.firestore.FieldValue.increment(questionList.size()));

            db.collection("users").document(userId)
                    .update(updates)
                    .addOnFailureListener(e -> {
                        // If document doesn't exist or fields are missing, set initial values
                        // Note: This fallback is simple; for production, SetOptions.merge() is better
                        db.collection("users").document(userId).set(updates, com.google.firebase.firestore.SetOptions.merge());
                    });
        }
        // --- END FIRESTORE CODE ---




        Intent intent = new Intent(this, quiz_result.class);
        intent.putExtra("CORRECT", correctCount);
        intent.putExtra("WRONG", wrongCount);
        intent.putStringArrayListExtra("REPORT", reportList);
        startActivity(intent);
        finish();
    }
}

