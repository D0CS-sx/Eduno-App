package com.eduno.challenges;

import android.os.Bundle;
import android.text.Editable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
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
        if (isAdded()) {
            requireActivity().runOnUiThread(() -> updateUI(state));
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
                    if (isAdded()) {
                        requireActivity().runOnUiThread(() -> updateNotesInfo(notes));
                    }
                }

                @Override
                public void onError(String error) {
                    if (isAdded()) {
                        requireActivity().runOnUiThread(() -> {
                            notesInfoText.setText(R.string.error_loading_notes);
                            createSoloChallengeBtn.setEnabled(false);
                            createSoloChallengeBtn.setText(R.string.error_loading_notes_button);
                        });
                    }
                }
            });
        }
    }

    private void updateNotesInfo(List<Note> notes) {
        if (notes.isEmpty()) {
            notesInfoText.setText(R.string.no_notes_found);
            createSoloChallengeBtn.setEnabled(false);
            createSoloChallengeBtn.setText(R.string.upload_notes_first);
        } else {
            StringBuilder infoText = new StringBuilder(getString(R.string.found_notes, notes.size()));
            for (int i = 0; i < Math.min(notes.size(), 3); i++) {
                infoText.append(getString(R.string.notes_summary, notes.get(i).getTitle()));
            }
            if (notes.size() > 3) {
                infoText.append(getString(R.string.more_notes, notes.size() - 3));
            }
            notesInfoText.setText(infoText.toString());
            createSoloChallengeBtn.setEnabled(true);
            createSoloChallengeBtn.setText(R.string.create_new_challenge);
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
                showToast(getString(R.string.no_questions_available));
            }
        });
    }

    private void setupClickListeners() {
        createSoloChallengeBtn.setOnClickListener(v -> {
            if (viewModel != null && viewModel.hasUserNotes()) {
                showCreateSoloChallengeDialog();
            } else {
                showToast(getString(R.string.upload_notes_first_toast));
            }
        });
    }

    private void showCreateSoloChallengeDialog() {
        MaterialAlertDialogBuilder dialogBuilder = new MaterialAlertDialogBuilder(requireContext());
        dialogBuilder.setTitle(R.string.create_new_challenge);

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_create_solo_challenge, null);
        dialogBuilder.setView(dialogView);

        TextInputEditText titleInput = dialogView.findViewById(R.id.titleInput);
        TextInputEditText descriptionInput = dialogView.findViewById(R.id.descriptionInput);
        Spinner difficultySpinner = dialogView.findViewById(R.id.difficultySpinner);
        TextInputEditText questionCountInput = dialogView.findViewById(R.id.questionCountInput);
        LinearLayout notesSelectionLayout = dialogView.findViewById(R.id.notesSelectionLayout);
        TextView notesSummary = dialogView.findViewById(R.id.notesSummary);
        TextView validationMessage = dialogView.findViewById(R.id.validationMessage);

        Editable text = questionCountInput.getText();
        if (text == null || text.toString().isEmpty()) {
            questionCountInput.setText(R.string.default_question_count);
        }

        setupDifficultySpinner(difficultySpinner);
        loadUserNotesForSelection(notesSelectionLayout, notesSummary);

        dialogBuilder.setPositiveButton(R.string.generate_test_button, (dialog, which) -> {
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

        dialogBuilder.setNegativeButton(android.R.string.cancel, null);
        dialogBuilder.show();
    }

    private boolean validateChallengeInputs(String title, String description, String questionCountStr,
                                            List<String> selectedNoteTitles, TextView validationMessage) {
        if (title.isEmpty()) {
            showValidationError(validationMessage, getString(R.string.please_enter_challenge_title));
            return false;
        }

        if (description.isEmpty()) {
            showValidationError(validationMessage, getString(R.string.please_enter_challenge_description));
            return false;
        }

        if (questionCountStr.isEmpty()) {
            showValidationError(validationMessage, getString(R.string.please_enter_number_of_questions));
            return false;
        }

        try {
            int questionCount = Integer.parseInt(questionCountStr);
            if (questionCount < 1 || questionCount > 20) {
                showValidationError(validationMessage, getString(R.string.please_enter_between_1_and_20_questions));
                return false;
            }
        } catch (NumberFormatException e) {
            showValidationError(validationMessage, getString(R.string.please_enter_valid_number_for_questions));
            return false;
        }

        if (selectedNoteTitles.isEmpty()) {
            showValidationError(validationMessage, getString(R.string.please_select_at_least_one_note));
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
                    if (isAdded()) {
                        requireActivity().runOnUiThread(() -> populateNotesSelection(notesLayout, notesSummary, notes));
                    }
                }

                @Override
                public void onError(String error) {
                    if (isAdded()) {
                        requireActivity().runOnUiThread(() -> {
                            if (notesSummary != null) {
                                notesSummary.setText(R.string.error_loading_notes);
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
            noNotesText.setText(R.string.no_notes_available);
            noNotesText.setTextColor(ContextCompat.getColor(requireContext(), android.R.color.holo_red_dark));
            noNotesText.setPadding(0, 16, 0, 16);
            notesLayout.addView(noNotesText);
            if (notesSummary != null) {
                notesSummary.setText(R.string.no_notes_available);
            }
            return;
        }

        if (notesSummary != null) {
            notesSummary.setText(R.string.select_notes_to_use);
        }

        LayoutInflater inflater = LayoutInflater.from(getContext());

        // Use CheckedTextView as the inflated view is of that type
        final CheckedTextView selectAll = (CheckedTextView) inflater.inflate(R.layout.custom_list_item_multiple_choice, notesLayout, false);
        selectAll.setText(R.string.select_all_notes);
        selectAll.setChecked(true);
        selectAll.setOnClickListener(v -> {
            // Since CheckedTextView does not have an OnCheckedChangeListener, we handle it with a ClickListener.
            // We manually toggle the state on click.
            selectAll.toggle();
            boolean isChecked = selectAll.isChecked();
            for (int i = 0; i < notesLayout.getChildCount(); i++) {
                View child = notesLayout.getChildAt(i);
                if (child instanceof CheckedTextView && child != selectAll) {
                    ((CheckedTextView) child).setChecked(isChecked);
                }
            }
        });
        notesLayout.addView(selectAll);

        View divider = new View(getContext());
        divider.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                1
        ));
        divider.setBackgroundColor(ContextCompat.getColor(requireContext(), android.R.color.darker_gray));
        notesLayout.addView(divider);

        for (Note note : notes) {
            CheckedTextView checkBox = (CheckedTextView) inflater.inflate(R.layout.custom_list_item_multiple_choice, notesLayout, false);
            checkBox.setText(note.getTitle());
            checkBox.setTag(note.getTitle());
            checkBox.setChecked(true);
            // We need to allow the user to toggle each checkbox individually.
            checkBox.setOnClickListener(v -> ((CheckedTextView) v).toggle());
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
            // We now check for CheckedTextView instead of CheckBox
            if (child instanceof CheckedTextView) {
                CheckedTextView ctv = (CheckedTextView) child;
                // Exclude the "Select All" item from the list of titles
                if (!getString(R.string.select_all_notes).equals(ctv.getText().toString()) &&
                        ctv.isChecked()) {
                    selectedTitles.add(ctv.getText().toString());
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
            showToast(getString(R.string.please_enter_valid_number_for_questions));
            return;
        }

        showGeneratingState(true, getString(R.string.generating_with_ai));

        // Use the unified AI generation method
        viewModel.generateChallengeWithAI(title, description, difficulty, questionCount,
                selectedNoteTitles, "solo", null, new ChallengeViewModel.ChallengeGenerationCallback() {
                    @Override
                    public void onChallengeGenerated(Challenge challenge) {
                        showGeneratingState(false, "");
                        showToast(getString(R.string.ai_challenge_created, challenge.getQuestions().size()));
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
                        showToast(getString(R.string.ai_generation_failed, error));
                    }
                });
    }

    private void showGeneratingState(boolean generating, String message) {
        if (isAdded()) {
            requireActivity().runOnUiThread(() -> {
                if (generating) {
                    createSoloChallengeBtn.setEnabled(false);
                    createSoloChallengeBtn.setText(message);
                    loadingProgress.setVisibility(View.VISIBLE);
                } else {
                    createSoloChallengeBtn.setEnabled(true);
                    createSoloChallengeBtn.setText(R.string.create_new_challenge);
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
                emptyStateText.setText(R.string.no_challenges_available);
            } else {
                emptyStateText.setVisibility(View.GONE);
            }

            loadingProgress.setVisibility(state.isLoading() ? View.VISIBLE : View.GONE);
            createSoloChallengeBtn.setEnabled(!state.isLoading() && viewModel.hasUserNotes());

            if (!state.isLoading()) {
                createSoloChallengeBtn.setText(R.string.create_new_challenge);
            }

            if (state.getError() != null && !state.getError().isEmpty()) {
                showToast(state.getError());
            }
        }
    }

    private void showToast(String message) {
        if (isAdded()) {
            Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
        }
    }
}
