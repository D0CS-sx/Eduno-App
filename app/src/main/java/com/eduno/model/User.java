package com.eduno.model;

import com.google.firebase.firestore.ServerTimestamp;
import java.util.Date;

/**
 * Represents a user in the Firestore database.
 */
public class User {
    private String name;
    private String email;
    private int streak;
    private Date lastChallenge;
    @ServerTimestamp
    private Date joinDate;
    public User(String name, String email) {
        this.name = name;
        this.email = email;
        this.streak = 0;
        this.lastChallenge = null;
        this.joinDate = new Date(); // Will be replaced by servers timestamp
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

    public Date getLastChallenge() {
        return lastChallenge;
    }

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

    public void setLastChallenge(Date lastChallenge) {
        this.lastChallenge = lastChallenge;
    }

    public void setJoinDate(Date joinDate) {
        this.joinDate = joinDate;
    }
}
