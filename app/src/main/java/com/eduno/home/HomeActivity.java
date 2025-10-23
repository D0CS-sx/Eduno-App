package com.eduno.home;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.eduno.R;
import com.eduno.challenges.ChallengeActivity;
import com.eduno.notes.NotesActivity;
import com.eduno.tests.TestActivity;
import com.eduno.chat.WelcomeActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.ArrayList;
import java.util.List;

public class HomeActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private HomeViewModel homeViewModel;
    private RecyclerView recentActivityRecyclerView;
    private RecentActivityAdapter recentActivityAdapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        drawerLayout = findViewById(R.id.drawer_layout);

        homeViewModel = new ViewModelProvider(this).get(HomeViewModel.class);

        TextView challengesValue = findViewById(R.id.challengesValue);
        TextView streakValue = findViewById(R.id.streakValue);
        TextView summariesValue = findViewById(R.id.summariesValue);

        homeViewModel.getChallengesCompleted().observe(this, challenges -> {
            challengesValue.setText(String.valueOf(challenges));
        });

        homeViewModel.getStudyStreak().observe(this, streak -> {
            streakValue.setText(String.valueOf(streak));
        });

        homeViewModel.getNotesUploaded().observe(this, notes -> {
            summariesValue.setText(String.valueOf(notes));
        });

        homeViewModel.loadStats();

        ImageView notificationIcon = findViewById(R.id.notificationIcon);
        notificationIcon.setOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));

        NavigationView navigationView = findViewById(R.id.nav_view);
        updateNavHeader(navigationView);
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
            startActivity(new Intent(this, WelcomeActivity.class));
        });

        challengesCard.setOnClickListener(v -> {
            startActivity(new Intent(this, ChallengeActivity.class));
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
                startActivity(new Intent(this, WelcomeActivity.class));
                return true;
            } else if (itemId == R.id.nav_challenges) {
                startActivity(new Intent(this, ChallengeActivity.class));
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

        setupRecentActivity();
    }

    private void setupRecentActivity() {
        recentActivityRecyclerView = findViewById(R.id.recentActivityRecyclerView);
        recentActivityRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        List<RecentActivity> recentActivities = new ArrayList<>();
        recentActivities.add(new RecentActivity("You completed the 'History of Rome' challenge!", "2 hours ago"));
        recentActivities.add(new RecentActivity("You uploaded a new note: 'Algebra Formulas'", "Yesterday"));
        recentActivities.add(new RecentActivity("You joined the 'Biology Study Group'", "3 days ago"));

        recentActivityAdapter = new RecentActivityAdapter(recentActivities);
        recentActivityRecyclerView.setAdapter(recentActivityAdapter);
    }

    private void updateNavHeader(NavigationView navigationView) {
        View headerView = navigationView.getHeaderView(0);
        TextView navHeaderName = headerView.findViewById(R.id.nav_header_name);
        TextView navHeaderEmail = headerView.findViewById(R.id.nav_header_email);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            navHeaderName.setText(user.getDisplayName());
            navHeaderEmail.setText(user.getEmail());
        } else {
            navHeaderName.setText(R.string.nav_header_default_name);
            navHeaderEmail.setText(R.string.nav_header_default_email);
        }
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
