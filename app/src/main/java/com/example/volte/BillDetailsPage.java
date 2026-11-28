package com.example.volte;

import android.content.Context;
import android.database.Cursor;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import java.util.Locale;

public final class BillDetailsPage {

    private final Context context;
    private final DatabaseHelper database;
    private final TextView monthView;
    private final TextView totalView;
    private final TextView breakdownView;

    private BillEntry openedBill;

    BillDetailsPage(View root, DatabaseHelper database,
                    Runnable onBack, Runnable onBillsChanged) {
        context = root.getContext();
        this.database = database;

        monthView = root.findViewById(R.id.tvDetailMonth);
        totalView = root.findViewById(R.id.tvDetailFinalCost);
        breakdownView = root.findViewById(R.id.tvDetailBreakdown);

        root.findViewById(R.id.btnBackToHistory)
                .setOnClickListener(view -> onBack.run());

        root.findViewById(R.id.btnEditBill).setOnClickListener(view -> {
            BillEntry bill = openedBill;
            if (bill == null) {
                return;
            }

            EditBillDialog.show(context, database, bill, () -> {
                onBillsChanged.run();
                if (!open(bill.id)) {
                    onBack.run();
                }
            });
        });

        root.findViewById(R.id.btnDeleteBill).setOnClickListener(view -> {
            BillEntry bill = openedBill;
            if (bill == null) {
                return;
            }

            new AlertDialog.Builder(context)
                    .setTitle("Delete this bill?")
                    .setMessage("This bill will be removed from History.")
                    .setNegativeButton("Cancel", null)
                    .setPositiveButton("Delete", (dialog, which) -> {
                        if (database.deleteBill(bill.id)) {
                            onBillsChanged.run();
                            onBack.run();
                        } else {
                            Toast.makeText(context, "Could not delete bill",
                                    Toast.LENGTH_SHORT).show();
                        }
                    })
                    .show();
        });
    }

    boolean open(long billId) {
        try (Cursor row = database.getBillById(billId)) {
            if (!row.moveToFirst()) {
                openedBill = null;
                Toast.makeText(context, "Bill not found", Toast.LENGTH_SHORT).show();
                return false;
            }

            openedBill = BillEntry.fromCursor(row);
        }

        monthView.setText(openedBill.month + " • Monthly summary");
        totalView.setText(String.format(Locale.US, "RM %.2f", openedBill.total));
        breakdownView.setText(String.format(
                Locale.US,
                "Electricity usage: %d kWh\nSubtotal: RM %.2f\nRebate (%d%%): −RM %.2f",
                openedBill.units,
                openedBill.subtotal,
                openedBill.rebatePercent,
                openedBill.subtotal - openedBill.total
        ));
        return true;
    }

    long getOpenedBillId() {
        return openedBill == null ? -1 : openedBill.id;
    }

    void close() {
        openedBill = null;
    }
}