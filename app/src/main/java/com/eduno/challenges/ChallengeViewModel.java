package com.eduno.challenges;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import androidx.lifecycle.ViewModel;

import com.eduno.chat.Team;
import com.eduno.model.Challenge;
import com.eduno.model.Note;
import com.eduno.model.Question;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.*;

public class ChallengeViewModel extends ViewModel {
    private ChallengeRepository repository;
    private ChallengeViewState currentState;
    private List<StateChangeListener> listeners;

    public ChallengeViewModel() {
        this.currentState = new ChallengeViewState();
        this.listeners = new ArrayList<>();
    }

    public ChallengeViewModel(Context context) {
        this.currentState = new ChallengeViewState();
        this.listeners = new ArrayList<>();
        if (context != null) {
            this.repository = new ChallengeRepository(this::onStateChanged, context);
        }
    }

    public void initializeRepository(Context context) {
        if (this.repository == null && context != null) {
            this.repository = new ChallengeRepository(this::onStateChanged, context);
        } else if (this.repository != null) {
            this.repository.setContext(context);
        }
    }

    public interface StateChangeListener {
        void onStateChanged(ChallengeViewState state);
    }

    public interface NotesCallback {
        void onNotesLoaded(List<Note> notes);
        void onError(String error);
    }

    public interface NotesTitlesCallback {
        void onNotesTitlesLoaded(List<String> noteTitles);
    }

    public interface ChallengeGenerationCallback {
        void onChallengeGenerated(Challenge challenge);
        void onValidationError(String error);
        void onGenerationError(String error);
    }

    public interface TeamsCallback {
        void onTeamsLoaded(List<Team> teams);
        void onError(String error);
    }

    // ScoreEntry class for leaderboard
    public static class ScoreEntry {
        private String userName;
        private int score;
        private String userId;

        public ScoreEntry() {
            // Default constructor required for Firestore
        }

        public ScoreEntry(String userName, int score) {
            this.userName = userName;
            this.score = score;
        }

        public ScoreEntry(String userName, int score, String userId) {
            this.userName = userName;
            this.score = score;
            this.userId = userId;
        }

        // Getters and setters
        public String getUserName() { return userName; }
        public void setUserName(String userName) { this.userName = userName; }

        public int getScore() { return score; }
        public void setScore(int score) { this.score = score; }

        public String getUserId() { return userId; }
        public void setUserId(String userId) { this.userId = userId; }
    }

    // Load user notes from repository
    public void loadUserNotes(NotesCallback callback) {
        if (repository != null) {
            repository.loadUserNotes(new ChallengeRepository.NotesCallback() {
                public void onNotesLoaded(List<Note> notes) {
                    if (callback != null) {
                        callback.onNotesLoaded(notes);
                    }
                }

                public void onError(String error) {
                    if (callback != null) {
                        callback.onError(error);
                    }
                }
            });
        } else {
            if (callback != null) {
                callback.onError("Repository not initialized");
            }
        }
    }

    // Load user teams from chat system
    public void loadUserTeams(TeamsCallback callback) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        FirebaseAuth auth = FirebaseAuth.getInstance();

        if (auth.getCurrentUser() == null) {
            if (callback != null) {
                callback.onError("User not authenticated");
            }
            return;
        }

        String userId = auth.getCurrentUser().getUid();

        db.collection("teams")
                .whereArrayContains("members", userId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        List<Team> teams = new ArrayList<>();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Team team = document.toObject(Team.class);
                            team.setId(document.getId());
                            teams.add(team);
                        }
                        if (callback != null) {
                            callback.onTeamsLoaded(teams);
                        }
                    } else {
                        if (callback != null) {
                            callback.onError("Failed to load teams: " + task.getException().getMessage());
                        }
                    }
                });
    }

    // Load team notes from chat system - UPDATED to use chat.Note
    public void loadTeamNotes(String teamId, NotesCallback callback) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        FirebaseAuth auth = FirebaseAuth.getInstance();

        if (auth.getCurrentUser() == null) {
            if (callback != null) {
                callback.onError("User not authenticated");
            }
            return;
        }

        db.collection("teams")
                .document(teamId)
                .collection("notes")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        List<Note> notes = new ArrayList<>();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            try {
                                // Convert chat.Note to challenge system Note
                                com.eduno.chat.Note chatNote = document.toObject(com.eduno.chat.Note.class);
                                Note challengeNote = new Note();
                                challengeNote.setTitle(chatNote.getTitle());
                                challengeNote.setContent(chatNote.getContent());
                                challengeNote.setId(document.getId());
                                notes.add(challengeNote);
                            } catch (Exception e) {
                                Log.e("ChallengeViewModel", "Error converting chat note: " + e.getMessage());
                            }
                        }
                        if (callback != null) {
                            callback.onNotesLoaded(notes);
                        }
                    } else {
                        if (callback != null) {
                            callback.onError("Failed to load team notes: " + task.getException().getMessage());
                        }
                    }
                });
    }

    // Generate solo challenge using specific notes
    public void generateCustomSoloChallenge(String title, String description, String difficulty,
                                            int questionCount, List<String> selectedNoteTitles,
                                            ChallengeGenerationCallback callback) {
        if (repository == null) {
            if (callback != null) {
                callback.onGenerationError("Repository not initialized");
            }
            return;
        }

        // Validate inputs
        if (title == null || title.trim().isEmpty()) {
            if (callback != null) {
                callback.onValidationError("Title cannot be empty");
            }
            return;
        }

        if (selectedNoteTitles == null || selectedNoteTitles.isEmpty()) {
            if (callback != null) {
                callback.onValidationError("Please select at least one note");
            }
            return;
        }

        repository.generateSoloChallengeFromNotes(title, description, difficulty, questionCount,
                selectedNoteTitles, new ChallengeRepository.AIQuestionCallback() {
                    @Override
                    public void onQuestionsGenerated(List<Question> questions) {
                        // Create challenge object
                        Challenge challenge = createChallengeObject(title, description, difficulty,
                                questionCount, questions, "solo", null, null);

                        // Add to repository
                        repository.addSoloChallenge(challenge);

                        if (callback != null) {
                            callback.onChallengeGenerated(challenge);
                        }
                    }

                    @Override
                    public void onError(String error) {
                        if (callback != null) {
                            callback.onGenerationError("AI Service Error: " + error);
                        }
                    }
                });
    }

    // Generate group challenge using AI and notes
    public void generateGroupChallenge(String title, String description, String difficulty,
                                       int questionCount, List<String> selectedNoteTitles,
                                       List<String> participants, String teamId, ChallengeGenerationCallback callback) {
        if (repository == null) {
            if (callback != null) {
                callback.onGenerationError("Repository not initialized");
            }
            return;
        }

        // Validate inputs
        if (title == null || title.trim().isEmpty()) {
            if (callback != null) {
                callback.onValidationError("Title cannot be empty");
            }
            return;
        }

        if (selectedNoteTitles == null || selectedNoteTitles.isEmpty()) {
            if (callback != null) {
                callback.onValidationError("Please select at least one note");
            }
            return;
        }

        if (participants == null || participants.isEmpty()) {
            if (callback != null) {
                callback.onValidationError("Please add at least one participant");
            }
            return;
        }

        repository.generateGroupChallengeFromNotes(title, description, difficulty, questionCount,
                selectedNoteTitles, participants, new ChallengeRepository.AIQuestionCallback() {
                    @Override
                    public void onQuestionsGenerated(List<Question> questions) {
                        // Create group challenge object
                        Challenge challenge = createChallengeObject(title, description, difficulty,
                                questionCount, questions, "group", participants, teamId);

                        // Add to repository
                        repository.addGroupChallenge(challenge);

                        if (callback != null) {
                            callback.onChallengeGenerated(challenge);
                        }
                    }

                    @Override
                    public void onError(String error) {
                        if (callback != null) {
                            callback.onGenerationError("AI Service Error: " + error);
                        }
                    }
                });
    }

    // Generate daily challenge
    public void generateDailyChallenge(List<String> selectedNoteTitles, ChallengeGenerationCallback callback) {
        if (repository != null) {
            repository.generateAIDailyChallenge(selectedNoteTitles, new ChallengeRepository.AIQuestionCallback() {
                @Override
                public void onQuestionsGenerated(List<Question> questions) {
                    Challenge challenge = createChallengeObject("Daily Challenge",
                            "Test your knowledge with today's challenge!", "Medium",
                            5, questions, "daily", null, null);

                    // Set as daily challenge
                    repository.setDailyChallenge(challenge);

                    if (callback != null) {
                        callback.onChallengeGenerated(challenge);
                    }
                }

                @Override
                public void onError(String error) {
                    if (callback != null) {
                        callback.onGenerationError("AI Service Error: " + error);
                    }
                }
            });
        } else {
            if (callback != null) {
                callback.onGenerationError("Repository not initialized");
            }
        }
    }

    // Unified method for AI challenge generation
    public void generateChallengeWithAI(String title, String description, String difficulty,
                                        int questionCount, List<String> selectedNoteTitles,
                                        String challengeType, List<String> participants, String teamId,
                                        ChallengeGenerationCallback callback) {
        if (repository == null) {
            if (callback != null) {
                callback.onGenerationError("Repository not initialized");
            }
            return;
        }

        // Validate inputs
        if (title == null || title.trim().isEmpty()) {
            if (callback != null) {
                callback.onValidationError("Title cannot be empty");
            }
            return;
        }

        if (selectedNoteTitles == null || selectedNoteTitles.isEmpty()) {
            if (callback != null) {
                callback.onValidationError("Please select at least one note");
            }
            return;
        }

        if (questionCount < 1 || questionCount > 50) {
            if (callback != null) {
                callback.onValidationError("Question count must be between 1-50");
            }
            return;
        }

        // Choose the appropriate generation method based on challenge type
        switch (challengeType) {
            case "solo":
                generateCustomSoloChallenge(title, description, difficulty, questionCount,
                        selectedNoteTitles, callback);
                break;

            case "group":
                if (participants == null || participants.isEmpty()) {
                    if (callback != null) {
                        callback.onValidationError("Please add at least one participant");
                    }
                    return;
                }
                generateGroupChallenge(title, description, difficulty, questionCount,
                        selectedNoteTitles, participants, teamId, callback);
                break;

            case "daily":
                generateDailyChallenge(selectedNoteTitles, callback);
                break;

            default:
                if (callback != null) {
                    callback.onGenerationError("Unknown challenge type: " + challengeType);
                }
        }
    }

    // Submit group challenge score to Firestore
    public void submitGroupChallengeScore(String challengeId, int score, String teamId) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        FirebaseAuth auth = FirebaseAuth.getInstance();

        if (auth.getCurrentUser() == null) {
            Log.e("ChallengeViewModel", "User not authenticated for group score submission");
            return;
        }

        String userId = auth.getCurrentUser().getUid();
        String userName = auth.getCurrentUser().getDisplayName();
        if (userName == null || userName.isEmpty()) {
            userName = auth.getCurrentUser().getEmail();
            if (userName == null) {
                userName = "Anonymous User";
            }
        }

        // Create score entry
        Map<String, Object> scoreData = new HashMap<>();
        scoreData.put("userId", userId);
        scoreData.put("userName", userName);
        scoreData.put("score", score);
        scoreData.put("challengeId", challengeId);
        scoreData.put("teamId", teamId);
        scoreData.put("timestamp", FieldValue.serverTimestamp());

        // Store in Firestore
        db.collection("group_challenge_scores")
                .document(challengeId + "_" + userId)
                .set(scoreData)
                .addOnSuccessListener(aVoid -> {
                    Log.d("ChallengeViewModel", "Group challenge score submitted successfully");
                    updateGroupLeaderboard(challengeId, teamId);
                })
                .addOnFailureListener(e -> {
                    Log.e("ChallengeViewModel", "Failed to submit group challenge score: " + e.getMessage());
                });
    }

    // Helper method to update leaderboard
    private void updateGroupLeaderboard(String challengeId, String teamId) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        db.collection("group_challenge_scores")
                .whereEqualTo("challengeId", challengeId)
                .whereEqualTo("teamId", teamId)
                .orderBy("score", Query.Direction.DESCENDING)
                .limit(10)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<ScoreEntry> leaderboard = new ArrayList<>();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        String userName = document.getString("userName");
                        Long scoreLong = document.getLong("score");
                        if (userName != null && scoreLong != null) {
                            leaderboard.add(new ScoreEntry(userName, scoreLong.intValue()));
                        }
                    }
                    Log.d("ChallengeViewModel", "Leaderboard updated with " + leaderboard.size() + " entries");
                })
                .addOnFailureListener(e -> {
                    Log.e("ChallengeViewModel", "Failed to update leaderboard: " + e.getMessage());
                });
    }

    private Challenge createChallengeObject(String title, String description, String difficulty,
                                            int questionCount, List<Question> questions,
                                            String type, List<String> participants, String teamId) {
        Challenge challenge = new Challenge();
        challenge.setId(UUID.randomUUID().toString());
        challenge.setTitle(title);
        challenge.setDescription(description);
        challenge.setDifficulty(difficulty);
        challenge.setQuestionCount(questionCount);
        challenge.setQuestions(questions != null ? questions : new ArrayList<>());
        challenge.setType(type);
        challenge.setCreatedAt(new Date());
        challenge.setIsActive(true);

        if (participants != null) {
            challenge.setParticipants(participants);
        }

        if (teamId != null) {
            challenge.setTeamId(teamId);
        }

        return challenge;
    }

    // Get available note titles
    public List<String> getAvailableNoteTitles() {
        if (repository != null) {
            return repository.getAvailableNoteTitles();
        }
        return new ArrayList<>();
    }

    // Get user note statistics
    public int getUserNoteCount() {
        if (repository != null) {
            return repository.getUserNoteCount();
        }
        return 0;
    }

    // Submit challenge attempt
    public void submitChallengeAttempt(String challengeId, int score, boolean isDaily) {
        if (repository != null) {
            repository.submitChallengeAttempt(challengeId, score, isDaily);
        }
    }

    // Update daily streak
    public void updateDailyStreak() {
        if (repository != null) {
            repository.updateStreak();
        }
    }

    // Refresh all data
    public void refreshData() {
        if (repository != null) {
            repository.refreshAllData();
        }
    }

    // Clear error
    public void clearError() {
        if (currentState != null) {
            currentState.setError(null);
        }
        if (repository != null) {
            repository.clearError();
        }
        notifyListeners();
    }

    // Get current state
    public ChallengeViewState getCurrentState() {
        return currentState;
    }

    // Get current day streak
    public int getCurrentDayStreak() {
        if (repository != null) {
            return repository.getCurrentDayStreak();
        }
        return 0;
    }

    // Add state change listener
    public void addStateChangeListener(StateChangeListener listener) {
        if (!listeners.contains(listener)) {
            listeners.add(listener);
            if (currentState != null) {
                listener.onStateChanged(currentState);
            }
        }
    }

    // Remove state change listener
    public void removeStateChangeListener(StateChangeListener listener) {
        listeners.remove(listener);
    }

    // Handle state changes from repository
    private void onStateChanged(ChallengeViewState newState) {
        this.currentState = newState;
        notifyListeners();
    }

    // Notify all listeners of state changes
    private void notifyListeners() {
        new Handler(Looper.getMainLooper()).post(() -> {
            for (StateChangeListener listener : new ArrayList<>(listeners)) {
                if (currentState != null) {
                    listener.onStateChanged(currentState);
                }
            }
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        if (listeners != null) {
            listeners.clear();
        }
    }

    // Helper methods
    public boolean isRepositoryInitialized() {
        return repository != null;
    }

    public boolean isLoading() {
        return currentState != null && currentState.isLoading();
    }

    public String getError() {
        return currentState != null ? currentState.getError() : "";
    }

    public List<Challenge> getSoloChallenges() {
        return currentState != null ? currentState.getSoloChallenges() : new ArrayList<>();
    }

    public List<Challenge> getGroupChallenges() {
        return currentState != null ? currentState.getGroupChallenges() : new ArrayList<>();
    }

    public Challenge getDailyChallenge() {
        return currentState != null ? currentState.getDailyChallenge() : null;
    }

    public boolean hasUserNotes() {
        return getUserNoteCount() > 0;
    }

    // Get challenge statistics
    public Map<String, Object> getChallengeStatistics() {
        Map<String, Object> stats = new HashMap<>();

        if (currentState != null) {
            List<Challenge> soloChallenges = currentState.getSoloChallenges();
            List<Challenge> groupChallenges = currentState.getGroupChallenges();

            stats.put("totalSoloChallenges", soloChallenges != null ? soloChallenges.size() : 0);
            stats.put("totalGroupChallenges", groupChallenges != null ? groupChallenges.size() : 0);
            stats.put("dailyChallengeAvailable", currentState.getDailyChallenge() != null);
            stats.put("currentStreak", getCurrentDayStreak());
            stats.put("userNoteCount", getUserNoteCount());
        }

        return stats;
    }

    // Load note titles for selection
    public void loadNoteTitles(NotesTitlesCallback callback) {
        if (repository != null) {
            repository.loadNotes(new ChallengeRepository.NotesLoadedCallback() {
                public void onNotesLoaded(List<String> noteTitles) {
                    if (callback != null) {
                        callback.onNotesTitlesLoaded(noteTitles);
                    }
                }
            });
        } else {
            if (callback != null) {
                callback.onNotesTitlesLoaded(new ArrayList<>());
            }
        }
    }

    // Extract content suggestion from note (for AI prompt)
    public String getNoteContentSuggestion(Note note) {
        if (note.getTitle() == null) return "General knowledge and concepts";
        String title = note.getTitle().toLowerCase();

        if (title.contains("math") || title.contains("algebra") || title.contains("calculus")) {
            return "Mathematical concepts, formulas, and problem-solving techniques";
        } else if (title.contains("science") || title.contains("physics") || title.contains("chemistry")) {
            return "Scientific principles, experiments, and theories";
        } else if (title.contains("history")) {
            return "Historical events, timelines, and important figures";
        } else if (title.contains("geography")) {
            return "Geographical features, countries, and cultures";
        } else if (title.contains("literature")) {
            return "Literary works, authors, and analysis";
        } else if (title.contains("computer") || title.contains("programming")) {
            return "Programming concepts, algorithms, and software development";
        } else {
            return "Key concepts and important information from the note";
        }
    }
}
