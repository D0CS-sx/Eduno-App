package com.eduno.chat;

// Note.java
public class Note {
    private String title;
    private String content;
    private String authorId;
    private String authorName;
    private Long timestamp;
    private String fileUrl;

    public Note() {} // Required for Firestore

    public Note(String title, String content, String authorId, String authorName, Long timestamp) {
        this.title = title;
        this.content = content;
        this.authorId = authorId;
        this.authorName = authorName;
        this.timestamp = timestamp;
    }

    // Getters and Setters (REQUIRED for Firestore mapping)
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getAuthorId() { return authorId; }
    public void setAuthorId(String authorId) { this.authorId = authorId; }

    public String getAuthorName() { return authorName; }
    public void setAuthorName(String authorName) { this.authorName = authorName; }

    public Long getTimestamp() { return timestamp; }
    public void setTimestamp(Long timestamp) { this.timestamp = timestamp; }

    public String getFileUrl() { return fileUrl; }
    public void setFileUrl(String fileUrl) { this.fileUrl = fileUrl; }
}
