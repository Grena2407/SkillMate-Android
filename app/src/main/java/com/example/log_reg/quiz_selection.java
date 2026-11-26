package com.example.log_reg;

import android.content.Intent;
import android.content.SharedPreferences; // Import this
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Arrays;

public class quiz_selection extends AppCompatActivity {

    private Button btnQuiz1, btnQuiz2;
    String urlQuiz1 = "https://gist.githubusercontent.com/Sujal1834/852e09ad3c84b7320c4325a444cff44f/raw/db4efecacedca6582294feb3aeeefcae0a55b625/quiz1.json";
    String urlQuiz2 = "https://gist.githubusercontent.com/Sujal1834/397add51e091f0f113e7b33915ac6e1a/raw/91942e8f62372dbfb13a130e94676af71b8aba75/quiz2.json";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz_selection);

        btnQuiz1 = findViewById(R.id.btn_quiz1);
        btnQuiz2 = findViewById(R.id.btn_quiz2);

        btnQuiz1.setOnClickListener(v -> checkAndStartQuiz(urlQuiz1));
        btnQuiz2.setOnClickListener(v -> checkAndStartQuiz(urlQuiz2));
    }

//    private void checkAndStartQuiz(String gistUrl) {
//
//        com.google.firebase.auth.FirebaseUser currentUser = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();
//        String uid = (currentUser != null) ? currentUser.getUid() : "guest";
//
//        // Use the same UNIQUE key structure: UID + Gist URL
//        String uniqueKey = uid + "_" + gistUrl;
//
//        SharedPreferences prefs = getSharedPreferences("QuizResults", MODE_PRIVATE);
//
//        // Check if this specific URL has been completed
//        boolean isCompleted = prefs.getBoolean(uniqueKey + "_completed", false);
//
//        if (isCompleted) {
//            // QUIZ DONE: Go directly to Result Activity
//            int correct = prefs.getInt(uniqueKey + "_correct", 0);
//            int wrong = prefs.getInt(uniqueKey + "_wrong", 0);
//            String reportString = prefs.getString(uniqueKey + "_report", "");
//
//            // Convert the saved string back to ArrayList
//            ArrayList<String> reportList = new ArrayList<>();
//            if (!reportString.isEmpty()) {
//                // Split by the delimiter we used earlier
//                String[] items = reportString.split("\\|\\|\\|");
//                reportList.addAll(Arrays.asList(items));
//            }
//
//            Intent intent = new Intent(quiz_selection.this, quiz_result.class);
//            intent.putExtra("CORRECT", correct);
//            intent.putExtra("WRONG", wrong);
//            intent.putStringArrayListExtra("REPORT", reportList);
//            startActivity(intent);
//        } else {
//            // QUIZ NOT DONE: Start the quiz normally
//            Intent intent = new Intent(quiz_selection.this, quiz.class);
//            intent.putExtra("GIST_URL", gistUrl);
//            startActivity(intent);
//        }
//    }

    private void checkAndStartQuiz(String gistUrl) {
        com.google.firebase.auth.FirebaseUser currentUser = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();

        if (currentUser == null) {
            // Safety check: if no user, just start quiz as guest (or force login)
            Intent intent = new Intent(quiz_selection.this, quiz.class);
            intent.putExtra("GIST_URL", gistUrl);
            startActivity(intent);
            return;
        }

        String uid = currentUser.getUid();
        com.google.firebase.firestore.FirebaseFirestore db = com.google.firebase.firestore.FirebaseFirestore.getInstance();

        // 1. Extract the simple Quiz Name from URL to query it
        // (Must match the logic used in quiz.java when saving)
        String quizName = "Unknown Quiz";
        if (gistUrl.contains("/")) {
            String fileName = gistUrl.substring(gistUrl.lastIndexOf("/") + 1);
            if (fileName.contains(".")) {
                quizName = fileName.substring(0, fileName.lastIndexOf("."));
            } else {
                quizName = fileName;
            }
        }

        // 2. Check Firestore for this quiz in the user's history
        db.collection("users")
                .document(uid)
                .collection("quiz_history")
                .whereEqualTo("quizId", quizName) // Check if this quiz exists
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && !task.getResult().isEmpty()) {
                        // --- QUIZ ALREADY TAKEN ---
                        // Get the first document found (assuming 1 attempt per quiz)
                        com.google.firebase.firestore.DocumentSnapshot doc = task.getResult().getDocuments().get(0);

                        // Retrieve saved data
                        Long scoreLong = doc.getLong("score");
                        Long totalLong = doc.getLong("totalQuestions");

                        int score = (scoreLong != null) ? scoreLong.intValue() : 0;
                        int total = (totalLong != null) ? totalLong.intValue() : 0;
                        int wrong = total - score;

                        // Note: Storing the full Q&A report in Firestore is expensive/complex.
                        // If you need the detailed report, you'd usually just show the score
                        // or re-download the questions. For now, we'll show a summary message.
                        ArrayList<String> reportList = new ArrayList<>();
                        reportList.add("You have already completed this quiz.");
                        reportList.add("Previous Score: " + score + " / " + total);

                        // Go to Result Activity
                        Intent intent = new Intent(quiz_selection.this, quiz_result.class);
                        intent.putExtra("CORRECT", score);
                        intent.putExtra("WRONG", wrong);
                        intent.putStringArrayListExtra("REPORT", reportList);
                        startActivity(intent);

                    } else {
                        // --- QUIZ NOT TAKEN YET ---
                        Intent intent = new Intent(quiz_selection.this, quiz.class);
                        intent.putExtra("GIST_URL", gistUrl);
                        startActivity(intent);
                    }
                })
                .addOnFailureListener(e -> {
                    // If network fails, maybe let them take it or show error
                    android.widget.Toast.makeText(this, "Error checking history", android.widget.Toast.LENGTH_SHORT).show();
                });
    }

}
