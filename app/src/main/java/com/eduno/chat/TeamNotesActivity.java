package com.eduno.chat;

import android.content.Intent; // You need to add this import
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
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

// 1. IMPLEMENT THE LISTENER INTERFACE
public class TeamNotesActivity extends AppCompatActivity implements NoteAdapter.OnNoteClickListener {

    private static final String TAG = "TeamNotesActivity";

    private String teamId;
    private String teamName;
    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private CollectionReference notesCollectionRef;

    private RecyclerView recyclerViewNotes;
    private FloatingActionButton fabAddNote;
    private TextView textViewTitle;

    private List<Note> noteList;
    private NoteAdapter noteAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_team_notes);

        // 1. Retrieve Team Data
        Intent intent = getIntent();
        teamId = intent.getStringExtra("TEAM_ID");
        teamName = intent.getStringExtra("TEAM_NAME");

        if (teamId == null || teamName == null) {
            Toast.makeText(this, "Missing team information. Cannot view notes.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // 2. Initialize Firebase and UI
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        textViewTitle = findViewById(R.id.text_view_notes_title);
        recyclerViewNotes = findViewById(R.id.recycler_view_notes);
        fabAddNote = findViewById(R.id.fab_add_note);

        textViewTitle.setText(teamName + " Notes");

        // 3. Setup Firestore Reference
        notesCollectionRef = db.collection("teams")
                .document(teamId)
                .collection("notes");

        // 4. Setup RecyclerView and Adapter
        noteList = new ArrayList<>();
        // 2. PASS 'this' as the OnNoteClickListener
        noteAdapter = new NoteAdapter(noteList, this);
        recyclerViewNotes.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewNotes.setAdapter(noteAdapter);

        // 5. Load and Listen for Notes
        loadSharedNotes();

        // 6. Setup FAB Listener
        fabAddNote.setOnClickListener(v -> showCreateNoteDialog());
    }

    private void loadSharedNotes() {
        // Order by timestamp, descending (newest note at the top)
        notesCollectionRef.orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Log.w(TAG, "Notes listen failed.", error);
                        return;
                    }

                    List<Note> newNotes = new ArrayList<>(); // Use a local list to hold new data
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
                    // Update the adapter's list
                    noteAdapter.updateNotes(newNotes);
                });
    }

    private void showCreateNoteDialog() {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "Authentication required to create a note.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Inflate the custom layout for the dialog (You need to create dialog_create_note.xml)
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_create_note, null);

        EditText editTitle = dialogView.findViewById(R.id.edit_note_title);
        EditText editContent = dialogView.findViewById(R.id.edit_note_content);
        Button buttonSave = dialogView.findViewById(R.id.button_save_note);
        Button buttonCancel = dialogView.findViewById(R.id.button_cancel_note);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Create New Shared Note")
                .setView(dialogView)
                .create();

        buttonSave.setOnClickListener(v -> {
            String title = editTitle.getText().toString().trim();
            String content = editContent.getText().toString().trim();

            if (title.isEmpty() || content.isEmpty()) {
                Toast.makeText(this, "Please enter both title and content.", Toast.LENGTH_SHORT).show();
                return;
            }

            saveNewNote(title, content, user);
            dialog.dismiss();
        });

        buttonCancel.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    private void saveNewNote(String title, String content, @NonNull FirebaseUser user) {
        // Placeholder Name: Replace with actual user name logic if available
        String authorName = user.isAnonymous() ? "Anon-" + user.getUid().substring(0, 4) : "User " + user.getUid().substring(0, 4);

        Note newNote = new Note(
                title,
                content,
                user.getUid(),
                authorName,
                System.currentTimeMillis()
        );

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

    // 3. IMPLEMENT THE CLICK HANDLER METHOD
    @Override
    public void onNoteClick(Note note) {
        showNoteContentDialog(note);
    }

    private void showNoteContentDialog(Note note) {
        // NOTE: You must create dialog_view_note.xml for this to work
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_view_note, null);

        TextView titleView = dialogView.findViewById(R.id.dialog_note_title);
        TextView contentView = dialogView.findViewById(R.id.dialog_note_content);
        TextView authorView = dialogView.findViewById(R.id.dialog_note_author);

        // Format timestamp
        String formattedTime = "";
        if (note.getTimestamp() != null) {
            SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy | hh:mm a", Locale.getDefault());
            formattedTime = dateFormat.format(new Date(note.getTimestamp()));
        }

        titleView.setText(note.getTitle());
        contentView.setText(note.getContent());
        authorView.setText("By: " + note.getAuthorName() + " | " + formattedTime);

        new AlertDialog.Builder(this)
                .setView(dialogView)
                .setPositiveButton("Close", (dialog, id) -> dialog.dismiss())
                .show();
    }
}
