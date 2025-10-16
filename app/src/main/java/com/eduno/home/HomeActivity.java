package com.eduno.home;

import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.eduno.R;
import com.eduno.notes.NotesActivity;
import com.eduno.tests.TestActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;

public class HomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        MaterialCardView collaborationCard = findViewById(R.id.collaborationCard);
        MaterialCardView challengesCard = findViewById(R.id.challengesCard);
        MaterialCardView notesCard = findViewById(R.id.notesCard);
        MaterialCardView testsCard = findViewById(R.id.testsCard);

        collaborationCard.setOnClickListener(v -> {
            // TODO: Create and navigate to the CollaborationActivity
        });

        challengesCard.setOnClickListener(v -> {
            // TODO: Create and navigate to the ChallengesActivity
        });

        notesCard.setOnClickListener(v -> {
            startActivity(new Intent(this, NotesActivity.class));
        });

        testsCard.setOnClickListener(v -> {
            startActivity(new Intent(this, TestActivity.class));
        });

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                // You are already on the Home screen
                return true;
            } else if (itemId == R.id.nav_chat) {
                // TODO: Create and navigate to the ChatActivity
                return true;
            } else if (itemId == R.id.nav_challenges) {
                // TODO: Create and navigate to the ChallengesActivity
                return true;
            } else if (itemId == R.id.nav_notes) {
                startActivity(new Intent(this, NotesActivity.class));
                return true;
            } else if (itemId == R.id.nav_tests) {
                startActivity(new Intent(this, TestActivity.class));
                return true;
            }
            return false;
        });
    }
}
