package com.eduno.model;

import com.google.firebase.firestore.PropertyName;

/**
 * Represents a chat entry in the /users/{uid}/my_chats subcollection.
 */
public class MyChat {

    private String name;
    private boolean isGroupChat;

    public MyChat() {
        // No-arg constructor required for Firestore
    }

    public MyChat(String name, boolean isGroupChat) {
        this.name = name;
        this.isGroupChat = isGroupChat;
    }

    // Getters
    public String getName() {
        return name;
    }

    @PropertyName("isGroupChat")
    public boolean isGroupChat() {
        return isGroupChat;
    }

    // Setters
    public void setName(String name) {
        this.name = name;
    }

    @PropertyName("isGroupChat")
    public void setGroupChat(boolean groupChat) {
        isGroupChat = groupChat;
    }
}
