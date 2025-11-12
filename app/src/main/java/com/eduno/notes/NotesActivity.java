package com.eduno.notes;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.eduno.R;
import com.eduno.model.Note;

import java.util.List;

public class NotesActivity extends AppCompatActivity {

    private Button btnUploadNew, btnBrowse, btnSaveNote;
    private EditText etNoteName;
    private FrameLayout dragDropBox;
    private View uploadForm;
    private LinearLayout notesContainer;
    private ProgressBar loadingIndicator;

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
        loadingIndicator = findViewById(R.id.loadingIndicator);

        uploadForm.setVisibility(View.GONE);

        // ViewModel setup
        viewModel = new ViewModelProvider(this).get(NotesViewModel.class);

        // Observe LiveData
        viewModel.getNotesLiveData().observe(this, this::displayNotes);
        viewModel.getIsLoading().observe(this, isLoading -> {
            if (isLoading) {
                loadingIndicator.setVisibility(View.VISIBLE);
            } else {
                loadingIndicator.setVisibility(View.GONE);
            }
        });

        // Show upload form
        btnUploadNew.setOnClickListener(view -> uploadForm.setVisibility(View.VISIBLE));

        // Browse for file
        btnBrowse.setOnClickListener(view -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("*/*");
            startActivityForResult(intent, 100);
        });

        // Save note button
        btnSaveNote.setOnClickListener(view -> {
            String noteName = etNoteName.getText().toString().trim();

            if (noteName.isEmpty() || selectedFileUri == null) {
                Toast.makeText(this, "Enter note name and select a file", Toast.LENGTH_SHORT).show();
                return;
            }

            viewModel.uploadNote(selectedFileUri, noteName, new NotesRepository.UploadCallback() {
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
    }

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
            RelativeLayout layout = new RelativeLayout(this);
            RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(RelativeLayout.LayoutParams.MATCH_PARENT, RelativeLayout.LayoutParams.WRAP_CONTENT);
            layoutParams.setMargins(0, 0, 0, 16);
            layout.setLayoutParams(layoutParams);
            layout.setPadding(24, 24, 24, 24);

            TextView tv = new TextView(this);
            tv.setText(note.getTitle());
            tv.setTextSize(16);

            ImageButton deleteButton = new ImageButton(this);
            deleteButton.setImageResource(android.R.drawable.ic_delete);
            deleteButton.setBackground(null);
            RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(RelativeLayout.LayoutParams.WRAP_CONTENT, RelativeLayout.LayoutParams.WRAP_CONTENT);
            params.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
            params.addRule(RelativeLayout.CENTER_VERTICAL);
            deleteButton.setLayoutParams(params);

            deleteButton.setOnClickListener(v -> {
                viewModel.deleteNote(note, new NotesRepository.UploadCallback() {
                    @Override
                    public void onUploadSuccess() {
                        Toast.makeText(NotesActivity.this, "Note deleted", Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onUploadFailure(Exception e) {
                        Toast.makeText(NotesActivity.this, "Failed to delete note: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
            });

            layout.addView(tv);
            layout.addView(deleteButton);
            notesContainer.addView(layout);
        }
    }
}
