package com.eduno.home;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class HomeViewModel extends ViewModel {

    private final MutableLiveData<Integer> challengesCompleted = new MutableLiveData<>();
    private final MutableLiveData<Integer> studyStreak = new MutableLiveData<>();
    private final MutableLiveData<Integer> notesUploaded = new MutableLiveData<>();

    public LiveData<Integer> getChallengesCompleted() {
        return challengesCompleted;
    }

    public LiveData<Integer> getStudyStreak() {
        return studyStreak;
    }

    public LiveData<Integer> getNotesUploaded() {
        return notesUploaded;
    }

    public void loadStats() {
        // TODO: Replace with actual data fetching
        challengesCompleted.setValue(0);
        studyStreak.setValue(0);
        notesUploaded.setValue(0);
    }
}
