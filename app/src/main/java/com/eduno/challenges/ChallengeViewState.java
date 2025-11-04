package com.eduno.challenges;

import com.eduno.model.Challenge;

import java.util.ArrayList;
import java.util.List;

public class ChallengeViewState {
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
