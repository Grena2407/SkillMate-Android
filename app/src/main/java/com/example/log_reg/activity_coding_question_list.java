package com.example.log_reg;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class activity_coding_question_list extends AppCompatActivity {

    private RecyclerView recyclerView;
    private CodingQuestionAdapter adapter;
    private List<CodingQuestion> questionList;
    private Set<String> solvedQuestionIds = new HashSet<>(); // Use a Set for fast lookups
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    private String gistUrl = "https://gist.githubusercontent.com/Sujal1834/92ff1cc67bd080f0ced49ffc6e194539/raw/93a6df4a1d614eb6c0723e3842b5b87a84f4a182/code_question.json";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_coding_question_list);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        recyclerView = findViewById(R.id.recycler_view_coding);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        questionList = new ArrayList<>();
        // Pass the empty set of solved IDs to the adapter initially
        adapter = new CodingQuestionAdapter(this, questionList, solvedQuestionIds);
        recyclerView.setAdapter(adapter);

        // Don't fetch questions immediately, wait until we have the user's solved list
    }

    @Override
    protected void onStart() {
        super.onStart();
        // Fetch data every time the screen is shown to get the latest progress
        fetchUserSolvedQuestions();
    }

    private void fetchUserSolvedQuestions() {
        if (mAuth.getCurrentUser() == null) {
            // If user is not logged in, just fetch all questions without checking progress
            fetchQuestionsFromGist();
            return;
        }

        String userId = mAuth.getCurrentUser().getUid();
        db.collection("users").document(userId).collection("solved_questions")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    solvedQuestionIds.clear();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        // The document ID is the question ID (e.g., "TwoSum")
                        solvedQuestionIds.add(document.getId());
                    }
                    // After we know which questions are solved, fetch the main list
                    fetchQuestionsFromGist();
                })
                .addOnFailureListener(e -> {
                    // On failure, just proceed without solved data
                    fetchQuestionsFromGist();
                });
    }

    private void fetchQuestionsFromGist() {
        StringRequest stringRequest = new StringRequest(Request.Method.GET, gistUrl,
                response -> {
                    Gson gson = new Gson();
                    Type listType = new TypeToken<ArrayList<CodingQuestion>>(){}.getType();
                    List<CodingQuestion> parsedList = gson.fromJson(response, listType);

                    if (parsedList != null) {
                        questionList.clear();
                        questionList.addAll(parsedList);
                        // Update the adapter with both the full list and the solved list
                        adapter.setSolvedQuestionIds(solvedQuestionIds);
                        adapter.notifyDataSetChanged();
                    }
                },
                error -> Toast.makeText(this, "Failed to load questions.", Toast.LENGTH_LONG).show()
        );

        Volley.newRequestQueue(this).add(stringRequest);
    }
}
