package com.eduno.challenges;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.eduno.R;
import com.eduno.model.Challenge;
import com.eduno.model.Question;

import java.util.Collections;
import java.util.List;

public class QuestionFragment extends Fragment {
    private static final String ARG_CHALLENGE = "challenge";
    private static final String ARG_CHALLENGE_TYPE = "challenge_type";

    private Challenge challenge;
    private String challengeType;
    private ChallengeViewModel viewModel;

    private TextView questionText;
    private RadioGroup optionsGroup;
    private Button submitButton;
    private Button nextButton;
    private ProgressBar loadingProgress;
    private TextView questionCounter;
    private TextView explanationText;

    private List<Question> questions;
    private int currentQuestionIndex = 0;
    private int score = 0;
    private boolean[] answeredCorrectly;
    private int correctAnswerIndex;

    public static QuestionFragment newInstance(Challenge challenge, String challengeType) {
        QuestionFragment fragment = new QuestionFragment();
        Bundle args = new Bundle();
        args.putParcelable(ARG_CHALLENGE, challenge);
        args.putString(ARG_CHALLENGE_TYPE, challengeType);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            challenge = getArguments().getParcelable(ARG_CHALLENGE);
            challengeType = getArguments().getString(ARG_CHALLENGE_TYPE);
            if (challenge != null) {
                questions = challenge.getQuestions();
                if (questions != null) {
                    answeredCorrectly = new boolean[questions.size()];
                }
            }
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_questions, container, false);
        initializeViews(view);
        setupClickListeners();

        if (questions != null && !questions.isEmpty()) {
            displayCurrentQuestion();
        } else {
            showErrorState();
        }

        return view;
    }

    private void initializeViews(View view) {
        questionText = view.findViewById(R.id.questionText);
        optionsGroup = view.findViewById(R.id.optionsGroup);
        submitButton = view.findViewById(R.id.submitButton);
        nextButton = view.findViewById(R.id.nextButton);
        loadingProgress = view.findViewById(R.id.loadingProgress);
        questionCounter = view.findViewById(R.id.questionCounter);
        explanationText = view.findViewById(R.id.explanationText);

        // Hide loading progress initially
        loadingProgress.setVisibility(View.GONE);
    }

    private void setupClickListeners() {
        submitButton.setOnClickListener(v -> checkAnswer());
        nextButton.setOnClickListener(v -> nextQuestion());
    }

    private void displayCurrentQuestion() {
        if (questions == null || currentQuestionIndex >= questions.size()) {
            showToast("No questions available");
            return;
        }

        Question currentQuestion = questions.get(currentQuestionIndex);

        // Set question text
        if (currentQuestion.getQuestionText() != null && !currentQuestion.getQuestionText().isEmpty()) {
            questionText.setText(currentQuestion.getQuestionText());
        } else {
            questionText.setText("Question " + (currentQuestionIndex + 1));
        }

        // Clear previous options
        optionsGroup.removeAllViews();

        // Add options
        List<String> options = currentQuestion.getOptions();
        correctAnswerIndex = currentQuestion.getCorrectAnswerIndex();
        String correctAnswer = options.get(correctAnswerIndex);
        Collections.shuffle(options);
        correctAnswerIndex = options.indexOf(correctAnswer);

        if (options != null && !options.isEmpty()) {
            for (int i = 0; i < options.size(); i++) {
                RadioButton radioButton = new RadioButton(getContext());
                radioButton.setText(options.get(i));
                radioButton.setId(i);
                radioButton.setPadding(16, 16, 16, 16);
                radioButton.setTextSize(16);
                radioButton.setButtonDrawable(R.drawable.radio_button_selector);
                radioButton.setLayoutParams(new RadioGroup.LayoutParams(
                        RadioGroup.LayoutParams.MATCH_PARENT,
                        RadioGroup.LayoutParams.WRAP_CONTENT
                ));
                optionsGroup.addView(radioButton);
            }
        } else {
            // Fallback options if no options are available
            String[] fallbackOptions = {"Option A", "Option B", "Option C", "Option D"};
            for (int i = 0; i < fallbackOptions.length; i++) {
                RadioButton radioButton = new RadioButton(getContext());
                radioButton.setText(fallbackOptions[i]);
                radioButton.setId(i);
                radioButton.setPadding(16, 16, 16, 16);
                radioButton.setTextSize(16);
                radioButton.setButtonDrawable(R.drawable.radio_button_selector);
                radioButton.setLayoutParams(new RadioGroup.LayoutParams(
                        RadioGroup.LayoutParams.MATCH_PARENT,
                        RadioGroup.LayoutParams.WRAP_CONTENT
                ));
                optionsGroup.addView(radioButton);
            }
        }

        // Update question counter
        questionCounter.setText(String.format("Question %d/%d",
                currentQuestionIndex + 1, questions.size()));

        // Reset UI state
        explanationText.setVisibility(View.GONE);
        submitButton.setEnabled(true);
        submitButton.setVisibility(View.VISIBLE);
        nextButton.setEnabled(false);
        nextButton.setVisibility(View.GONE);
        optionsGroup.setEnabled(true);

        // Clear any previous background colors
        for (int i = 0; i < optionsGroup.getChildCount(); i++) {
            View child = optionsGroup.getChildAt(i);
            child.setBackgroundColor(android.graphics.Color.TRANSPARENT);
        }
    }

    private void checkAnswer() {
        if (questions == null || currentQuestionIndex >= questions.size()) {
            return;
        }

        int selectedId = optionsGroup.getCheckedRadioButtonId();
        if (selectedId == -1) {
            showToast("Please select an answer");
            return;
        }

        boolean isCorrect = (selectedId == correctAnswerIndex);

        // Update score and track correct answers
        if (isCorrect) {
            score++;
            answeredCorrectly[currentQuestionIndex] = true;
            showToast("Correct! 🎉");
        } else {
            answeredCorrectly[currentQuestionIndex] = false;
            showToast("Incorrect 😔");
        }

        // Show explanation
        String explanation = questions.get(currentQuestionIndex).getExplanation();
        if (explanation == null || explanation.isEmpty()) {
            explanation = "No explanation provided.";
        }
        explanationText.setText(explanation);
        explanationText.setVisibility(View.VISIBLE);

        // Disable further selection
        optionsGroup.setEnabled(false);
        submitButton.setEnabled(false);
        submitButton.setVisibility(View.GONE);
        nextButton.setEnabled(true);
        nextButton.setVisibility(View.VISIBLE);

        // Highlight correct and incorrect answers
        highlightAnswers(selectedId);
    }

    private void highlightAnswers(int selectedId) {
        // Highlight correct answer in green
        RadioButton correctButton = optionsGroup.findViewById(correctAnswerIndex);
        if (correctButton != null) {
            correctButton.setBackgroundColor(getResources().getColor(android.R.color.holo_green_light, null));
            correctButton.setTextColor(getResources().getColor(android.R.color.black, null));
        }

        // Highlight incorrect selected answer in red (if wrong)
        if (selectedId != correctAnswerIndex) {
            RadioButton selectedButton = optionsGroup.findViewById(selectedId);
            if (selectedButton != null) {
                selectedButton.setBackgroundColor(getResources().getColor(android.R.color.holo_red_light, null));
                selectedButton.setTextColor(getResources().getColor(android.R.color.black, null));
            }
        }
    }

    private void nextQuestion() {
        currentQuestionIndex++;
        if (currentQuestionIndex < questions.size()) {
            displayCurrentQuestion();
        } else {
            finishChallenge();
        }
    }

    private void finishChallenge() {
        if (questions == null || questions.isEmpty()) {
            showToast("No questions to evaluate");
            return;
        }

        double percentage = (double) score / questions.size() * 100;
        String performanceMessage = getPerformanceMessage(percentage);

        if (viewModel != null) {
            boolean isDaily = "daily".equals(challengeType);
            viewModel.submitChallengeAttempt(challenge.getId(), score, isDaily);

            if (isDaily && percentage >= 60) {
                viewModel.updateDailyStreak();
            }
        }

        showResultsDialog(percentage, performanceMessage);
    }

    private String getPerformanceMessage(double percentage) {
        if (percentage >= 90) {
            return "Outstanding! 🌟";
        } else if (percentage >= 80) {
            return "Excellent work! 🎯";
        } else if (percentage >= 70) {
            return "Great job! 👍";
        } else if (percentage >= 60) {
            return "Good effort! 💪";
        } else if (percentage >= 50) {
            return "Not bad, keep practicing! 📚";
        } else {
            return "Keep studying and try again! 🔄";
        }
    }

    private void showResultsDialog(double percentage, String performanceMessage) {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(getContext());
        builder.setTitle("Challenge Complete!")
                .setMessage(String.format("Your score: %d/%d (%.1f%%)\n%s\n\n%s",
                        score, questions.size(), percentage,
                        performanceMessage,
                        getDetailedResults()))
                .setPositiveButton("Finish", (dialog, which) -> {
                    if (getActivity() != null) {
                        getActivity().onBackPressed();
                    }
                })
                .setCancelable(false)
                .show();
    }

    private String getDetailedResults() {
        if (answeredCorrectly == null) return "";

        StringBuilder results = new StringBuilder();
        for (int i = 0; i < answeredCorrectly.length; i++) {
            results.append("Q").append(i + 1).append(": ")
                    .append(answeredCorrectly[i] ? "✅" : "❌")
                    .append(i < answeredCorrectly.length - 1 ? " " : "");
        }
        return results.toString();
    }

    private void showErrorState() {
        questionText.setText("No questions available");
        questionCounter.setText("0/0");
        submitButton.setEnabled(false);
        nextButton.setEnabled(false);
        explanationText.setText("Please try generating a new challenge");
        explanationText.setVisibility(View.VISIBLE);
    }

    private void showToast(String message) {
        if (getContext() != null) {
            android.widget.Toast.makeText(getContext(), message, android.widget.Toast.LENGTH_SHORT).show();
        }
    }

    public void setViewModel(ChallengeViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void onResume() {
        super.onResume();
        // Update activity title based on challenge type
        if (getActivity() instanceof ChallengeActivity) {
            String title = "Challenge";
            if (challengeType != null) {
                switch (challengeType) {
                    case "daily":
                        title = "Daily Challenge";
                        break;
                    case "solo":
                        title = "Solo Challenge";
                        break;
                    case "group":
                        title = "Group Challenge";
                        break;
                }
            }
            ((ChallengeActivity) getActivity()).setToolbarTitle(title);
            ((ChallengeActivity) getActivity()).showBackButton(true);
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        // Reset activity title when leaving
        if (getActivity() instanceof ChallengeActivity) {
            ((ChallengeActivity) getActivity()).setToolbarTitle("Challenges");
        }
    }

    // Helper method to get current progress
    public int getCurrentProgress() {
        if (questions == null || questions.isEmpty()) return 0;
        return (int) ((currentQuestionIndex / (float) questions.size()) * 100);
    }

    // Helper method to get current question number
    public int getCurrentQuestionNumber() {
        return currentQuestionIndex + 1;
    }

    // Helper method to get total questions
    public int getTotalQuestions() {
        return questions != null ? questions.size() : 0;
    }

    // Helper method to get current score
    public int getCurrentScore() {
        return score;
    }

    // Helper method to check if challenge is completed
    public boolean isChallengeCompleted() {
        return questions != null && currentQuestionIndex >= questions.size();
    }
}
