package com.example.trackbuddy.activity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.example.trackbuddy.utils.DBHelper;
import com.example.trackbuddy.R;
import com.example.trackbuddy.adapter.SliderAdapter;
import com.example.trackbuddy.utils.NavHelper;
import com.example.trackbuddy.utils.Utils;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {
    DBHelper dbHelper;
    ViewPager2 viewPager2;
    TextView tvGreeting;
    ImageView btnLogout;
    LinearLayout cardViewFriends, cardReports, btnAddFriend;

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!Utils.checkSession(this)) return;
        setContentView(R.layout.activity_main);

        dbHelper = new DBHelper(this);

        int userId = Utils.getLoggedInUserId(this);
        String username = Utils.getLoggedInUsername(this);

        viewPager2 = findViewById(R.id.viewPager);
        tvGreeting = findViewById(R.id.tvGreeting);
        btnLogout = findViewById(R.id.btnLogout);

        cardViewFriends = findViewById(R.id.cardViewFriends);
        cardReports = findViewById(R.id.cardReports);
        btnAddFriend = findViewById(R.id.btnAddFriend);

        btnLogout.setOnClickListener(this);
        cardViewFriends.setOnClickListener(this);
        cardReports.setOnClickListener(this);
        btnAddFriend.setOnClickListener(this);

        // Update Greeting
        tvGreeting.setText("Hello, " + username);

        // Fetch real statistics from database for this specific user
        int friendsCount = dbHelper.getFriendsCount(userId);
        String upcomingBirthday = dbHelper.getUpcomingBirthday(userId);

        List<String> titles = new ArrayList<>();
        titles.add(friendsCount + " friends");
        titles.add(upcomingBirthday);

        SliderAdapter adapter = new SliderAdapter(titles);
        viewPager2.setAdapter(adapter);

        // Setup Bottom Navigation
        Utils.setupNavigation(this, NavHelper.Tab.MENU);
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.btnLogout) {
            Utils.showLogoutDialog(this);
        } else if (id == R.id.cardViewFriends) {
            startActivity(new Intent(this, FriendsListActivity.class));
        } else if (id == R.id.cardReports) {
            startActivity(new Intent(this, ReportActivity.class));
        } else if (id == R.id.btnAddFriend) {
            startActivity(new Intent(this, ManageFriendActivity.class));
        }
    }
}
