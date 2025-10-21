package com.eduno.notes;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.eduno.R;

import java.util.List;

public class NotesActivity extends AppCompatActivity {

    private Button btnUploadNew, btnBrowse, btnSaveNote;
    private EditText etNoteName;
    private FrameLayout dragDropBox;
    private View uploadForm;
    private LinearLayout notesContainer;

    private NotesViewModel viewModel;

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

        // Hide upload form initially
        uploadForm.setVisibility(View.GONE);

        viewModel = new ViewModelProvider(this).get(NotesViewModel.class);

        // Observe notes LiveData
        viewModel.getNotesLiveData().observe(this, this::displayNotes);

        // Show upload form when "Upload New Note" clicked
        btnUploadNew.setOnClickListener(view -> uploadForm.setVisibility(View.VISIBLE));

        // Browse button placeholder
        btnBrowse.setOnClickListener(view -> {
            // TODO: Implement file browsing logic
        });

        // Save note button
        btnSaveNote.setOnClickListener(view -> {
            String noteName = etNoteName.getText().toString().trim();
            if (!noteName.isEmpty()) {
                viewModel.saveNote(noteName); // save to repository
                etNoteName.setText("");        // clear input
                uploadForm.setVisibility(View.GONE); // hide form
            }
        });
    }

    // Display notes dynamically in the LinearLayout
    private void displayNotes(List<String> notes) {
        notesContainer.removeAllViews();
        for (String note : notes) {
            TextView tv = new TextView(this);
            tv.setText(note);
            tv.setTextSize(16);
            tv.setPadding(16, 16, 16, 16);
            notesContainer.addView(tv);
        }
    }
}
