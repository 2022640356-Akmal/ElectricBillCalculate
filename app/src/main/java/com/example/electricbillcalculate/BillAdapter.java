package com.example.electricbillcalculate;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import java.util.List;
import java.util.Locale;

/**
 * Custom ArrayAdapter for the bill history ListView.
 * Displays month name and final cost in each row.
 */
public class BillAdapter extends ArrayAdapter<String[]> {

    private final Context context;
    private final List<String[]> data; // each String[]: {id, month, unit, total, rebate, finalcost}

    public BillAdapter(Context context, List<String[]> data) {
        super(context, R.layout.list_item_bill, data);
        this.context = context;
        this.data    = data;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context)
                    .inflate(R.layout.list_item_bill, parent, false);
        }

        String[] row = data.get(position);
        String month     = row[1];
        String unit      = row[2];
        String finalCost = row[5];

        TextView tvMonth     = convertView.findViewById(R.id.tvItemMonth);
        TextView tvUnit      = convertView.findViewById(R.id.tvItemUnit);
        TextView tvFinalCost = convertView.findViewById(R.id.tvItemFinalCost);

        tvMonth.setText(month);
        tvUnit.setText(unit + " kWh");

        try {
            double cost = Double.parseDouble(finalCost);
            tvFinalCost.setText(String.format(Locale.getDefault(), "RM %.2f", cost));
        } catch (NumberFormatException e) {
            tvFinalCost.setText("RM " + finalCost);
        }

        return convertView;
    }
}
