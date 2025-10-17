package com.eduno.model;

public class Note {
    private String id;
    private String content;

    // No-arg constructor required by Firebase
    public Note() {
    }

    // Constructor for dummy data / easier initialization
    public Note(String id, String content) {
        this.id = id;
        this.content = content;
    }

    // Getters and setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}

