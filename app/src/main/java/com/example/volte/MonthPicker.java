package com.example.volte;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.widget.GridLayout;
import android.widget.TextView;

import com.google.android.material.button.MaterialButton;

import java.text.DateFormatSymbols;
import java.util.Locale;

public final class MonthPicker {

    private static final String[] MONTH_LABELS = {
            "Jan", "Feb", "Mac", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    };

    private static final String[] MONTH_NAMES =
            new DateFormatSymbols(Locale.ENGLISH).getMonths();

    private MonthPicker() {
    }

    interface OnMonthSelected {
        void onMonthSelected(int monthIndex);
    }

    static String getMonthName(int monthIndex) {
        return MONTH_NAMES[monthIndex];
    }

    static void setup(GridLayout grid, TextView title, String initialMonth,
                      OnMonthSelected listener) {
        float density = grid.getResources().getDisplayMetrics().density;
        int height = Math.round(48 * density);
        int gap = Math.round(3 * density);

        grid.removeAllViews();

        for (int index = 0; index < MONTH_LABELS.length; index++) {
            int monthIndex = index;
            String month = MONTH_NAMES[index];

            MaterialButton button = new MaterialButton(grid.getContext());
            button.setText(MONTH_LABELS[index]);
            button.setContentDescription(month);
            button.setAllCaps(false);
            button.setTextSize(12);
            button.setMinWidth(0);
            button.setMinimumWidth(0);
            button.setPadding(0, 0, 0, 0);

            int columns = grid.getColumnCount();

            GridLayout.LayoutParams params = new GridLayout.LayoutParams(
                    GridLayout.spec(index / columns),
                    GridLayout.spec(index % columns, GridLayout.FILL, 1f)
            );

            params.width = 0;
            params.height = height;
            params.setMargins(gap, 0, gap, 0);
            grid.addView(button, params);

            button.setOnClickListener(view -> {
                highlightMonth(grid, title, month);
                if (listener != null) {
                    listener.onMonthSelected(monthIndex);
                }
            });
        }

        highlightMonth(grid, title, initialMonth);
    }

    private static void highlightMonth(GridLayout grid, TextView title, String month) {
        title.setText(month);

        for (int index = 0; index < grid.getChildCount(); index++) {
            MaterialButton button = (MaterialButton) grid.getChildAt(index);
            boolean selected = MONTH_NAMES[index].equals(month);

            button.setSelected(selected);
            button.setBackgroundTintList(ColorStateList.valueOf(
                    Color.parseColor(selected ? "#43294F" : "#D8BDF0")
            ));
            button.setTextColor(Color.parseColor(selected ? "#FFF8FC" : "#26162F"));
        }
    }
}