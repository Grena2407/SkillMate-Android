package com.example.log_reg;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class all_users extends AppCompatActivity {

    private static final String TAG = "AllUsersActivity";
    private RecyclerView recyclerView;
    private UserAdapter userAdapter;
    private List<User> userList;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_all_users);

        db = FirebaseFirestore.getInstance();
        recyclerView = findViewById(R.id.recyclerView_users);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        userList = new ArrayList<>();
        userAdapter = new UserAdapter(userList);
        recyclerView.setAdapter(userAdapter);

        fetchAllUsers();
    }

    private void fetchAllUsers() {
        db.collection("users")
                .get() // This is the 'get' method for all documents in a collection
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        if (task.getResult().isEmpty()) {
                            Toast.makeText(this, "No users found.", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        userList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            // This automatically converts the document to your User object
                            User user = document.toObject(User.class);
                            userList.add(user);
                            Log.d(TAG, "Fetched user: " + user.getFullName());
                        }
                        // This tells the RecyclerView to update its view
                        userAdapter.notifyDataSetChanged();
                    } else {
                        Log.w(TAG, "Error getting documents.", task.getException());
                        Toast.makeText(this, "Error fetching data.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    public void openindex(View v) {
        Intent intent = new Intent(all_users.this, MainActivity_index.class);
        startActivity(intent);
    }
}
