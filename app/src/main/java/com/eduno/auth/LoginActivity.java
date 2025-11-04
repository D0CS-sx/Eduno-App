package com.eduno.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.Group;
import androidx.lifecycle.ViewModelProvider;

import com.eduno.R;
import com.eduno.home.HomeActivity;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.textfield.TextInputEditText;

public class LoginActivity extends AppCompatActivity {

    private AuthViewModel authViewModel;
    private Group loginFormGroup, signupFormGroup;
    private TextInputEditText emailEditTextLogin, passwordEditTextLogin;
    private TextInputEditText usernameEditTextSignup, emailEditTextSignup, passwordEditTextSignup, confirmPasswordEditTextSignup;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        authViewModel = new ViewModelProvider(this, new AuthViewModelFactory()).get(AuthViewModel.class);

        initializeViews();
        setupTabListener();
        setupButtonListeners();
        observeViewModel();
    }

    private void initializeViews() {
        loginFormGroup = findViewById(R.id.loginFormGroup);
        signupFormGroup = findViewById(R.id.signupFormGroup);

        emailEditTextLogin = findViewById(R.id.emailEditTextLogin);
        passwordEditTextLogin = findViewById(R.id.passwordEditTextLogin);

        usernameEditTextSignup = findViewById(R.id.usernameEditTextSignup);
        emailEditTextSignup = findViewById(R.id.emailEditTextSignup);
        passwordEditTextSignup = findViewById(R.id.passwordEditTextSignup);
        confirmPasswordEditTextSignup = findViewById(R.id.confirmPasswordEditTextSignup);
    }

    private void setupTabListener() {
        TabLayout tabLayout = findViewById(R.id.tabLayout);
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (tab.getPosition() == 0) {
                    loginFormGroup.setVisibility(View.VISIBLE);
                    signupFormGroup.setVisibility(View.GONE);
                } else {
                    loginFormGroup.setVisibility(View.GONE);
                    signupFormGroup.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) { }

            @Override
            public void onTabReselected(TabLayout.Tab tab) { }
        });
    }

    private void setupButtonListeners() {
        Button loginButton = findViewById(R.id.loginButton);
        loginButton.setOnClickListener(v -> {
            String email = emailEditTextLogin.getText().toString();
            String password = passwordEditTextLogin.getText().toString();
            if (!email.isEmpty() && !password.isEmpty()) {
                authViewModel.login(email, password);
            } else {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            }
        });

        Button signupButton = findViewById(R.id.signupButton);
        signupButton.setOnClickListener(v -> {
            String email = emailEditTextSignup.getText().toString();
            String password = passwordEditTextSignup.getText().toString();
            String confirmPassword = confirmPasswordEditTextSignup.getText().toString();

            if (!password.equals(confirmPassword)) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!email.isEmpty() && !password.isEmpty()) {
                authViewModel.register(email, password);
            } else {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            }
        });

        Button forgotPasswordButton = findViewById(R.id.forgotPasswordButton);
        forgotPasswordButton.setOnClickListener(v -> showForgotPasswordDialog());
    }

    private void observeViewModel() {
        authViewModel.getUserLiveData().observe(this, firebaseUser -> {
            if (firebaseUser != null) {
                // Navigate to HomeActivity or your main app screen
                startActivity(new Intent(this, HomeActivity.class));
                finish();
            }
        });

        authViewModel.getErrorLiveData().observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showForgotPasswordDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Forgot Password");

        final EditText emailInput = new EditText(this);
        emailInput.setHint("Enter your email");
        builder.setView(emailInput);

        builder.setPositiveButton("Reset", (dialog, which) -> {
            String email = emailInput.getText().toString();
            if (!email.isEmpty()) {
                authViewModel.sendPasswordResetEmail(email);
            } else {
                Toast.makeText(this, "Please enter your email", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());

        builder.show();
    }
}
