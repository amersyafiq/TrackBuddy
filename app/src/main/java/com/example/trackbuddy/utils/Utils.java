package com.example.trackbuddy.utils;

import static android.content.Context.MODE_PRIVATE;

import android.app.Activity;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;

import androidx.appcompat.app.AlertDialog;
import androidx.core.app.NotificationCompat;

import com.example.trackbuddy.R;
import com.example.trackbuddy.activity.FriendsListActivity;
import com.example.trackbuddy.activity.LoginActivity;
import com.example.trackbuddy.activity.MainActivity;
import com.example.trackbuddy.activity.ReportActivity;
import com.example.trackbuddy.activity.SplashActivity;
import com.example.trackbuddy.model.Friend;

import java.util.List;

public class Utils {
    private static final String CHANNEL_ID = "birthday_notifications";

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

    public static void triggerBirthdayNotifications(Context context) {
        DBHelper dbHelper = new DBHelper(context);
        int userId = getLoggedInUserId(context);
        if (userId == -1) return;

        List<Friend> friends = dbHelper.getFriendsWithBirthdayTomorrow(userId);
        for (Friend friend : friends) {
            showNotification(context, "Birthday Tomorrow!", 
                friend.getName() + "'s birthday is tomorrow (" + friend.getDob() + ")");
        }
        
        if (friends.isEmpty()) {
            android.widget.Toast.makeText(context, "No birthdays tomorrow.", android.widget.Toast.LENGTH_SHORT).show();
        }
    }

    private static void showNotification(Context context, String title, String message) {
        NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, "Birthday Reminders", NotificationManager.IMPORTANCE_DEFAULT);
            notificationManager.createNotificationChannel(channel);
        }

        Intent intent = new Intent(context, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_logo) // Assuming ic_logo exists
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        notificationManager.notify((int) System.currentTimeMillis(), builder.build());
    }
}
