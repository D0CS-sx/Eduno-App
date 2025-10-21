package com.eduno.chat;

import java.util.List;

/**
 * Represents a group chat in the Firestore database.
 */
public class GroupChat {

    private String name;
    private List<String> members;

    public GroupChat() {
        // No-arg constructor required for Firestore
    }

    public GroupChat(String name, List<String> members) {
        this.name = name;
        this.members = members;
    }

    // Getters
    public String getName() {
        return name;
    }

    public List<String> getMembers() {
        return members;
    }

    // Setters
    public void setName(String name) {
        this.name = name;
    }

    public void setMembers(List<String> members) {
        this.members = members;
    }
}
