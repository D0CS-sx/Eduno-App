package com.eduno.repository;

import com.eduno.model.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;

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

    /**
     * Initializes the repository and gets instances of Firestore and FirebaseAuth.
     */
    public FirestoreRepository() {
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
        usersCollection = db.collection("users");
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
}
