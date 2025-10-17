package com.eduno.notes;

import java.util.ArrayList;
import java.util.List;

public class NotesRepository {

    private final List<String> notesList = new ArrayList<>();

    public interface NotesCallback {
        void onNotesLoaded(List<String> notes);
    }

    public NotesRepository() {
        // Sample initial notes
        notesList.add("Sample Note 1");
        notesList.add("Sample Note 2");
        notesList.add("Sample Note 3");
    }

    // Fetch notes (callback used to simulate async behavior)
    public void getNotes(NotesCallback callback) {
        callback.onNotesLoaded(new ArrayList<>(notesList)); // return copy
    }

    // Save a new note
    public void saveNote(String noteName) {
        notesList.add(noteName);
    }
}
