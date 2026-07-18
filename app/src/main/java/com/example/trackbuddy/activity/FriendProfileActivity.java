package com.example.trackbuddy.activity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.trackbuddy.R;
import com.example.trackbuddy.model.Friend;
import com.example.trackbuddy.utils.DBHelper;
import com.example.trackbuddy.utils.Utils;

public class FriendProfileActivity extends AppCompatActivity implements View.OnClickListener {
    private DBHelper dbHelper;
    private int friendId, userId;
    private String username;
    private Friend friend;
    private ImageView btnBack, imgProfilePhoto;
    private TextView tvName, tvGenderBadge, tvPhone, tvEmail, tvAddress, tvDob;
    LinearLayout btnEdit, btnDelete, btnTriggerNotification;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!Utils.checkSession(this)) return;
        setContentView(R.layout.activity_friend_profile);

        friendId = getIntent().getIntExtra("FRIEND_ID", -1);
        dbHelper = new DBHelper(this);

        userId = Utils.getLoggedInUserId(this);
        username = Utils.getLoggedInUsername(this);

        imgProfilePhoto = findViewById(R.id.imgProfilePhoto);
        tvName = findViewById(R.id.tvName);
        tvGenderBadge = findViewById(R.id.tvGenderBadge);
        tvPhone = findViewById(R.id.tvPhone);
        tvEmail = findViewById(R.id.tvEmail);
        tvAddress = findViewById(R.id.tvAddress);
        tvDob = findViewById(R.id.tvDob);

        btnBack = findViewById(R.id.btnBack);
        btnEdit = findViewById(R.id.btnEdit);
        btnDelete = findViewById(R.id.btnDelete);
        btnTriggerNotification = findViewById(R.id.btnTriggerNotification);

        btnBack.setOnClickListener(this);
        btnEdit.setOnClickListener(this);
        btnDelete.setOnClickListener(this);
        btnTriggerNotification.setOnClickListener(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadFriend();
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.btnBack) finish();
        else if (id == R.id.btnEdit) {
            Intent intent = new Intent(this, ManageFriendActivity.class);
            intent.putExtra("FRIEND_ID", friendId);
            startActivity(intent);
        }
        else if (id == R.id.btnDelete) confirmDelete();
        else if (id == R.id.btnTriggerNotification) {
            Utils.triggerBirthdayNotifications(this);
        }
    }

    private void loadFriend() {
        if (friendId == -1) {
            Toast.makeText(this, "Friend not found.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        friend = dbHelper.getFriendObjById(friendId);
        if (friend == null) {
            Toast.makeText(this, "Friend not found.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvName.setText(friend.getName() != null ? friend.getName().toUpperCase() : "");
        tvPhone.setText(friend.getHpNo() != null && !friend.getHpNo().isEmpty() ? friend.getHpNo() : "No phone number");
        tvEmail.setText(friend.getEmail() != null && !friend.getEmail().isEmpty() ? friend.getEmail() : "No email address");
        tvAddress.setText(friend.getFullAddress());
        tvDob.setText(friend.getDob() != null && !friend.getDob().isEmpty() ? friend.getDob() : "No DOB set");

        String gender = friend.getGender() == null ? "" : friend.getGender();
        tvGenderBadge.setText(gender.toUpperCase());
        if (gender.equalsIgnoreCase("Male")) {
            tvGenderBadge.setBackgroundResource(R.drawable.bg_badge_male);
            tvGenderBadge.setTextColor(getResources().getColor(R.color.badge_male_text));
        } else if (gender.equalsIgnoreCase("Female")) {
            tvGenderBadge.setBackgroundResource(R.drawable.bg_badge_female);
            tvGenderBadge.setTextColor(getResources().getColor(R.color.badge_female_text));
        }

        if (friend.getPhotoUri() != null && !friend.getPhotoUri().trim().isEmpty()) {
            try {
                imgProfilePhoto.setImageURI(Uri.parse(friend.getPhotoUri()));
            } catch (Exception ignored) {
            }
        }
    }
    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Friend")
                .setMessage("Remove " + friend.getName() + " from your list? This cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    dbHelper.deleteFriend(friendId);
                    Toast.makeText(this, friend.getName() + " deleted.", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
