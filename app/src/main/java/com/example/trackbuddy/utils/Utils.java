package com.example.trackbuddy.utils;

import static android.content.Context.MODE_PRIVATE;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import androidx.appcompat.app.AlertDialog;

import com.example.trackbuddy.R;
import com.example.trackbuddy.activity.FriendsListActivity;
import com.example.trackbuddy.activity.LoginActivity;
import com.example.trackbuddy.activity.MainActivity;
import com.example.trackbuddy.activity.ReportActivity;
import com.example.trackbuddy.activity.SplashActivity;

public class Utils {

    public static boolean checkSession(final Activity activity) {
        SharedPreferences sharedPreferences = activity.getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        int userId = sharedPreferences.getInt("userId", -1);

        if (userId == -1) {
            Intent intent = new Intent(activity, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            activity.startActivity(intent);
            activity.finish();
            return false;
        }

        return true;
    }

    public static String getLoggedInUsername(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        return sharedPreferences.getString("username", null);
    }

    public static int getLoggedInUserId(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        return sharedPreferences.getInt("userId", -1);
    }

    public static void setupNavigation(final Activity activity, NavHelper.Tab currentTab) {
        NavHelper.setSelected(activity, currentTab);

        activity.findViewById(R.id.navMenu).setOnClickListener(v -> {
            if (currentTab != NavHelper.Tab.MENU) {
                activity.startActivity(new Intent(activity, MainActivity.class));
                activity.finish();
            }
        });

        activity.findViewById(R.id.navFriends).setOnClickListener(v -> {
            if (currentTab != NavHelper.Tab.FRIENDS) {
                activity.startActivity(new Intent(activity, FriendsListActivity.class));
                activity.finish();
            }
        });

        activity.findViewById(R.id.navEvents).setVisibility(android.view.View.GONE);

        activity.findViewById(R.id.navReports).setOnClickListener(v -> {
            if (currentTab != NavHelper.Tab.REPORTS) {
                activity.startActivity(new Intent(activity, ReportActivity.class));
                activity.finish();
            }
        });
    }

    public static void showLogoutDialog(final Activity activity) {
        new AlertDialog.Builder(activity)
                .setTitle("Logout")
                .setMessage("Are you sure you want to log out?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    SharedPreferences sharedPreferences = activity.getSharedPreferences("UserSession", MODE_PRIVATE);
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.clear();
                    editor.apply();

                    Intent intent = new Intent(activity, SplashActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    activity.startActivity(intent);
                    activity.finish();
                })
                .setNegativeButton("No", (dialog, which) -> dialog.dismiss())
                .setCancelable(true)
                .show();
    }
}
