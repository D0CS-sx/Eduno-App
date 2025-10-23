package com.eduno.notes;

import android.net.Uri;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.eduno.model.Note;

import java.util.List;

public class NotesViewModel extends ViewModel {

    private final NotesRepository repository;
    private final MutableLiveData<List<Note>> notesLiveData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>();

    public NotesViewModel() {
        repository = new NotesRepository();
        loadNotes();
    }

    public LiveData<List<Note>> getNotesLiveData() {
        return notesLiveData;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public void setLoading(boolean loading) {
        isLoading.setValue(loading);
    }

    public void loadNotes() {
        repository.getNotes(notes -> notesLiveData.postValue(notes));
    }

    public void uploadNote(Uri fileUri, String noteTitle, NotesRepository.UploadCallback callback) {
        setLoading(true);
        repository.uploadNote(fileUri, noteTitle, new NotesRepository.UploadCallback() {
            @Override
            public void onUploadSuccess() {
                loadNotes(); // refresh notes after upload
                setLoading(false);
                callback.onUploadSuccess();
            }

            @Override
            public void onUploadFailure(Exception e) {
                setLoading(false);
                callback.onUploadFailure(e);
            }
        });
    }

    public void deleteNote(Note note, NotesRepository.UploadCallback callback) {
        setLoading(true);
        repository.deleteNote(note, new NotesRepository.UploadCallback() {
            @Override
            public void onUploadSuccess() {
                loadNotes(); // Refresh notes after deletion
                setLoading(false);
                callback.onUploadSuccess();
            }

            @Override
            public void onUploadFailure(Exception e) {
                setLoading(false);
                callback.onUploadFailure(e);
            }
        });
    }
}
