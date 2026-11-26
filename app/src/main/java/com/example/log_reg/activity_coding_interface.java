package com.example.log_reg;

import android.app.AlertDialog;import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import com.google.gson.Gson;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FieldValue;

import java.util.HashMap;
import java.util.Map;

public class activity_coding_interface extends AppCompatActivity {

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private CodingQuestion question;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_coding_interface);

        // Initialize Firebase
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        // Get question data from Intent
        String questionJson = getIntent().getStringExtra("QUESTION_JSON");
        question = new Gson().fromJson(questionJson, CodingQuestion.class);

        // Initialize views
        TextView tvTitle = findViewById(R.id.tv_coding_title);
        TextView tvDescription = findViewById(R.id.tv_coding_description);
        EditText etCode = findViewById(R.id.et_code_editor);
        Button btnSubmit = findViewById(R.id.btn_submit_code);

        // Set data to views
        tvTitle.setText(question.getTitle());
        tvDescription.setText(question.getDescription());

        // Submit button logic
        btnSubmit.setOnClickListener(v -> {
            String userCode = etCode.getText().toString();
            String sampleSolution = question.getSampleSolution();

            // Simple check: ignore whitespace, new lines, and case
            String simplifiedUserCode = userCode.replaceAll("\\s+", "").toLowerCase();
            String simplifiedSolution = sampleSolution.replaceAll("\\s+", "").toLowerCase();

            if (simplifiedUserCode.equals(simplifiedSolution)) {
                // --- CODE IS "CORRECT" ---
                markQuestionAsSolved();
            } else {
                // --- CODE IS "INCORRECT" ---
                new AlertDialog.Builder(this)
                        .setTitle("Incorrect")
                        .setMessage("Your code doesn't match the sample solution. Here's a hint to help you:\n\n" + question.getHint())
                        .setPositiveButton("Try Again", null)
//                        .setNeutralButton("Show Solution", (dialog, which) -> {
//                            new AlertDialog.Builder(activity_coding_interface.this)
//                                    .setTitle("Sample Solution")
//                                    .setMessage(question.getSampleSolution())
//                                    .setPositiveButton("Got it", null)
//                                    .show();
//                        })
                        .show();
            }
        });
    }

    private void markQuestionAsSolved() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "You must be logged in to save progress.", Toast.LENGTH_SHORT).show();
            return;
        }
        String userId = currentUser.getUid();

        // 1. Mark this specific question as solved for the user
        // We use the question title as a simple, readable document ID
        String questionId = question.getTitle().replaceAll("\\s+", ""); // e.g., "TwoSum"
        Map<String, Object> solvedData = new HashMap<>();
        solvedData.put("solved", true);

        db.collection("users").document(userId)
                .collection("solved_questions").document(questionId)
                .set(solvedData)
                .addOnSuccessListener(aVoid -> {
                    // 2. Increment the user's total solve count based on difficulty
                    incrementSolveCount(userId, question.getDifficulty());
                })
                .addOnFailureListener(e -> Toast.makeText(activity_coding_interface.this, "Failed to save progress.", Toast.LENGTH_SHORT).show());
    }

    private void incrementSolveCount(String userId, String difficulty) {
        String fieldToIncrement;
        switch (difficulty.toLowerCase()) {
            case "medium":
                fieldToIncrement = "mediumSolved";
                break;
            case "hard":
                fieldToIncrement = "hardSolved";
                break;
            default: // "easy"
                fieldToIncrement = "easySolved";
                break;
        }

        // Use FieldValue.increment() to safely update the counters
        db.collection("users").document(userId)
                .update(fieldToIncrement, FieldValue.increment(1),
                        "totalSolved", FieldValue.increment(1))
                .addOnSuccessListener(aVoid -> {
                    // 3. After all saving is done, show the "Correct Answer" screen
                    Intent intent = new Intent(activity_coding_interface.this, activity_correct_answer.class);
                    intent.putExtra("QUESTION_TITLE", question.getTitle());
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    // If the fields don't exist, this will fail. We need to create them.
                    // This is a simple fallback for the first time.
                    Map<String, Object> initialCounts = new HashMap<>();
                    initialCounts.put(fieldToIncrement, 1);
                    initialCounts.put("totalSolved", 1);
                    db.collection("users").document(userId).set(initialCounts, com.google.firebase.firestore.SetOptions.merge())
                            .addOnSuccessListener(aVoid2 -> {
                                Intent intent = new Intent(activity_coding_interface.this, activity_correct_answer.class);
                                intent.putExtra("QUESTION_TITLE", question.getTitle());
                                startActivity(intent);
                                finish();
                            });
                });
    }
}
