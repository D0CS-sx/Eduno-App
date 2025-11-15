package com.eduno.chat;

// Message.java
public class Message {
    private String text;
    private String senderId;
    private String senderName; // Used for display
    private Long timestamp;

    // NEW FIELD: To store the unique Firestore Document ID for deletion
    private String documentId;

    // 1. Required public no-argument constructor for Firestore
    public Message() {}

    // 2. Optional constructor for creating new messages
    public Message(String text, String senderId, String senderName, Long timestamp) {
        this.text = text;
        this.senderId = senderId;
        this.senderName = senderName;
        this.timestamp = timestamp;
    }

    // 3. Public Getters and Setters (REQUIRED for Firestore mapping)
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public String getSenderId() { return senderId; }
    public void setSenderId(String senderId) { this.senderId = senderId; }

    public String getSenderName() { return senderName; }
    public void setSenderName(String senderName) { this.senderName = senderName; }

    public Long getTimestamp() { return timestamp; }
    public void setTimestamp(Long timestamp) { this.timestamp = timestamp; }

    // NEW GETTER AND SETTER for documentId
    public String getDocumentId() {
        return documentId;
    }

    public void setDocumentId(String documentId) {
        this.documentId = documentId;
    }
}