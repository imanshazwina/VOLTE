package com.example.volte;

import android.database.Cursor;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Locale;

public final class HistoryPage {

    private final DatabaseHelper database;
    private final BillListAdapter adapter;
    private final TextView totalView;
    private final TextView insightView;

    interface OnBillSelected {
        void onBillSelected(long billId);
    }

    HistoryPage(View root, DatabaseHelper database, OnBillSelected listener) {
        this.database = database;

        totalView = root.findViewById(R.id.tvHistoryTotal);
        insightView = root.findViewById(R.id.tvHistoryInsight);

        ListView list = root.findViewById(R.id.listSavedBills);
        adapter = new BillListAdapter(root.getContext());
        list.setAdapter(adapter);
        list.setEmptyView(root.findViewById(R.id.tvEmptyHistory));

        list.setOnItemClickListener((parent, view, position, id) -> {
            BillEntry bill = adapter.getItem(position);
            if (bill != null) {
                listener.onBillSelected(bill.id);
            }
        });

        refresh();
    }

    void refresh() {
        ArrayList<BillEntry> bills = new ArrayList<>();
        long totalCents = 0;

        try (Cursor rows = database.getSavedBills()) {
            while (rows.moveToNext()) {
                BillEntry bill = BillEntry.fromCursor(rows);
                bills.add(bill);
                totalCents += Math.round(bill.total * 100);
            }
        }

        adapter.setNotifyOnChange(false);
        adapter.clear();
        adapter.addAll(bills);
        adapter.notifyDataSetChanged();

        totalView.setText(String.format(Locale.US, "RM %.2f", totalCents / 100.0));

        BillEntry latestMonth = null;
        BillEntry previousMonth = null;

        for (int monthIndex = 11; monthIndex >= 0; monthIndex--) {
            String monthName = MonthPicker.getMonthName(monthIndex);

            for (BillEntry bill : bills) {
                if (monthName.equalsIgnoreCase(bill.month)) {
                    if (latestMonth == null) {
                        latestMonth = bill;
                    } else {
                        previousMonth = bill;
                    }
                    break;
                }
            }

            if (previousMonth != null) {
                break;
            }
        }

        if (latestMonth == null || previousMonth == null) {
            insightView.setText("Save bills from two different months to compare usage.");
            return;
        }

        int difference = latestMonth.units - previousMonth.units;

        if (difference == 0) {
            insightView.setText(String.format(
                    Locale.US, "%s and %s both used %d kWh.",
                    latestMonth.month, previousMonth.month, latestMonth.units
            ));
        } else {
            insightView.setText(String.format(
                    Locale.US, "%s used %d kWh %s than %s.",
                    latestMonth.month,
                    Math.abs(difference),
                    difference > 0 ? "more" : "less",
                    previousMonth.month
            ));
        }
    }
}