package com.eduno.model;

import com.google.firebase.firestore.Exclude;
import com.google.firebase.firestore.PropertyName;
import com.google.firebase.firestore.ServerTimestamp;
import java.util.Date;

/**
 * Represents a note in the Firestore database.
 */
public class Note {
    @Exclude
    private String id;
    private String ownerUid;
    private String storagePath;
    private String title;
    @ServerTimestamp
    private Date uploadedAt;

    // This field is for local use and will not be saved to Firestore
    private String content;

    public Note() {}

    public Note(String ownerUid, String storagePath, String title) {
        this.ownerUid = ownerUid;
        this.storagePath = storagePath;
        this.title = title;
    }

    // Getters
    @Exclude
    public String getId() {
        return id;
    }

    @PropertyName("owneruid")
    public String getOwnerUid() {
        return ownerUid;
    }

    @PropertyName("storagePath")
    public String getStoragePath() {
        return storagePath;
    }

    public String getTitle() {
        return title;
    }

    @PropertyName("uploadedAt")
    public Date getUploadedAt() {
        return uploadedAt;
    }

    @Exclude
    public String getContent() {
        return content;
    }

    // Setters
    @Exclude
    public void setId(String id) {
        this.id = id;
    }

    @PropertyName("owneruid")
    public void setOwnerUid(String ownerUid) {
        this.ownerUid = ownerUid;
    }

    @PropertyName("storagePath")
    public void setStoragePath(String storagePath) {
        this.storagePath = storagePath;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    @PropertyName("uploadedAt")
    public void setUploadedAt(Date uploadedAt) {
        this.uploadedAt = uploadedAt;
    }

    @Exclude
    public void setContent(String content) {
        this.content = content;
    }
}
