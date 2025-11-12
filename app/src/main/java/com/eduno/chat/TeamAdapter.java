package com.eduno.chat;

import android.content.Context;
import android.app.AlertDialog; // Import added for AlertDialog
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton; // Import added for the ImageButton
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.eduno.R;

import java.util.List;

public class TeamAdapter extends RecyclerView.Adapter<TeamAdapter.TeamViewHolder> {

    private List<Team> teamList;
    private Context context;
    private OnTeamClickListener listener;

    // 1. UPDATED INTERFACE to include the delete method
    public interface OnTeamClickListener {
        void onTeamClick(Team team);
        void onTeamDeleteClick(Team team); // <-- NEW: Delete method signature
    }

    // Constructor remains the same
    public TeamAdapter(Context context, List<Team> teamList, OnTeamClickListener listener) {
        this.context = context;
        this.teamList = teamList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TeamViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_team, parent, false);
        return new TeamViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TeamViewHolder holder, int position) {
        Team team = teamList.get(position);
        holder.teamNameTextView.setText(team.getName());
        holder.teamSizeTextView.setText("Members: " + team.getSize());

        // Regular Item Click (Opens Chat)
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onTeamClick(team);
            }
        });

        // 2. NEW: Delete Button Click Listener
        holder.buttonDeleteTeam.setOnClickListener(v -> {
            if (listener != null) {
                // Show a confirmation dialog before deleting (BEST PRACTICE)
                new AlertDialog.Builder(context)
                        .setTitle("Delete Team")
                        .setMessage("Are you sure you want to delete the team: " + team.getName() + "? This action cannot be undone.")
                        .setPositiveButton("Delete", (dialog, which) -> {
                            // 3. Call the new interface method when confirmed
                            listener.onTeamDeleteClick(team);
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            } else {
                Toast.makeText(context, "Listener not set.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return teamList.size();
    }

    // 4. UPDATED ViewHolder to include the ImageButton
    public static class TeamViewHolder extends RecyclerView.ViewHolder {
        TextView teamNameTextView;
        TextView teamSizeTextView;
        ImageButton buttonDeleteTeam; // <-- NEW: Declare the delete button

        public TeamViewHolder(@NonNull View itemView) {
            super(itemView);
            teamNameTextView = itemView.findViewById(R.id.text_view_team_name);
            teamSizeTextView = itemView.findViewById(R.id.text_view_team_size);
            buttonDeleteTeam = itemView.findViewById(R.id.button_delete_team); // <-- NEW: Initialize the delete button
        }
    }
}