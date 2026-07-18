package com.example.trackbuddy.activity;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.trackbuddy.R;
import com.example.trackbuddy.model.Friend;
import com.example.trackbuddy.utils.DBHelper;
import com.example.trackbuddy.utils.Utils;

import java.util.Calendar;
import java.util.regex.Pattern;

public class ManageFriendActivity extends AppCompatActivity implements View.OnClickListener {
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+?[0-9\\-\\s]{7,15}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$");

    private DBHelper dbHelper;
    private int friendId, userId;
    private ImageView imgProfilePhoto, btnBack, btnEditPhoto;
    private EditText etFullName, etPhone, etEmail, etDob, etAddress1, etAddress2, etAddress3, etAddress4;
    private Spinner spinnerGender;
    private TextView tvScreenTitle, tvSaveLabel;
    LinearLayout btnSave;
    private String selectedPhotoUri = null;
    private final ActivityResultLauncher<String> pickImageLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    try {
                        getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    } catch (SecurityException ignored) {
                    }
                    selectedPhotoUri = uri.toString();
                    imgProfilePhoto.setPadding(0, 0, 0, 0);
                    imgProfilePhoto.setImageTintList(null);
                    imgProfilePhoto.setImageURI(uri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!Utils.checkSession(this)) return;
        setContentView(R.layout.activity_manage_friend);

        friendId = getIntent().getIntExtra("FRIEND_ID", -1);
        dbHelper = new DBHelper(this);

        tvScreenTitle = findViewById(R.id.tvScreenTitle);
        tvSaveLabel = findViewById(R.id.tvSaveLabel);

        imgProfilePhoto = findViewById(R.id.imgProfilePhoto);
        etFullName = findViewById(R.id.etFullName);
        etPhone = findViewById(R.id.etPhone);
        etEmail = findViewById(R.id.etEmail);
        etDob = findViewById(R.id.etDob);
        etAddress1 = findViewById(R.id.etAddress1);
        etAddress2 = findViewById(R.id.etAddress2);
        etAddress3 = findViewById(R.id.etAddress3);
        etAddress4 = findViewById(R.id.etAddress4);
        spinnerGender = findViewById(R.id.spinnerGender);

        btnBack = findViewById(R.id.btnBack);
        btnSave = findViewById(R.id.btnSave);
        btnEditPhoto = findViewById(R.id.btnEditPhoto);

        btnBack.setOnClickListener(this);
        btnSave.setOnClickListener(this);
        imgProfilePhoto.setOnClickListener(this);
        btnEditPhoto.setOnClickListener(this);
        etDob.setOnClickListener(this);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(getApplicationContext(), androidx.appcompat.R.layout.support_simple_spinner_dropdown_item, new String[]{"Male", "Female"});
        adapter.setDropDownViewResource(androidx.appcompat.R.layout.support_simple_spinner_dropdown_item);
        spinnerGender.setAdapter(adapter);

        if (friendId != -1) {
            tvScreenTitle.setText("EDIT FRIEND");
            tvSaveLabel.setText("Save Changes");
            loadExistingFriend();
        }
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.btnBack) finish();
        else if (id == R.id.imgProfilePhoto || id == R.id.btnEditPhoto) pickImageLauncher.launch("image/*");
        else if (id == R.id.btnSave) saveFriend();
        else if (id == R.id.etDob) showDatePicker();
    }

    private void showDatePicker() {
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year1, monthOfYear, dayOfMonth) -> {
                    String date = String.format("%04d-%02d-%02d", year1, (monthOfYear + 1), dayOfMonth);
                    etDob.setText(date);
                }, year, month, day);
        datePickerDialog.show();
    }

    private void loadExistingFriend() {
        Friend friend = dbHelper.getFriendObjById(friendId);
        if (friend == null) {
            Toast.makeText(this, "Friend not found.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        etFullName.setText(friend.getName());
        etPhone.setText(friend.getHpNo());
        etEmail.setText(friend.getEmail());
        etDob.setText(friend.getDob());
        etAddress1.setText(friend.getAddress1());
        etAddress2.setText(friend.getAddress2());
        etAddress3.setText(friend.getAddress3());
        etAddress4.setText(friend.getAddress4());

        String gender = friend.getGender();
        if (gender != null) {
            ArrayAdapter adapter = (ArrayAdapter) spinnerGender.getAdapter();
            int pos = adapter.getPosition(gender.equalsIgnoreCase("male") ? "Male"
                    : gender.equalsIgnoreCase("female") ? "Female" : "Non-Binary");
            if (pos >= 0) spinnerGender.setSelection(pos);
        }

        if (friend.getPhotoUri() != null && !friend.getPhotoUri().trim().isEmpty()) {
            selectedPhotoUri = friend.getPhotoUri();
            try {
                imgProfilePhoto.setPadding(0, 0, 0, 0);
                imgProfilePhoto.setImageTintList(null);
                imgProfilePhoto.setImageURI(Uri.parse(friend.getPhotoUri()));
            } catch (Exception ignored) {
            }
        }
    }

    private void saveFriend() {
        String name = etFullName.getText().toString().trim();
        String gender = spinnerGender.getSelectedItem() != null ? spinnerGender.getSelectedItem().toString() : "";
        String dob = etDob.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String add1 = etAddress1.getText().toString().trim();
        String add2 = etAddress2.getText().toString().trim();
        String add3 = etAddress3.getText().toString().trim();
        String add4 = etAddress4.getText().toString().trim();

        if (!validateInput(name, dob, phone, email)) {
            return;
        }

        if (friendId == -1) {
            userId = Utils.getLoggedInUserId(this);
            long newId = dbHelper.addFriend(userId, selectedPhotoUri, name, gender, dob, phone, email, add1, add2, add3, add4);
            if (newId != -1) {
                Toast.makeText(this, name + " added.", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to save friend.", Toast.LENGTH_SHORT).show();
            }
        } else {
            int rows = dbHelper.updateFriend(friendId, selectedPhotoUri, name, gender, dob, phone, email, add1, add2, add3, add4);
            if (rows > 0) {
                Toast.makeText(this, "Changes saved.", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to update friend.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private boolean validateInput(String name, String dob, String phone, String email) {
        if (name.isEmpty()) {
            etFullName.setError("Name is required");
            etFullName.requestFocus();
            return false;
        }

        if (dob.isEmpty()) {
            etDob.setError("Date of birth is required");
            etDob.requestFocus();
            return false;
        }

        if (phone.isEmpty()) {
            etPhone.setError("Phone number is required");
            etPhone.requestFocus();
            return false;
        }

        if (!PHONE_PATTERN.matcher(phone).matches()) {
            etPhone.setError("Please enter a valid phone number");
            etPhone.requestFocus();
            return false;
        }

        if (!email.isEmpty() && !EMAIL_PATTERN.matcher(email).matches()) {
            etEmail.setError("Please enter a valid email address");
            etEmail.requestFocus();
            return false;
        }

        return true;
    }
}
