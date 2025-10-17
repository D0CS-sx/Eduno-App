package com.eduno.notes;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.List;

public class NotesViewModel extends ViewModel {

    private final NotesRepository repository;
    private final MutableLiveData<List<String>> notesLiveData = new MutableLiveData<>();

    public NotesViewModel() {
        repository = new NotesRepository();
        loadNotes();
    }

    public LiveData<List<String>> getNotesLiveData() {
        return notesLiveData;
    }

    public void loadNotes() {
        repository.getNotes(notes -> notesLiveData.postValue(notes));
    }

    public void saveNote(String noteName) {
        repository.saveNote(noteName);
        loadNotes(); // refresh after saving
    }
}
