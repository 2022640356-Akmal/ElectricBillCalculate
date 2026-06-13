package com.example.electricbillcalculate;

import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class ViewBillActivity extends AppCompatActivity {

    private TextView tvDetailId, tvDetailMonth, tvDetailUnit,
                     tvDetailTotal, tvDetailRebate, tvDetailFinal;
    private Button btnEdit, btnDelete, btnBackView;

    private DatabaseHelper dbHelper;
    private String recordId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_bill);

        dbHelper = new DatabaseHelper(this);
        recordId = getIntent().getStringExtra("record_id");

        tvDetailId     = findViewById(R.id.tvDetailId);
        tvDetailMonth  = findViewById(R.id.tvDetailMonth);
        tvDetailUnit   = findViewById(R.id.tvDetailUnit);
        tvDetailTotal  = findViewById(R.id.tvDetailTotal);
        tvDetailRebate = findViewById(R.id.tvDetailRebate);
        tvDetailFinal  = findViewById(R.id.tvDetailFinal);
        btnEdit        = findViewById(R.id.btnEdit);
        btnDelete      = findViewById(R.id.btnDelete);
        btnBackView    = findViewById(R.id.btnBackView);

        loadRecord();

        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(ViewBillActivity.this, UpdateBillActivity.class);
            intent.putExtra("record_id", recordId);
            startActivity(intent);
            finish();
        });

        btnDelete.setOnClickListener(v -> confirmDelete());

        btnBackView.setOnClickListener(v -> finish());
    }

    private void loadRecord() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT _id, month, unit, total_charges, rebate, final_cost FROM bills WHERE _id = ?",
                new String[]{recordId});

        if (cursor.moveToFirst()) {
            tvDetailId.setText(cursor.getString(0));
            tvDetailMonth.setText(cursor.getString(1));
            tvDetailUnit.setText(String.format(Locale.getDefault(), "%.1f kWh",
                    Double.parseDouble(cursor.getString(2))));
            tvDetailTotal.setText(String.format(Locale.getDefault(), "RM %.2f",
                    Double.parseDouble(cursor.getString(3))));
            tvDetailRebate.setText(cursor.getString(4) + "%");
            tvDetailFinal.setText(String.format(Locale.getDefault(), "RM %.2f",
                    Double.parseDouble(cursor.getString(5))));
        } else {
            Toast.makeText(this, "Record not found!", Toast.LENGTH_SHORT).show();
            finish();
        }

        cursor.close();
        db.close();
    }

    private void confirmDelete() {
        String month = tvDetailMonth.getText().toString();
        new AlertDialog.Builder(this)
                .setTitle("Delete Record")
                .setMessage("Delete the bill for " + month + "?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    SQLiteDatabase db = dbHelper.getWritableDatabase();
                    int rows = db.delete(DatabaseHelper.TABLE_BILLS,
                            DatabaseHelper.COL_ID + " = ?",
                            new String[]{recordId});
                    db.close();

                    if (rows > 0) {
                        Toast.makeText(this, "✅ Deleted!", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(this, "❌ Delete failed!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
