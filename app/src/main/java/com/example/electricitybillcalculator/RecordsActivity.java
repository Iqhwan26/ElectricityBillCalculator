package com.example.electricitybillcalculator;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

public class RecordsActivity extends AppCompatActivity {

    // Declare variables
    DataHelper dbHelper;

    Cursor cursor;

    String[] records;
    int[] recordIds;

    ListView listViewRecords;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_records);

        // Connect Database
        dbHelper = new DataHelper(this);

        // Initialize ListView
        listViewRecords = findViewById(R.id.listViewRecords);

        // Display records
        RefreshList();

        // ListView Item Click Logic
        listViewRecords.setOnItemClickListener(
                new AdapterView.OnItemClickListener() {

                    @Override
                    public void onItemClick(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        // Open Record Detail Activity
                        Intent intent = new Intent(
                                RecordsActivity.this,
                                RecordDetailActivity.class
                        );

                        intent.putExtra("recordId", recordIds[position]);

                        startActivity(intent);
                    }
                }
        );
    }

    // Refresh ListView
    public void RefreshList() {

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        cursor = db.rawQuery(
                "SELECT * FROM bill_records ORDER BY id DESC",
                null
        );

        records = new String[cursor.getCount()];
        recordIds = new int[cursor.getCount()];

        cursor.moveToFirst();

        for (int cc = 0; cc < cursor.getCount(); cc++) {

            cursor.moveToPosition(cc);

            recordIds[cc] = cursor.getInt(0);

            String month = cursor.getString(1);

            double finalCost = cursor.getDouble(5);

            records[cc] = month + " - RM " +
                    String.format(java.util.Locale.US, "%.2f", finalCost);
        }

        // Set ListView Adapter
        listViewRecords.setAdapter(
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_list_item_1,
                        records
                )
        );

        cursor.close();
    }

    // Refresh ListView when returning to this page
    @Override
    protected void onResume() {
        super.onResume();

        if (dbHelper != null && listViewRecords != null) {
            RefreshList();
        }
    }
}
