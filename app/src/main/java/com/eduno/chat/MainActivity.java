package com.eduno.chat;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.eduno.R;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

// NOTE: TeamAdapter.OnTeamClickListener must be updated in TeamAdapter.java first!
public class MainActivity extends AppCompatActivity implements TeamAdapter.OnTeamClickListener {

    private static final String TAG = "MainActivity";

    // UI elements
    private EditText editTextTeamName;
    private EditText editTextTeamSize;
    private Button buttonCreateTeam;
    private RecyclerView recyclerViewTeams;

    // Firebase
    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private CollectionReference teamsCollection;

    // RecyclerView components
    private TeamAdapter teamAdapter;
    private List<Team> teamList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        // 1. Initialize Firebase
        FirebaseApp.initializeApp(this);
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
        teamsCollection = db.collection("teams");

        // 2. Initialize UI components
        editTextTeamName = findViewById(R.id.edit_text_team_name);
        editTextTeamSize = findViewById(R.id.edit_text_team_size);
        buttonCreateTeam = findViewById(R.id.button_create_team);
        recyclerViewTeams = findViewById(R.id.recycler_view_teams);

        // Disable button until user is signed in
        buttonCreateTeam.setEnabled(false);

        // 3. Setup RecyclerView
        teamList = new ArrayList<>();
        teamAdapter = new TeamAdapter(MainActivity.this, teamList, this);
        recyclerViewTeams.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewTeams.setAdapter(teamAdapter);

        // 4. Handle Anonymous Sign-in
        authenticateUser();

        // 5. Load teams in real-time
        loadTeams();

        // 6. Setup listener for the Create Team button
        buttonCreateTeam.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                attemptCreateTeam();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        clearTeamCreationInputs();
    }

    private void clearTeamCreationInputs() {
        if (editTextTeamName != null) {
            editTextTeamName.setText("");
        }
        if (editTextTeamSize != null) {
            editTextTeamSize.setText("");
        }
        Log.d(TAG, "Team creation input fields cleared on resume.");
    }

    private void authenticateUser() {
        if (auth.getCurrentUser() != null) {
            Log.d(TAG, "User already signed in: " + auth.getCurrentUser().getUid());
            buttonCreateTeam.setEnabled(true);
            return;
        }

        auth.signInAnonymously()
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            Log.d(TAG, "signInAnonymously:success");
                            buttonCreateTeam.setEnabled(true);
                        } else {
                            Log.w(TAG, "signInAnonymously:failure", task.getException());
                            Toast.makeText(MainActivity.this, "Authentication Failed. Cannot create teams.",
                                    Toast.LENGTH_LONG).show();
                            buttonCreateTeam.setEnabled(false);
                        }
                    }
                });
    }

    private void attemptCreateTeam() {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "Authentication not ready. Please wait.", Toast.LENGTH_SHORT).show();
            return;
        }

        String teamName = editTextTeamName.getText().toString().trim();
        String teamSizeStr = editTextTeamSize.getText().toString().trim();

        if (teamName.isEmpty() || teamSizeStr.isEmpty()) {
            Toast.makeText(this, "Please enter both team name and size.", Toast.LENGTH_SHORT).show();
            return;
        }

        int teamSize;
        try {
            teamSize = Integer.parseInt(teamSizeStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Team size must be a valid number.", Toast.LENGTH_SHORT).show();
            return;
        }

        createTeamInFirestore(teamName, teamSize, user.getUid());
    }

    private void createTeamInFirestore(String teamName, int teamSize, String creatorId) {
        Map<String, Object> teamData = new HashMap<>();
        teamData.put("name", teamName);
        teamData.put("size", teamSize);
        teamData.put("creatorId", creatorId);
        teamData.put("createdAt", System.currentTimeMillis());
        teamData.put("members", Arrays.asList(creatorId));

        teamsCollection.add(teamData)
                .addOnSuccessListener(documentReference -> {
                    String teamId = documentReference.getId();
                    Toast.makeText(MainActivity.this, teamName + " created successfully!", Toast.LENGTH_SHORT).show();

                    Log.d(TAG, "Team created. Navigating to ChatRoomActivity.");
                    Intent intent = new Intent(MainActivity.this, ChatRoomActivity.class);
                    intent.putExtra("TEAM_ID", teamId);
                    intent.putExtra("TEAM_NAME", teamName);
                    startActivity(intent);

                    editTextTeamName.setText("");
                    editTextTeamSize.setText("");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error adding document", e);
                    Toast.makeText(MainActivity.this, "Error creating team: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void loadTeams() {
        teamsCollection.addSnapshotListener((value, error) -> {
            if (error != null) {
                Log.w(TAG, "Listen failed.", error);
                return;
            }

            teamList.clear();
            for (QueryDocumentSnapshot doc : value) {
                try {
                    Team team = doc.toObject(Team.class);
                    team.setId(doc.getId());
                    teamList.add(team);
                } catch (Exception e) {
                    Log.e(TAG, "Error parsing team document: " + doc.getId(), e);
                }
            }
            teamAdapter.notifyDataSetChanged();
        });
    }

    // 1. Implementation for the regular team click (Open Chat)
    @Override
    public void onTeamClick(Team team) {
        Log.d(TAG, "Existing team clicked: " + team.getName());

        Intent intent = new Intent(MainActivity.this, ChatRoomActivity.class);
        intent.putExtra("TEAM_ID", team.getId());
        intent.putExtra("TEAM_NAME", team.getName());
        startActivity(intent);
    }

    // 2. NEW: Implementation for the Team Deletion Click
    @Override
    public void onTeamDeleteClick(Team team) {
        // Start the deletion process
        deleteTeam(team);
    }

    // 3. NEW: Method to handle Firestore Deletion
    private void deleteTeam(Team team) {
        if (team.getId() == null) {
            Toast.makeText(this, "Error: Cannot delete team with missing ID.", Toast.LENGTH_SHORT).show();
            return;
        }

        // IMPORTANT: Deletes the document. Rules require the user to be a member.
        teamsCollection.document(team.getId())
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Team document successfully deleted: " + team.getName());
                    Toast.makeText(MainActivity.this, team.getName() + " deleted.", Toast.LENGTH_SHORT).show();
                    // The loadTeams listener handles the RecyclerView update automatically
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error deleting team: " + team.getName(), e);

                    String errorMessage = "Failed to delete team.";
                    if (e.getMessage() != null && e.getMessage().contains("PERMISSION_DENIED")) {
                        errorMessage += " You must be a member of the team to delete it.";
                    } else {
                        errorMessage += " " + e.getMessage();
                    }

                    Toast.makeText(MainActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                });
    }
}