package com.example.trackbuddy;

import android.app.Activity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

public class NavHelper {

    public enum Tab { MENU, FRIENDS, EVENTS, REPORTS }

    public static void setSelected(Activity activity, Tab selected) {

        ImageView menuIcon = activity.findViewById(R.id.navMenuIcon);
        TextView menuLabel = activity.findViewById(R.id.navMenuLabel);

        ImageView friendsIcon = activity.findViewById(R.id.navFriendsIcon);
        TextView friendsLabel = activity.findViewById(R.id.navFriendsLabel);

        ImageView eventsIcon = activity.findViewById(R.id.navEventsIcon);
        TextView eventsLabel = activity.findViewById(R.id.navEventsLabel);

        ImageView reportsIcon = activity.findViewById(R.id.navReportsIcon);
        TextView reportsLabel = activity.findViewById(R.id.navReportsLabel);

        if (menuIcon == null) return; // bottom nav not present on this screen

        int teal = ContextCompat.getColor(activity, R.color.primary_teal);
        int white = ContextCompat.getColor(activity, R.color.white);
        int gray = ContextCompat.getColor(activity, R.color.text_secondary);

        // Reset all to unselected
        menuIcon.setImageTintList(android.content.res.ColorStateList.valueOf(gray));
        menuLabel.setTextColor(gray);
        friendsIcon.setImageTintList(android.content.res.ColorStateList.valueOf(gray));
        friendsLabel.setTextColor(gray);
        eventsIcon.setImageTintList(android.content.res.ColorStateList.valueOf(gray));
        eventsLabel.setTextColor(gray);
        reportsIcon.setImageTintList(android.content.res.ColorStateList.valueOf(gray));
        reportsLabel.setTextColor(gray);

        switch (selected) {
            case MENU:
                menuIcon.setImageTintList(android.content.res.ColorStateList.valueOf(white));
                menuLabel.setTextColor(white);
                break;
            case FRIENDS:
                friendsIcon.setImageTintList(android.content.res.ColorStateList.valueOf(teal));
                friendsLabel.setTextColor(teal);
                break;
            case EVENTS:
                eventsIcon.setImageTintList(android.content.res.ColorStateList.valueOf(teal));
                eventsLabel.setTextColor(teal);
                break;
            case REPORTS:
                reportsIcon.setImageTintList(android.content.res.ColorStateList.valueOf(teal));
                reportsLabel.setTextColor(teal);
                break;
        }
    }
}
