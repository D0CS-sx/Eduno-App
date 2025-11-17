package com.eduno.model;

import android.os.Parcel;
import android.os.Parcelable;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Challenge implements Parcelable {
    private String id;
    private String title;
    private String description;
    private String type; // "daily", "solo", "group"
    private String topic;
    private List<Question> questions;
    private Date createdAt;
    private Boolean isActive;
    private Integer timeLimit;
    private String difficulty;
    private Integer questionCount;

    // Group challenge specific fields
    private String leaderId;
    private List<String> participants;
    private List<ScoreEntry> leaderboard;
    private String teamId;

    public Challenge() {}

    protected Challenge(Parcel in) {
        id = in.readString();
        title = in.readString();
        description = in.readString();
        type = in.readString();
        topic = in.readString();
        questions = in.createTypedArrayList(Question.CREATOR);
        long tmpCreatedAt = in.readLong();
        createdAt = tmpCreatedAt == -1 ? null : new Date(tmpCreatedAt);
        byte tmpIsActive = in.readByte();
        isActive = tmpIsActive == 0 ? null : tmpIsActive == 1;
        if (in.readByte() == 0) {
            timeLimit = null;
        } else {
            timeLimit = in.readInt();
        }
        difficulty = in.readString();
        if (in.readByte() == 0) {
            questionCount = null;
        } else {
            questionCount = in.readInt();
        }
        leaderId = in.readString();
        participants = in.createStringArrayList();
        leaderboard = in.createTypedArrayList(ScoreEntry.CREATOR);
        teamId = in.readString();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(id);
        dest.writeString(title);
        dest.writeString(description);
        dest.writeString(type);
        dest.writeString(topic);
        dest.writeTypedList(questions);
        dest.writeLong(createdAt != null ? createdAt.getTime() : -1);
        dest.writeByte((byte) (isActive == null ? 0 : isActive ? 1 : 2));
        if (timeLimit == null) {
            dest.writeByte((byte) 0);
        } else {
            dest.writeByte((byte) 1);
            dest.writeInt(timeLimit);
        }
        dest.writeString(difficulty);
        if (questionCount == null) {
            dest.writeByte((byte) 0);
        } else {
            dest.writeByte((byte) 1);
            dest.writeInt(questionCount);
        }
        dest.writeString(leaderId);
        dest.writeStringList(participants);
        dest.writeTypedList(leaderboard);
        dest.writeString(teamId);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<Challenge> CREATOR = new Creator<Challenge>() {
        @Override
        public Challenge createFromParcel(Parcel in) {
            return new Challenge(in);
        }

        @Override
        public Challenge[] newArray(int size) {
            return new Challenge[size];
        }
    };

    // Getters and setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }

    public List<Question> getQuestions() { return questions; }
    public void setQuestions(List<Question> questions) { this.questions = questions; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }

    public Integer getTimeLimit() { return timeLimit; }
    public void setTimeLimit(Integer timeLimit) { this.timeLimit = timeLimit; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    public Integer getQuestionCount() { return questionCount; }
    public void setQuestionCount(Integer questionCount) { this.questionCount = questionCount; }

    public String getLeaderId() { return leaderId; }
    public void setLeaderId(String leaderId) { this.leaderId = leaderId; }

    public List<String> getParticipants() { return participants; }
    public void setParticipants(List<String> participants) { this.participants = participants; }

    public List<ScoreEntry> getLeaderboard() { return leaderboard; }
    public void setLeaderboard(List<ScoreEntry> leaderboard) { this.leaderboard = leaderboard; }

    public String getTeamId() { return teamId; }
    public void setTeamId(String teamId) { this.teamId = teamId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Challenge challenge = (Challenge) o;
        return id != null ? id.equals(challenge.id) : challenge.id == null;
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
}
