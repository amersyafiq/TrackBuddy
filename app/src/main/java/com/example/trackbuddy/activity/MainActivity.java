package com.example.trackbuddy.activity;

import android.annotation.SuppressLint;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.example.trackbuddy.utils.DBHelper;
import com.example.trackbuddy.utils.NavHelper;
import com.example.trackbuddy.R;
import com.example.trackbuddy.adapter.SliderAdapter;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {
    DBHelper dbHelper;
    ViewPager2 viewPager2;
    TextView tvGreeting;
    ImageView btnLogout;
    LinearLayout cardViewFriends, cardEvents, cardReports, btnAddFriend;

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DBHelper(this);

        // Logout if no user ID
        SharedPreferences sharedPreferences = getSharedPreferences("UserSession", MODE_PRIVATE);
        int userId = sharedPreferences.getInt("userId", -1);
        String username = sharedPreferences.getString("username", null);
        if (userId == -1) {
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        }

        viewPager2 = findViewById(R.id.viewPager);
        tvGreeting = findViewById(R.id.tvGreeting);
        btnLogout = findViewById(R.id.btnLogout);

        cardViewFriends = findViewById(R.id.cardViewFriends);
        cardEvents = findViewById(R.id.cardEvents);
        cardReports = findViewById(R.id.navReports);
        btnAddFriend = findViewById(R.id.btnAddFriend);

        btnLogout.setOnClickListener(this);
        cardViewFriends.setOnClickListener(this);
        cardEvents.setOnClickListener(this);
        cardReports.setOnClickListener(this);
        btnAddFriend.setOnClickListener(this);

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

        // Setup Bottom Navigation
        setupNavigation();
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.btnLogout) logout();
        else if (id == R.id.cardViewFriends) startActivity(new Intent(this, FriendsListActivity.class));
    }

    private void setupNavigation() {
        NavHelper.setSelected(this, NavHelper.Tab.MENU);

        findViewById(R.id.navMenu).setOnClickListener(v -> {
        });

        findViewById(R.id.navFriends).setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(this, FriendsListActivity.class);
            startActivity(intent);
        });

        findViewById(R.id.navEvents).setOnClickListener(v -> {
            // startActivity(new Intent(this, EventsActivity.class));
        });

        findViewById(R.id.navReports).setOnClickListener(v -> {
            // startActivity(new Intent(this, ReportsActivity.class));
        });
    }

    private void logout() {
        new AlertDialog.Builder(MainActivity.this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to log out?")
                .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        SharedPreferences sharedPreferences = getSharedPreferences("UserSession", MODE_PRIVATE);
                        SharedPreferences.Editor editor = sharedPreferences.edit();
                        editor.clear();
                        editor.apply();

                        Intent intent = new Intent(MainActivity.this, SplashActivity.class);
                        startActivity(intent);
                        finish();
                    }
                })
                .setNegativeButton("No", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                    }
                })
                .setCancelable(true)
                .show();
    }
}