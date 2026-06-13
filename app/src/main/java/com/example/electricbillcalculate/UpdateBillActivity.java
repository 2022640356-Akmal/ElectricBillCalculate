package com.example.electricbillcalculate;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class UpdateBillActivity extends AppCompatActivity {

    private EditText editUpdateId, editUpdateUnit;
    private Spinner spinnerUpdateMonth;
    private SeekBar seekBarUpdateRebate;
    private TextView tvUpdateRebateValue;
    private Button btnUpdateSave, btnUpdateBack;

    private DatabaseHelper dbHelper;
    private String recordId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update_bill);

        dbHelper = new DatabaseHelper(this);
        recordId = getIntent().getStringExtra("record_id");

        editUpdateId          = findViewById(R.id.editUpdateId);
        spinnerUpdateMonth    = findViewById(R.id.spinnerUpdateMonth);
        editUpdateUnit        = findViewById(R.id.editUpdateUnit);
        seekBarUpdateRebate   = findViewById(R.id.seekBarUpdateRebate);
        tvUpdateRebateValue   = findViewById(R.id.tvUpdateRebateValue);
        btnUpdateSave         = findViewById(R.id.btnUpdateSave);
        btnUpdateBack         = findViewById(R.id.btnUpdateBack);

        // Set up spinner
        ArrayAdapter<CharSequence> monthAdapter = ArrayAdapter.createFromResource(
                this, R.array.months, android.R.layout.simple_spinner_item);
        monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerUpdateMonth.setAdapter(monthAdapter);

        // SeekBar listener
        seekBarUpdateRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvUpdateRebateValue.setText(progress + "%");
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        loadRecord();

        btnUpdateSave.setOnClickListener(v -> saveChanges());
        btnUpdateBack.setOnClickListener(v -> finish());
    }

    private void loadRecord() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT _id, month, unit, rebate FROM bills WHERE _id = ?",
                new String[]{recordId});

        if (cursor.moveToFirst()) {
            editUpdateId.setText(cursor.getString(0));
            editUpdateUnit.setText(cursor.getString(2));

            // Set spinner to saved month
            String month = cursor.getString(1);
            String[] months = getResources().getStringArray(R.array.months);
            for (int i = 0; i < months.length; i++) {
                if (months[i].equals(month)) {
                    spinnerUpdateMonth.setSelection(i);
                    break;
                }
            }

            int rebate = Integer.parseInt(cursor.getString(3));
            seekBarUpdateRebate.setProgress(rebate);
            tvUpdateRebateValue.setText(rebate + "%");
        }

        cursor.close();
        db.close();
    }

    private void saveChanges() {
        String unitStr = editUpdateUnit.getText().toString().trim();

        if (unitStr.isEmpty()) {
            editUpdateUnit.setError("Required");
            Toast.makeText(this, "⚠️ Please enter units used!", Toast.LENGTH_SHORT).show();
            return;
        }

        double unit;
        try {
            unit = Double.parseDouble(unitStr);
        } catch (NumberFormatException e) {
            editUpdateUnit.setError("Invalid number");
            Toast.makeText(this, "⚠️ Invalid unit value!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (unit < 1 || unit > 1000) {
            editUpdateUnit.setError("Value must be 1–1000");
            Toast.makeText(this, "⚠️ Units must be between 1 and 1000 kWh!", Toast.LENGTH_SHORT).show();
            return;
        }

        String month     = spinnerUpdateMonth.getSelectedItem().toString();
        int    rebatePct = seekBarUpdateRebate.getProgress();
        double total     = computeCharges(unit);
        double finalCost = total - (total * rebatePct / 100.0);

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv  = new ContentValues();
        cv.put(DatabaseHelper.COL_MONTH,  month);
        cv.put(DatabaseHelper.COL_UNIT,   unit);
        cv.put(DatabaseHelper.COL_TOTAL,  total);
        cv.put(DatabaseHelper.COL_REBATE, rebatePct);
        cv.put(DatabaseHelper.COL_FINAL,  finalCost);

        int rows = db.update(DatabaseHelper.TABLE_BILLS, cv,
                DatabaseHelper.COL_ID + " = ?", new String[]{recordId});
        db.close();

        if (rows > 0) {
            Toast.makeText(this, "✅ Record updated!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "❌ Update failed!", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * TNB tiered charge calculation (same logic as MainActivity).
     */
    private double computeCharges(double unit) {
        double charges = 0;
        if (unit <= 200) {
            charges = unit * 0.218;
        } else if (unit <= 300) {
            charges = 200 * 0.218 + (unit - 200) * 0.334;
        } else if (unit <= 600) {
            charges = 200 * 0.218 + 100 * 0.334 + (unit - 300) * 0.516;
        } else {
            charges = 200 * 0.218 + 100 * 0.334 + 300 * 0.516 + (unit - 600) * 0.546;
        }
        return charges;
    }
}
