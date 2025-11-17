package com.eduno.chat;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.eduno.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class ChatRoomActivity extends AppCompatActivity implements MessageAdapter.OnMessageActionListener {

    private static final String TAG = "ChatRoomActivity";
    private static final int FILE_SELECT_CODE = 100;

    private TextView textViewTitle;
    private RecyclerView recyclerViewMessages;
    private EditText editTextMessage;
    private Button buttonSendMessage;
    private Button buttonViewNotes;
    private LinearLayout noteUploadSection;
    private EditText editTextNoteTitle;
    private Button buttonBrowseFile;
    private Button buttonSaveNote;

    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private String teamId;
    private String teamName;
    private CollectionReference chatMessagesRef;
    private CollectionReference teamNotesRef;

    private List<com.eduno.chat.Message> messageList;
    private MessageAdapter messageAdapter;

    private String currentUserId;
    private Uri selectedFileUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat_room);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        FirebaseUser user = auth.getCurrentUser();
        if (user != null) {
            currentUserId = user.getUid();
        } else {
            Toast.makeText(this, "Authentication failed. Please log in.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        if (!retrieveTeamData()) {
            return;
        }

        initializeUI();

        textViewTitle.setText("Chat Room: " + teamName);

        messageList = new ArrayList<>();
        messageAdapter = new MessageAdapter(messageList, this, currentUserId);

        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        recyclerViewMessages.setLayoutManager(layoutManager);
        recyclerViewMessages.setAdapter(messageAdapter);

        chatMessagesRef = db.collection("teams").document(teamId).collection("chats");
        teamNotesRef = db.collection("teams").document(teamId).collection("notes");

        loadChatMessages();
        setupClickListeners();
    }

    private void initializeUI() {
        textViewTitle = findViewById(R.id.text_view_chat_title);
        recyclerViewMessages = findViewById(R.id.recycler_view_messages);
        editTextMessage = findViewById(R.id.edit_text_message_input);
        buttonSendMessage = findViewById(R.id.button_send_message);
        buttonViewNotes = findViewById(R.id.button_view_notes);
        noteUploadSection = findViewById(R.id.note_upload_section);
        editTextNoteTitle = findViewById(R.id.edit_text_note_title);
        buttonBrowseFile = findViewById(R.id.button_browse_file);
        buttonSaveNote = findViewById(R.id.button_save_note);
    }

    private void setupClickListeners() {
        buttonSendMessage.setOnClickListener(v -> sendMessage());
        buttonViewNotes.setOnClickListener(v -> noteUploadSection.setVisibility(noteUploadSection.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE));
        buttonBrowseFile.setOnClickListener(v -> openFileSelector());
        buttonSaveNote.setOnClickListener(v -> saveNote());
    }

    private boolean retrieveTeamData() {
        Intent intent = getIntent();
        teamName = intent.getStringExtra("TEAM_NAME");
        teamId = intent.getStringExtra("TEAM_ID");

        if (teamId == null || teamName == null) {
            Toast.makeText(this, "Missing team information. Cannot start chat.", Toast.LENGTH_LONG).show();
            finish();
            return false;
        }
        return true;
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

    private void saveNote() {
        String noteTitle = editTextNoteTitle.getText().toString().trim();
        if (noteTitle.isEmpty() || selectedFileUri == null) {
            Toast.makeText(this, "Please enter a title and select a file.", Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "Authentication required.", Toast.LENGTH_SHORT).show();
            return;
        }

        String authorName = user.getEmail() != null ? user.getEmail() : "Anonymous";
        Note note = new Note(noteTitle, "", user.getUid(), authorName, System.currentTimeMillis());

        teamNotesRef.add(note)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "Note saved successfully!", Toast.LENGTH_SHORT).show();
                    noteUploadSection.setVisibility(View.GONE);
                    editTextNoteTitle.setText("");
                    selectedFileUri = null;
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Failed to save note: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void sendMessage() {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "Authentication required.", Toast.LENGTH_SHORT).show();
            return;
        }

        String messageText = editTextMessage.getText().toString().trim();
        if (messageText.isEmpty()) {
            return;
        }

        String senderName = user.getEmail() != null ? user.getEmail() : "Anonymous";

        com.eduno.chat.Message newMessage = new com.eduno.chat.Message(
                messageText,
                user.getUid(),
                senderName,
                System.currentTimeMillis()
        );

        chatMessagesRef.add(newMessage)
                .addOnSuccessListener(documentReference -> {
                    Log.d(TAG, "Message sent successfully.");
                    editTextMessage.setText("");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error sending message", e);
                    Toast.makeText(this, "Failed to send message: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void loadChatMessages() {
        chatMessagesRef.orderBy("timestamp", Query.Direction.ASCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Log.w(TAG, "Chat Listen failed.", error);
                        return;
                    }

                    List<com.eduno.chat.Message> newMessages = new ArrayList<>();
                    if (value != null) {
                        for (QueryDocumentSnapshot doc : value) {
                            try {
                                com.eduno.chat.Message message = doc.toObject(com.eduno.chat.Message.class);
                                message.setDocumentId(doc.getId());
                                newMessages.add(message);
                            } catch (Exception e) {
                                Log.e(TAG, "Error parsing message document: " + doc.getId(), e);
                            }
                        }
                    }

                    messageAdapter.updateMessages(newMessages);
                    recyclerViewMessages.scrollToPosition(messageAdapter.getItemCount() - 1);
                });
    }

    @Override
    public void onDeleteAction(com.eduno.chat.Message message) {
        if (!message.getSenderId().equals(currentUserId)) {
            Toast.makeText(this, "You can only delete your own messages.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (message.getDocumentId() == null || message.getDocumentId().isEmpty()) {
            Log.e(TAG, "Cannot delete message: Document ID is missing.");
            Toast.makeText(this, "Error: Message ID missing.", Toast.LENGTH_SHORT).show();
            return;
        }

        showDeleteConfirmationDialog(message);
    }

    private void showDeleteConfirmationDialog(com.eduno.chat.Message message) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Message")
                .setMessage("Are you sure you want to delete this message? This cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> deleteMessage(message.getDocumentId()))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteMessage(String documentId) {
        chatMessagesRef.document(documentId).delete()
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Message successfully deleted: " + documentId);
                    Toast.makeText(ChatRoomActivity.this, "Message deleted.", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error deleting message: " + documentId, e);
                    Toast.makeText(ChatRoomActivity.this, "Error deleting message.", Toast.LENGTH_SHORT).show();
                });
    }
}
