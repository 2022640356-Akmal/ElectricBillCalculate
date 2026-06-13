package com.example.electricbillcalculate;

import android.content.ContentValues;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    // UI components
    private Spinner spinnerMonth;
    private EditText editUnit;
    private SeekBar seekBarRebate;
    private TextView tvRebateValue;
    private Button btnCalculate, btnSave, btnViewHistory, btnAbout;
    private LinearLayout layoutResult;

    // Result TextViews
    private TextView tvResultMonth, tvResultUnit, tvResultTotal, tvResultRebate, tvResultFinal;

    // Database
    private DatabaseHelper dbHelper;

    // Calculation results (kept for save action)
    private double lastTotalCharges = 0;
    private double lastFinalCost = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);

        // Bind views
        spinnerMonth    = findViewById(R.id.spinnerMonth);
        editUnit        = findViewById(R.id.editUnit);
        seekBarRebate   = findViewById(R.id.seekBarRebate);
        tvRebateValue   = findViewById(R.id.tvRebateValue);
        btnCalculate    = findViewById(R.id.btnCalculate);
        btnSave         = findViewById(R.id.btnSave);
        btnViewHistory  = findViewById(R.id.btnViewHistory);
        btnAbout        = findViewById(R.id.btnAbout);
        layoutResult    = findViewById(R.id.layoutResult);

        tvResultMonth   = findViewById(R.id.tvResultMonth);
        tvResultUnit    = findViewById(R.id.tvResultUnit);
        tvResultTotal   = findViewById(R.id.tvResultTotal);
        tvResultRebate  = findViewById(R.id.tvResultRebate);
        tvResultFinal   = findViewById(R.id.tvResultFinal);

        // SeekBar listener — update rebate label live
        seekBarRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvRebateValue.setText(progress + "%");
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Calculate button
        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateBill();
            }
        });

        // Save button
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveBill();
            }
        });

        // History button
        btnViewHistory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, ListActivity.class));
            }
        });

        // About button
        btnAbout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, AboutActivity.class));
            }
        });
    }

    /**
     * Validate inputs and compute the electricity bill.
     */
    private void calculateBill() {
        String unitStr = editUnit.getText().toString().trim();

        // --- Validate unit input ---
        if (unitStr.isEmpty()) {
            editUnit.setError("Please enter units used (kWh)");
            editUnit.requestFocus();
            Toast.makeText(this, "⚠️ Unit field is required!", Toast.LENGTH_SHORT).show();
            return;
        }

        double unit;
        try {
            unit = Double.parseDouble(unitStr);
        } catch (NumberFormatException e) {
            editUnit.setError("Invalid number format");
            editUnit.requestFocus();
            Toast.makeText(this, "⚠️ Please enter a valid number!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (unit < 1 || unit > 1000) {
            editUnit.setError("Value must be between 1 and 1000");
            editUnit.requestFocus();
            Toast.makeText(this, "⚠️ Units must be between 1 and 1000 kWh!", Toast.LENGTH_SHORT).show();
            return;
        }

        // --- Compute tiered charges ---
        double totalCharges = computeCharges(unit);
        int rebatePct       = seekBarRebate.getProgress();
        double finalCost    = totalCharges - (totalCharges * rebatePct / 100.0);

        // Store for save
        lastTotalCharges = totalCharges;
        lastFinalCost    = finalCost;

        // --- Update UI ---
        String selectedMonth = spinnerMonth.getSelectedItem().toString();
        tvResultMonth.setText(selectedMonth);
        tvResultUnit.setText(String.format(Locale.getDefault(), "%.1f kWh", unit));
        tvResultTotal.setText(String.format(Locale.getDefault(), "RM %.2f", totalCharges));
        tvResultRebate.setText(rebatePct + "%  (-RM " +
                String.format(Locale.getDefault(), "%.2f", totalCharges * rebatePct / 100.0) + ")");
        tvResultFinal.setText(String.format(Locale.getDefault(), "RM %.2f", finalCost));

        layoutResult.setVisibility(View.VISIBLE);
        Toast.makeText(this, "✅ Calculation complete!", Toast.LENGTH_SHORT).show();
    }

    /**
     * TNB block tariff calculation.
     * Block 1: 1–200   → 21.8 sen/kWh
     * Block 2: 201–300 → 33.4 sen/kWh
     * Block 3: 301–600 → 51.6 sen/kWh
     * Block 4: 601–1000 → 54.6 sen/kWh
     */
    private double computeCharges(double unit) {
        double charges = 0;

        if (unit <= 200) {
            charges = unit * 0.218;
        } else if (unit <= 300) {
            charges = 200 * 0.218;
            charges += (unit - 200) * 0.334;
        } else if (unit <= 600) {
            charges = 200 * 0.218;
            charges += 100 * 0.334;
            charges += (unit - 300) * 0.516;
        } else {
            charges = 200 * 0.218;
            charges += 100 * 0.334;
            charges += 300 * 0.516;
            charges += (unit - 600) * 0.546;
        }

        return charges;
    }

    /**
     * Save the last calculated result to SQLite database.
     */
    private void saveBill() {
        if (layoutResult.getVisibility() != View.VISIBLE) {
            Toast.makeText(this, "⚠️ Please calculate a bill first!", Toast.LENGTH_SHORT).show();
            return;
        }

        String month    = spinnerMonth.getSelectedItem().toString();
        String unitStr  = editUnit.getText().toString().trim();
        int rebatePct   = seekBarRebate.getProgress();

        double unit;
        try {
            unit = Double.parseDouble(unitStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "⚠️ Invalid unit value!", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv  = new ContentValues();
        cv.put(DatabaseHelper.COL_MONTH,  month);
        cv.put(DatabaseHelper.COL_UNIT,   unit);
        cv.put(DatabaseHelper.COL_TOTAL,  lastTotalCharges);
        cv.put(DatabaseHelper.COL_REBATE, rebatePct);
        cv.put(DatabaseHelper.COL_FINAL,  lastFinalCost);

        long result = db.insert(DatabaseHelper.TABLE_BILLS, null, cv);
        db.close();

        if (result != -1) {
            Toast.makeText(this, "✅ Bill saved to database!", Toast.LENGTH_SHORT).show();
            btnSave.setEnabled(false);
            btnSave.setText("✔ Saved");
        } else {
            Toast.makeText(this, "❌ Failed to save. Try again.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Re-enable save button when returning to this screen
        if (btnSave != null) {
            btnSave.setEnabled(true);
            btnSave.setText("💾 Save to Database");
        }
    }
}
