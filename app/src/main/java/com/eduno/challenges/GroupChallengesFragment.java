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
            if (challenge.getQuestions() != null && !challenge.getQuestions().isEmpty()) {
                QuestionFragment questionFragment = QuestionFragment.newInstance(challenge, "group");
                questionFragment.setViewModel(viewModel);

                getParentFragmentManager().beginTransaction()
                        .replace(R.id.challengeFragmentContainer, questionFragment)
                        .addToBackStack(null)
                        .commit();
            } else {
                showToast("No questions available");
            }
        });

        adapter.setOnLeaderboardClickListener(challenge -> {
            showToast("Leaderboard for: " + challenge.getTitle());
        });
    }

    private void setupClickListeners() {
        createGroupChallengeBtn.setOnClickListener(v -> {
            showCreateGroupChallengeDialog();
        });
    }

    private void showCreateGroupChallengeDialog() {
        MaterialAlertDialogBuilder dialogBuilder = new MaterialAlertDialogBuilder(requireContext());
        dialogBuilder.setTitle("Create Group Challenge");

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_create_group_challenge, null);
        dialogBuilder.setView(dialogView);

        TextInputEditText titleInput = dialogView.findViewById(R.id.titleInput);
        TextInputEditText descriptionInput = dialogView.findViewById(R.id.descriptionInput);
        Spinner difficultySpinner = dialogView.findViewById(R.id.difficultySpinner);
        TextInputEditText questionCountInput = dialogView.findViewById(R.id.questionCountInput);
        TextInputEditText participantsInput = dialogView.findViewById(R.id.participantsInput);
        TextView validationMessage = dialogView.findViewById(R.id.validationMessage);

        setupDifficultySpinner(difficultySpinner);

        dialogBuilder.setPositiveButton("Generate", (dialog, which) -> {
            String title = titleInput.getText() != null ? titleInput.getText().toString().trim() : "";
            String description = descriptionInput.getText() != null ? descriptionInput.getText().toString().trim() : "";
            String difficulty = difficultySpinner.getSelectedItem().toString();
            String questionCountStr = questionCountInput.getText() != null ? questionCountInput.getText().toString().trim() : "";
            String participantsStr = participantsInput.getText() != null ? participantsInput.getText().toString().trim() : "";

            if (validateGroupChallengeInputs(title, description, questionCountStr, participantsStr, validationMessage)) {
                int questionCount = Integer.parseInt(questionCountStr);
                List<String> participants = parseParticipants(participantsStr);

                List<String> selectedNoteTitles = viewModel != null ? viewModel.getAvailableNoteTitles() : new ArrayList<>();

                if (viewModel != null && !selectedNoteTitles.isEmpty()) {
                    generateGroupChallenge(title, description, difficulty, questionCount, selectedNoteTitles, participants);
                } else {
                    showToast("Upload notes first to create challenges");
                }
            }
        });

        dialogBuilder.setNegativeButton("Cancel", (dialog, which) -> {
            dialog.dismiss();
        });

        dialogBuilder.show();
    }

    private boolean validateGroupChallengeInputs(String title, String description, String questionCountStr,
                                                 String participantsStr, TextView validationMessage) {
        if (title.isEmpty()) {
            showValidationError(validationMessage, "Please enter a challenge title");
            return false;
        }

        if (description.isEmpty()) {
            showValidationError(validationMessage, "Please enter a challenge description");
            return false;
        }

        if (questionCountStr.isEmpty()) {
            showValidationError(validationMessage, "Please enter the number of questions");
            return false;
        }

        try {
            int questionCount = Integer.parseInt(questionCountStr);
            if (questionCount < 1 || questionCount > 50) {
                showValidationError(validationMessage, "Please enter between 1-50 questions");
                return false;
            }
        } catch (NumberFormatException e) {
            showValidationError(validationMessage, "Please enter a valid number for questions");
            return false;
        }

        if (participantsStr.isEmpty()) {
            showValidationError(validationMessage, "Please enter at least one participant");
            return false;
        }

        List<String> participants = parseParticipants(participantsStr);
        if (participants.isEmpty()) {
            showValidationError(validationMessage, "Please enter valid participant names (comma separated)");
            return false;
        }

        // Clear any previous error
        if (validationMessage != null) {
            validationMessage.setVisibility(View.GONE);
        }
        return true;
    }

    private void showValidationError(TextView validationMessage, String message) {
        if (validationMessage != null) {
            validationMessage.setText(message);
            validationMessage.setVisibility(View.VISIBLE);
        } else {
            // Fallback to toast
            showToast(message);
        }
    }

    private void setupDifficultySpinner(Spinner spinner) {
        String[] difficulties = {"Easy", "Medium", "Hard"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, difficulties);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }

    private List<String> parseParticipants(String participantsStr) {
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

    private void generateGroupChallenge(String title, String description, String difficulty,
                                        int questionCount, List<String> selectedNoteTitles, List<String> participants) {
        if (!viewModel.isRepositoryInitialized()) {
            showToast("System not ready. Please try again.");
            return;
        }

        showGeneratingState(true, "Generating group challenge with AI...");

        // Use the unified AI generation method
        viewModel.generateChallengeWithAI(title, description, difficulty, questionCount,
                selectedNoteTitles, "group", participants, new ChallengeViewModel.ChallengeGenerationCallback() {
                    @Override
                    public void onChallengeGenerated(Challenge challenge) {
                        showGeneratingState(false, "");
                        showToast("AI Group challenge created successfully!");
                        updateUI(viewModel.getCurrentState());
                        if (groupChallengesRecyclerView != null) {
                            groupChallengesRecyclerView.smoothScrollToPosition(0);
                        }
                    }

                    @Override
                    public void onValidationError(String error) {
                        showGeneratingState(false, "");
                        showToast("Validation error: " + error);
                    }

                    @Override
                    public void onGenerationError(String error) {
                        showGeneratingState(false, "");
                        showToast("AI Generation failed: " + error);
                    }
                });
    }

    private void showGeneratingState(boolean generating, String message) {
        if (getActivity() != null) {
            getActivity().runOnUiThread(() -> {
                if (generating) {
                    createGroupChallengeBtn.setEnabled(false);
                    createGroupChallengeBtn.setText(message);
                    loadingProgress.setVisibility(View.VISIBLE);
                } else {
                    createGroupChallengeBtn.setEnabled(true);
                    createGroupChallengeBtn.setText("Create Group Challenge");
                    loadingProgress.setVisibility(View.GONE);
                }
            });
        }
    }

    private void updateUI(ChallengeViewState state) {
        if (state != null) {
            List<Challenge> challenges = state.getGroupChallenges();

            if (adapter != null) {
                adapter.setChallenges(challenges);
            }

            if (challenges == null || challenges.isEmpty()) {
                emptyStateText.setVisibility(View.VISIBLE);
                emptyStateText.setText("No group challenges");
            } else {
                emptyStateText.setVisibility(View.GONE);
            }

            loadingProgress.setVisibility(state.isLoading() ? View.VISIBLE : View.GONE);
            createGroupChallengeBtn.setEnabled(!state.isLoading());
        }
    }

    private void showToast(String message) {
        if (getContext() != null) {
            android.widget.Toast.makeText(getContext(), message, android.widget.Toast.LENGTH_LONG).show();
        }
    }
}