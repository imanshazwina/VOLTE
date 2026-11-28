package com.example.volte;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import java.util.Locale;

public final class BillListAdapter extends ArrayAdapter<BillEntry> {

    public BillListAdapter(Context context) {
        super(context, R.layout.list_bill_item);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View row = convertView;
        if (row == null) {
            row = LayoutInflater.from(getContext())
                    .inflate(R.layout.list_bill_item, parent, false);
        }

        BillEntry bill = getItem(position);
        TextView month = row.findViewById(R.id.tvBillMonth);
        TextView usage = row.findViewById(R.id.tvBillUsage);
        TextView amount = row.findViewById(R.id.tvBillAmount);

        month.setText(bill.month);
        usage.setText(String.format(
                Locale.US, "%d kWh · %d%% rebate", bill.units, bill.rebatePercent
        ));
        amount.setText(String.format(Locale.US, "RM %.2f", bill.total));

        return row;
    }
}