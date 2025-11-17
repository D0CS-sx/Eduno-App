package com.eduno.chat;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.eduno.R;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class TeamNotesActivity extends AppCompatActivity implements NoteAdapter.OnNoteClickListener {

    private static final String TAG = "TeamNotesActivity";
    private static final int FILE_SELECT_CODE = 100;

    private String teamId;
    private String teamName;
    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private FirebaseStorage storage;
    private CollectionReference notesCollectionRef;

    private RecyclerView recyclerViewNotes;
    private FloatingActionButton fabAddNote;
    private MaterialToolbar toolbar;

    private List<Note> noteList;
    private NoteAdapter noteAdapter;
    private Uri selectedFileUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_team_notes);

        Intent intent = getIntent();
        teamId = intent.getStringExtra("TEAM_ID");
        teamName = intent.getStringExtra("TEAM_NAME");

        if (teamId == null || teamName == null) {
            Toast.makeText(this, "Missing team information. Cannot view notes.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
        storage = FirebaseStorage.getInstance();

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        recyclerViewNotes = findViewById(R.id.recycler_view_notes);
        fabAddNote = findViewById(R.id.fab_add_note);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(teamName + " Notes");
        }

        notesCollectionRef = db.collection("teams").document(teamId).collection("notes");

        noteList = new ArrayList<>();
        noteAdapter = new NoteAdapter(noteList, this);
        recyclerViewNotes.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewNotes.setAdapter(noteAdapter);

        loadSharedNotes();

        fabAddNote.setOnClickListener(v -> showCreateNoteDialog());
    }

    private void loadSharedNotes() {
        notesCollectionRef.orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Log.w(TAG, "Notes listen failed.", error);
                        return;
                    }

                    List<Note> newNotes = new ArrayList<>();
                    if (value != null) {
                        for (QueryDocumentSnapshot doc : value) {
                            try {
                                Note note = doc.toObject(Note.class);
                                newNotes.add(note);
                            } catch (Exception e) {
                                Log.e(TAG, "Error parsing note document: " + doc.getId(), e);
                            }
                        }
                    }
                    noteAdapter.updateNotes(newNotes);
                });
    }

    private void showCreateNoteDialog() {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "Authentication required to create a note.", Toast.LENGTH_SHORT).show();
            return;
        }

        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_create_note, null);

        EditText editTitle = dialogView.findViewById(R.id.edit_note_title);
        EditText editContent = dialogView.findViewById(R.id.edit_note_content);
        Button buttonBrowse = dialogView.findViewById(R.id.button_browse_file);
        TextView textFileSelected = dialogView.findViewById(R.id.text_file_selected);
        Button buttonSave = dialogView.findViewById(R.id.button_save_note);
        Button buttonCancel = dialogView.findViewById(R.id.button_cancel_note);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Create New Shared Note")
                .setView(dialogView)
                .create();

        buttonBrowse.setOnClickListener(v -> openFileSelector());

        buttonSave.setOnClickListener(v -> {
            String title = editTitle.getText().toString().trim();
            String content = editContent.getText().toString().trim();

            if (title.isEmpty()) {
                Toast.makeText(this, "Please enter a title.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (selectedFileUri != null) {
                uploadFileAndSaveNote(title, content, user, selectedFileUri);
            } else {
                saveNewNote(title, content, user, null);
            }
            dialog.dismiss();
        });

        buttonCancel.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    private void openFileSelector() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("*/*");
        startActivityForResult(intent, FILE_SELECT_CODE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == FILE_SELECT_CODE && resultCode == RESULT_OK && data != null) {
            selectedFileUri = data.getData();
            Toast.makeText(this, "File selected: " + selectedFileUri.getPath(), Toast.LENGTH_SHORT).show();
        }
    }

    private void uploadFileAndSaveNote(String title, String content, @NonNull FirebaseUser user, Uri fileUri) {
        StorageReference storageRef = storage.getReference();
        StorageReference fileRef = storageRef.child("team_notes/" + teamId + "/" + UUID.randomUUID().toString());

        fileRef.putFile(fileUri)
                .addOnSuccessListener(taskSnapshot -> fileRef.getDownloadUrl().addOnSuccessListener(uri -> {
                    saveNewNote(title, content, user, uri.toString());
                }))
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to upload file.", Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Error uploading file.", e);
                });
    }

    private void saveNewNote(String title, String content, @NonNull FirebaseUser user, String fileUrl) {
        String authorName = user.isAnonymous() ? "Anon-" + user.getUid().substring(0, 4) : "User " + user.getUid().substring(0, 4);

        Note newNote = new Note(
                title,
                content,
                user.getUid(),
                authorName,
                System.currentTimeMillis()
        );
        if (fileUrl != null) {
            newNote.setFileUrl(fileUrl);
        }

        notesCollectionRef.add(newNote)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "Note shared successfully!", Toast.LENGTH_SHORT).show();
                    Log.d(TAG, "Note saved with ID: " + documentReference.getId());
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to share note.", Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Error saving note.", e);
                });
    }

    @Override
    public void onNoteClick(Note note) {
        showNoteContentDialog(note);
    }

    private void showNoteContentDialog(Note note) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_view_note, null);

        TextView titleView = dialogView.findViewById(R.id.dialog_note_title);
        TextView contentView = dialogView.findViewById(R.id.dialog_note_content);
        TextView authorView = dialogView.findViewById(R.id.dialog_note_author);
        Button viewAttachmentButton = dialogView.findViewById(R.id.button_view_attachment);

        String formattedTime = "";
        if (note.getTimestamp() != null) {
            SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy | hh:mm a", Locale.getDefault());
            formattedTime = dateFormat.format(new Date(note.getTimestamp()));
        }

        titleView.setText(note.getTitle());
        contentView.setText(note.getContent());
        authorView.setText("By: " + note.getAuthorName() + " | " + formattedTime);

        if (note.getFileUrl() != null && !note.getFileUrl().isEmpty()) {
            viewAttachmentButton.setVisibility(View.VISIBLE);
            viewAttachmentButton.setOnClickListener(v -> {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(note.getFileUrl()));
                startActivity(intent);
            });
        }

        new AlertDialog.Builder(this)
                .setView(dialogView)
                .setPositiveButton("Close", (dialog, id) -> dialog.dismiss())
                .show();
    }
}
