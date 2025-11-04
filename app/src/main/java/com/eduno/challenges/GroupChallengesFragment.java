package com.eduno.challenges;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.eduno.R;
import com.eduno.model.Challenge;
import com.eduno.challenges.ChallengeViewState;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import java.util.ArrayList;
import java.util.List;

public class GroupChallengesFragment extends Fragment implements ChallengeViewModel.StateChangeListener {
    private ChallengeViewModel viewModel;
    private RecyclerView groupChallengesRecyclerView;
    private ProgressBar loadingProgress;
    private TextView emptyStateText;
    private GroupChallengeAdapter adapter;
    private Button createGroupChallengeBtn;

    public void setViewModel(ChallengeViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_group_challenges, container, false);
        initializeViews(view);
        setupRecyclerView();
        setupClickListeners();
        return view;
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
        groupChallengesRecyclerView = view.findViewById(R.id.groupChallengesRecyclerView);
        loadingProgress = view.findViewById(R.id.loadingProgress);
        emptyStateText = view.findViewById(R.id.emptyStateText);
        createGroupChallengeBtn = view.findViewById(R.id.createGroupChallengeBtn);
    }

    private void setupRecyclerView() {
        adapter = new GroupChallengeAdapter();
        groupChallengesRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        groupChallengesRecyclerView.setAdapter(adapter);

        adapter.setOnChallengeClickListener(challenge -> {
            if (getContext() != null) {
                android.widget.Toast.makeText(getContext(), "Starting group challenge: " + challenge.getTitle(), android.widget.Toast.LENGTH_SHORT).show();
            }
        });

        adapter.setOnLeaderboardClickListener(challenge -> {
            if (getContext() != null) {
                android.widget.Toast.makeText(getContext(), "Showing leaderboard for: " + challenge.getTitle(), android.widget.Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupClickListeners() {
        createGroupChallengeBtn.setOnClickListener(v -> {
            showCreateGroupChallengeDialog();
        });
    }

    private void updateUI(ChallengeViewState state) {
        if (state != null) {
            List<Challenge> challenges = state.getGroupChallenges();

            if (adapter != null) {
                adapter.setChallenges(challenges);
            }

            if (challenges == null || challenges.isEmpty()) {
                emptyStateText.setVisibility(View.VISIBLE);
                emptyStateText.setText("No group challenges available. Create one or get invited!");
            } else {
                emptyStateText.setVisibility(View.GONE);
            }

            loadingProgress.setVisibility(state.isLoading() ? View.VISIBLE : View.GONE);
            createGroupChallengeBtn.setEnabled(!state.isLoading());
        }
    }

    private void showCreateGroupChallengeDialog() {
        MaterialAlertDialogBuilder dialogBuilder = new MaterialAlertDialogBuilder(requireContext());
        dialogBuilder.setTitle("Create Group Challenge");

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_create_group_challenge, null);
        dialogBuilder.setView(dialogView);

        // Initialize dialog views
        TextInputEditText titleInput = dialogView.findViewById(R.id.titleInput);
        TextInputEditText descriptionInput = dialogView.findViewById(R.id.descriptionInput);
        Spinner topicSpinner = dialogView.findViewById(R.id.topicSpinner);
        Spinner difficultySpinner = dialogView.findViewById(R.id.difficultySpinner);
        TextInputEditText questionCountInput = dialogView.findViewById(R.id.questionCountInput);
        TextInputEditText participantsInput = dialogView.findViewById(R.id.participantsInput);

        // Setup spinners
        setupTopicSpinner(topicSpinner);
        setupDifficultySpinner(difficultySpinner);

        dialogBuilder.setPositiveButton("Create", (dialog, which) -> {
            String title = titleInput.getText() != null ? titleInput.getText().toString().trim() : "";
            String description = descriptionInput.getText() != null ? descriptionInput.getText().toString().trim() : "";
            String topic = topicSpinner.getSelectedItem().toString();
            String difficulty = difficultySpinner.getSelectedItem().toString();
            String questionCountStr = questionCountInput.getText() != null ? questionCountInput.getText().toString().trim() : "";
            String participantsStr = participantsInput.getText() != null ? participantsInput.getText().toString().trim() : "";

            // Validate inputs
            if (validateInputs(title, description, questionCountStr, participantsStr)) {
                int questionCount = Integer.parseInt(questionCountStr);
                List<String> participants = parseParticipants(participantsStr);

                if (viewModel != null) {
                    viewModel.generateCustomGroupChallenge(topic, difficulty, questionCount, participants);
                }
            }
        });

        dialogBuilder.setNegativeButton("Cancel", (dialog, which) -> {
            dialog.dismiss();
        });

        dialogBuilder.show();
    }

    private void setupTopicSpinner(Spinner spinner) {
        String[] topics = {"Mathematics", "Science", "History", "Geography", "Literature", "Computer Science", "General Knowledge"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, topics);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }

    private void setupDifficultySpinner(Spinner spinner) {
        String[] difficulties = {"Easy", "Medium", "Hard"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, difficulties);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }

    private boolean validateInputs(String title, String description, String questionCountStr, String participantsStr) {
        if (title.isEmpty()) {
            showError("Please enter a challenge title");
            return false;
        }

        if (description.isEmpty()) {
            showError("Please enter a challenge description");
            return false;
        }

        if (questionCountStr.isEmpty()) {
            showError("Please enter the number of questions");
            return false;
        }

        try {
            int questionCount = Integer.parseInt(questionCountStr);
            if (questionCount < 1 || questionCount > 50) {
                showError("Question count must be between 1 and 50");
                return false;
            }
        } catch (NumberFormatException e) {
            showError("Please enter a valid number for questions");
            return false;
        }

        if (participantsStr.isEmpty()) {
            showError("Please enter at least one participant");
            return false;
        }

        return true;
    }

    private List<String> parseParticipants(String participantsStr) {
        // Split by commas and trim whitespace
        String[] participantArray = participantsStr.split(",");
        List<String> participants = new ArrayList<>();

        for (String participant : participantArray) {
            String trimmed = participant.trim();
            if (!trimmed.isEmpty()) {
                participants.add(trimmed);
            }
        }

        return participants;
    }

    private void showError(String message) {
        if (getContext() != null) {
            android.widget.Toast.makeText(getContext(), message, android.widget.Toast.LENGTH_LONG).show();
        }
    }
}