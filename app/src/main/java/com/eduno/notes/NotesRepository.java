package com.eduno.notes;

import android.net.Uri;

import androidx.annotation.NonNull;

import com.eduno.model.Note;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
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

    // Upload note file and save metadata + content
    public void uploadNote(Uri fileUri, String noteTitle, String noteContent, UploadCallback callback) {
        if (auth.getCurrentUser() == null) {
            callback.onUploadFailure(new Exception("User not logged in"));
            return;
        }

        String userId = auth.getCurrentUser().getUid();
        String noteId = UUID.randomUUID().toString();
        StorageReference fileRef = storage.getReference()
                .child("notes/" + userId + "/" + noteId + "_" + noteTitle);

        // Upload file to Firebase Storage
        fileRef.putFile(fileUri)
                .addOnSuccessListener(taskSnapshot -> fileRef.getDownloadUrl().addOnSuccessListener(uri -> {
                    // Create Note object with content
                    Note note = new Note(
                            noteId,
                            userId,
                            noteTitle,
                            uri.toString(),
                            System.currentTimeMillis(),
                            noteContent
                    );

                    // Save Note metadata to Firestore
                    db.collection("notes").document(noteId)
                            .set(note)
                            .addOnSuccessListener(unused -> callback.onUploadSuccess())
                            .addOnFailureListener(callback::onUploadFailure);

                }).addOnFailureListener(callback::onUploadFailure))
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
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<Note> notes = new ArrayList<>();
                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        Note note = doc.toObject(Note.class);
                        if (note != null) {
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
        StorageReference fileRef = storage.getReferenceFromUrl(note.getDownloadUrl());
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
