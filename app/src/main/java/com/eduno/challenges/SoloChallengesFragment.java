package com.eduno.challenges;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.eduno.R;
import com.eduno.model.Challenge;
import com.eduno.model.Note;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import java.util.ArrayList;
import java.util.List;

public class SoloChallengesFragment extends Fragment implements ChallengeViewModel.StateChangeListener {
    private ChallengeViewModel viewModel;
    private RecyclerView soloChallengesRecyclerView;
    private ProgressBar loadingProgress;
    private TextView emptyStateText;
    private SoloChallengeAdapter adapter;
    private Button createSoloChallengeBtn;
    private TextView notesInfoText;

    public void setViewModel(ChallengeViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_solo_challenges, container, false);
        initializeViews(view);
        setupRecyclerView();
        setupClickListeners();
        loadUserNotesInfo();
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
        soloChallengesRecyclerView = view.findViewById(R.id.soloChallengesRecyclerView);
        loadingProgress = view.findViewById(R.id.loadingProgress);
        emptyStateText = view.findViewById(R.id.emptyStateText);
        createSoloChallengeBtn = view.findViewById(R.id.createSoloChallengeBtn);
        notesInfoText = view.findViewById(R.id.notesInfoText);
    }

    private void loadUserNotesInfo() {
        if (viewModel != null) {
            viewModel.loadUserNotes(new ChallengeViewModel.NotesCallback() {
                @Override
                public void onNotesLoaded(List<Note> notes) {
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            updateNotesInfo(notes);
                        });
                    }
                }

                @Override
                public void onError(String error) {
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            notesInfoText.setText("Error loading notes");
                            createSoloChallengeBtn.setEnabled(false);
                            createSoloChallengeBtn.setText("Error Loading Notes");
                        });
                    }
                }
            });
        }
    }

    private void updateNotesInfo(List<Note> notes) {
        if (notes.isEmpty()) {
            notesInfoText.setText("No notes found");
            createSoloChallengeBtn.setEnabled(false);
            createSoloChallengeBtn.setText("Upload Notes First");
        } else {
            String infoText = "Found " + notes.size() + " notes\n";
            for (int i = 0; i < Math.min(notes.size(), 3); i++) {
                infoText += "• " + notes.get(i).getTitle() + "\n";
            }
            if (notes.size() > 3) {
                infoText += "• and " + (notes.size() - 3) + " more...";
            }
            notesInfoText.setText(infoText);
            createSoloChallengeBtn.setEnabled(true);
            createSoloChallengeBtn.setText("Create New Challenge");
        }
    }

    private void setupRecyclerView() {
        adapter = new SoloChallengeAdapter();
        soloChallengesRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        soloChallengesRecyclerView.setAdapter(adapter);

        adapter.setOnChallengeClickListener(challenge -> {
            if (challenge.getQuestions() != null && !challenge.getQuestions().isEmpty()) {
                QuestionFragment questionFragment = QuestionFragment.newInstance(challenge, "solo");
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

    private void setupClickListeners() {
        createSoloChallengeBtn.setOnClickListener(v -> {
            if (viewModel != null && viewModel.hasUserNotes()) {
                showCreateSoloChallengeDialog();
            } else {
                showToast("Upload notes first");
            }
        });
    }

    private void showCreateSoloChallengeDialog() {
        MaterialAlertDialogBuilder dialogBuilder = new MaterialAlertDialogBuilder(requireContext());
        dialogBuilder.setTitle("Create Challenge");

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_create_solo_challenge, null);
        dialogBuilder.setView(dialogView);

        TextInputEditText titleInput = dialogView.findViewById(R.id.titleInput);
        TextInputEditText descriptionInput = dialogView.findViewById(R.id.descriptionInput);
        Spinner difficultySpinner = dialogView.findViewById(R.id.difficultySpinner);
        TextInputEditText questionCountInput = dialogView.findViewById(R.id.questionCountInput);
        LinearLayout notesSelectionLayout = dialogView.findViewById(R.id.notesSelectionLayout);
        TextView notesSummary = dialogView.findViewById(R.id.notesSummary);
        TextView validationMessage = dialogView.findViewById(R.id.validationMessage);

        if (questionCountInput.getText().toString().isEmpty()) {
            questionCountInput.setText("10");
        }

        setupDifficultySpinner(difficultySpinner);
        loadUserNotesForSelection(notesSelectionLayout, notesSummary);

        dialogBuilder.setPositiveButton("Generate", (dialog, which) -> {
            String title = titleInput.getText() != null ? titleInput.getText().toString().trim() : "";
            String description = descriptionInput.getText() != null ? descriptionInput.getText().toString().trim() : "";
            String difficulty = difficultySpinner.getSelectedItem().toString();
            String questionCountStr = questionCountInput.getText() != null ? questionCountInput.getText().toString().trim() : "";

            List<String> selectedNoteTitles = getSelectedNoteTitles(notesSelectionLayout);

            // Validate inputs
            if (validateChallengeInputs(title, description, questionCountStr, selectedNoteTitles, validationMessage)) {
                generateChallenge(title, description, difficulty, questionCountStr, selectedNoteTitles);
            }
        });

        dialogBuilder.setNegativeButton("Cancel", null);
        dialogBuilder.show();
    }

    private boolean validateChallengeInputs(String title, String description, String questionCountStr,
                                            List<String> selectedNoteTitles, TextView validationMessage) {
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
            if (questionCount < 1 || questionCount > 20) {
                showValidationError(validationMessage, "Please enter between 1-20 questions");
                return false;
            }
        } catch (NumberFormatException e) {
            showValidationError(validationMessage, "Please enter a valid number for questions");
            return false;
        }

        if (selectedNoteTitles.isEmpty()) {
            showValidationError(validationMessage, "Please select at least one note");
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
            // Fallback to toast if validationMessage is not available
            showToast(message);
        }
    }

    private void setupDifficultySpinner(Spinner spinner) {
        String[] difficulties = {"Easy", "Medium", "Hard"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, difficulties);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }

    private void loadUserNotesForSelection(LinearLayout notesLayout, TextView notesSummary) {
        if (viewModel != null) {
            viewModel.loadUserNotes(new ChallengeViewModel.NotesCallback() {
                @Override
                public void onNotesLoaded(List<Note> notes) {
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            populateNotesSelection(notesLayout, notesSummary, notes);
                        });
                    }
                }

                @Override
                public void onError(String error) {
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            if (notesSummary != null) {
                                notesSummary.setText("Error loading notes");
                            }
                        });
                    }
                }
            });
        }
    }

    private void populateNotesSelection(LinearLayout notesLayout, TextView notesSummary, List<Note> notes) {
        notesLayout.removeAllViews();

        if (notes.isEmpty()) {
            TextView noNotesText = new TextView(getContext());
            noNotesText.setText("No notes available");
            noNotesText.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
            noNotesText.setPadding(0, 16, 0, 16);
            notesLayout.addView(noNotesText);
            if (notesSummary != null) {
                notesSummary.setText("No notes available");
            }
            return;
        }

        if (notesSummary != null) {
            notesSummary.setText("Select notes to use:");
        }

        CheckBox selectAll = new CheckBox(getContext());
        selectAll.setText("Select All Notes");
        selectAll.setPadding(0, 8, 0, 16);
        selectAll.setTextSize(16);
        selectAll.setTextColor(getResources().getColor(android.R.color.holo_blue_dark));
        selectAll.setChecked(true);
        selectAll.setOnCheckedChangeListener((buttonView, isChecked) -> {
            for (int i = 0; i < notesLayout.getChildCount(); i++) {
                View child = notesLayout.getChildAt(i);
                if (child instanceof CheckBox && child != selectAll) {
                    ((CheckBox) child).setChecked(isChecked);
                }
            }
        });
        notesLayout.addView(selectAll);

        View divider = new View(getContext());
        divider.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                1
        ));
        divider.setBackgroundColor(getResources().getColor(android.R.color.darker_gray));
        notesLayout.addView(divider);

        for (Note note : notes) {
            CheckBox checkBox = new CheckBox(getContext());
            checkBox.setText(note.getTitle());
            checkBox.setTag(note.getTitle());
            checkBox.setPadding(0, 12, 0, 12);
            checkBox.setTextSize(14);
            checkBox.setChecked(true);
            notesLayout.addView(checkBox);
        }
    }

    private List<String> getSelectedNoteTitles(LinearLayout notesLayout) {
        List<String> selectedTitles = new ArrayList<>();

        if (notesLayout == null) {
            return selectedTitles;
        }

        for (int i = 0; i < notesLayout.getChildCount(); i++) {
            View child = notesLayout.getChildAt(i);
            if (child instanceof CheckBox) {
                CheckBox checkBox = (CheckBox) child;
                if (!checkBox.getText().toString().equals("Select All Notes") &&
                        checkBox.isChecked()) {
                    selectedTitles.add(checkBox.getText().toString());
                }
            }
        }

        Log.d("SoloChallengesFragment", "Selected " + selectedTitles.size() + " notes");
        return selectedTitles;
    }

    private void generateChallenge(String title, String description, String difficulty,
                                   String questionCountStr, List<String> selectedNoteTitles) {
        int questionCount;
        try {
            questionCount = Integer.parseInt(questionCountStr);
        } catch (NumberFormatException e) {
            showToast("Please enter a valid number");
            return;
        }

        showGeneratingState(true, "Generating with AI...");

        // Use the unified AI generation method
        viewModel.generateChallengeWithAI(title, description, difficulty, questionCount,
                selectedNoteTitles, "solo", null, new ChallengeViewModel.ChallengeGenerationCallback() {
                    @Override
                    public void onChallengeGenerated(Challenge challenge) {
                        showGeneratingState(false, "");
                        showToast("AI Challenge created with " + challenge.getQuestions().size() + " questions");
                        updateUI(viewModel.getCurrentState());
                        if (soloChallengesRecyclerView != null) {
                            soloChallengesRecyclerView.smoothScrollToPosition(0);
                        }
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
                    createSoloChallengeBtn.setEnabled(false);
                    createSoloChallengeBtn.setText(message);
                    loadingProgress.setVisibility(View.VISIBLE);
                } else {
                    createSoloChallengeBtn.setEnabled(true);
                    createSoloChallengeBtn.setText("Create New Challenge");
                    loadingProgress.setVisibility(View.GONE);
                }
            });
        }
    }

    private void updateUI(ChallengeViewState state) {
        if (state != null) {
            List<Challenge> challenges = state.getSoloChallenges();

            if (adapter != null) {
                adapter.setChallenges(challenges);
            }

            if (challenges == null || challenges.isEmpty()) {
                emptyStateText.setVisibility(View.VISIBLE);
                emptyStateText.setText("No challenges available");
            } else {
                emptyStateText.setVisibility(View.GONE);
            }

            loadingProgress.setVisibility(state.isLoading() ? View.VISIBLE : View.GONE);
            createSoloChallengeBtn.setEnabled(!state.isLoading() && viewModel.hasUserNotes());

            if (!state.isLoading()) {
                createSoloChallengeBtn.setText("Create New Challenge");
            }

            if (state.getError() != null && !state.getError().isEmpty()) {
                showToast(state.getError());
            }
        }
    }

    private void showToast(String message) {
        if (getContext() != null) {
            Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
        }
    }
}