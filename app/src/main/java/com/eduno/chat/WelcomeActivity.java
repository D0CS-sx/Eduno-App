package com.eduno.chat;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import com.eduno.R;

public class WelcomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_welcome); // 1. Set the new layout

        Button chatButton = findViewById(R.id.button_start_chat); // 2. Find the button

        // 3. Set the click listener to navigate to MainActivity
        chatButton.setOnClickListener(v -> {
            Intent intent = new Intent(WelcomeActivity.this, MainActivity.class);
            startActivity(intent);
            finish(); // Optional: Close WelcomeActivity so user can't press back to it
        });
    }
}