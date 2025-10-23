package com.eduno.home;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.eduno.R;
import com.eduno.notes.NotesActivity;
import com.eduno.tests.TestActivity;
import com.eduno.chat.WelcomeActivity; // <--- ADDED IMPORT
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.navigation.NavigationView;

public class HomeActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        drawerLayout = findViewById(R.id.drawer_layout);

        ImageView notificationIcon = findViewById(R.id.notificationIcon);
        notificationIcon.setOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));

        MaterialButton viewAllNotificationsButton = findViewById(R.id.viewAllNotificationsButton);
        viewAllNotificationsButton.setOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));

        NavigationView navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                // Handle navigation view item clicks here.
                int id = item.getItemId();

                if (id == R.id.nav_new_member_invite) {
                    Toast.makeText(HomeActivity.this, "New member invite clicked", Toast.LENGTH_SHORT).show();
                } else if (id == R.id.nav_group_challenge_invite) {
                    Toast.makeText(HomeActivity.this, "Group challenge invite clicked", Toast.LENGTH_SHORT).show();
                } else if (id == R.id.nav_daily_solo_challenge) {
                    Toast.makeText(HomeActivity.this, "Daily solo challenge clicked", Toast.LENGTH_SHORT).show();
                }

                drawerLayout.closeDrawer(GravityCompat.START);
                return true;
            }
        });

        MaterialCardView collaborationCard = findViewById(R.id.collaborationCard);
        MaterialCardView challengesCard = findViewById(R.id.challengesCard);
        MaterialCardView notesCard = findViewById(R.id.notesCard);
        MaterialCardView testsCard = findViewById(R.id.testsCard);

        collaborationCard.setOnClickListener(v -> {
            // FIX: Navigate to the WelcomeActivity
            startActivity(new Intent(this, WelcomeActivity.class));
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

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }
}