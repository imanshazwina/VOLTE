package com.example.volte;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String TABLE_BILLS = "bills";

    private static final String[] BILL_COLUMNS = {
            "month", "units", "rebate_percent", "final_cost",
            "id", "total_charges"
    };

    public DatabaseHelper(Context context) {
        super(context, "volte_bills.db", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_BILLS + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "month TEXT NOT NULL, "
                + "units INTEGER NOT NULL, "
                + "total_charges REAL NOT NULL, "
                + "rebate_percent INTEGER NOT NULL, "
                + "final_cost REAL NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Database version 1 has no migrations.
    }

    public boolean saveBill(String month, int units, double charges,
                            int rebatePercent, double finalCost) {
        ContentValues values = makeBillValues(
                month, units, charges, rebatePercent, finalCost
        );

        return getWritableDatabase().insert(TABLE_BILLS, null, values) != -1;
    }

    public Cursor getSavedBills() {
        return getReadableDatabase().query(
                TABLE_BILLS, BILL_COLUMNS,
                null, null, null, null, "id DESC"
        );
    }

    public Cursor getBillById(long billId) {
        return getReadableDatabase().query(
                TABLE_BILLS, BILL_COLUMNS,
                "id = ?", new String[]{String.valueOf(billId)},
                null, null, null
        );
    }

    public boolean updateBill(long billId, String month, int units,
                              double charges, int rebatePercent, double finalCost) {
        ContentValues values = makeBillValues(
                month, units, charges, rebatePercent, finalCost
        );

        return getWritableDatabase().update(
                TABLE_BILLS, values, "id = ?",
                new String[]{String.valueOf(billId)}
        ) == 1;
    }

    public boolean deleteBill(long billId) {
        return getWritableDatabase().delete(
                TABLE_BILLS, "id = ?",
                new String[]{String.valueOf(billId)}
        ) == 1;
    }

    private ContentValues makeBillValues(String month, int units, double charges,
                                         int rebatePercent, double finalCost) {
        ContentValues values = new ContentValues();
        values.put("month", month);
        values.put("units", units);
        values.put("total_charges", charges);
        values.put("rebate_percent", rebatePercent);
        values.put("final_cost", finalCost);
        return values;
    }
}