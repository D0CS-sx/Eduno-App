package com.eduno.notes;

import android.net.Uri;

import com.eduno.model.Note;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class NotesRepository {

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private final FirebaseStorage storage = FirebaseStorage.getInstance();
    private final FirebaseAuth auth = FirebaseAuth.getInstance();

    public interface NotesCallback {
        void onNotesLoaded(List<Note> notes);
    }

    public interface UploadCallback {
        void onUploadSuccess();
        void onUploadFailure(Exception e);
    }

    // Upload note file and save metadata
    public void uploadNote(Uri fileUri, String noteTitle, UploadCallback callback) {
        if (auth.getCurrentUser() == null) {
            callback.onUploadFailure(new Exception("User not logged in"));
            return;
        }

        String userId = auth.getCurrentUser().getUid();
        String noteId = UUID.randomUUID().toString();
        StorageReference fileRef = storage.getReference()
                .child("notes/" + userId + "/" + noteId);

        // Upload file to Firebase Storage
        fileRef.putFile(fileUri)
                .addOnSuccessListener(taskSnapshot -> {
                    String storagePath = fileRef.getPath();

                    Note note = new Note(
                            userId,
                            storagePath,
                            noteTitle
                    );

                    // Save Note metadata to Firestore
                    db.collection("notes").document(noteId)
                            .set(note)
                            .addOnSuccessListener(unused -> callback.onUploadSuccess())
                            .addOnFailureListener(callback::onUploadFailure);

                })
                .addOnFailureListener(callback::onUploadFailure);
    }

    // Fetch all notes for logged-in user
    public void getNotes(NotesCallback callback) {
        if (auth.getCurrentUser() == null) {
            callback.onNotesLoaded(new ArrayList<>());
            return;
        }

        String userId = auth.getCurrentUser().getUid();

        db.collection("notes")
                .whereEqualTo("owneruid", userId)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<Note> notes = new ArrayList<>();
                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        Note note = doc.toObject(Note.class);
                        if (note != null) {
                            note.setId(doc.getId());
                            notes.add(note);
                        }
                    }
                    callback.onNotesLoaded(notes);
                })
                .addOnFailureListener(e -> callback.onNotesLoaded(new ArrayList<>()));
    }

    // Optional: delete a note
    public void deleteNote(Note note, UploadCallback callback) {
        if (auth.getCurrentUser() == null) {
            callback.onUploadFailure(new Exception("User not logged in"));
            return;
        }

        // Delete file from Storage
        StorageReference fileRef = storage.getReference(note.getStoragePath());
        fileRef.delete()
                .addOnSuccessListener(unused -> {
                    // Delete Firestore document
                    db.collection("notes").document(note.getId())
                            .delete()
                            .addOnSuccessListener(unused1 -> callback.onUploadSuccess())
                            .addOnFailureListener(callback::onUploadFailure);
                })
                .addOnFailureListener(callback::onUploadFailure);
    }
}
