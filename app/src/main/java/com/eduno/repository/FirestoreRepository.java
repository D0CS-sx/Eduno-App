package com.eduno.repository;

import com.eduno.chat.GroupChat;
import com.eduno.model.Message;
import com.eduno.model.Note;
import com.eduno.model.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.List;

/**
 * A repository for handling all interactions with the Firebase Firestore database.
 * This class provides a clean API for the rest of the application to interact with
 * the database without needing to know the implementation details.
 */
public class FirestoreRepository {

    private final FirebaseFirestore db;
    private final FirebaseAuth auth;

    // Collection references
    private final CollectionReference usersCollection;
    private final CollectionReference notesCollection;
    private final CollectionReference groupChatsCollection;
    private final CollectionReference chatRoomsCollection;

    /**
     * Initializes the repository and gets instances of Firestore and FirebaseAuth.
     */
    public FirestoreRepository() {
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
        usersCollection = db.collection("users");
        notesCollection = db.collection("notes");
        groupChatsCollection = db.collection("group_chats");
        chatRoomsCollection = db.collection("chat_rooms");
    }

    /**
     * A generic callback interface for operations that may succeed or fail.
     * T The type of data to be returned on success.
     */
    public interface FirestoreCallback<T> {
        void onSuccess(T result);
        void onError(Exception e);
    }

    /**
     * Gets the currently authenticated user from Firebase Auth.
     * @return The current FirebaseUser, or null if no user is signed in.
     */
    public FirebaseUser getCurrentUser() {
        return auth.getCurrentUser();
    }

    /**
     * Creates a new user document in the 'users' collection.
     * uid The user's unique ID from Firebase Auth.
     * name The user's display name.
     * email The user's email address.
     * callback A callback to handle the result of the operation.
     */
    public void createUser(String uid, String name, String email, FirestoreCallback<Void> callback) {
        User user = new User(name, email);
        usersCollection.document(uid).set(user)
                .addOnSuccessListener(aVoid -> callback.onSuccess(null))
                .addOnFailureListener(callback::onError);
    }

    /**
     * Fetches a user's profile from the 'users' collection.
     * uid The UID of the user to fetch.
     * callback A callback to handle the resulting User object.
     */
    public void getUser(String uid, FirestoreCallback<User> callback) {
        usersCollection.document(uid).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        User user = documentSnapshot.toObject(User.class);
                        callback.onSuccess(user);
                    } else {
                        callback.onError(new Exception("User not found."));
                    }
                })
                .addOnFailureListener(callback::onError);
    }

    /**
     * Adds a new note to the 'notes' collection.
     * note The Note object to add.
     * callback A callback to handle the result of the operation.
     */
    public void addNote(Note note, FirestoreCallback<Void> callback) {
        notesCollection.add(note)
                .addOnSuccessListener(documentReference -> callback.onSuccess(null))
                .addOnFailureListener(callback::onError);
    }

    /**
     * Fetches all notes for the currently logged-in user.
     * callback A callback to handle the list of notes.
     */
    public void getNotesForCurrentUser(FirestoreCallback<List<Note>> callback) {
        FirebaseUser currentUser = getCurrentUser();
        if (currentUser == null) {
            callback.onError(new Exception("No user logged in."));
            return;
        }

        notesCollection.whereEqualTo("ownerUid", currentUser.getUid())
                .orderBy("uploadedAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Note> notes = queryDocumentSnapshots.toObjects(Note.class);
                    callback.onSuccess(notes);
                })
                .addOnFailureListener(callback::onError);
    }

    /**
     * Creates a new group chat.
     * groupChat The GroupChat object to create.
     * callback A callback to handle the result of the operation.
     */
    public void createGroupChat(GroupChat groupChat, FirestoreCallback<Void> callback) {
        groupChatsCollection.add(groupChat)
                .addOnSuccessListener(documentReference -> callback.onSuccess(null))
                .addOnFailureListener(callback::onError);
    }

    /**
     * Sends a message to a specific chat room.
     * chatRoomId The ID of the chat room.
     * message The Message object to send.
     * callback A callback to handle the result of the operation.
     */
    public void sendMessage(String chatRoomId, Message message, FirestoreCallback<Void> callback) {
        chatRoomsCollection.document(chatRoomId).collection("messages").add(message)
                .addOnSuccessListener(documentReference -> callback.onSuccess(null))
                .addOnFailureListener(callback::onError);
    }

    /**
     * Listens for real-time updates to messages in a chat room.
     * chatRoomId The ID of the chat room to listen to.
     * callback A callback to handle the list of messages.
     */
    public void getMessagesForChatRoom(String chatRoomId, FirestoreCallback<List<Message>> callback) {
        chatRoomsCollection.document(chatRoomId).collection("messages")
                .orderBy("timestamp", Query.Direction.ASCENDING)
                .addSnapshotListener((queryDocumentSnapshots, e) -> {
                    if (e != null) {
                        callback.onError(e);
                        return;
                    }

                    if (queryDocumentSnapshots != null) {
                        List<Message> messages = queryDocumentSnapshots.toObjects(Message.class);
                        callback.onSuccess(messages);
                    }
                });
    }
}
