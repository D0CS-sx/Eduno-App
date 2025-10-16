package com.eduno.model;

public class Challenge {
    private String question;
    private String answer;

    public Challenge(String question, String answer) {
        this.question = question;
        this.answer = answer;
    }

    public String getQuestion() {
        return question;
    }

    public String getAnswer() {
        return answer;
    }
}
