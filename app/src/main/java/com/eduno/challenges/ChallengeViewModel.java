package com.eduno.challenges;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.eduno.model.Challenge;
import com.eduno.model.Note;
import com.eduno.repository.OpenAIRepository;

import java.util.List;

public class ChallengeViewModel extends ViewModel {

    private final OpenAIRepository openAIRepository;
    private final MutableLiveData<Challenge> _challenge = new MutableLiveData<>();
    public final LiveData<Challenge> challenge = _challenge;

    private final MutableLiveData<String> _error = new MutableLiveData<>();
    public final LiveData<String> error = _error;

    public ChallengeViewModel() {
        this.openAIRepository = new OpenAIRepository();
    }

    public void generateChallenge(List<Note> notes) {
        openAIRepository.generateChallenge(notes, new OpenAIRepository.ChallengeCallback() {
            @Override
            public void onChallengeLoaded(Challenge challenge) {
                _challenge.postValue(challenge);
            }

            @Override
            public void onError(String message) {
                _error.postValue(message);
            }
        });
    }
}
