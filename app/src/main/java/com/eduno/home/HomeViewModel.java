package com.eduno.home;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.eduno.challenges.ChallengeRepository;
import com.eduno.challenges.ChallengeViewState;
import com.eduno.model.Challenge;
import com.eduno.model.Note;
import com.eduno.notes.NotesRepository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class HomeViewModel extends ViewModel implements ChallengeRepository.StateUpdateCallback {

    private final MutableLiveData<Integer> dailyChallengeStreak = new MutableLiveData<>();
    private final MutableLiveData<Integer> leaderboardPosition = new MutableLiveData<>();
    private final MutableLiveData<Integer> notesUploaded = new MutableLiveData<>();
    private final NotesRepository notesRepository;
    private final ChallengeRepository challengeRepository;

    private final MutableLiveData<List<ActivityItem>> recentActivities = new MutableLiveData<>();

    public HomeViewModel() {
        notesRepository = new NotesRepository();
        challengeRepository = new ChallengeRepository(this);
    }

    public LiveData<Integer> getDailyChallengeStreak() {
        return dailyChallengeStreak;
    }

    public LiveData<Integer> getLeaderboardPosition() {
        return leaderboardPosition;
    }

    public void setLeaderboardPosition(int position) {
        leaderboardPosition.setValue(position);
    }

    public LiveData<Integer> getNotesUploaded() {
        return notesUploaded;
    }

    public LiveData<List<ActivityItem>> getRecentActivities() {
        return recentActivities;
    }

    public void loadStats() {
        challengeRepository.refreshAllData();
        notesRepository.getNotes(notes -> {
            notesUploaded.postValue(notes.size());
            updateRecentActivities(challengeRepository.getCurrentState(), notes);
        });
        leaderboardPosition.setValue(1); // Dummy value
    }

    @Override
    public void onStateUpdate(ChallengeViewState newState) {
        dailyChallengeStreak.postValue(newState.getUserStreak());
        notesRepository.getNotes(notes -> {
            updateRecentActivities(newState, notes);
        });
    }

    private void updateRecentActivities(ChallengeViewState challengeState, List<Note> notes) {
        List<ActivityItem> allActivities = new ArrayList<>();

        if (challengeState.getSoloChallenges() != null) {
            for (Challenge challenge : challengeState.getSoloChallenges()) {
                if (challenge.getCreatedAt() != null) {
                    allActivities.add(new ActivityItem("Completed: " + challenge.getTitle(), challenge.getCreatedAt()));
                }
            }
        }
        if (challengeState.getGroupChallenges() != null) {
            for (Challenge challenge : challengeState.getGroupChallenges()) {
                if (challenge.getCreatedAt() != null) {
                    allActivities.add(new ActivityItem("Completed: " + challenge.getTitle(), challenge.getCreatedAt()));
                }
            }
        }
        if (challengeState.getDailyChallenge() != null && challengeState.getDailyChallenge().getCreatedAt() != null) {
            allActivities.add(new ActivityItem("Completed: " + challengeState.getDailyChallenge().getTitle(), challengeState.getDailyChallenge().getCreatedAt()));
        }

        if (notes != null) {
            for (Note note : notes) {
                if (note.getUploadedAt() != null) {
                    allActivities.add(new ActivityItem("Uploaded: " + note.getTitle(), note.getUploadedAt()));
                }
            }
        }

        allActivities.sort(Comparator.comparing(ActivityItem::getDate).reversed());

        recentActivities.postValue(allActivities.stream().limit(5).collect(Collectors.toList()));
    }
}
