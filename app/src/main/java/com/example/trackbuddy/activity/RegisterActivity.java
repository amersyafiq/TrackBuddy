package com.example.trackbuddy.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.trackbuddy.utils.DBHelper;
import com.example.trackbuddy.R;

import java.util.regex.Pattern;

public class RegisterActivity extends AppCompatActivity implements View.OnClickListener {

    private static final int USERNAME_MIN_LEN = 4;
    private static final int USERNAME_MAX_LEN = 20;
    private static final int PASSWORD_MIN_LEN = 6;

    // letters, numbers, underscore only
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_]+$");
    // at least one letter and one digit
    private static final Pattern PASSWORD_HAS_LETTER = Pattern.compile(".*[a-zA-Z].*");
    private static final Pattern PASSWORD_HAS_DIGIT = Pattern.compile(".*\\d.*");

    private DBHelper dbHelper;
    private EditText etUsername, etPassword;
    private Button btnRegister;
    private TextView tvSignUpLink;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        dbHelper = new DBHelper(this);

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnRegister = findViewById(R.id.btnRegister);
        tvSignUpLink = findViewById(R.id.tvSignUpLink);

        btnRegister.setOnClickListener(this);
        tvSignUpLink.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.btnRegister) attemptRegister();
        else if (id == R.id.tvSignUpLink) {
            // Already have an account -> go back to Login
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
        }
    }

    private void attemptRegister() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (!validateInput(username, password)) {
            return;
        }

        if (dbHelper.isUsernameTaken(username)) {
            etUsername.setError("That username is already taken");
            etUsername.requestFocus();
            return;
        }

        long newUserId = dbHelper.registerUser(username, password);

        if (newUserId != -1) {
            Toast.makeText(this, "Account created! Please log in.", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            intent.putExtra("PREFILL_USERNAME", username);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Registration failed. Please try again.", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean validateInput(String username, String password) {
        if (username.isEmpty()) {
            etUsername.setError("Username is required");
            etUsername.requestFocus();
            return false;
        }

        if (username.length() < USERNAME_MIN_LEN || username.length() > USERNAME_MAX_LEN) {
            etUsername.setError("Username must be " + USERNAME_MIN_LEN + "-" + USERNAME_MAX_LEN + " characters");
            etUsername.requestFocus();
            return false;
        }

        if (!USERNAME_PATTERN.matcher(username).matches()) {
            etUsername.setError("Username can only contain letters, numbers, and underscores");
            etUsername.requestFocus();
            return false;
        }

        if (password.isEmpty()) {
            etPassword.setError("Password is required");
            etPassword.requestFocus();
            return false;
        }

        if (password.length() < PASSWORD_MIN_LEN) {
            etPassword.setError("Password must be at least " + PASSWORD_MIN_LEN + " characters");
            etPassword.requestFocus();
            return false;
        }

        if (!PASSWORD_HAS_LETTER.matcher(password).matches() || !PASSWORD_HAS_DIGIT.matcher(password).matches()) {
            etPassword.setError("Password must contain at least one letter and one number");
            etPassword.requestFocus();
            return false;
        }

        if (password.equalsIgnoreCase(username)) {
            etPassword.setError("Password cannot be the same as your username");
            etPassword.requestFocus();
            return false;
        }

        return true;
    }
}