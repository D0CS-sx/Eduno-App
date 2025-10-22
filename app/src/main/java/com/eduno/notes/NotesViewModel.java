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

    public NotesViewModel() {
        repository = new NotesRepository();
        loadNotes();
    }

    public LiveData<List<Note>> getNotesLiveData() {
        return notesLiveData;
    }

    public void loadNotes() {
        repository.getNotes(notes -> notesLiveData.postValue(notes));
    }

    public void uploadNote(Uri fileUri, String noteTitle, NotesRepository.UploadCallback callback) {
        repository.uploadNote(fileUri, noteTitle, new NotesRepository.UploadCallback() {
            @Override
            public void onUploadSuccess() {
                loadNotes(); // refresh notes after upload
                callback.onUploadSuccess();
            }

            @Override
            public void onUploadFailure(Exception e) {
                callback.onUploadFailure(e);
            }
        });
    }

    public void deleteNote(Note note, NotesRepository.UploadCallback callback) {
        repository.deleteNote(note, new NotesRepository.UploadCallback() {
            @Override
            public void onUploadSuccess() {
                loadNotes(); // Refresh notes after deletion
                callback.onUploadSuccess();
            }

            @Override
            public void onUploadFailure(Exception e) {
                callback.onUploadFailure(e);
            }
        });
    }
}
