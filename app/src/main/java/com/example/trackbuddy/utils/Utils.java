package com.example.trackbuddy.utils;

import static android.content.Context.MODE_PRIVATE;
import static androidx.core.content.ContextCompat.startActivity;

import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;

import androidx.appcompat.app.AlertDialog;

import com.example.trackbuddy.R;
import com.example.trackbuddy.activity.FriendsListActivity;
import com.example.trackbuddy.activity.LoginActivity;
import com.example.trackbuddy.activity.SplashActivity;

public class Utils {
    public static boolean checkSession(final Activity activity) {
        SharedPreferences sharedPreferences = activity.getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        int userId = sharedPreferences.getInt("userId", -1);

        if (userId == -1) {
            // No session found, boot the user to LoginActivity immediately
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

        // Menu Tab Click
        activity.findViewById(R.id.navMenu).setOnClickListener(v -> {
            // Only navigate if we aren't already on MainActivity/Menu
            // If needed: activity.startActivity(new Intent(activity, MainActivity.class));
        });

        // Friends Tab Click
        activity.findViewById(R.id.navFriends).setOnClickListener(v -> {
            Intent intent = new Intent(activity, FriendsListActivity.class);
            activity.startActivity(intent);
        });

        // Events Tab Click
        activity.findViewById(R.id.navEvents).setOnClickListener(v -> {
            // activity.startActivity(new Intent(activity, EventsActivity.class));
        });

        // Reports Tab Click
        activity.findViewById(R.id.navReports).setOnClickListener(v -> {
            // activity.startActivity(new Intent(activity, ReportsActivity.class));
        });
    }

    // Global logout confirmation helper
    public static void showLogoutDialog(final Activity activity) {
        new AlertDialog.Builder(activity)
                .setTitle("Logout")
                .setMessage("Are you sure you want to log out?")
                .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // Clear the active user session
                        SharedPreferences sharedPreferences = activity.getSharedPreferences("UserSession", MODE_PRIVATE);
                        SharedPreferences.Editor editor = sharedPreferences.edit();
                        editor.clear();
                        editor.apply();

                        // Redirect to splash/login and clear activity history
                        Intent intent = new Intent(activity, SplashActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        activity.startActivity(intent);
                        activity.finish();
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
