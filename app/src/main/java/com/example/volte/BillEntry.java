package com.example.volte;

import android.database.Cursor;

public final class BillEntry {

    final long id;
    final String month;
    final int units;
    final int rebatePercent;
    final double subtotal;
    final double total;

    private BillEntry(long id, String month, int units, int rebatePercent,
                      double subtotal, double total) {
        this.id = id;
        this.month = month;
        this.units = units;
        this.rebatePercent = rebatePercent;
        this.subtotal = subtotal;
        this.total = total;
    }

    static BillEntry fromCursor(Cursor row) {
        return new BillEntry(
                row.getLong(row.getColumnIndexOrThrow("id")),
                row.getString(row.getColumnIndexOrThrow("month")),
                row.getInt(row.getColumnIndexOrThrow("units")),
                row.getInt(row.getColumnIndexOrThrow("rebate_percent")),
                row.getDouble(row.getColumnIndexOrThrow("total_charges")),
                row.getDouble(row.getColumnIndexOrThrow("final_cost"))
        );
    }
}