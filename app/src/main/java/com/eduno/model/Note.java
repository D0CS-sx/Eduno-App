package com.eduno.model;

public class Note {
    private String id;
    private String userId;
    private String title;
    private String downloadUrl;
    private long timestamp;
    private String content; // NEW: store the actual note content

    public Note() {} // Firebase needs empty constructor

    public Note(String id, String userId, String title, String downloadUrl, long timestamp, String content) {
        this.id = id;
        this.userId = userId;
        this.title = title;
        this.downloadUrl = downloadUrl;
        this.timestamp = timestamp;
        this.content = content;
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

    public String getContent() { return content; } // NEW getter
    public void setContent(String content) { this.content = content; } // NEW setter
}
