package com.example.log_reg;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.gson.Gson;
import java.util.List;
import java.util.Set; // Import Set

public class CodingQuestionAdapter extends RecyclerView.Adapter<CodingQuestionAdapter.ViewHolder> {
    private Context context;
    private List<CodingQuestion> questionList;
    private Set<String> solvedQuestionIds; // A set to hold the IDs of solved questions

    public CodingQuestionAdapter(Context context, List<CodingQuestion> questionList, Set<String> solvedQuestionIds) {
        this.context = context;
        this.questionList = questionList;
        this.solvedQuestionIds = solvedQuestionIds;
    }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.activity_item_coding_question, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CodingQuestion question = questionList.get(position);

        holder.title.setText(question.getTitle());
        holder.difficulty.setText(question.getDifficulty());

        // Generate the question ID just like in the interface activity
        String questionId = question.getTitle().replaceAll("\\s+", "");

        // --- NEW LOGIC: SHOW A CHECKMARK IF SOLVED ---
        if (solvedQuestionIds.contains(questionId)) {
            // Add a checkmark drawable to the end of the title
            holder.title.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_check_circle_small, 0);
        } else {
            // Remove the checkmark if not solved
            holder.title.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0);
        }

        switch (question.getDifficulty().toLowerCase()) {
            case "medium":
                holder.difficulty.setBackgroundResource(R.drawable.bg_difficulty_medium);
                break;
            case "hard":
                holder.difficulty.setBackgroundResource(R.drawable.bg_difficulty_hard);
                break;
            default:
                holder.difficulty.setBackgroundResource(R.drawable.bg_difficulty_easy);
                break;
        }

        holder.itemView.setOnClickListener(v -> {
            // --- NEW LOGIC: CHECK IF SOLVED BEFORE OPENING ---
            if (solvedQuestionIds.contains(questionId)) {
                // If solved, go directly to the Correct Answer screen
                Intent intent = new Intent(context, activity_correct_answer.class);
                intent.putExtra("QUESTION_TITLE", question.getTitle());
                context.startActivity(intent);
            } else {
                // If not solved, go to the coding interface
                Intent intent = new Intent(context, activity_coding_interface.class);
                intent.putExtra("QUESTION_JSON", new Gson().toJson(question));
                context.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() { return questionList.size(); }

    // Method to update the solved questions list
    public void setSolvedQuestionIds(Set<String> solvedQuestionIds) {
        this.solvedQuestionIds = solvedQuestionIds;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView title, difficulty;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.tv_question_title);
            difficulty = itemView.findViewById(R.id.tv_question_difficulty);
        }
    }
}
