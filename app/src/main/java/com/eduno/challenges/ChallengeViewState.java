package com.eduno.challenges;

import com.eduno.model.Challenge;
import java.util.List;

public class ChallengeViewState {
    private List<Challenge> soloChallenges;
    private List<Challenge> groupChallenges;
    private Challenge dailyChallenge;
    private int userStreak;
    private boolean isLoading;
    private String error;

    public ChallengeViewState() {
        // Default constructor
    }

    // Getters and setters
    public List<Challenge> getSoloChallenges() {
        return soloChallenges;
    }

    public void setSoloChallenges(List<Challenge> soloChallenges) {
        this.soloChallenges = soloChallenges;
    }

    public List<Challenge> getGroupChallenges() {
        return groupChallenges;
    }

    public void setGroupChallenges(List<Challenge> groupChallenges) {
        this.groupChallenges = groupChallenges;
    }

    public Challenge getDailyChallenge() {
        return dailyChallenge;
    }

    public void setDailyChallenge(Challenge dailyChallenge) {
        this.dailyChallenge = dailyChallenge;
    }

    public int getUserStreak() {
        return userStreak;
    }

    public void setUserStreak(int userStreak) {
        this.userStreak = userStreak;
    }

    public boolean isLoading() {
        return isLoading;
    }

    public void setLoading(boolean loading) {
        isLoading = loading;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }
}