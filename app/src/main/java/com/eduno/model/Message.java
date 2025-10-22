package com.eduno.model;

import com.google.firebase.firestore.PropertyName;
import com.google.firebase.firestore.ServerTimestamp;
import java.util.Date;

public class Message {

    private String senderID;
    private String senderName;
    private String text;
    private Date timestamp;

    public Message() {
        // No-arg constructor required for Firestore
    }

    public Message(String senderID, String senderName, String text) {
        this.senderID = senderID;
        this.senderName = senderName;
        this.text = text;
    }

    @PropertyName("senderID")
    public String getSenderID() {
        return senderID;
    }

    @PropertyName("senderID")
    public void setSenderID(String senderID) {
        this.senderID = senderID;
    }

    @PropertyName("senderName")
    public String getSenderName() {
        return senderName;
    }

    @PropertyName("senderName")
    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    @ServerTimestamp
    public Date getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Date timestamp) {
        this.timestamp = timestamp;
    }
}
