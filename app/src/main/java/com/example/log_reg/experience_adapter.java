package com.example.log_reg;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;
import java.util.Set;

public class experience_adapter extends RecyclerView.Adapter<experience_adapter.ViewHolder> {

    private Context context;
    private List<experience> list;
    private Set<String> bookmarkedExperienceIds;

    public experience_adapter(Context context, List<experience> list, Set<String> bookmarkedIds) {
        this.context = context;
        this.list = list;
        this.bookmarkedExperienceIds = bookmarkedIds;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.activity_item_experience, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        experience exp = list.get(position);
        holder.tvCompany.setText(exp.getCompanyName());
        holder.tvRole.setText(exp.getJobRole());
        holder.tvUser.setText("By: " + exp.getUserName());

        // Set the initial state of the bookmark icon
        if (bookmarkedExperienceIds.contains(exp.getExperienceId())) {
            holder.btnBookmark.setImageResource(R.drawable.ic_bookmark_filled);
        } else {
            holder.btnBookmark.setImageResource(R.drawable.ic_bookmark_border);
        }
        // Handle bookmark button click
        holder.btnBookmark.setOnClickListener(v -> {
            if (context instanceof activity_experience) {
                ((activity_experience) context).toggleBookmark(exp, holder.btnBookmark);
            }
        });

        holder.itemView.setOnClickListener(v -> {
            // Call method in Activity to show dialog
            if (context instanceof activity_experience) {
                ((activity_experience) context).showDetailDialog(exp);
            }
        });
    }

    @Override
    public int getItemCount() { return list.size(); }

    // Method to update the adapter with new data
    public void updateBookmarks(Set<String> newBookmarkedIds) {
        this.bookmarkedExperienceIds = newBookmarkedIds;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCompany, tvRole, tvUser;
        ImageButton btnBookmark;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCompany = itemView.findViewById(R.id.tv_item_company);
            tvRole = itemView.findViewById(R.id.tv_item_role);
            tvUser = itemView.findViewById(R.id.tv_item_user);
            btnBookmark = itemView.findViewById(R.id.btn_bookmark);
        }
    }
}
