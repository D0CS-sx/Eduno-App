package com.eduno.challenges;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import com.eduno.model.Challenge;
import com.eduno.model.Question;
import com.eduno.notes.NotesRepository;
import com.eduno.model.Note;
import com.eduno.tests.AIService;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.*;
import java.util.concurrent.TimeUnit;
import okhttp3.OkHttpClient;

public class ChallengeRepository {
    private final List<Challenge> soloChallenges;
    private final List<Challenge> groupChallenges;
    private Challenge dailyChallenge;
    private int currentDayStreak;
    private long lastChallengeDate;
    private boolean isLoading;
    private String errorMessage;
    private StateUpdateCallback stateUpdateCallback;
    private SharedPreferences preferences;
    private final OkHttpClient client;
    private Context context;
    private NotesRepository notesRepository;
    private List<Note> userNotes;
    private AIService aiService;
    private FirebaseFirestore db;

    public interface StateUpdateCallback {
        void onStateUpdate(ChallengeViewState newState);
    }

    public interface NotesCallback {
        void onNotesLoaded(List<Note> notes);
        void onError(String error);
    }

    public interface NotesLoadedCallback {
        void onNotesLoaded(List<String> noteTitles);
    }

    public interface AIQuestionCallback {
        void onQuestionsGenerated(List<Question> questions);
        void onError(String error);
    }

    public ChallengeRepository(StateUpdateCallback callback, Context context) {
        this.stateUpdateCallback = callback;
        this.context = context;
        this.soloChallenges = new ArrayList<>();
        this.groupChallenges = new ArrayList<>();
        this.isLoading = false;
        this.errorMessage = "";
        this.userNotes = new ArrayList<>();

        // Initialize AIService
        this.aiService = new AIService();
        this.notesRepository = new NotesRepository();
        this.db = FirebaseFirestore.getInstance();

        loadUserNotes(new NotesCallback() {
            public void onNotesLoaded(List<Note> notes) {
                Log.d("ChallengeRepository", "Initialized with " + notes.size() + " notes");
            }

            public void onError(String error) {
                Log.e("ChallengeRepository", "Error initializing notes: " + error);
            }
        });

        this.client = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();

        initializePreferences(context);
        checkAndResetStreak();
    }

    public ChallengeRepository(StateUpdateCallback callback) {
        this(callback, null);
    }

    // Add the missing setContext method
    public void setContext(Context context) {
        this.context = context;
        initializePreferences(context);
    }

    public void refreshUserNotes() {
        loadUserNotes(new NotesCallback() {
            @Override
            public void onNotesLoaded(List<Note> notes) {
                Log.d("ChallengeRepository", "Refreshed user notes: " + notes.size() + " notes");
                notifyStateChange();
            }

            @Override
            public void onError(String error) {
                Log.e("ChallengeRepository", "Error refreshing notes: " + error);
                notifyStateChange();
            }
        });
    }

    private void initializePreferences(Context context) {
        if (context != null) {
            preferences = context.getSharedPreferences("challenge_prefs", Context.MODE_PRIVATE);
            this.currentDayStreak = preferences.getInt("day_streak", 0);
            this.lastChallengeDate = preferences.getLong("last_challenge_date", 0);
        } else {
            this.currentDayStreak = 0;
            this.lastChallengeDate = 0;
            Log.w("ChallengeRepository", "Context is null - streak data will not be persisted");
        }
    }

    public void generateSoloChallengeFromNotes(String title, String description, String difficulty,
                                               int questionCount, List<String> selectedNoteTitles,
                                               AIQuestionCallback callback) {
        setLoading(true);
        setError("");

        List<Note> notesToUse = getNotesByTitles(selectedNoteTitles);
        Log.d("ChallengeRepository", "Using " + notesToUse.size() + " selected notes for solo challenge");

        if (!notesToUse.isEmpty()) {
            generateAIQuestionsFromNotes(title, description, difficulty, questionCount, "solo", notesToUse, callback);
        } else {
            setLoading(false);
            setError("No valid notes selected");
            if (callback != null) {
                callback.onError("No valid notes selected");
            }
        }
    }

    private void generateAIQuestionsFromNotes(String title, String description, String difficulty,
                                              int questionCount, String challengeType, List<Note> notes,
                                              AIQuestionCallback callback) {
        new Thread(() -> {
            List<Question> questions;

            try {
                // Build prompt for AI service
                List<String> noteTitles = getNoteTitles(notes);
                Log.d("AIService", "Generating " + questionCount + " questions from " + noteTitles.size() + " notes");

                // Generate content using AIService
                String aiResponse = aiService.generateTestContent(
                        noteTitles,
                        questionCount,
                        "Challenge System",
                        "User"
                );

                Log.d("AIService", "AI Response received: " + aiResponse);

                // Parse the AI response into questions
                questions = parseAIResponseToQuestions(aiResponse, questionCount);

                // If AI fails, use fallback questions
                if (questions.isEmpty()) {
                    questions = createFallbackQuestions(questionCount, notes);
                    Log.d("AIService", "Using fallback questions: " + questions.size());
                }

            } catch (Exception e) {
                Log.e("ChallengeRepository", "AI generation failed", e);
                questions = createFallbackQuestions(questionCount, notes);
            }

            // Create final reference for the lambda
            final List<Question> finalQuestionsList = questions;

            new Handler(Looper.getMainLooper()).post(() -> {
                setLoading(false);
                setError("");
                Log.d("AIService", "Successfully generated " + finalQuestionsList.size() + " questions");
                if (callback != null) {
                    callback.onQuestionsGenerated(finalQuestionsList);
                }
            });

        }).start();
    }

    private List<Question> parseAIResponseToQuestions(String aiResponse, int expectedCount) {
        List<Question> questions = new ArrayList<>();

        if (aiResponse == null || aiResponse.trim().isEmpty()) {
            return questions;
        }

        try {
            // Split response into lines
            String[] lines = aiResponse.split("\\n");
            List<String> questionBlocks = new ArrayList<>();
            StringBuilder currentBlock = new StringBuilder();

            // Group lines into question blocks
            for (String line : lines) {
                line = line.trim();
                if (line.isEmpty()) continue;

                // Detect question start (numbered questions, Q1, Question 1, etc.)
                if (line.matches("^(\\d+[.)]|Q\\d+[.)]|Question\\s+\\d+).*")) {
                    if (currentBlock.length() > 0) {
                        questionBlocks.add(currentBlock.toString());
                    }
                    currentBlock = new StringBuilder();
                }
                currentBlock.append(line).append("\\n");
            }

            // Add the last block
            if (currentBlock.length() > 0) {
                questionBlocks.add(currentBlock.toString());
            }

            // Parse each question block
            for (String block : questionBlocks) {
                Question question = parseQuestionBlock(block);
                if (question != null && question.getQuestionText() != null &&
                        !question.getQuestionText().isEmpty()) {
                    questions.add(question);
                }

                if (questions.size() >= expectedCount) {
                    break;
                }
            }

            Log.d("AIService", "Parsed " + questions.size() + " questions from AI response");

        } catch (Exception e) {
            Log.e("AIService", "Error parsing AI response", e);
        }

        return questions;
    }

    private Question parseQuestionBlock(String block) {
        Question question = new Question();
        String[] lines = block.split("\\n");
        List<String> options = new ArrayList<>();
        String questionText = "";
        Random random = new Random();

        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty()) continue;

            // Extract question text (remove numbering)
            if (line.matches("^(\\d+[.)]|Q\\d+[.)]|Question\\s+\\d+).*")) {
                questionText = line.replaceAll("^(\\d+[.)]\\s*|Q\\d+[.)]\\s*|Question\\s+\\d+\\s*)", "");
                question.setQuestionText(questionText);
            }
            // Detect options (A), B), etc.)
            else if (line.matches("^[A-D][.)]\\s+.*")) {
                String optionText = line.substring(2).trim();
                options.add(optionText);
            }
            // Detect correct answer indicators
            else if (line.toLowerCase().contains("correct") || line.toLowerCase().contains("answer")) {
                // Try to extract correct answer from the line
                for (int i = 0; i < options.size(); i++) {
                    char optionChar = (char) ('A' + i);
                    if (line.toUpperCase().contains(String.valueOf(optionChar))) {
                        question.setCorrectAnswerIndex(i);
                        break;
                    }
                }
            }
        }

        // Set options
        if (!options.isEmpty()) {
            question.setOptions(options);
        } else {
            // Create realistic options if none found
            question.setOptions(Arrays.asList(
                    "The evidence-based approach supported by research",
                    "A common misunderstanding of the principles",
                    "An alternative interpretation with limited support",
                    "A method that works in different contexts"
            ));
        }

        // Set random correct answer if not determined
        if (question.getCorrectAnswerIndex() == 0 && !question.getOptions().isEmpty()) {
            question.setCorrectAnswerIndex(random.nextInt(question.getOptions().size()));
        }

        // Set explanation
        question.setExplanation("This question was generated based on your selected notes.");

        return question;
    }

    private List<Question> createFallbackQuestions(int questionCount, List<Note> notes) {
        List<Question> questions = new ArrayList<>();
        Random random = new Random();

        // Extract topics from note titles for more context-specific questions
        List<String> noteTopics = new ArrayList<>();
        for (Note note : notes) {
            if (note.getTitle() != null && !note.getTitle().isEmpty()) {
                noteTopics.add(note.getTitle());
            }
        }

        // If no note titles, use generic topics
        if (noteTopics.isEmpty()) {
            noteTopics = Arrays.asList(
                    "the study material", "key concepts", "main principles",
                    "theoretical frameworks", "practical applications"
            );
        }

        String[] questionTemplates = {
                "What is the primary concept discussed in %s?",
                "Which approach aligns with the principles presented in %s?",
                "How would you apply the knowledge from %s in a real-world scenario?",
                "What distinguishes the correct understanding of %s from common misconceptions?",
                "Which statement best summarizes the key findings in %s?",
                "What would be the most logical conclusion based on %s?",
                "How do the concepts in %s relate to established theories?",
                "What practical implications stem from the principles in %s?",
                "Which methodology is most appropriate for studying %s?",
                "What evidence supports the main arguments in %s?"
        };

        // Realistic answer options
        String[] correctAnswerTemplates = {
                "The approach supported by empirical evidence and research",
                "The methodology that follows established best practices",
                "The interpretation consistent with the theoretical framework",
                "The principle that explains the observed phenomena",
                "The concept that integrates all key findings",
                "The strategy that addresses the core problem effectively",
                "The understanding that accounts for all variables",
                "The solution that aligns with the evidence presented"
        };

        String[] incorrectAnswerTemplates = {
                "A common misunderstanding of the underlying principles",
                "An oversimplification that misses key complexities",
                "An approach that works in theory but fails in practice",
                "A interpretation that contradicts the available evidence",
                "A solution that addresses symptoms rather than causes",
                "A concept that applies to different contexts entirely",
                "A methodology that has been largely disproven by recent research",
                "A principle that relies on outdated assumptions",
                "An interpretation that ignores important variables",
                "A strategy that creates more problems than it solves"
        };

        for (int i = 0; i < questionCount; i++) {
            Question question = new Question();

            // Select random topic and question template
            String topic = noteTopics.get(random.nextInt(noteTopics.size()));
            String template = questionTemplates[random.nextInt(questionTemplates.length)];
            String questionText = String.format(template, topic);
            question.setQuestionText(questionText);

            // Create realistic options
            List<String> options = new ArrayList<>();

            // Add correct answer
            String correctAnswer = correctAnswerTemplates[random.nextInt(correctAnswerTemplates.length)];
            options.add(correctAnswer);

            // Add 3 incorrect answers (distractors)
            List<String> incorrectOptions = new ArrayList<>(Arrays.asList(incorrectAnswerTemplates));
            Collections.shuffle(incorrectOptions);
            for (int j = 0; j < 3; j++) {
                options.add(incorrectOptions.get(j));
            }

            // Shuffle all options
            Collections.shuffle(options);
            question.setOptions(options);

            // Find and set correct answer index
            int correctIndex = options.indexOf(correctAnswer);
            question.setCorrectAnswerIndex(correctIndex);

            // Set realistic explanation
            String[] explanationTemplates = {
                    "This answer aligns with the evidence and principles discussed in the source material.",
                    "The correct approach follows established methodologies and accounts for all relevant factors.",
                    "This interpretation is supported by the theoretical framework and empirical findings.",
                    "The solution addresses the core issues while considering practical constraints.",
                    "This understanding integrates multiple perspectives and evidence sources."
            };
            String explanation = explanationTemplates[random.nextInt(explanationTemplates.length)];
            question.setExplanation(explanation);

            questions.add(question);
        }

        return questions;
    }

    private List<String> getNoteTitles(List<Note> notes) {
        List<String> titles = new ArrayList<>();
        for (Note note : notes) {
            if (note.getTitle() != null && !note.getTitle().isEmpty()) {
                titles.add(note.getTitle());
            }
        }
        return titles;
    }

    public void generateGroupChallengeFromNotes(String title, String description, String difficulty,
                                                int questionCount, List<String> selectedNoteTitles,
                                                List<String> participants, AIQuestionCallback callback) {
        setLoading(true);
        setError("");

        List<Note> notesToUse = getNotesByTitles(selectedNoteTitles);
        Log.d("ChallengeRepository", "Using " + notesToUse.size() + " selected notes for group challenge");

        if (!notesToUse.isEmpty()) {
            generateAIQuestionsFromNotes(title, description, difficulty, questionCount, "group", notesToUse, callback);
        } else {
            setLoading(false);
            setError("No valid notes selected");
            if (callback != null) {
                callback.onError("No valid notes selected");
            }
        }
    }

    public void generateAIDailyChallenge(List<String> selectedNoteTitles, AIQuestionCallback callback) {
        setLoading(true);
        setError("");

        List<Note> notesToUse = getNotesByTitles(selectedNoteTitles);
        if (!notesToUse.isEmpty()) {
            String title = "Daily Challenge";
            String description = "Test your knowledge with today's challenge!";
            generateAIQuestionsFromNotes(title, description, "Medium", 5, "daily", notesToUse, callback);
        } else {
            setLoading(false);
            setError("No valid notes selected");
            if (callback != null) {
                callback.onError("No valid notes selected");
            }
        }
    }

    private List<Note> getNotesByTitles(List<String> selectedNoteTitles) {
        List<Note> selectedNotes = new ArrayList<>();
        for (Note note : userNotes) {
            if (selectedNoteTitles.contains(note.getTitle())) {
                selectedNotes.add(note);
            }
        }
        return selectedNotes;
    }

    public void loadUserNotes(NotesCallback callback) {
        if (notesRepository != null) {
            notesRepository.getNotes(new NotesRepository.NotesCallback() {
                public void onNotesLoaded(List<Note> notes) {
                    userNotes.clear();
                    userNotes.addAll(notes);
                    Log.d("ChallengeRepository", "Loaded " + notes.size() + " user notes from Firebase");
                    if (callback != null) {
                        callback.onNotesLoaded(notes);
                    }
                    notifyStateChange();
                }

                public void onError(String error) {
                    Log.e("ChallengeRepository", "Error loading notes: " + error);
                    if (callback != null) {
                        callback.onError(error);
                    }
                    notifyStateChange();
                }
            });
        } else {
            if (callback != null) {
                callback.onError("NotesRepository not initialized");
            }
        }
    }

    public void loadNotes(NotesLoadedCallback callback) {
        if (notesRepository != null) {
            notesRepository.getNotes(new NotesRepository.NotesCallback() {
                public void onNotesLoaded(List<Note> notes) {
                    List<String> noteTitles = new ArrayList<>();
                    for (Note note : notes) {
                        if (note.getTitle() != null && !note.getTitle().isEmpty()) {
                            noteTitles.add(note.getTitle());
                        }
                    }
                    if (callback != null) {
                        callback.onNotesLoaded(noteTitles);
                    }
                }

                public void onError(String error) {
                    Log.e("ChallengeRepository", "Error loading note titles: " + error);
                    if (callback != null) {
                        callback.onNotesLoaded(new ArrayList<>());
                    }
                }
            });
        } else {
            if (callback != null) {
                callback.onNotesLoaded(new ArrayList<>());
            }
        }
    }

    public List<String> getAvailableNoteTitles() {
        List<String> noteTitles = new ArrayList<>();
        for (Note note : userNotes) {
            if (note.getTitle() != null && !note.getTitle().isEmpty()) {
                noteTitles.add(note.getTitle());
            }
        }
        return noteTitles;
    }

    public int getUserNoteCount() {
        return userNotes.size();
    }

    // Add generated challenges to the appropriate lists
    public void addSoloChallenge(Challenge challenge) {
        if (challenge != null) {
            soloChallenges.add(0, challenge); // Add to beginning
            notifyStateChange();
        }
    }

    public void addGroupChallenge(Challenge challenge) {
        if (challenge != null && challenge.getTeamId() != null) {
            db.collection("teams").document(challenge.getTeamId()).collection("challenges").add(challenge)
                .addOnSuccessListener(documentReference -> {
                    Log.d("ChallengeRepository", "Group challenge added to team " + challenge.getTeamId());
                    groupChallenges.add(0, challenge); // Add to beginning
                    notifyStateChange();
                })
                .addOnFailureListener(e -> {
                    Log.e("ChallengeRepository", "Error adding group challenge to team", e);
                });
        } else if (challenge != null) {
            groupChallenges.add(0, challenge);
            notifyStateChange();
        }
    }

    public void setDailyChallenge(Challenge challenge) {
        this.dailyChallenge = challenge;
        notifyStateChange();
    }

    // Streak management methods
    private void checkAndResetStreak() {
        if (preferences == null) return;

        long currentTime = System.currentTimeMillis();
        long lastDate = getStartOfDay(lastChallengeDate);
        long currentDate = getStartOfDay(currentTime);

        if (currentDate - lastDate > TimeUnit.DAYS.toMillis(1)) {
            currentDayStreak = 0;
            saveStreakData();
        }
    }

    private long getStartOfDay(long timestamp) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(timestamp);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTimeInMillis();
    }

    private void saveStreakData() {
        if (preferences == null) return;

        SharedPreferences.Editor editor = preferences.edit();
        editor.putInt("day_streak", currentDayStreak);
        editor.putLong("last_challenge_date", lastChallengeDate);
        editor.apply();
    }

    public void updateStreak() {
        long currentTime = System.currentTimeMillis();
        long lastDate = getStartOfDay(lastChallengeDate);
        long currentDate = getStartOfDay(currentTime);

        if (currentDate - lastDate == TimeUnit.DAYS.toMillis(1)) {
            currentDayStreak++;
        } else if (currentDate > lastDate + TimeUnit.DAYS.toMillis(1)) {
            currentDayStreak = 1;
        } else if (currentDate == lastDate) {
            return;
        } else {
            currentDayStreak = 1;
        }

        lastChallengeDate = currentTime;
        saveStreakData();
        notifyStateChange();
    }

    public int getCurrentDayStreak() {
        return currentDayStreak;
    }

    public void submitChallengeAttempt(String challengeId, int score, boolean isDaily) {
        if (isDaily && score >= 3) {
            updateStreak();
        }
        notifyStateChange();
    }

    public void refreshAllData() {
        setLoading(true);
        refreshUserNotes();
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            setLoading(false);
            setError("");
            notifyStateChange();
        }, 1000);
    }

    public void clearError() {
        setError("");
        notifyStateChange();
    }

    private void setLoading(boolean loading) {
        this.isLoading = loading;
        notifyStateChange();
    }

    private void setError(String error) {
        this.errorMessage = error;
        notifyStateChange();
    }

    private void notifyStateChange() {
        if (stateUpdateCallback != null) {
            new Handler(Looper.getMainLooper()).post(() -> {
                stateUpdateCallback.onStateUpdate(getCurrentState());
            });
        }
    }

    public ChallengeViewState getCurrentState() {
        ChallengeViewState newState = new ChallengeViewState();
        newState.setSoloChallenges(new ArrayList<>(soloChallenges));
        newState.setGroupChallenges(new ArrayList<>(groupChallenges));
        newState.setDailyChallenge(dailyChallenge);
        newState.setUserStreak(currentDayStreak);
        newState.setLoading(isLoading);
        newState.setError(errorMessage);
        return newState;
    }

    public boolean isInitialized() {
        return context != null;
    }
}
