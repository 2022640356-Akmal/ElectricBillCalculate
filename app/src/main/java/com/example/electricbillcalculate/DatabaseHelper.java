package com.example.electricbillcalculate;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "electric_bills.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_BILLS     = "bills";
    public static final String COL_ID          = "_id";
    public static final String COL_MONTH       = "month";
    public static final String COL_UNIT        = "unit";
    public static final String COL_TOTAL       = "total_charges";
    public static final String COL_REBATE      = "rebate";
    public static final String COL_FINAL       = "final_cost";

    private static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE_BILLS + " (" +
            COL_ID     + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COL_MONTH  + " TEXT NOT NULL, " +
            COL_UNIT   + " REAL NOT NULL, " +
            COL_TOTAL  + " REAL NOT NULL, " +
            COL_REBATE + " INTEGER NOT NULL, " +
            COL_FINAL  + " REAL NOT NULL" +
            ");";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BILLS);
        onCreate(db);
    }
}
