package com.example.lab_individualassignment;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/** Local SQLite storage for bills. */
public class BillDbHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "bills.db";
    private static final int DB_VERSION = 1;

    private static final String TABLE = "bills";
    private static final String COLS = "id, month_index, month_name, units, total_charges, rebate_percent, final_cost";

    public BillDbHelper(Context context) {
        super(context.getApplicationContext(), DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "month_index INTEGER NOT NULL, "
                + "month_name TEXT NOT NULL, "
                + "units INTEGER NOT NULL, "
                + "total_charges REAL NOT NULL, "
                + "rebate_percent REAL NOT NULL, "
                + "final_cost REAL NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    private ContentValues toValues(Bill b) {
        ContentValues v = new ContentValues();
        v.put("month_index", b.monthIndex);
        v.put("month_name", b.monthName);
        v.put("units", b.units);
        v.put("total_charges", b.totalCharges);
        v.put("rebate_percent", b.rebatePercent);
        v.put("final_cost", b.finalCost);
        return v;
    }

    private Bill fromCursor(Cursor c) {
        Bill b = new Bill();
        b.id = c.getLong(0);
        b.monthIndex = c.getInt(1);
        b.monthName = c.getString(2);
        b.units = c.getInt(3);
        b.totalCharges = c.getDouble(4);
        b.rebatePercent = c.getDouble(5);
        b.finalCost = c.getDouble(6);
        return b;
    }

    public long insert(Bill b) {
        return getWritableDatabase().insert(TABLE, null, toValues(b));
    }

    public int update(Bill b) {
        return getWritableDatabase().update(TABLE, toValues(b), "id = ?", new String[]{String.valueOf(b.id)});
    }

    public int delete(long id) {
        return getWritableDatabase().delete(TABLE, "id = ?", new String[]{String.valueOf(id)});
    }

    public Bill getById(long id) {
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT " + COLS + " FROM " + TABLE + " WHERE id = ?", new String[]{String.valueOf(id)})) {
            return c.moveToFirst() ? fromCursor(c) : null;
        }
    }

    /** Returns the record for a month, ignoring the record with id {@code exceptId}. */
    public Bill getByMonth(int monthIndex, long exceptId) {
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT " + COLS + " FROM " + TABLE + " WHERE month_index = ? AND id <> ?",
                new String[]{String.valueOf(monthIndex), String.valueOf(exceptId)})) {
            return c.moveToFirst() ? fromCursor(c) : null;
        }
    }

    /** All bills ordered Jan to Dec. */
    public List<Bill> getAll() {
        List<Bill> list = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT " + COLS + " FROM " + TABLE + " ORDER BY month_index ASC, id ASC", null)) {
            while (c.moveToNext()) list.add(fromCursor(c));
        }
        return list;
    }
}
