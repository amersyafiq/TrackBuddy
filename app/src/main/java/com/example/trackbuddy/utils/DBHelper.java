package com.example.trackbuddy.utils;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.trackbuddy.model.Friend;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DBHelper extends SQLiteOpenHelper {

    // Database Information
    private static final String DATABASE_NAME = "trackbuddy.db";
    private static final int DATABASE_VERSION = 3;

    // --- TABLE NAMES ---
    private static final String TABLE_USER = "user_table";
    private static final String TABLE_FRIEND = "friend_table";

    // --- USER TABLE COLUMNS ---
    private static final String COL_USER_ID = "user_id";
    private static final String COL_USERNAME = "username";
    private static final String COL_PASSWORD = "password";

    // --- FRIEND TABLE COLUMNS ---
    private static final String COL_FRIEND_ID = "friend_id";
    private static final String COL_PHOTO_URI = "photo_uri";
    private static final String COL_NAME = "name";
    private static final String COL_GENDER = "gender";
    private static final String COL_DOB = "dob";
    private static final String COL_HP_NO = "hp_no";
    private static final String COL_EMAIL = "email";
    private static final String COL_ADDRESS1 = "address1";
    private static final String COL_ADDRESS2 = "address2";
    private static final String COL_ADDRESS3 = "address3";
    private static final String COL_ADDRESS4 = "address4";
    private static final String COL_F_USER_ID = "user_id"; // FK to User Table

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // Enable Foreign Keys for SQLite
    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // User Table
        String createTableUser = "CREATE TABLE " + TABLE_USER + " ("
                + COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_USERNAME + " TEXT, "
                + COL_PASSWORD + " TEXT)";
        db.execSQL(createTableUser);

        // Friend Table
        String createTableFriend = "CREATE TABLE " + TABLE_FRIEND + " ("
                + COL_FRIEND_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_F_USER_ID + " INTEGER, "
                + COL_PHOTO_URI + " TEXT, "
                + COL_NAME + " TEXT, "
                + COL_GENDER + " TEXT, "
                + COL_DOB + " TEXT, "
                + COL_HP_NO + " TEXT, "
                + COL_EMAIL + " TEXT, "
                + COL_ADDRESS1 + " TEXT, "
                + COL_ADDRESS2 + " TEXT, "
                + COL_ADDRESS3 + " TEXT, "
                + COL_ADDRESS4 + " TEXT, "
                + "FOREIGN KEY(" + COL_F_USER_ID + ") REFERENCES " + TABLE_USER + "(" + COL_USER_ID + ") ON DELETE CASCADE)";
        db.execSQL(createTableFriend);

        // TEST DATA (admin / admin123)
        db.execSQL("INSERT INTO " + TABLE_USER + " (username, password) VALUES ('admin', 'admin123')");
        db.execSQL("INSERT INTO " + TABLE_FRIEND + " (name, user_id, gender, dob, hp_no, email, address4) VALUES ('Nabil', 1, 'Male', '1995-05-20', '012-3456789', 'nabil@example.com', 'SELANGOR')");
        db.execSQL("INSERT INTO " + TABLE_FRIEND + " (name, user_id, gender, dob, hp_no, email, address4) VALUES ('Sofiya', 1, 'Female', '1998-12-15', '019-8765432', 'sofiya@example.com', 'KUALA LUMPUR')");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_FRIEND);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USER);
        db.execSQL("DROP TABLE IF EXISTS event_table");
        onCreate(db);
    }

    // Check credentials for Login Screen
    public int getUserId(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COL_USER_ID + " FROM " + TABLE_USER + " WHERE "
                + COL_USERNAME + "=? AND " + COL_PASSWORD + "=?", new String[]{username, password});
        int id = -1;
        if (cursor.moveToFirst()) {
            id = cursor.getInt(0);
        }
        cursor.close();
        return id;
    }

    // Check credentials for Login Screen (Legacy kept for compatibility if needed elsewhere)
    public boolean checkUser(String username, String password) {
        return getUserId(username, password) != -1;
    }

    // Check if a username is already registered
    public boolean isUsernameTaken(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USER + " WHERE " + COL_USERNAME + "=?",
                new String[]{username});
        boolean exists = (cursor.getCount() > 0);
        cursor.close();
        return exists;
    }

    // Insert a new user account, returns the new row id, or -1 on failure
    public long registerUser(String username, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_USERNAME, username);
        values.put(COL_PASSWORD, password);
        return db.insert(TABLE_USER, null, values);
    }

    // CREATE: Add a new friend
    public long addFriend(int userId, String photoUri, String name, String gender, String dob, String hpNo, String email,
                          String add1, String add2, String add3, String add4) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_F_USER_ID, userId);
        values.put(COL_PHOTO_URI, photoUri);
        values.put(COL_NAME, name);
        values.put(COL_GENDER, gender);
        values.put(COL_DOB, dob);
        values.put(COL_HP_NO, hpNo);
        values.put(COL_EMAIL, email);
        values.put(COL_ADDRESS1, add1);
        values.put(COL_ADDRESS2, add2);
        values.put(COL_ADDRESS3, add3);
        values.put(COL_ADDRESS4, add4); // State

        return db.insert(TABLE_FRIEND, null, values);
    }

    // READ: Get all friends (For Friend List Screen)
    public List<Friend> getAllFriends(int userId) {
        List<Friend> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_FRIEND + " WHERE " + COL_F_USER_ID + "=?" + " ORDER BY " + COL_NAME + " ASC", new String[]{String.valueOf(userId)});

        if (cursor.moveToFirst()) {
            do {
                list.add(cursorToFriend(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    // READ: Search for friends name (For Friend List Screen)
    public List<Friend> searchFriend(int userId, String key) {
        List<Friend> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_FRIEND + " WHERE " + COL_F_USER_ID + "=? AND " + COL_NAME + " LIKE ?" + " ORDER BY " + COL_NAME + " ASC",
                new String[]{String.valueOf(userId), "%" + key + "%"});

        if (cursor.moveToFirst()) {
            do {
                list.add(cursorToFriend(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    // READ: Get single friend detail
    public Cursor getFriendById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_FRIEND + " WHERE " + COL_FRIEND_ID + "=?", new String[]{String.valueOf(id)});
    }
    public Friend getFriendObjById(int id) {
        Friend friend = null;
        Cursor c = getFriendById(id);
        if (c != null) {
            if (c.moveToFirst()) {
                friend = cursorToFriend(c);
            }
            c.close();
        }
        return friend;
    }
    private Friend cursorToFriend(Cursor c) {
        Friend f = new Friend();
        f.setId(c.getInt(c.getColumnIndexOrThrow(COL_FRIEND_ID)));
        f.setPhotoUri(c.getString(c.getColumnIndexOrThrow(COL_PHOTO_URI)));
        f.setName(c.getString(c.getColumnIndexOrThrow(COL_NAME)));
        f.setGender(c.getString(c.getColumnIndexOrThrow(COL_GENDER)));
        f.setDob(c.getString(c.getColumnIndexOrThrow(COL_DOB)));
        f.setHpNo(c.getString(c.getColumnIndexOrThrow(COL_HP_NO)));
        f.setEmail(c.getString(c.getColumnIndexOrThrow(COL_EMAIL)));
        f.setAddress1(c.getString(c.getColumnIndexOrThrow(COL_ADDRESS1)));
        f.setAddress2(c.getString(c.getColumnIndexOrThrow(COL_ADDRESS2)));
        f.setAddress3(c.getString(c.getColumnIndexOrThrow(COL_ADDRESS3)));
        f.setAddress4(c.getString(c.getColumnIndexOrThrow(COL_ADDRESS4)));
        return f;
    }

    // UPDATE: Update existing friend
    public int updateFriend(int id, String photoUri, String name, String gender, String dob, String hpNo, String email,
                            String add1, String add2, String add3, String add4) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_PHOTO_URI, photoUri);
        values.put(COL_NAME, name);
        values.put(COL_GENDER, gender);
        values.put(COL_DOB, dob);
        values.put(COL_HP_NO, hpNo);
        values.put(COL_EMAIL, email);
        values.put(COL_ADDRESS1, add1);
        values.put(COL_ADDRESS2, add2);
        values.put(COL_ADDRESS3, add3);
        values.put(COL_ADDRESS4, add4);

        return db.update(TABLE_FRIEND, values, COL_FRIEND_ID + "=?", new String[]{String.valueOf(id)});
    }

    // DELETE: Delete friend
    public void deleteFriend(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_FRIEND, COL_FRIEND_ID + "=?", new String[]{String.valueOf(id)});
    }

    // Get count of friends grouped by gender (For Pie/Bar Chart)
    public Cursor getGenderCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT " + COL_GENDER + ", COUNT(*) as count FROM " + TABLE_FRIEND + " GROUP BY " + COL_GENDER, null);
    }

    public Map<String, Integer> getGenderCounts() {
        Map<String, Integer> counts = new LinkedHashMap<>();
        Cursor cursor = getGenderCount();
        if (cursor.moveToFirst()) {
            do {
                String gender = cursor.getString(0);
                int count = cursor.getInt(1);
                counts.put(gender != null ? gender : "Unknown", count);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return counts;
    }

    // Get count of friends grouped by state (For Bar Chart)
    public Cursor getStateCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT " + COL_ADDRESS4 + ", COUNT(*) as count FROM " + TABLE_FRIEND + " GROUP BY " + COL_ADDRESS4, null);
    }

    public Map<String, Integer> getStateCounts() {
        Map<String, Integer> counts = new LinkedHashMap<>();
        Cursor cursor = getStateCount();
        if (cursor.moveToFirst()) {
            do {
                String state = cursor.getString(0);
                int count = cursor.getInt(1);
                counts.put(state != null && !state.isEmpty() ? state : "Other", count);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return counts;
    }

    // --- STATISTICS METHODS ---

    public int getFriendsCount(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_FRIEND + " WHERE " + COL_F_USER_ID + "=?", new String[]{String.valueOf(userId)});
        int count = 0;
        if (cursor.moveToFirst()) count = cursor.getInt(0);
        cursor.close();
        return count;
    }

    /**
     * Get the upcoming birthday.
     */
    public String getUpcomingBirthday(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        // SQL query to find the friend whose birthday is closest to today.
        // strftime('%m-%d', dob) gives us the month and day.
        String query = "SELECT " + COL_NAME + ", " + COL_DOB +
                " FROM " + TABLE_FRIEND +
                " WHERE " + COL_F_USER_ID + "=? " +
                " ORDER BY strftime('%m-%d', " + COL_DOB + ") >= strftime('%m-%d', 'now') DESC, strftime('%m-%d', " + COL_DOB + ") ASC LIMIT 1";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});
        String result = "No upcoming birthdays";
        if (cursor.moveToFirst()) {
            String name = cursor.getString(0);
            String dob = cursor.getString(1);
            result = name + "'s birthday is on " + dob;
        }
        cursor.close();
        return result;
    }

    public List<Friend> getFriendsWithBirthdayTomorrow(int userId) {
        List<Friend> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        // date('now', '+1 day') gives us tomorrow's date.
        String query = "SELECT * FROM " + TABLE_FRIEND +
                " WHERE " + COL_F_USER_ID + "=? AND strftime('%m-%d', " + COL_DOB + ") = strftime('%m-%d', 'now', '+1 day')";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});
        if (cursor.moveToFirst()) {
            do {
                list.add(cursorToFriend(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }
}
