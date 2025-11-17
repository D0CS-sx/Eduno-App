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
import com.eduno.chat.Team;
import com.eduno.model.Challenge;
import com.eduno.model.Note;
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
    private List<Team> availableTeams = new ArrayList<>();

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
        loadAvailableTeams();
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
    }

    private void loadAvailableTeams() {
        viewModel.loadUserTeams(new ChallengeViewModel.TeamsCallback() {
            @Override
            public void onTeamsLoaded(List<Team> teams) {
                availableTeams.clear();
                availableTeams.addAll(teams);
                updateCreateButtonState();
            }

            @Override
            public void onError(String error) {
                showToast("Error loading teams: " + error);
                updateCreateButtonState();
            }
        });
    }

    private void updateCreateButtonState() {
        if (getActivity() != null) {
            getActivity().runOnUiThread(() -> {
                createGroupChallengeBtn.setEnabled(!availableTeams.isEmpty());
                if (availableTeams.isEmpty()) {
                    createGroupChallengeBtn.setText("Join a Team First");
                } else {
                    createGroupChallengeBtn.setText("Create Group Challenge");
                }
            });
        }
    }

    private void setupClickListeners() {
        createGroupChallengeBtn.setOnClickListener(v -> {
            if (availableTeams.isEmpty()) {
                showToast("Join a team first to create group challenges");
                return;
            }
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
        Spinner teamSpinner = dialogView.findViewById(R.id.teamSpinner);
        TextInputEditText questionCountInput = dialogView.findViewById(R.id.questionCountInput);
        TextView validationMessage = dialogView.findViewById(R.id.validationMessage);
        TextView teamNotesInfo = dialogView.findViewById(R.id.teamNotesInfo);

        setupDifficultySpinner(difficultySpinner);
        setupTeamSpinner(teamSpinner);

        // Set default question count
        if (questionCountInput != null && questionCountInput.getText().toString().isEmpty()) {
            questionCountInput.setText("10");
        }

        dialogBuilder.setPositiveButton("Generate", (dialog, which) -> {
            String title = titleInput != null ? titleInput.getText().toString().trim() : "";
            String description = descriptionInput != null ? descriptionInput.getText().toString().trim() : "";
            String difficulty = difficultySpinner != null ? difficultySpinner.getSelectedItem().toString() : "Medium";
            Team selectedTeam = teamSpinner != null ? (Team) teamSpinner.getSelectedItem() : null;
            String questionCountStr = questionCountInput != null ? questionCountInput.getText().toString().trim() : "";

            if (validateGroupChallengeInputs(title, description, questionCountStr, selectedTeam, validationMessage)) {
                int questionCount = Integer.parseInt(questionCountStr);
                generateGroupChallenge(title, description, difficulty, questionCount, selectedTeam);
            }
        });

        dialogBuilder.setNegativeButton("Cancel", (dialog, which) -> {
            dialog.dismiss();
        });

        dialogBuilder.show();
    }

    private void setupDifficultySpinner(Spinner spinner) {
        if (spinner == null) return;

        String[] difficulties = {"Easy", "Medium", "Hard"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, difficulties);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }

    private void setupTeamSpinner(Spinner spinner) {
        if (spinner == null) return;

        TeamSpinnerAdapter adapter = new TeamSpinnerAdapter(requireContext(), availableTeams);
        spinner.setAdapter(adapter);
    }

    private boolean validateGroupChallengeInputs(String title, String description, String questionCountStr,
                                                 Team selectedTeam, TextView validationMessage) {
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

        if (selectedTeam == null) {
            showValidationError(validationMessage, "Please select a team");
            return false;
        }

        // Clear any previous error
        if (validationMessage != null) {
            validationMessage.setVisibility(View.GONE);
        }
        return true;
    }

    private void generateGroupChallenge(String title, String description, String difficulty,
                                        int questionCount, Team selectedTeam) {
        if (!viewModel.isRepositoryInitialized()) {
            showToast("System not ready. Please try again.");
            return;
        }

        showGeneratingState(true, "Generating group challenge with AI...");

        viewModel.loadTeamNotes(selectedTeam.getId(), new ChallengeViewModel.NotesCallback() {
            @Override
            public void onNotesLoaded(List<Note> notes) {
                List<String> selectedNoteTitles = new ArrayList<>();
                for (Note note : notes) {
                    if (note.getTitle() != null && !note.getTitle().isEmpty()) {
                        selectedNoteTitles.add(note.getTitle());
                    }
                }

                if (selectedNoteTitles.isEmpty()) {
                    showGeneratingState(false, "");
                    showToast("No notes available in this team. Please add notes to your team first.");
                    return;
                }

                // Use team members as participants
                List<String> participants = selectedTeam.getMembers();
                if (participants == null || participants.isEmpty()) {
                    participants = new ArrayList<>();
                    // Add current user as default participant
                    participants.add("current_user");
                }

                viewModel.generateChallengeWithAI(title, description, difficulty, questionCount,
                        selectedNoteTitles, "group", participants, selectedTeam.getId(), new ChallengeViewModel.ChallengeGenerationCallback() {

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

            @Override
            public void onError(String error) {
                showGeneratingState(false, "");
                showToast("Error loading team notes: " + error);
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
                    createGroupChallengeBtn.setEnabled(!availableTeams.isEmpty());
                    createGroupChallengeBtn.setText(availableTeams.isEmpty() ? "Join a Team First" : "Create Group Challenge");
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
                emptyStateText.setText("No group challenges available. Create one or get invited!");
            } else {
                emptyStateText.setVisibility(View.GONE);
            }

            loadingProgress.setVisibility(state.isLoading() ? View.VISIBLE : View.GONE);
        }
    }

    private void showToast(String message) {
        if (getContext() != null) {
            android.widget.Toast.makeText(getContext(), message, android.widget.Toast.LENGTH_LONG).show();
        }
    }

    private void showValidationError(TextView validationMessage, String message) {
        if (validationMessage != null) {
            validationMessage.setText(message);
            validationMessage.setVisibility(View.VISIBLE);
        } else {
            showToast(message);
        }
    }
}