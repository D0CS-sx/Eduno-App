package com.eduno.chat;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.eduno.R;

import java.util.List;

public class TeamAdapter extends RecyclerView.Adapter<TeamAdapter.TeamViewHolder> {

    private List<Team> teamList;
    private Context context;
    // 1. New field to hold the listener reference
    private OnTeamClickListener listener;

    // Define the interface that MainActivity implements
    public interface OnTeamClickListener {
        // FIX: The interface must define the method signature!
        void onTeamClick(Team team);
    }

    // 2. Updated Constructor to accept the listener
    // Note: We rename the third parameter to 'listener' for clarity
    public TeamAdapter(Context context, List<Team> teamList, OnTeamClickListener listener) {
        this.context = context;
        this.teamList = teamList;
        this.listener = listener; // Store the listener (which is MainActivity)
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

        // 3. Use the listener to handle the click
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                // This calls the onTeamClick method implemented in MainActivity
                listener.onTeamClick(team);
            } else {
                // Fallback (or remove if you're sure the listener is always set)
                Toast.makeText(context, "Listener not set.", Toast.LENGTH_SHORT).show();
            }
        });

        // Removed: The Toast and Intent logic here is redundant
        // because it's now handled by the onTeamClick in MainActivity.
    }

    @Override
    public int getItemCount() {
        return teamList.size();
    }

    public static class TeamViewHolder extends RecyclerView.ViewHolder {
        TextView teamNameTextView;
        TextView teamSizeTextView;

        public TeamViewHolder(@NonNull View itemView) {
            super(itemView);
            teamNameTextView = itemView.findViewById(R.id.text_view_team_name);
            teamSizeTextView = itemView.findViewById(R.id.text_view_team_size);
        }
    }
}