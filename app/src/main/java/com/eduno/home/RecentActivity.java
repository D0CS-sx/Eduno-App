package com.eduno.home;

public class RecentActivity {
    private final String text;
    private final String time;

    public RecentActivity(String text, String time) {
        this.text = text;
        this.time = time;
    }

    public String getText() {
        return text;
    }

    public String getTime() {
        return time;
    }
}
