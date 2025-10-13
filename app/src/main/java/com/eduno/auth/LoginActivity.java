package com.eduno.auth;

import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.eduno.R;

/**
 * An activity that handles user authentication, providing forms for login and sign-up.
 * This is the entry point of the application.
 */
public class LoginActivity extends AppCompatActivity {

    @java.lang.Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // This links the activity to its XML layout file.
        // You will need to create 'res/layout/activity_login.xml'
        setContentView(R.layout.activity_login);

        // TODO: Initialize UI elements and set up button click listeners here.
    }
}
