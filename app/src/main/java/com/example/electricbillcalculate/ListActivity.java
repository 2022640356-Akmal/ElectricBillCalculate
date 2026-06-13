package com.example.electricbillcalculate;

import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class ListActivity extends AppCompatActivity {

    private ListView listViewBills;
    private TextView tvEmpty;
    private Button btnBackList;

    private DatabaseHelper dbHelper;
    private List<String[]> billList = new ArrayList<>(); // {id, month, unit, total, rebate, final}
    private BillAdapter adapter;

    // Allow MainActivity-like refresh from child activities
    public static ListActivity instance;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);

        instance    = this;
        dbHelper    = new DatabaseHelper(this);

        listViewBills = findViewById(R.id.listViewBills);
        tvEmpty       = findViewById(R.id.tvEmpty);
        btnBackList   = findViewById(R.id.btnBackList);

        adapter = new BillAdapter(this, billList);
        listViewBills.setAdapter(adapter);

        loadBills();
        setupClickListeners();

        btnBackList.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBills();
    }

    /**
     * Load all records from database and refresh ListView.
     */
    public void loadBills() {
        billList.clear();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT _id, month, unit, total_charges, rebate, final_cost FROM bills ORDER BY _id DESC",
                null);

        if (cursor.moveToFirst()) {
            do {
                String[] row = new String[]{
                        cursor.getString(0), // id
                        cursor.getString(1), // month
                        cursor.getString(2), // unit
                        cursor.getString(3), // total
                        cursor.getString(4), // rebate
                        cursor.getString(5)  // final
                };
                billList.add(row);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();

        adapter.notifyDataSetChanged();

        // Show/hide empty state
        if (billList.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            listViewBills.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            listViewBills.setVisibility(View.VISIBLE);
        }
    }

    private void setupClickListeners() {
        listViewBills.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                final String[] row      = billList.get(position);
                final String recordId   = row[0];
                final String month      = row[1];

                final CharSequence[] options = {"🔍 View Details", "✏️ Edit", "🗑️ Delete"};

                AlertDialog.Builder builder = new AlertDialog.Builder(ListActivity.this);
                builder.setTitle("Record: " + month);
                builder.setItems(options, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        switch (which) {
                            case 0: // View
                                Intent viewIntent = new Intent(ListActivity.this, ViewBillActivity.class);
                                viewIntent.putExtra("record_id", recordId);
                                startActivity(viewIntent);
                                break;
                            case 1: // Edit
                                Intent editIntent = new Intent(ListActivity.this, UpdateBillActivity.class);
                                editIntent.putExtra("record_id", recordId);
                                startActivity(editIntent);
                                break;
                            case 2: // Delete
                                confirmDelete(recordId, month);
                                break;
                        }
                    }
                });
                builder.create().show();
            }
        });
    }

    private void confirmDelete(String recordId, String month) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Record")
                .setMessage("Are you sure you want to delete the bill for " + month + "?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    SQLiteDatabase db = dbHelper.getWritableDatabase();
                    int rows = db.delete(DatabaseHelper.TABLE_BILLS,
                            DatabaseHelper.COL_ID + " = ?",
                            new String[]{recordId});
                    db.close();

                    if (rows > 0) {
                        Toast.makeText(this, "✅ Record deleted!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "❌ Delete failed!", Toast.LENGTH_SHORT).show();
                    }
                    loadBills();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
