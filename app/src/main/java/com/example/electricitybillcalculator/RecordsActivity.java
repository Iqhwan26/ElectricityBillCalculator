package com.example.electricitybillcalculator;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class RecordsActivity extends AppCompatActivity {

    DataHelper dbHelper;
    ListView listViewRecords;

    ArrayList<String> records;
    ArrayList<Integer> recordIds;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_records);

        setTitle("Bill Records");

        dbHelper = new DataHelper(this);

        listViewRecords = findViewById(R.id.listViewRecords);

        RefreshList();

        listViewRecords.setOnItemClickListener((parent, view, position, id) -> {

            Intent intent = new Intent(
                    RecordsActivity.this,
                    RecordDetailActivity.class
            );

            intent.putExtra("recordId", recordIds.get(position));

            startActivity(intent);
        });
    }

    public void RefreshList() {

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor;

        // Retrieve all records from database
        cursor = db.rawQuery("SELECT * FROM bill_records", null);

        records = new ArrayList<>();
        recordIds = new ArrayList<>();

        if (cursor.moveToFirst()) {

            do {
                int id = cursor.getInt(0);
                String month = cursor.getString(1);
                double finalCost = cursor.getDouble(5);

                String record = month + " - RM "
                        + String.format(java.util.Locale.US, "%.2f", finalCost);

                records.add(record);
                recordIds.add(id);

            } while (cursor.moveToNext());
        }

        cursor.close();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                records
        );

        listViewRecords.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();

        RefreshList();
    }
}
