package com.eduno.model;

import android.os.Parcel;
import android.os.Parcelable;

public class ScoreEntry implements Parcelable {
    private String userId;
    private String userName;
    private int score;
    private long timestamp;

    public ScoreEntry() {}

    public ScoreEntry(String userId, String userName, int score, long timestamp) {
        this.userId = userId;
        this.userName = userName;
        this.score = score;
        this.timestamp = timestamp;
    }

    protected ScoreEntry(Parcel in) {
        userId = in.readString();
        userName = in.readString();
        score = in.readInt();
        timestamp = in.readLong();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(userId);
        dest.writeString(userName);
        dest.writeInt(score);
        dest.writeLong(timestamp);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<ScoreEntry> CREATOR = new Creator<ScoreEntry>() {
        @Override
        public ScoreEntry createFromParcel(Parcel in) {
            return new ScoreEntry(in);
        }

        @Override
        public ScoreEntry[] newArray(int size) {
            return new ScoreEntry[size];
        }
    };

    // Getters and setters
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}