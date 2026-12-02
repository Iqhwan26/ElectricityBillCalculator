package com.example.electricitybillcalculator;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

public class DataHelper extends SQLiteOpenHelper {

    // Database Name
    private static final String DATABASE_NAME = "electricitybill.db";

    // Database Version
    private static final int DATABASE_VERSION = 2;

    // Create Constructor
    public DataHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // Create Table
    @Override
    public void onCreate(SQLiteDatabase db) {

        String sql = "CREATE TABLE bill_records (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "month TEXT NULL, " +
                "unit INTEGER, " +
                "rebate REAL, " +
                "totalCharges REAL, " +
                "finalCost REAL);";

        Log.d("Data", "onCreate: " + sql);

        db.execSQL(sql);
    }

    // Upgrade Database Version
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        // Delete old table
        db.execSQL("DROP TABLE IF EXISTS bill_records");

        // Create new table
        onCreate(db);
    }
}