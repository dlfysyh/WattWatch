package com.example.individualass;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "WattWatch.db";
    private static final int DATABASE_VERSION = 1;

    // Table and Column definitions
    public static final String TABLE_NAME = "bill_history";
    public static final String COL_ID = "id";
    public static final String COL_MONTH = "month";
    public static final String COL_UNITS = "units";
    public static final String COL_TOTAL_CHARGES = "total_charges";
    public static final String COL_REBATE = "rebate";
    public static final String COL_FINAL_COST = "final_cost";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // SQL query statement to create our storage table
        String createTable = "CREATE TABLE " + TABLE_NAME + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_MONTH + " TEXT, " +
                COL_UNITS + " REAL, " +
                COL_TOTAL_CHARGES + " REAL, " +
                COL_REBATE + " INTEGER, " +
                COL_FINAL_COST + " REAL)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    // METHOD: Insert a new calculation record into SQLite
    public boolean insertData(String month, double units, double totalCharges, int rebate, double finalCost) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_MONTH, month);
        contentValues.put(COL_UNITS, units);
        contentValues.put(COL_TOTAL_CHARGES, totalCharges);
        contentValues.put(COL_REBATE, rebate);
        contentValues.put(COL_FINAL_COST, finalCost);

        long result = db.insert(TABLE_NAME, null, contentValues);
        return result != -1; // returns true if insert succeeded
    }

    // METHOD: Read all bill records from the database
    public Cursor getAllData() {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_NAME, null);
    }

    // METHOD: Retrieve a single bill's details by its unique Database ID
    public Cursor getDataById(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_NAME + " WHERE " + COL_ID + " = " + id, null);
    }

    // METHOD: Update an existing calculation entry (For the Edit requirement)
    public boolean updateData(int id, String month, double units, double totalCharges, int rebate, double finalCost) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_MONTH, month);
        contentValues.put(COL_UNITS, units);
        contentValues.put(COL_TOTAL_CHARGES, totalCharges);
        contentValues.put(COL_REBATE, rebate);
        contentValues.put(COL_FINAL_COST, finalCost);

        int rowsAffected = db.update(TABLE_NAME, contentValues, COL_ID + " = ?", new String[]{String.valueOf(id)});
        return rowsAffected > 0;
    }

    // METHOD: Erase a calculation record (For the Delete requirement)
    public boolean deleteData(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rowsDeleted = db.delete(TABLE_NAME, COL_ID + " = ?", new String[]{String.valueOf(id)});
        return rowsDeleted > 0;
    }
}