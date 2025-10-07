package com.eduno.home

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.eduno.R

/**
 * The main screen of the application after a user has logged in.
 * This will serve as the central hub or dashboard.
 */
class HomeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Set the content view for this activity. You will need to create a corresponding
        // layout file, for example, 'res/layout/activity_home.xml'.
        setContentView(R.layout.activity_home)

        // You will add your UI logic here, such as setting up navigation,
        // displaying user data, etc.
    }
}
