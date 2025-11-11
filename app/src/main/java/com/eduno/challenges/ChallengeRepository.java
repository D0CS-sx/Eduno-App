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
import java.util.*;
import java.util.concurrent.TimeUnit;
import okhttp3.OkHttpClient;

public class ChallengeRepository {
    private final List<Challenge> soloChallenges;
    private final List<Challenge> groupChallenges;
    private int currentDayStreak;
    private long lastChallengeDate;
    private Challenge dailyChallenge;
    private boolean isLoading;
    private String errorMessage;
    private StateUpdateCallback stateUpdateCallback;
    private SharedPreferences preferences;
    private final OkHttpClient client;
    private Context context;
    private NotesRepository notesRepository;
    private List<Note> userNotes;
    private AIService aiService;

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
            try {
                // Build prompt for AI service
                List<String> noteTitles = getNoteTitles(notes);
                Log.d("AIService", "Generating " + questionCount + " questions from " + noteTitles.size() + " notes");

                // Generate content using AIService
                String aiResponse = aiService.generateTestContent(
                        noteTitles,
                        questionCount, // Using question count as marks
                        "Challenge System",
                        "User"
                );

                Log.d("AIService", "AI Response received: " + aiResponse);

                // Parse the AI response into questions
                List<Question> questions = parseAIResponseToQuestions(aiResponse, questionCount, notes);

                new Handler(Looper.getMainLooper()).post(() -> {
                    setLoading(false);
                    setError("");
                    Log.d("AIService", "Successfully generated " + questions.size() + " questions");
                    if (callback != null) {
                        callback.onQuestionsGenerated(questions);
                    }
                });

            } catch (Exception e) {
                Log.e("ChallengeRepository", "AI generation failed", e);
                new Handler(Looper.getMainLooper()).post(() -> {
                    List<Question> fallbackQuestions = createFallbackQuestions(questionCount, notes);
                    setLoading(false);
                    setError("Using fallback questions - AI service unavailable");
                    if (callback != null) {
                        callback.onQuestionsGenerated(fallbackQuestions);
                    }
                });
            }
        }).start();
    }

    private List<Question> parseAIResponseToQuestions(String aiResponse, int expectedCount, List<Note> sourceNotes) {
        List<Question> questions = new ArrayList<>();
        Random random = new Random();

        try {
            // Split response into lines and parse
            String[] lines = aiResponse.split("\n");
            List<String> questionBlocks = new ArrayList<>();
            StringBuilder currentBlock = new StringBuilder();

            // Group lines into question blocks
            for (String line : lines) {
                line = line.trim();
                if (line.isEmpty()) continue;

                // Detect question start (numbered questions)
                if (line.matches("^\\d+[\\).]\\s+.*") || line.matches("^Q\\d+[\\).]\\s+.*")) {
                    if (currentBlock.length() > 0) {
                        questionBlocks.add(currentBlock.toString());
                    }
                    currentBlock = new StringBuilder();
                }
                currentBlock.append(line).append("\n");
            }

            // Add the last block
            if (currentBlock.length() > 0) {
                questionBlocks.add(currentBlock.toString());
            }

            // Parse each question block
            for (String block : questionBlocks) {
                Question question = parseQuestionBlock(block, sourceNotes, random);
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

        // Fill missing questions with fallback ones
        while (questions.size() < expectedCount) {
            questions.add(createFallbackQuestion(questions.size() + 1, sourceNotes, random));
        }

        return questions.subList(0, Math.min(questions.size(), expectedCount));
    }

    private Question parseQuestionBlock(String block, List<Note> sourceNotes, Random random) {
        Question question = new Question();
        String[] lines = block.split("\n");
        List<String> options = new ArrayList<>();
        String questionText = "";

        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty()) continue;

            // Extract question text (remove numbering)
            if (line.matches("^\\d+[\\).]\\s+.*") || line.matches("^Q\\d+[\\).]\\s+.*")) {
                questionText = line.replaceAll("^\\d+[\\).]\\s*", "")
                        .replaceAll("^Q\\d+[\\).]\\s*", "");
                question.setQuestionText(questionText);
            }
            // Detect options (A), B), etc.)
            else if (line.matches("^[A-D][\\).]\\s+.*")) {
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
            // Create default options if none found
            question.setOptions(createDefaultOptions(sourceNotes, random));
        }

        // Set random correct answer if not determined
        if (question.getCorrectAnswerIndex() == 0 && !question.getOptions().isEmpty()) {
            question.setCorrectAnswerIndex(random.nextInt(question.getOptions().size()));
        }

        // Set explanation
        question.setExplanation("This question is based on your selected notes: " +
                getRandomNoteContext(sourceNotes, random));

        return question;
    }

    private List<String> createDefaultOptions(List<Note> notes, Random random) {
        String context = getRandomNoteContext(notes, random);
        return Arrays.asList(
                "Correct answer based on " + context,
                "Common misconception about " + context,
                "Unrelated but plausible concept",
                "Partially correct but incomplete understanding"
        );
    }

    private List<Question> createFallbackQuestions(int questionCount, List<Note> notes) {
        List<Question> questions = new ArrayList<>();
        Random random = new Random();

        for (int i = 0; i < questionCount; i++) {
            questions.add(createFallbackQuestion(i + 1, notes, random));
        }

        return questions;
    }

    private Question createFallbackQuestion(int number, List<Note> notes, Random random) {
        Question question = new Question();

        String noteContext = getRandomNoteContext(notes, random);
        String[] questionTemplates = {
                "What is the main concept discussed in " + noteContext + "?",
                "Which principle is most important in " + noteContext + "?",
                "How would you apply the knowledge from " + noteContext + " in practice?",
                "What is a key takeaway from " + noteContext + "?",
                "Which statement best describes the content of " + noteContext + "?"
        };

        question.setQuestionText(questionTemplates[random.nextInt(questionTemplates.length)]);

        // Create realistic options
        List<String> options = Arrays.asList(
                "The correct understanding based on the source material",
                "A common misconception about this topic",
                "An unrelated but plausible concept",
                "A partially correct but incomplete answer"
        );

        // Shuffle options
        Collections.shuffle(options);
        question.setOptions(options);

        // Set correct answer (first option after shuffle)
        question.setCorrectAnswerIndex(0);

        question.setExplanation("This question tests your understanding of " + noteContext + " based on your notes.");

        return question;
    }

    private String getRandomNoteContext(List<Note> notes, Random random) {
        if (notes.isEmpty()) return "the study material";
        Note note = notes.get(random.nextInt(notes.size()));
        return note.getTitle();
    }

    private List<String> getNoteTitles(List<Note> notes) {
        List<String> titles = new ArrayList<>();
        for (Note note : notes) {
            titles.add(note.getTitle());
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