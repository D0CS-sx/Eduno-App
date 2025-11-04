package com.eduno.home;

import java.util.Date;

public class ActivityItem {
    private final String description;
    private final Date date;

    public ActivityItem(String description, Date date) {
        this.description = description;
        this.date = date;
    }

    public String getDescription() {
        return description;
    }

    public Date getDate() {
        return date;
    }
}
