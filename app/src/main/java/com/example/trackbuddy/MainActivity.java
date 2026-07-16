package com.example.trackbuddy;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.viewpager2.widget.ViewPager2;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    ViewPager2 viewPager2;
    TextView tvGreeting;

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        DBHelper dbHelper = new DBHelper(this);

        viewPager2 = findViewById(R.id.viewPager);
        tvGreeting = findViewById(R.id.tvGreeting);

        // Get user ID and Username from Intent
        int userId = getIntent().getIntExtra("USER_ID", -1);
        String username = getIntent().getStringExtra("USERNAME");

        // Update Greeting
        tvGreeting.setText("Hello, " + username);

        // Fetch real statistics from database for this specific user
        int friendsCount = dbHelper.getFriendsCount(userId);
        int eventsCount = dbHelper.getEventsCount(userId);
        String upcomingBirthday = dbHelper.getUpcomingBirthday(userId);

        List<String> titles = new ArrayList<>();
        titles.add(friendsCount + " friends");
        titles.add(eventsCount + " activities");
        titles.add(upcomingBirthday);

        SliderAdapter adapter = new SliderAdapter(titles);
        viewPager2.setAdapter(adapter);

    }
}