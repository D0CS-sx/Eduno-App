package com.eduno.auth;

import androidx.lifecycle.MutableLiveData;
import com.eduno.repository.FirestoreRepository;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class AuthRepository {

    private final FirebaseAuth firebaseAuth = FirebaseAuth.getInstance();
    private final FirestoreRepository firestoreRepository;
    private final MutableLiveData<FirebaseUser> userLiveData = new MutableLiveData<>();
    private final MutableLiveData<String> errorLiveData = new MutableLiveData<>();

    public AuthRepository() {
        // In a larger app, this would be injected using a framework like Dagger or Hilt
        this.firestoreRepository = new FirestoreRepository();
    }

    public MutableLiveData<FirebaseUser> getUserLiveData() {
        return userLiveData;
    }

    public MutableLiveData<String> getErrorLiveData() {
        return errorLiveData;
    }

    public void login(String email, String password) {
        firebaseAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        userLiveData.postValue(firebaseAuth.getCurrentUser());
                    } else {
                        errorLiveData.postValue(task.getException().getMessage());
                    }
                });
    }

    public void register(String email, String password) {
        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser firebaseUser = firebaseAuth.getCurrentUser();
                        if (firebaseUser != null) {
                            String uid = firebaseUser.getUid();
                            String userEmail = firebaseUser.getEmail();
                            
                            // Create a default name from the email. 
                            // Consider adding a 'name' field to your registration screen.
                            String name = "";
                            if (userEmail != null && userEmail.contains("@")) {
                                name = userEmail.split("@")[0];
                            }

                            firestoreRepository.createUser(uid, name, userEmail, new FirestoreRepository.FirestoreCallback<Void>() {
                                @Override
                                public void onSuccess(Void result) {
                                    // Successfully created user document, now post user to LiveData
                                    userLiveData.postValue(firebaseUser);
                                }

                                @Override
                                public void onError(Exception e) {
                                    // Failed to create the user document in Firestore.
                                    // This leaves an inconsistent state (auth user exists, but no profile).
                                    // A more robust solution would delete the auth user here.
                                    errorLiveData.postValue("Registration succeeded, but failed to save user profile: " + e.getMessage());
                                }
                            });
                        }
                    } else {
                        errorLiveData.postValue(task.getException().getMessage());
                    }
                });
    }

    public void sendPasswordResetEmail(String email) {
        firebaseAuth.sendPasswordResetEmail(email)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        errorLiveData.postValue("Password reset email sent successfully.");
                    } else {
                        errorLiveData.postValue(task.getException().getMessage());
                    }
                });
    }
}
