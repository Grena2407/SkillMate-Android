package com.example.log_reg;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.TextUtils;import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.List;
import java.util.Map;

public class activity_experience extends AppCompatActivity {

    private RecyclerView recyclerView;
    private experience_adapter adapter;
    private List<experience> list;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private FloatingActionButton fabAdd;
    private Set<String> bookmarkedIds = new HashSet<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_experience); // Create this XML below

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        recyclerView = findViewById(R.id.recycler_view_exp);
        fabAdd = findViewById(R.id.fab_add_exp);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        list = new ArrayList<>();
        adapter = new experience_adapter(this, list,bookmarkedIds);
        recyclerView.setAdapter(adapter);

        // Click FAB to Add New Experience
        fabAdd.setOnClickListener(v -> showAddEditDialog(null));

        fetchExperiences();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Fetch user's bookmarks first, then fetch all experiences
        fetchUserBookmarks();
    }

    // --- NEW METHODS ---

    private void fetchUserBookmarks() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            // If no user is logged in, just fetch experiences without bookmarks
            fetchExperiences();
            return;
        }

        String userId = currentUser.getUid();
        db.collection("users").document(userId).collection("bookmarked_experiences")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    bookmarkedIds.clear();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        bookmarkedIds.add(doc.getId()); // The document ID is the experience ID
                    }
                    // After getting the bookmarks, fetch the main experience list
                    fetchExperiences();
                })
                .addOnFailureListener(e -> {
                    // On failure, proceed without bookmark data
                    fetchExperiences();
                });
    }

    public void toggleBookmark(experience exp, ImageButton btnBookmark) {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "You must be logged in to bookmark.", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = currentUser.getUid();
        String expId = exp.getExperienceId();

        // The sub-collection document for the bookmark
        DocumentReference bookmarkRef = db.collection("users").document(userId)
                .collection("bookmarked_experiences").document(expId);

        if (bookmarkedIds.contains(expId)) {
            // --- UN-BOOKMARK ---
            bookmarkRef.delete().addOnSuccessListener(aVoid -> {
                bookmarkedIds.remove(expId);
                btnBookmark.setImageResource(R.drawable.ic_bookmark_border);
                Toast.makeText(this, "Bookmark removed", Toast.LENGTH_SHORT).show();
            });
        } else {
            // --- BOOKMARK ---
            // We just need the document to exist, so we can set an empty map
            Map<String, Object> data = new HashMap<>();
            data.put("bookmarkedAt", new Timestamp(new Date())); // Optional timestamp

            bookmarkRef.set(data).addOnSuccessListener(aVoid -> {
                bookmarkedIds.add(expId);
                btnBookmark.setImageResource(R.drawable.ic_bookmark_filled);
                Toast.makeText(this, "Bookmarked!", Toast.LENGTH_SHORT).show();
            });
        }
    }

    // --- END NEW METHODS ---

    private void fetchExperiences() {
        db.collection("experiences")
                .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    list.clear();
                    for (DocumentSnapshot d : queryDocumentSnapshots) {
                        experience exp = d.toObject(experience.class);
                        list.add(exp);
                    }
//                    adapter.notifyDataSetChanged();
                    adapter.updateBookmarks(bookmarkedIds);
                });
    }

    // --- DIALOG 1: ADD or EDIT Experience ---
    public void showAddEditDialog(experience experienceToEdit) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.activity_dialog_add_experience, null);
        builder.setView(view);

        EditText etCompany = view.findViewById(R.id.et_company);
        EditText etRole = view.findViewById(R.id.et_role);
        EditText etSummary = view.findViewById(R.id.et_summary);
        Button btnSave = view.findViewById(R.id.btn_save_exp);
        TextView tvTitle = view.findViewById(R.id.tv_dialog_title);

        AlertDialog dialog = builder.create();

        // Check if we are editing existing data
        if (experienceToEdit != null) {
            tvTitle.setText("Edit Experience");
            etCompany.setText(experienceToEdit.getCompanyName());
            etRole.setText(experienceToEdit.getJobRole());
            etSummary.setText(experienceToEdit.getSummary());
            btnSave.setText("Update");
        }

        btnSave.setOnClickListener(v -> {
            String company = etCompany.getText().toString().trim();
            String role = etRole.getText().toString().trim();
            String summary = etSummary.getText().toString().trim();

            if (TextUtils.isEmpty(company) || TextUtils.isEmpty(role) || TextUtils.isEmpty(summary)) {
                Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            String userId = mAuth.getCurrentUser().getUid();

            if (experienceToEdit == null) {
                // --- CREATE NEW ---
                String expId = db.collection("experiences").document().getId();

                // Fetch user name for the post
                db.collection("users").document(userId).get().addOnSuccessListener(doc -> {
                    String userName = doc.getString("fullName");
                    if (userName == null) userName = "Anonymous";

                    experience newExp = new experience(expId, userId, userName, company, role, summary, new Timestamp(new Date()));
                    db.collection("experiences").document(expId).set(newExp).addOnSuccessListener(a -> {
                        Toast.makeText(this, "Posted!", Toast.LENGTH_SHORT).show();
                        fetchExperiences();
                        dialog.dismiss();
                    });
                });
            } else {
                // --- UPDATE EXISTING ---
                Map<String, Object> updates = new HashMap<>();
                updates.put("companyName", company);
                updates.put("jobRole", role);
                updates.put("summary", summary);

                db.collection("experiences").document(experienceToEdit.getExperienceId())
                        .update(updates)
                        .addOnSuccessListener(a -> {
                            Toast.makeText(this, "Updated!", Toast.LENGTH_SHORT).show();
                            fetchExperiences();
                            dialog.dismiss();
                        });
            }
        });

        dialog.show();
    }

    // --- DIALOG 2: VIEW DETAILS (And Delete) ---
    public void showDetailDialog(experience exp) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.activity_dialog_detail_experience, null);
        builder.setView(view);

        TextView tvComp = view.findViewById(R.id.detail_company);
        TextView tvRole = view.findViewById(R.id.detail_role);
        TextView tvSum = view.findViewById(R.id.detail_summary);
        TextView tvUser = view.findViewById(R.id.detail_user);
        Button btnEdit = view.findViewById(R.id.btn_edit);
        Button btnDelete = view.findViewById(R.id.btn_delete);

        tvComp.setText(exp.getCompanyName());
        tvRole.setText(exp.getJobRole());
        tvSum.setText(exp.getSummary());
        tvUser.setText("Posted by: " + exp.getUserName());

        String currentUserId = mAuth.getCurrentUser().getUid();
        AlertDialog dialog = builder.create();

        // Only show Edit/Delete if current user is the owner
        if (currentUserId.equals(exp.getUserId())) {
            btnEdit.setVisibility(View.VISIBLE);
            btnDelete.setVisibility(View.VISIBLE);

            btnEdit.setOnClickListener(v -> {
                dialog.dismiss();
                showAddEditDialog(exp); // Re-open the Add dialog with data filled
            });

            btnDelete.setOnClickListener(v -> {
                db.collection("experiences").document(exp.getExperienceId()).delete()
                        .addOnSuccessListener(a -> {
                            Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show();
                            fetchExperiences();
                            dialog.dismiss();
                        });
            });
        } else {
            btnEdit.setVisibility(View.GONE);
            btnDelete.setVisibility(View.GONE);
        }

        dialog.show();
    }
}
