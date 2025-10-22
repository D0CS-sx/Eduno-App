package com.eduno.tests;

import android.content.Context;

import com.eduno.model.Note;
import com.eduno.notes.NotesRepository;

import java.util.ArrayList;
import java.util.List;

public class TestRepository {

    private final NotesRepository notesRepository;

    public interface NotesLoadedCallback {
        void onNotesLoaded(List<String> notes);
    }

    public TestRepository(Context context) {
        // You could pass context if you later want to connect to a database or API
        notesRepository = new NotesRepository();
    }

    // Fetch notes from NotesRepository
    public void loadNotes(NotesLoadedCallback callback) {
        notesRepository.getNotes(notes -> {
            List<String> noteTitles = new ArrayList<>();
            for (Note note : notes) {
                if (note.getTitle() != null && !note.getTitle().isEmpty()) {
                    noteTitles.add(note.getTitle());
                }
            }
            callback.onNotesLoaded(noteTitles);
        });
    }

    // Generate a test (for now, simple mock logic)
    public String generateTest(List<String> selectedNotes, int totalMarks, String teacherName, String teacherSurname) {
        StringBuilder testContent = new StringBuilder();
        testContent.append("Teacher: ").append(teacherName).append(" ").append(teacherSurname).append("\n");
        testContent.append("Total Marks: ").append(totalMarks).append("\n\n");
        testContent.append("=== Generated Test ===\n\n");

        int questionNumber = 1;
        for (String note : selectedNotes) {
            testContent.append(questionNumber++)
                    .append(". Based on note: ")
                    .append(note)
                    .append("\n   Question: [AI-generated question based on '")
                    .append(note)
                    .append("']\n\n");
        }

        testContent.append("End of Test.\n");
        return testContent.toString();
    }

}
