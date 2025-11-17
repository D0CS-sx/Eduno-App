package com.eduno.home;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.eduno.R;
import java.util.ArrayList;
import java.util.List;

public class LeaderboardAdapter extends RecyclerView.Adapter<LeaderboardAdapter.LeaderboardViewHolder> {

    private final List<LeaderboardItem> leaderboardItems;

    public LeaderboardAdapter() {
        this.leaderboardItems = new ArrayList<>();
        // Add dummy data
        leaderboardItems.add(new LeaderboardItem(1, "Player One", 100));
        leaderboardItems.add(new LeaderboardItem(2, "Player Two", 90));
        leaderboardItems.add(new LeaderboardItem(3, "Player Three", 80));
    }

    @NonNull
    @Override
    public LeaderboardViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.leaderboard_item, parent, false);
        return new LeaderboardViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LeaderboardViewHolder holder, int position) {
        LeaderboardItem item = leaderboardItems.get(position);
        holder.rankTextView.setText(String.valueOf(item.getRank()));
        holder.nameTextView.setText(item.getName());
        holder.scoreTextView.setText(String.valueOf(item.getScore()));

        if (item.getRank() == 1) {
            holder.itemView.setBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.gold));
            holder.crownIcon.setVisibility(View.VISIBLE);
        } else if (item.getRank() == 2) {
            holder.itemView.setBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.silver));
            holder.crownIcon.setVisibility(View.GONE);
        } else if (item.getRank() == 3) {
            holder.itemView.setBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.bronze));
            holder.crownIcon.setVisibility(View.GONE);
        } else {
            holder.itemView.setBackgroundColor(Color.TRANSPARENT);
            holder.crownIcon.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return leaderboardItems.size();
    }

    static class LeaderboardViewHolder extends RecyclerView.ViewHolder {
        TextView rankTextView;
        TextView nameTextView;
        TextView scoreTextView;
        ImageView crownIcon;

        public LeaderboardViewHolder(@NonNull View itemView) {
            super(itemView);
            rankTextView = itemView.findViewById(R.id.rank_text_view);
            nameTextView = itemView.findViewById(R.id.name_text_view);
            scoreTextView = itemView.findViewById(R.id.score_text_view);
            crownIcon = itemView.findViewById(R.id.crown_icon);
        }
    }

    static class LeaderboardItem {
        private final int rank;
        private final String name;
        private final int score;

        public LeaderboardItem(int rank, String name, int score) {
            this.rank = rank;
            this.name = name;
            this.score = score;
        }

        public int getRank() {
            return rank;
        }

        public String getName() {
            return name;
        }

        public int getScore() {
            return score;
        }
    }
}
