package com.example.volte;

import android.content.Context;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import java.util.Locale;

public final class EditBillDialog {

    private EditBillDialog() {
    }

    static void show(Context context, DatabaseHelper database,
                     BillEntry bill, Runnable onSaved) {
        View form = LayoutInflater.from(context)
                .inflate(R.layout.dialog_edit_bill, null);

        TextView monthTitle = form.findViewById(R.id.tvEditMonth);
        GridLayout monthGrid = form.findViewById(R.id.gridEditMonths);
        EditText unitsInput = form.findViewById(R.id.etEditUnits);
        TextView estimate = form.findViewById(R.id.tvEditEstimate);

        MonthPicker.setup(monthGrid, monthTitle, bill.month, null);
        unitsInput.setText(String.valueOf(bill.units));
        updateEstimate(estimate, bill.units);

        unitsInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence text, int start,
                                          int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence text, int start,
                                      int before, int count) {
                updateEstimate(estimate, BillCalculator.getValidUnits(text.toString()));
            }

            @Override
            public void afterTextChanged(Editable text) {
            }
        });

        AlertDialog dialog = new AlertDialog.Builder(context)
                .setTitle("Edit Bill")
                .setView(form)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save Changes", null)
                .show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
            int units = BillCalculator.getValidUnits(unitsInput.getText().toString());
            if (units == 0) {
                unitsInput.setError("Enter usage from 1 to 1000 kWh");
                unitsInput.requestFocus();
                return;
            }

            String month = monthTitle.getText().toString();
            int rebate = BillCalculator.getRebatePercent(units);
            double charges = BillCalculator.calculateCharges(units);
            double total = BillCalculator.applyRebate(charges, rebate);

            if (!database.updateBill(bill.id, month, units, charges, rebate, total)) {
                Toast.makeText(context, "Could not update bill",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            dialog.dismiss();
            onSaved.run();
        });
    }

    private static void updateEstimate(TextView estimate, int units) {
        if (units == 0) {
            estimate.setText("Enter usage from 1 to 1000 kWh");
            return;
        }

        int rebate = BillCalculator.getRebatePercent(units);
        double charges = BillCalculator.calculateCharges(units);
        double total = BillCalculator.applyRebate(charges, rebate);

        estimate.setText(String.format(
                Locale.US, "Rebate: %d%%\nUpdated total: RM %.2f", rebate, total
        ));
    }
}