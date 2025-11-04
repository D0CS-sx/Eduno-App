package com.eduno.challenges;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.eduno.R;
import com.eduno.model.Challenge;
import com.eduno.challenges.ChallengeViewState;
import java.util.Locale;

public class DailyChallengeFragment extends Fragment implements ChallengeViewModel.StateChangeListener {
    private ChallengeViewModel viewModel;
    private TextView streakCount;
    private TextView dailyChallengeTitle;
    private TextView dailyChallengeDescription;
    private TextView errorText;
    private Button startDailyChallengeBtn;
    private Button generateChallengeBtn;
    private ProgressBar loadingProgress;
    private Spinner topicSpinner;

    public void setViewModel(ChallengeViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_daily_challenge, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        initializeViews(view);
        setupTopicSpinner();
        setupClickListeners();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (viewModel != null) {
            viewModel.addStateChangeListener(this);
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        if (viewModel != null) {
            viewModel.removeStateChangeListener(this);
        }
    }

    @Override
    public void onStateChanged(ChallengeViewState state) {
        if (getActivity() != null) {
            getActivity().runOnUiThread(() -> updateUI(state));
        }
    }

    private void initializeViews(View view) {
        streakCount = view.findViewById(R.id.streakCount);
        dailyChallengeTitle = view.findViewById(R.id.dailyChallengeTitle);
        dailyChallengeDescription = view.findViewById(R.id.dailyChallengeDescription);
        startDailyChallengeBtn = view.findViewById(R.id.startDailyChallengeBtn);
        generateChallengeBtn = view.findViewById(R.id.generateChallengeBtn);
        loadingProgress = view.findViewById(R.id.loadingProgress);
        errorText = view.findViewById(R.id.errorText);
        topicSpinner = view.findViewById(R.id.dailyTopicSpinner);
    }

    private void setupTopicSpinner() {
        String[] topics = {"Mathematics", "Science", "History", "Geography", "Literature", "Computer Science", "General Knowledge"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, topics);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        topicSpinner.setAdapter(adapter);
    }

    private void setupClickListeners() {
        generateChallengeBtn.setOnClickListener(v -> {
            String selectedTopic = topicSpinner.getSelectedItem().toString();
            if (viewModel != null) {
                viewModel.generateDailyChallenge(selectedTopic);
            }
        });

        startDailyChallengeBtn.setOnClickListener(v -> {
            if (getContext() != null) {
                android.widget.Toast.makeText(getContext(), "Starting daily challenge...", android.widget.Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateUI(ChallengeViewState state) {
        if (state != null) {
            streakCount.setText(String.format(Locale.getDefault(), "%d days", state.getUserStreak()));

            Challenge dailyChallenge = state.getDailyChallenge();
            if (dailyChallenge != null) {
                updateUIWithChallenge(dailyChallenge);
            } else {
                dailyChallengeTitle.setText("No challenge available");
                dailyChallengeDescription.setText("Generate a new challenge to get started!");
                startDailyChallengeBtn.setEnabled(false);
            }

            loadingProgress.setVisibility(state.isLoading() ? View.VISIBLE : View.GONE);
            generateChallengeBtn.setEnabled(!state.isLoading());

            if (state.getError() != null && !state.getError().isEmpty()) {
                errorText.setText(state.getError());
                errorText.setVisibility(View.VISIBLE);
            } else {
                errorText.setVisibility(View.GONE);
            }
        }
    }

    private void updateUIWithChallenge(Challenge challenge) {
        dailyChallengeTitle.setText(challenge.getTitle());
        dailyChallengeDescription.setText(challenge.getDescription());
        startDailyChallengeBtn.setEnabled(true);

        for (int i = 0; i < topicSpinner.getCount(); i++) {
            if (topicSpinner.getItemAtPosition(i).toString().equals(challenge.getTopic())) {
                topicSpinner.setSelection(i);
                break;
            }
        }
    }
}
