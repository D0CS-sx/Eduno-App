package com.eduno.model;

public class Note {
    private String id;
    private String userId;
    private String title;
    private String downloadUrl;
    private long timestamp;

    public Note() {} // Firebase needs empty constructor

    public Note(String id, String userId, String title, String downloadUrl, long timestamp) {
        this.id = id;
        this.userId = userId;
        this.title = title;
        this.downloadUrl = downloadUrl;
        this.timestamp = timestamp;
    }

    // Getters & Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDownloadUrl() { return downloadUrl; }
    public void setDownloadUrl(String downloadUrl) { this.downloadUrl = downloadUrl; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
