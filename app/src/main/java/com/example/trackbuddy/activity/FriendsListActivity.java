package com.example.trackbuddy.activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.trackbuddy.R;
import com.example.trackbuddy.adapter.FriendAdapter;
import com.example.trackbuddy.utils.DBHelper;
import com.example.trackbuddy.model.Friend;
import com.example.trackbuddy.utils.NavHelper;
import com.example.trackbuddy.utils.Utils;

import java.util.ArrayList;
import java.util.List;

public class FriendsListActivity extends AppCompatActivity implements View.OnClickListener, FriendAdapter.OnFriendActionListener {

    private DBHelper dbHelper;
    private RecyclerView recyclerFriends;
    private TextView tvEmptyState;
    private ImageView btnLogout, btnAddFriend;
    private EditText etSearch;
    private FriendAdapter adapter;
    private int userId;
    private String username;

    private final List<Friend> friendList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!Utils.checkSession(this)) return;
        setContentView(R.layout.activity_friends_list);

        dbHelper = new DBHelper(this);

        userId = Utils.getLoggedInUserId(this);
        username = Utils.getLoggedInUsername(this);

        recyclerFriends = findViewById(R.id.recyclerFriends);
        tvEmptyState = findViewById(R.id.tvEmptyState);

        etSearch = findViewById(R.id.etSearch);
        btnLogout = findViewById(R.id.btnLogout);
        btnAddFriend = findViewById(R.id.btnAddFriend);

        btnLogout.setOnClickListener(this);
        btnAddFriend.setOnClickListener(this);

        // Recycler
        recyclerFriends.setLayoutManager(new LinearLayoutManager(this));
        adapter = new FriendAdapter(friendList, this);
        recyclerFriends.setAdapter(adapter);
        adapter.notifyDataSetChanged();

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { loadFriends(s.toString()); }
            @Override public void afterTextChanged(Editable s) {}
        });

        Utils.setupNavigation(this, NavHelper.Tab.FRIENDS);
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.btnLogout) Utils.showLogoutDialog(this);
//        else if (id == R.id.btnAddFriend) startActivity(new Intent(this, AddFriendActivity.class));
    }

    @Override
    public void onFriendClick(Friend friend) {
        Intent intent = new Intent(this, FriendProfileActivity.class);
        intent.putExtra("FRIEND_ID", friend.getId());
        startActivity(intent);
    }

    @Override
    public void onEditClick(Friend friend) {
        Intent intent = new Intent(this, FriendProfileActivity.class);
        intent.putExtra("FRIEND_ID", friend.getId());
        startActivity(intent);
    }

    @Override
    public void onDeleteClick(Friend friend) {
        new AlertDialog.Builder(this)
            .setTitle("Delete Friend")
            .setMessage("Remove " + friend.getName() + " from your list? This cannot be undone.")
            .setPositiveButton("Delete", (dialog, which) -> {
                dbHelper.deleteFriend(friend.getId());
                loadFriends(etSearch.getText().toString());
                Toast.makeText(this, friend.getName() + " deleted.", Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton("Cancel", null)
            .show();
    }


    @Override
    protected void onResume() {
        super.onResume();
        loadFriends(etSearch.getText().toString());
        Utils.setupNavigation(this, NavHelper.Tab.FRIENDS);
    }

    private void loadFriends(String keyword) {
        List<Friend> results = (keyword == null || keyword.trim().isEmpty())
                ? dbHelper.getAllFriends(userId)
                : dbHelper.searchFriend(userId, keyword);

        friendList.clear();
        friendList.addAll(results);
        adapter.notifyDataSetChanged();

        tvEmptyState.setVisibility(friendList.isEmpty() ? View.VISIBLE : View.GONE);
        recyclerFriends.setVisibility(friendList.isEmpty() ? View.GONE : View.VISIBLE);
    }
}
