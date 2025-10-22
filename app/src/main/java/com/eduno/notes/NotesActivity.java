package com.eduno.notes;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.eduno.R;
import com.eduno.model.Note;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class NotesActivity extends AppCompatActivity {

    private Button btnUploadNew, btnBrowse, btnSaveNote;
    private EditText etNoteName;
    private FrameLayout dragDropBox;
    private View uploadForm;
    private LinearLayout notesContainer;

    private NotesViewModel viewModel;
    private Uri selectedFileUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notes);

        // Link UI elements
        btnUploadNew = findViewById(R.id.btnUploadNew);
        btnBrowse = findViewById(R.id.btnBrowse);
        btnSaveNote = findViewById(R.id.btnSaveNote);
        etNoteName = findViewById(R.id.etNoteName);
        dragDropBox = findViewById(R.id.dragDropBox);
        uploadForm = findViewById(R.id.uploadForm);
        notesContainer = findViewById(R.id.notesContainer);

        uploadForm.setVisibility(View.GONE);

        // ViewModel setup
        viewModel = new ViewModelProvider(this).get(NotesViewModel.class);

        // Observe LiveData
        viewModel.getNotesLiveData().observe(this, this::displayNotes);

        // Show upload form
        btnUploadNew.setOnClickListener(view -> uploadForm.setVisibility(View.VISIBLE));

        // Browse for file
        btnBrowse.setOnClickListener(view -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("*/*");
            startActivityForResult(intent, 100);
        });

        // Save note button
        btnSaveNote.setOnClickListener(view -> saveNote());
    }

    private void saveNote() {
        String noteName = etNoteName.getText().toString().trim();

        if (noteName.isEmpty() || selectedFileUri == null) {
            Toast.makeText(this, "Enter note name and select a file", Toast.LENGTH_SHORT).show();
            return;
        }

        // Disable the save button to prevent multiple clicks
        btnSaveNote.setEnabled(false);

        // Move PDF extraction to a background thread
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            // Background work
            String noteContent = PdfUtils.extractTextFromPdf(this, selectedFileUri);

            handler.post(() -> {
                // UI-related work
                btnSaveNote.setEnabled(true); // Re-enable the button

                if (noteContent == null) {
                    Toast.makeText(this, "Failed to extract content from PDF.", Toast.LENGTH_LONG).show();
                    return;
                }

                viewModel.uploadNote(selectedFileUri, noteName, noteContent, new NotesRepository.UploadCallback() {
                    @Override
                    public void onUploadSuccess() {
                        Toast.makeText(NotesActivity.this, "Note uploaded!", Toast.LENGTH_SHORT).show();
                        etNoteName.setText("");
                        uploadForm.setVisibility(View.GONE);
                        selectedFileUri = null;
                    }

                    @Override
                    public void onUploadFailure(Exception e) {
                        Toast.makeText(NotesActivity.this, "Upload failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
            });
        });
    }

    // Handle file chooser result properly
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100 && resultCode == RESULT_OK && data != null) {
            selectedFileUri = data.getData();
            if (selectedFileUri != null) {
                Toast.makeText(this, "File selected", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // Display notes from Firebase
    private void displayNotes(List<Note> notes) {
        notesContainer.removeAllViews();
        for (Note note : notes) {
            TextView tv = new TextView(this);
            tv.setText(note.getTitle());
            tv.setTextSize(16);
            tv.setPadding(16, 16, 16, 16);
            notesContainer.addView(tv);
        }
    }
}
