package com.example.agritaskplanner;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "AgriPlannerDB";
    private static final int DATABASE_VERSION = 1;

    // Table and Column Names
    public static final String TABLE_TASKS = "tasks";
    public static final String COLUMN_ID = "_id"; // Primary key
    public static final String COLUMN_NAME = "name";
    public static final String COLUMN_PRIORITY = "priority";
    public static final String COLUMN_SCHEDULE_DATE = "schedule_date";

    // Database Creation SQL Statement
    private static final String DATABASE_CREATE = "create table "
            + TABLE_TASKS + "("
            + COLUMN_ID + " integer primary key autoincrement, "
            + COLUMN_NAME + " text not null, "
            + COLUMN_PRIORITY + " text not null, "
            + COLUMN_SCHEDULE_DATE + " text not null"
            + ");";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase database) {
        database.execSQL(DATABASE_CREATE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // In a simple app, we just drop and recreate the table
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TASKS);
        onCreate(db);
    }

    /**
     * Creates a new AgriTask record in the database.
     * @return the ID of the newly inserted task.
     */
    public long createTask(AgriTask task) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, task.getName());
        values.put(COLUMN_PRIORITY, task.getPriority());
        values.put(COLUMN_SCHEDULE_DATE, task.getScheduleDate());

        // Inserting Row and getting the new primary key ID
        long id = db.insert(TABLE_TASKS, null, values);
        db.close();
        return id;
    }

    /**
     * Retrieves all AgriTasks from the database, sorted by schedule date.
     */
    public List<AgriTask> getAllTasks() {
        List<AgriTask> taskList = new ArrayList<>();
        // Order by date string (YYYY-MM-DD format ensures correct sorting)
        String selectQuery = "SELECT * FROM " + TABLE_TASKS + " ORDER BY " + COLUMN_SCHEDULE_DATE + " ASC";

        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        // Looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                AgriTask task = new AgriTask(
                        cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRIORITY)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SCHEDULE_DATE))
                );
                taskList.add(task);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return taskList;
    }

    /**
     * Deletes a single task record based on its database ID.
     */
    public void deleteTask(AgriTask task) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_TASKS, COLUMN_ID + " = ?",
                new String[] { String.valueOf(task.getId()) });
        db.close();
    }
}