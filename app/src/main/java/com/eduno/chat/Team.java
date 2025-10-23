package com.eduno.chat;

import java.util.List;

// Team.java
public class Team {
    private String id;
    private String name;
    private int size;
    private String creatorId;
    private Long createdAt;

    // NEW FIELD: REQUIRED TO MAP THE 'members' LIST CREATED IN MainActivity
    private List<String> members;

    // REQUIRED for Firestore deserialization
    public Team() {
        // Must have a public no-argument constructor
    }

    // Constructor for creation (optional, but good for consistency)
    public Team(String id, String name, int size, String creatorId, List<String> members) {
        this.id = id;
        this.name = name;
        this.size = size;
        this.creatorId = creatorId;
        this.members = members; // Include the new field
    }

    // Getters and Setters (REQUIRED for Firestore mapping)
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getSize() { return size; }
    public void setSize(int size) { this.size = size; }

    public String getCreatorId() { return creatorId; }
    public void setCreatorId(String creatorId) { this.creatorId = creatorId; }

    public Long getCreatedAt() { return createdAt; }
    public void setCreatedAt(Long createdAt) {
        this.createdAt = createdAt;
    }

    // 🌟 NEW GETTER AND SETTER FOR 'members' 🌟
    public List<String> getMembers() { return members; }
    public void setMembers(List<String> members) { this.members = members; }
}