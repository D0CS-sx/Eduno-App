package com.eduno.repository;

import com.eduno.model.Note;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class FirestoreRepository {

    private final FirebaseFirestore db;

    public FirestoreRepository() {
        // This will be properly initialized once the google-services.json is in place
        // and the Firebase app is initialized in EdunoApp.
        db = FirebaseFirestore.getInstance();
    }

    public interface NotesCallback {
        void onNotesLoaded(List<Note> notes);
        void onError(String message);
    }

    public void getNotesForCurrentUser(NotesCallback callback) {
        // TODO: Replace this with the actual Firebase implementation to fetch notes
        // for the currently logged-in user. You'll need to get the current user's ID
        // from your authentication repository (e.g., AuthRepository).

        // For now, returning sample data to allow UI development to proceed.
        List<Note> sampleNotes = new ArrayList<>();
        sampleNotes.add(new Note("sample1", "The War of 1812 was fought between the United States and the British Empire."));
        sampleNotes.add(new Note("sample2", "Photosynthesis is the process used by plants to convert light energy into chemical energy."));
        sampleNotes.add(new Note("sample3", "A right-angled triangle has one angle that is exactly 90 degrees."));

        // Simulate a successful data load
        callback.onNotesLoaded(sampleNotes);

        // To simulate an error, you could use:
        // callback.onError("Failed to load notes. Please try again.");
    }

    // You can also add placeholder methods for other Firestore operations.
    // For example:
    /*
    public interface CompletionCallback {
        void onComplete();
        void onError(String message);
    }

    public void addNote(Note note, CompletionCallback callback) {
        // TODO: Implement Firebase add logic for the current user.
        // db.collection("users").document(currentUserId).collection("notes").add(note)...;
    }

    public void updateNote(Note note, CompletionCallback callback) {
        // TODO: Implement Firebase update logic for a specific note.
    }
    */
}
