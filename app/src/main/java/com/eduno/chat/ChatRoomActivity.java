package com.eduno.chat;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog; // NEW: Import for confirmation dialog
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

// MODIFIED: Implement the OnMessageActionListener interface
public class ChatRoomActivity extends AppCompatActivity implements MessageAdapter.OnMessageActionListener {

    private static final String TAG = "ChatRoomActivity";

    private TextView textViewTitle;
    private RecyclerView recyclerViewMessages;
    private EditText editTextMessage;
    private Button buttonSendMessage;
    private Button buttonViewNotes; // <-- NEW: Declare the Notes button

    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private String teamId;
    private String teamName;
    private CollectionReference chatMessagesRef;

    private List<com.eduno.chat.Message> messageList;
    private MessageAdapter messageAdapter;

    private String currentUserId; // NEW: Store the current user's ID

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat_room);

        // 1. Initialize Firebase
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        // NEW: Get current user ID early
        FirebaseUser user = auth.getCurrentUser();
        if (user != null) {
            currentUserId = user.getUid();
        } else {
            Toast.makeText(this, "Authentication failed. Please log in.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // 2. Retrieve Team Data
        if (!retrieveTeamData()) {
            return;
        }

        // 3. Initialize UI
        textViewTitle = findViewById(R.id.text_view_chat_title);
        recyclerViewMessages = findViewById(R.id.recycler_view_messages);
        editTextMessage = findViewById(R.id.edit_text_message_input);
        buttonSendMessage = findViewById(R.id.button_send_message);
        buttonViewNotes = findViewById(R.id.button_view_notes); // <-- NEW: Initialize the Notes button

        textViewTitle.setText("Chat Room: " + teamName);

        // 4. Setup RecyclerView and Adapter
        messageList = new ArrayList<>();

        // MODIFIED: Pass the listener (this) and the currentUserId to the adapter
        messageAdapter = new MessageAdapter(messageList, this, currentUserId);

        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        // This ensures the newest message is at the bottom
        layoutManager.setStackFromEnd(true);
        recyclerViewMessages.setLayoutManager(layoutManager);
        recyclerViewMessages.setAdapter(messageAdapter);

        // 5. Setup Firestore Reference
        chatMessagesRef = db.collection("teams")
                .document(teamId)
                .collection("chats");

        // 6. Start real-time listening
        loadChatMessages();

        // 7. Setup Send Button Listener
        buttonSendMessage.setOnClickListener(v -> sendMessage());

        // 8. Setup Notes Button Listener <-- Hook up the button click
        buttonViewNotes.setOnClickListener(v -> launchNotesActivity());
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

    // NEW METHOD: Launches the TeamNotesActivity
    private void launchNotesActivity() {
        Log.d(TAG, "Launching TeamNotesActivity for Team ID: " + teamId);
        Intent intent = new Intent(ChatRoomActivity.this, TeamNotesActivity.class);

        // CRITICAL: Pass the team data required by TeamNotesActivity
        intent.putExtra("TEAM_ID", teamId);
        intent.putExtra("TEAM_NAME", teamName);

        startActivity(intent);
    }

    private void sendMessage() {
        FirebaseUser user = auth.getCurrentUser();
        // user is already checked in onCreate, but kept here as a safeguard
        if (user == null) {
            Toast.makeText(this, "Authentication required.", Toast.LENGTH_SHORT).show();
            return;
        }

        String messageText = editTextMessage.getText().toString().trim();
        if (messageText.isEmpty()) {
            return; // Do nothing if the message is empty
        }

        String senderName;
        if (user.isAnonymous()) {
            senderName = "Anonymous";
        } else {
            senderName = user.getEmail(); // Use email as the sender's name
        }

        // Create the message object
        com.eduno.chat.Message newMessage = new com.eduno.chat.Message(
                messageText,
                user.getUid(),
                senderName,
                System.currentTimeMillis()
        );

        // Save to Firestore
        chatMessagesRef.add(newMessage)
                .addOnSuccessListener(documentReference -> {
                    Log.d(TAG, "Message sent successfully.");
                    editTextMessage.setText(""); // Clear input
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error sending message", e);
                    Toast.makeText(this, "Failed to send message: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void loadChatMessages() {
        // Order by timestamp to display messages in chronological order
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

                                // CRITICAL MODIFICATION: Capture the document ID
                                message.setDocumentId(doc.getId());

                                newMessages.add(message);
                            } catch (Exception e) {
                                Log.e(TAG, "Error parsing message document: " + doc.getId(), e);
                            }
                        }
                    }

                    // Update adapter data
                    messageAdapter.updateMessages(newMessages);
                    // Scroll to the latest message
                    recyclerViewMessages.scrollToPosition(messageAdapter.getItemCount() - 1);
                });
    }

    // =================================================================
    // NEW: Implementation of MessageAdapter.OnMessageActionListener
    // =================================================================

    /**
     * Called by the adapter when the user long-presses their own message.
     * @param message The message object being deleted.
     */
    @Override
    public void onDeleteAction(com.eduno.chat.Message message) {
        // Safety check, although the adapter should only trigger this for the sender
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

    /**
     * Shows a confirmation dialog before deleting the message.
     */
    private void showDeleteConfirmationDialog(com.eduno.chat.Message message) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Message")
                .setMessage("Are you sure you want to delete this message? This cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    // User confirmed deletion
                    deleteMessage(message.getDocumentId());
                })
                .setNegativeButton("Cancel", null) // Dismisses the dialog
                .show();
    }

    /**
     * Performs the actual deletion from Firestore.
     * @param documentId The Firestore document ID of the message to delete.
     */
    private void deleteMessage(String documentId) {
        chatMessagesRef.document(documentId).delete()
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Message successfully deleted: " + documentId);
                    // The snapshot listener handles the list update automatically
                    Toast.makeText(ChatRoomActivity.this, "Message deleted.", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error deleting message: " + documentId, e);
                    Toast.makeText(ChatRoomActivity.this, "Error deleting message.", Toast.LENGTH_SHORT).show();
                });
    }
}
