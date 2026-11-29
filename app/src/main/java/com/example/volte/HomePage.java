package com.example.volte;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.Window;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

import java.util.Locale;

public final class HomePage {

    private int selectedMonth;

    HomePage(View root, Window window, DatabaseHelper database,
             int initialMonth, Runnable onBillSaved) {
        selectedMonth = initialMonth;

        GridLayout grid = root.findViewById(R.id.gridMonths);
        grid.setColumnCount(6);

        TextView monthTitle = root.findViewById(R.id.tvSelectedMonth);

        MonthPicker.setup(grid, monthTitle, MonthPicker.getMonthName(initialMonth),
                monthIndex -> selectedMonth = monthIndex);

        EditText unitsInput = root.findViewById(R.id.etUnits);
        TextView rebateValue = root.findViewById(R.id.tvRebateValue);
        TextView finalCost = root.findViewById(R.id.tvFinalCost);
        TextView totalCharges = root.findViewById(R.id.tvTotalCharges);
        MaterialButton saveButton = root.findViewById(R.id.btnSave);
        saveButton.setEnabled(false);

        unitsInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence text, int start,
                                          int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence text, int start,
                                      int before, int count) {
                int units = BillCalculator.getValidUnits(text.toString());

                if (text.length() == 0) {
                    rebateValue.setText("Rebate Percentage");
                } else if (units == 0) {
                    rebateValue.setText("Enter 1–1000 kWh");
                } else {
                    rebateValue.setText(BillCalculator.getRebatePercent(units) + "%");
                }

                totalCharges.setText("RM 0.00");
                finalCost.setText("RM 0.00");
                saveButton.setEnabled(false);
            }

            @Override
            public void afterTextChanged(Editable text) {
            }
        });

        root.findViewById(R.id.btnCalculate).setOnClickListener(view -> {
            int units = BillCalculator.getValidUnits(unitsInput.getText().toString());
            if (units == 0) {
                unitsInput.setError("Enter usage from 1 to 1000 kWh");
                return;
            }

            double charges = BillCalculator.calculateCharges(units);
            int rebate = BillCalculator.getRebatePercent(units);
            double total = BillCalculator.applyRebate(charges, rebate);

            totalCharges.setText(String.format(Locale.US, "RM %.2f", charges));
            finalCost.setText(String.format(Locale.US, "RM %.2f", total));
            saveButton.setEnabled(true);
        });

        saveButton.setOnClickListener(view -> {
            int units = BillCalculator.getValidUnits(unitsInput.getText().toString());
            if (units == 0) {
                return;
            }

            String month = MonthPicker.getMonthName(selectedMonth);
            double charges = BillCalculator.calculateCharges(units);
            int rebate = BillCalculator.getRebatePercent(units);
            double total = BillCalculator.applyRebate(charges, rebate);

            if (!database.saveBill(month, units, charges, rebate, total)) {
                Toast.makeText(root.getContext(), "Could not save bill",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            saveButton.setEnabled(false);
            WindowCompat.getInsetsController(window, unitsInput)
                    .hide(WindowInsetsCompat.Type.ime());
            unitsInput.clearFocus();
            onBillSaved.run();
        });
    }

    int getSelectedMonth() {
        return selectedMonth;
    }
}