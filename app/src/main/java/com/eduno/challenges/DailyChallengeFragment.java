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
import com.eduno.model.Note;
import java.util.ArrayList;
import java.util.List;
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
    private Spinner noteSelectionSpinner;
    private TextView notesInfoText;
    private TextView rewardStatus;
    private int dailyReward = 10;

    public void setViewModel(ChallengeViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_daily_challenge, container, false);
        initializeViews(view);
        setupNoteSelectionSpinner();
        setupClickListeners();
        loadUserNotesInfo();

        if (viewModel != null) {
            updateUI(viewModel.getCurrentState());
        }
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (viewModel != null) {
            viewModel.addStateChangeListener(this);
            loadUserNotesInfo();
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
        noteSelectionSpinner = view.findViewById(R.id.dailyTopicSpinner);
        notesInfoText = view.findViewById(R.id.notesInfoText);
        rewardStatus = view.findViewById(R.id.rewardStatus);
    }

    private void loadUserNotesInfo() {
        if (viewModel != null) {
            viewModel.loadUserNotes(new ChallengeViewModel.NotesCallback() {
                @Override
                public void onNotesLoaded(List<Note> notes) {
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            updateNotesInfo(notes);
                            setupNoteSelectionSpinner(notes);
                        });
                    }
                }

                @Override
                public void onError(String error) {
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            notesInfoText.setText("Error loading notes");
                            generateChallengeBtn.setEnabled(false);
                            generateChallengeBtn.setText("Error Loading Notes");
                        });
                    }
                }
            });
        }
    }

    private void updateNotesInfo(List<Note> notes) {
        if (notes.isEmpty()) {
            notesInfoText.setText("No notes found");
            generateChallengeBtn.setEnabled(false);
            generateChallengeBtn.setText("Upload Notes First");
        } else {
            String infoText = "Found " + notes.size() + " notes\n";
            for (int i = 0; i < Math.min(notes.size(), 3); i++) {
                infoText += "• " + notes.get(i).getTitle() + "\n";
            }
            if (notes.size() > 3) {
                infoText += "• and " + (notes.size() - 3) + " more...";
            }
            notesInfoText.setText(infoText);
            generateChallengeBtn.setEnabled(true);
            generateChallengeBtn.setText("Generate Daily Challenge");
        }
    }

    private void setupNoteSelectionSpinner() {
        List<String> noteTitles = new ArrayList<>();
        noteTitles.add("Loading notes...");

        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, noteTitles);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        noteSelectionSpinner.setAdapter(adapter);
    }

    private void setupNoteSelectionSpinner(List<Note> notes) {
        List<String> noteTitles = new ArrayList<>();
        if (notes.isEmpty()) {
            noteTitles.add("No notes available");
            generateChallengeBtn.setEnabled(false);
        } else {
            for (Note note : notes) {
                noteTitles.add(note.getTitle());
            }
            generateChallengeBtn.setEnabled(true);
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, noteTitles);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        noteSelectionSpinner.setAdapter(adapter);
    }

    private void setupClickListeners() {
        generateChallengeBtn.setOnClickListener(v -> {
            if (viewModel != null) {
                String selectedNoteTitle = noteSelectionSpinner.getSelectedItem().toString();
                List<String> selectedNoteTitles = new ArrayList<>();

                if (!selectedNoteTitle.equals("No notes available") &&
                        !selectedNoteTitle.equals("Loading notes...")) {
                    selectedNoteTitles.add(selectedNoteTitle);
                }

                if (!selectedNoteTitles.isEmpty()) {
                    generateDailyChallenge(selectedNoteTitles);
                } else {
                    showToast("Upload notes first");
                }
            }
        });

        startDailyChallengeBtn.setOnClickListener(v -> {
            Challenge dailyChallenge = viewModel != null ? viewModel.getDailyChallenge() : null;
            if (dailyChallenge != null && dailyChallenge.getQuestions() != null && !dailyChallenge.getQuestions().isEmpty()) {
                QuestionFragment questionFragment = QuestionFragment.newInstance(dailyChallenge, "daily");
                questionFragment.setViewModel(viewModel);

                getParentFragmentManager().beginTransaction()
                        .replace(R.id.challengeFragmentContainer, questionFragment)
                        .addToBackStack(null)
                        .commit();
            } else {
                showToast("Generate challenge first");
            }
        });
    }

    private void generateDailyChallenge(List<String> selectedNoteTitles) {
        if (!viewModel.isRepositoryInitialized()) {
            showToast("System not ready");
            return;
        }

        showGeneratingState(true, "Generating with AI...");

        // Use the unified AI generation method
        viewModel.generateChallengeWithAI("Daily Challenge",
                "Test your knowledge with today's challenge!", "Medium", 5,
                selectedNoteTitles, "daily", null, null, new ChallengeViewModel.ChallengeGenerationCallback() {
                    @Override
                    public void onChallengeGenerated(Challenge challenge) {
                        showGeneratingState(false, "");
                        showToast("AI Daily challenge ready!");
                        updateUI(viewModel.getCurrentState());
                        startDailyChallengeBtn.setEnabled(true);
                    }

                    @Override
                    public void onValidationError(String error) {
                        showGeneratingState(false, "");
                        showToast(error);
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
                    generateChallengeBtn.setEnabled(false);
                    generateChallengeBtn.setText(message);
                    loadingProgress.setVisibility(View.VISIBLE);
                    startDailyChallengeBtn.setEnabled(false);
                } else {
                    generateChallengeBtn.setEnabled(true);
                    generateChallengeBtn.setText("Generate Daily Challenge");
                    loadingProgress.setVisibility(View.GONE);
                }
            });
        }
    }

    private void updateUI(ChallengeViewState state) {
        if (state != null) {
            streakCount.setText(String.format(Locale.getDefault(), "%d days", state.getUserStreak()));
            rewardStatus.setText(String.format(Locale.getDefault(), "Daily Reward: %d points", dailyReward));

            Challenge dailyChallenge = state.getDailyChallenge();
            if (dailyChallenge != null) {
                updateUIWithChallenge(dailyChallenge);
            } else {
                dailyChallengeTitle.setText("No challenge available");
                dailyChallengeDescription.setText("Generate a new challenge");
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

            if (!state.isLoading()) {
                generateChallengeBtn.setText("Generate Daily Challenge");
            }
        }
    }

    private void updateUIWithChallenge(Challenge challenge) {
        dailyChallengeTitle.setText(challenge.getTitle());

        String description = challenge.getDescription();
        if (description == null || description.isEmpty()) {
            description = "Daily challenge ready";
        }
        dailyChallengeDescription.setText(description);

        if (challenge.getQuestions() != null) {
            dailyChallengeDescription.setText(description +
                    "\n\n" + challenge.getQuestions().size() + " questions • " +
                    (challenge.getDifficulty() != null ? challenge.getDifficulty() : "Medium"));
        }

        startDailyChallengeBtn.setEnabled(true);
    }

    private void showToast(String message) {
        if (getContext() != null) {
            android.widget.Toast.makeText(getContext(), message, android.widget.Toast.LENGTH_SHORT).show();
        }
    }
}
