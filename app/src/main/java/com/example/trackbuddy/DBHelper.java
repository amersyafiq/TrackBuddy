package com.example.trackbuddy;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DBHelper extends SQLiteOpenHelper {

    // Database Information
    private static final String DATABASE_NAME = "trackbuddy.db";
    private static final int DATABASE_VERSION = 1;

    // --- TABLE NAMES ---
    private static final String TABLE_USER = "user_table";
    private static final String TABLE_FRIEND = "friend_table";
    private static final String TABLE_EVENT = "event_table";

    // --- USER TABLE COLUMNS ---
    private static final String COL_USER_ID = "user_id";
    private static final String COL_USERNAME = "username";
    private static final String COL_PASSWORD = "password";

    // --- FRIEND TABLE COLUMNS ---
    private static final String COL_FRIEND_ID = "friend_id";
    private static final String COL_PHOTO_URI = "photo_uri";
    private static final String COL_NAME = "name";
    private static final String COL_GENDER = "gender";
    private static final String COL_HP_NO = "hp_no";
    private static final String COL_EMAIL = "email";
    private static final String COL_ADDRESS1 = "address1";
    private static final String COL_ADDRESS2 = "address2";
    private static final String COL_ADDRESS3 = "address3";
    private static final String COL_ADDRESS4 = "address4";

    // --- EVENT TABLE COLUMNS ---
    private static final String COL_EVENT_ID = "event_id";
    private static final String COL_EV_FRIEND_ID = "friend_id"; // FK
    private static final String COL_TITLE = "title";
    private static final String COL_EVENT_DATE = "event_date";
    private static final String COL_EVENT_TIME = "event_time";
    private static final String COL_NOTES = "notes";
    private static final String COL_REMINDER_OFFSET = "reminder_offset";
    private static final String COL_NOTIFIED = "notified";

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
                + COL_PHOTO_URI + " TEXT, "
                + COL_NAME + " TEXT, "
                + COL_GENDER + " TEXT, "
                + COL_HP_NO + " TEXT, "
                + COL_EMAIL + " TEXT, "
                + COL_ADDRESS1 + " TEXT, "
                + COL_ADDRESS2 + " TEXT, "
                + COL_ADDRESS3 + " TEXT, "
                + COL_ADDRESS4 + " TEXT)";
        db.execSQL(createTableFriend);

        // Event Table
        String createTableEvent = "CREATE TABLE " + TABLE_EVENT + " ("
                + COL_EVENT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_EV_FRIEND_ID + " INTEGER, "
                + COL_TITLE + " TEXT, "
                + COL_EVENT_DATE + " TEXT, "
                + COL_EVENT_TIME + " TEXT, "
                + COL_NOTES + " TEXT, "
                + COL_REMINDER_OFFSET + " INTEGER, "
                + COL_NOTIFIED + " INTEGER DEFAULT 0, "
                + "FOREIGN KEY(" + COL_EV_FRIEND_ID + ") REFERENCES " + TABLE_FRIEND + "(" + COL_FRIEND_ID + ") ON DELETE CASCADE)";
        db.execSQL(createTableEvent);

        // TEST DATA (admin / admin123)
        db.execSQL("INSERT INTO " + TABLE_USER + " (username, password) VALUES ('admin', 'admin123')");
        db.execSQL("INSERT INTO " + TABLE_FRIEND + " (name, gender, hp_no, email, address4) VALUES ('Nabil', 'Male', '012-3456789', 'nabil@example.com', 'SELANGOR')");
        db.execSQL("INSERT INTO " + TABLE_FRIEND + " (name, gender, hp_no, email, address4) VALUES ('Sofiya', 'Female', '019-8765432', 'sofiya@example.com', 'KUALA LUMPUR')");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EVENT);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_FRIEND);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USER);
        onCreate(db);
    }

    // Check credentials for Login Screen
    public boolean checkUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USER + " WHERE "
                + COL_USERNAME + "=? AND " + COL_PASSWORD + "=?", new String[]{username, password});
        boolean exists = (cursor.getCount() > 0);
        cursor.close();
        return exists;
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
    public long addFriend(String photoUri, String name, String gender, String hpNo, String email,
                          String add1, String add2, String add3, String add4) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_PHOTO_URI, photoUri);
        values.put(COL_NAME, name);
        values.put(COL_GENDER, gender);
        values.put(COL_HP_NO, hpNo);
        values.put(COL_EMAIL, email);
        values.put(COL_ADDRESS1, add1);
        values.put(COL_ADDRESS2, add2);
        values.put(COL_ADDRESS3, add3);
        values.put(COL_ADDRESS4, add4); // State

        return db.insert(TABLE_FRIEND, null, values);
    }

    // READ: Get all friends (For Friend List Screen)
    public Cursor getAllFriends() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_FRIEND + " ORDER BY " + COL_NAME + " ASC", null);
    }

    // READ: Get single friend detail
    public Cursor getFriendById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_FRIEND + " WHERE " + COL_FRIEND_ID + "=?", new String[]{String.valueOf(id)});
    }

    // UPDATE: Update existing friend
    public int updateFriend(int id, String photoUri, String name, String gender, String hpNo, String email,
                            String add1, String add2, String add3, String add4) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_PHOTO_URI, photoUri);
        values.put(COL_NAME, name);
        values.put(COL_GENDER, gender);
        values.put(COL_HP_NO, hpNo);
        values.put(COL_EMAIL, email);
        values.put(COL_ADDRESS1, add1);
        values.put(COL_ADDRESS2, add2);
        values.put(COL_ADDRESS3, add3);
        values.put(COL_ADDRESS4, add4);

        return db.update(TABLE_FRIEND, values, COL_FRIEND_ID + "=?", new String[]{String.valueOf(id)});
    }

    // DELETE: Delete friend (Cascades to delete linked events due to ON DELETE CASCADE)
    public void deleteFriend(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_FRIEND, COL_FRIEND_ID + "=?", new String[]{String.valueOf(id)});
    }

    // SEARCH: Search friend by name (For Search Screen)
    public Cursor searchFriends(String keyword) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_FRIEND + " WHERE " + COL_NAME + " LIKE ? ORDER BY " + COL_NAME + " ASC",
                new String[]{"%" + keyword + "%"});
    }

    // Get count of friends grouped by gender (For Pie/Bar Chart)
    public Cursor getGenderCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT " + COL_GENDER + ", COUNT(*) as count FROM " + TABLE_FRIEND + " GROUP BY " + COL_GENDER, null);
    }

    // Get count of friends grouped by state (For Bar Chart)
    public Cursor getStateCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT " + COL_ADDRESS4 + ", COUNT(*) as count FROM " + TABLE_FRIEND + " GROUP BY " + COL_ADDRESS4, null);
    }

    // CREATE: Add new event
    public long addEvent(int friendId, String title, String date, String time, String notes, int reminderOffset) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_EV_FRIEND_ID, friendId);
        values.put(COL_TITLE, title);
        values.put(COL_EVENT_DATE, date);
        values.put(COL_EVENT_TIME, time);
        values.put(COL_NOTES, notes);
        values.put(COL_REMINDER_OFFSET, reminderOffset);
        values.put(COL_NOTIFIED, 0); // Default to not notified

        return db.insert(TABLE_EVENT, null, values);
    }

    // READ: Get all events (Joined with friend table to get the friend's name/photo)
    public Cursor getAllEvents() {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT e.*, f." + COL_NAME + ", f." + COL_PHOTO_URI +
                " FROM " + TABLE_EVENT + " e " +
                " INNER JOIN " + TABLE_FRIEND + " f ON e." + COL_EV_FRIEND_ID + " = f." + COL_FRIEND_ID +
                " ORDER BY e." + COL_EVENT_DATE + " ASC, e." + COL_EVENT_TIME + " ASC";
        return db.rawQuery(query, null);
    }

    // UPDATE: Edit event
    public int updateEvent(int eventId, int friendId, String title, String date, String time, String notes, int reminderOffset) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_EV_FRIEND_ID, friendId);
        values.put(COL_TITLE, title);
        values.put(COL_EVENT_DATE, date);
        values.put(COL_EVENT_TIME, time);
        values.put(COL_NOTES, notes);
        values.put(COL_REMINDER_OFFSET, reminderOffset);
        values.put(COL_NOTIFIED, 0); // Reset notification flag if updated

        return db.update(TABLE_EVENT, values, COL_EVENT_ID + "=?", new String[]{String.valueOf(eventId)});
    }

    // DELETE: Delete event
    public void deleteEvent(int eventId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_EVENT, COL_EVENT_ID + "=?", new String[]{String.valueOf(eventId)});
    }

    // Mark event as notified (To avoid duplicate AlarmManager triggers)
    public void markEventNotified(int eventId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_NOTIFIED, 1);
        db.update(TABLE_EVENT, values, COL_EVENT_ID + "=?", new String[]{String.valueOf(eventId)});
    }
}
