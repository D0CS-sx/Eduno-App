package com.eduno.challenges;

import android.os.Handler;
import android.os.Looper;
import androidx.lifecycle.ViewModel;
import com.eduno.model.Challenge;
import java.util.*;

public class ChallengeViewModel extends ViewModel {
    private ChallengeRepository repository;
    private ChallengeViewState currentState;
    private List<StateChangeListener> listeners;
    private String currentTopic;

    public ChallengeViewModel() {
        this.currentState = new ChallengeViewState();
        this.listeners = new ArrayList<>();
        this.currentTopic = "General Knowledge";
        this.repository = new ChallengeRepository(this::onStateChanged);
    }

    public interface StateChangeListener {
        void onStateChanged(ChallengeViewState state);
    }

    public void addStateChangeListener(StateChangeListener listener) {
        if (!listeners.contains(listener)) {
            listeners.add(listener);
            // Notify immediately with current state
            listener.onStateChanged(currentState);
        }
    }

    public void removeStateChangeListener(StateChangeListener listener) {
        listeners.remove(listener);
    }

    private void onStateChanged(ChallengeViewState newState) {
        this.currentState = newState;
        notifyListeners();
    }

    private void notifyListeners() {
        new Handler(Looper.getMainLooper()).post(() -> {
            for (StateChangeListener listener : new ArrayList<>(listeners)) {
                listener.onStateChanged(currentState);
            }
        });
    }

    public ChallengeViewState getCurrentState() {
        return currentState;
    }

    public void generateDailyChallenge(String topic) {
        currentTopic = topic;
        repository.generateAIDailyChallenge(topic);
    }

    public void generateCustomSoloChallenge(String topic, String difficulty, int questionCount) {
        repository.generateCustomChallenge(topic, difficulty, questionCount, "solo");
    }

    public void generateCustomGroupChallenge(String topic, String difficulty, int questionCount, List<String> participantIds) {
        repository.generateCustomChallenge(topic, difficulty, questionCount, "group");
    }

    public void submitChallengeAttempt(String challengeId, int score, boolean isDaily) {
        repository.submitChallengeAttempt(challengeId, score, isDaily);
    }

    public void refreshData() {
        repository.refreshAllData();
    }

    public void clearError() {
        currentState.setError(null);
        repository.clearError();
        notifyListeners();
    }
}

class ChallengeViewState {
    private List<Challenge> soloChallenges;
    private List<Challenge> groupChallenges;
    private Challenge dailyChallenge;
    private Integer userStreak;
    private boolean isLoading;
    private String error;

    public ChallengeViewState() {
        this.soloChallenges = new ArrayList<>();
        this.groupChallenges = new ArrayList<>();
        this.userStreak = 0;
        this.isLoading = false;
        this.error = null;
    }

    public ChallengeViewState(ChallengeViewState other) {
        this.soloChallenges = new ArrayList<>(other.soloChallenges);
        this.groupChallenges = new ArrayList<>(other.groupChallenges);
        this.dailyChallenge = other.dailyChallenge;
        this.userStreak = other.userStreak;
        this.isLoading = other.isLoading;
        this.error = other.error;
    }

    public List<Challenge> getSoloChallenges() { return soloChallenges; }
    public void setSoloChallenges(List<Challenge> soloChallenges) {
        this.soloChallenges = soloChallenges != null ? new ArrayList<>(soloChallenges) : new ArrayList<>();
    }

    public List<Challenge> getGroupChallenges() { return groupChallenges; }
    public void setGroupChallenges(List<Challenge> groupChallenges) {
        this.groupChallenges = groupChallenges != null ? new ArrayList<>(groupChallenges) : new ArrayList<>();
    }

    public Challenge getDailyChallenge() { return dailyChallenge; }
    public void setDailyChallenge(Challenge dailyChallenge) { this.dailyChallenge = dailyChallenge; }

    public Integer getUserStreak() { return userStreak; }
    public void setUserStreak(Integer userStreak) { this.userStreak = userStreak != null ? userStreak : 0; }

    public boolean isLoading() { return isLoading; }
    public void setLoading(boolean loading) { isLoading = loading; }

    public String getError() { return error; }
    public void setError(String error) { this.error = error; }
}