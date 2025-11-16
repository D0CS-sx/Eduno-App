package com.eduno.home;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Calendar;

public class StreakManager {

    private static final String PREFS_NAME = "StreakPrefs";
    private static final String LAST_LOGIN_DATE = "lastLoginDate";
    private static final String CURRENT_STREAK = "currentStreak";

    private SharedPreferences sharedPreferences;

    public StreakManager(Context context) {
        this.sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public void updateStreak() {
        Calendar today = Calendar.getInstance();
        long lastLogin = sharedPreferences.getLong(LAST_LOGIN_DATE, 0);

        if (lastLogin == 0) {
            // First login
            sharedPreferences.edit()
                .putLong(LAST_LOGIN_DATE, today.getTimeInMillis())
                .putInt(CURRENT_STREAK, 1)
                .apply();
            return;
        }

        Calendar lastLoginDate = Calendar.getInstance();
        lastLoginDate.setTimeInMillis(lastLogin);

        if (isSameDay(today, lastLoginDate)) {
            // Already logged in today
            return;
        }

        if (isConsecutiveDay(today, lastLoginDate)) {
            // Increment streak
            int currentStreak = sharedPreferences.getInt(CURRENT_STREAK, 0);
            sharedPreferences.edit()
                .putInt(CURRENT_STREAK, currentStreak + 1)
                .putLong(LAST_LOGIN_DATE, today.getTimeInMillis())
                .apply();
        } else {
            // Reset streak
            sharedPreferences.edit()
                .putInt(CURRENT_STREAK, 1)
                .putLong(LAST_LOGIN_DATE, today.getTimeInMillis())
                .apply();
        }
    }

    public int getStreak() {
        return sharedPreferences.getInt(CURRENT_STREAK, 0);
    }

    private boolean isSameDay(Calendar cal1, Calendar cal2) {
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
               cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR);
    }

    private boolean isConsecutiveDay(Calendar cal1, Calendar cal2) {
        cal2.add(Calendar.DAY_OF_YEAR, 1);
        return isSameDay(cal1, cal2);
    }
}
