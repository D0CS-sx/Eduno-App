package com.eduno.challenges;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.eduno.R;
import com.eduno.model.Challenge;
import java.util.ArrayList;
import java.util.List;

public class GroupChallengeAdapter extends RecyclerView.Adapter<GroupChallengeAdapter.GroupChallengeViewHolder> {
    private List<Challenge> challenges = new ArrayList<>();
    private OnChallengeClickListener challengeListener;
    private OnLeaderboardClickListener leaderboardListener;

    public interface OnChallengeClickListener {
        void onChallengeClick(Challenge challenge);
    }

    public interface OnLeaderboardClickListener {
        void onLeaderboardClick(Challenge challenge);
    }

    public void setOnChallengeClickListener(OnChallengeClickListener listener) {
        this.challengeListener = listener;
    }

    public void setOnLeaderboardClickListener(OnLeaderboardClickListener listener) {
        this.leaderboardListener = listener;
    }

    public void setChallenges(List<Challenge> challenges) {
        this.challenges = challenges != null ? new ArrayList<>(challenges) : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public GroupChallengeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_group_challenge, parent, false);
        return new GroupChallengeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GroupChallengeViewHolder holder, int position) {
        Challenge challenge = challenges.get(position);
        holder.bind(challenge);

        holder.itemView.setOnClickListener(v -> {
            if (challengeListener != null) {
                challengeListener.onChallengeClick(challenge);
            }
        });

        holder.leaderboardButton.setOnClickListener(v -> {
            if (leaderboardListener != null) {
                leaderboardListener.onLeaderboardClick(challenge);
            }
        });
    }

    @Override
    public int getItemCount() {
        return challenges.size();
    }

    static class GroupChallengeViewHolder extends RecyclerView.ViewHolder {
        private final TextView titleText;
        private final TextView descriptionText;
        private final TextView topicText;
        private final TextView participantCountText;
        private final TextView leaderboardButton;
        private final TextView difficultyText;

        public GroupChallengeViewHolder(@NonNull View itemView) {
            super(itemView);
            titleText = itemView.findViewById(R.id.challengeTitle);
            descriptionText = itemView.findViewById(R.id.challengeDescription);
            topicText = itemView.findViewById(R.id.challengeTopic);
            participantCountText = itemView.findViewById(R.id.participantCount);
            leaderboardButton = itemView.findViewById(R.id.leaderboardButton);
            difficultyText = itemView.findViewById(R.id.difficultyText);
        }

        public void bind(Challenge challenge) {
            titleText.setText(challenge.getTitle());
            descriptionText.setText(challenge.getDescription());
            topicText.setText(challenge.getTopic());
            int participantCount = challenge.getParticipants() != null ? challenge.getParticipants().size() : 0;
            participantCountText.setText(String.format("%d participants", participantCount));

            if (challenge.getDifficulty() != null) {
                difficultyText.setText(challenge.getDifficulty());
                difficultyText.setVisibility(View.VISIBLE);
            } else {
                difficultyText.setVisibility(View.GONE);
            }
        }
    }
}
