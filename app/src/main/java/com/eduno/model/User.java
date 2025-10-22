package com.eduno.model;

import com.google.firebase.firestore.PropertyName;
import com.google.firebase.firestore.ServerTimestamp;
import java.util.Date;

/**
 * Represents a user in the Firestore database.
 */
public class User {
    private String name;
    private String email;
    private int streak;
    private Date lastChallengeDate;
    @ServerTimestamp
    private Date joinDate;

    public User() {
        // Required for Firestore
    }

    public User(String name, String email) {
        this.name = name;
        this.email = email;
        this.streak = 0;
        this.lastChallengeDate = null;
    }

    // Getters
    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public int getStreak() {
        return streak;
    }

    @PropertyName("lastchallengedate")
    public Date getLastChallengeDate() {
        return lastChallengeDate;
    }

    @PropertyName("join_date")
    public Date getJoinDate() {
        return joinDate;
    }

    // Setters
    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setStreak(int streak) {
        this.streak = streak;
    }

    @PropertyName("lastchallengedate")
    public void setLastChallengeDate(Date lastChallengeDate) {
        this.lastChallengeDate = lastChallengeDate;
    }

    @PropertyName("join_date")
    public void setJoinDate(Date joinDate) {
        this.joinDate = joinDate;
    }
}
