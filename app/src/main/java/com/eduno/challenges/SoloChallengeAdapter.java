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

public class SoloChallengeAdapter extends RecyclerView.Adapter<SoloChallengeAdapter.ChallengeViewHolder> {
    private List<Challenge> challenges = new ArrayList<>();
    private OnChallengeClickListener listener;

    public interface OnChallengeClickListener {
        void onChallengeClick(Challenge challenge);
    }

    public void setOnChallengeClickListener(OnChallengeClickListener listener) {
        this.listener = listener;
    }

    public void setChallenges(List<Challenge> challenges) {
        this.challenges = challenges != null ? new ArrayList<>(challenges) : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ChallengeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_solo_challenge, parent, false);
        return new ChallengeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChallengeViewHolder holder, int position) {
        Challenge challenge = challenges.get(position);
        holder.bind(challenge);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onChallengeClick(challenge);
            }
        });
    }

    @Override
    public int getItemCount() {
        return challenges.size();
    }

    static class ChallengeViewHolder extends RecyclerView.ViewHolder {
        private final TextView titleText;
        private final TextView descriptionText;
        private final TextView topicText;
        private final TextView questionCountText;
        private final TextView difficultyText;

        public ChallengeViewHolder(@NonNull View itemView) {
            super(itemView);
            titleText = itemView.findViewById(R.id.challengeTitle);
            descriptionText = itemView.findViewById(R.id.challengeDescription);
            topicText = itemView.findViewById(R.id.challengeTopic);
            questionCountText = itemView.findViewById(R.id.questionCount);
            difficultyText = itemView.findViewById(R.id.difficultyText);
        }

        public void bind(Challenge challenge) {
            titleText.setText(challenge.getTitle());
            descriptionText.setText(challenge.getDescription());
            topicText.setText(challenge.getTopic());
            questionCountText.setText(String.format("%d questions", challenge.getQuestionCount()));

            if (challenge.getDifficulty() != null) {
                difficultyText.setText(challenge.getDifficulty());
                difficultyText.setVisibility(View.VISIBLE);
            } else {
                difficultyText.setVisibility(View.GONE);
            }
        }
    }
}
