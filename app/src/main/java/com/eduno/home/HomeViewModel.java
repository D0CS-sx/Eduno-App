package com.eduno.home;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.eduno.challenges.ChallengeRepository;
import com.eduno.challenges.ChallengeViewState;
import com.eduno.notes.NotesRepository;

public class HomeViewModel extends ViewModel implements ChallengeRepository.StateUpdateCallback {

    private final MutableLiveData<Integer> challengesCompleted = new MutableLiveData<>();
    private final MutableLiveData<Integer> studyStreak = new MutableLiveData<>();
    private final MutableLiveData<Integer> notesUploaded = new MutableLiveData<>();
    private final NotesRepository notesRepository;
    private final ChallengeRepository challengeRepository;

    public HomeViewModel() {
        notesRepository = new NotesRepository();
        challengeRepository = new ChallengeRepository(this);
    }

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
        challengeRepository.refreshAllData();
        notesRepository.getNotes(notes -> notesUploaded.postValue(notes.size()));
    }

    @Override
    public void onStateUpdate(ChallengeViewState newState) {
        challengesCompleted.postValue(newState.getSoloChallenges().size() + newState.getGroupChallenges().size());
        studyStreak.postValue(newState.getUserStreak());
    }
}
