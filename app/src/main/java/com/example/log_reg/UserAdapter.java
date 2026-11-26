package com.example.log_reg;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.UserViewHolder> {

    private List<User> userList;

    public UserAdapter(List<User> userList) {
        this.userList = userList;
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.activity_item_user_row, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        User user = userList.get(position);
        holder.fullNameTextView.setText(user.getFullName());
        holder.emailTextView.setText(user.getEmail());

        if (user.getVerified() != null && user.getVerified()) {
            holder.verifiedTextView.setText("Verified");
            holder.verifiedTextView.setTextColor(Color.parseColor("#008000")); // Green color
        } else {
            holder.verifiedTextView.setText("Not Verified");
            holder.verifiedTextView.setTextColor(Color.RED); // Red color
        }
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    public static class UserViewHolder extends RecyclerView.ViewHolder {
        TextView fullNameTextView;
        TextView emailTextView;
        TextView verifiedTextView;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            fullNameTextView = itemView.findViewById(R.id.textView_row_fullName);
            emailTextView = itemView.findViewById(R.id.textView_row_email);
            verifiedTextView = itemView.findViewById(R.id.textView_row_verified);
        }
    }
}
