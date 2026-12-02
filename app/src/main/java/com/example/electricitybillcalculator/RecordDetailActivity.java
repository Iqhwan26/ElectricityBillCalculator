package com.example.electricitybillcalculator;

import android.app.AlertDialog;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class RecordDetailActivity extends AppCompatActivity {

    // Declare variables
    DataHelper dbHelper;

    Cursor cursor;

    Spinner spinnerMonthDetail;
    EditText edtUnitDetail;
    RadioGroup radioGroupRebateDetail;

    TextView txtTotalChargesDetail;
    TextView txtFinalCostDetail;

    Button btnSave, btnDelete, btnBack;

    int recordId;

    double totalCharges, finalCost, rebate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_record_detail);

        // Connect Database
        dbHelper = new DataHelper(this);

        // Initialize XML components
        spinnerMonthDetail = findViewById(R.id.spinnerMonthDetail);
        edtUnitDetail = findViewById(R.id.edtUnitDetail);
        radioGroupRebateDetail = findViewById(R.id.radioGroupRebateDetail);

        txtTotalChargesDetail = findViewById(R.id.txtTotalChargesDetail);
        txtFinalCostDetail = findViewById(R.id.txtFinalCostDetail);

        btnSave = findViewById(R.id.btnSave);
        btnDelete = findViewById(R.id.btnDelete);
        btnBack = findViewById(R.id.btnBack);

        // Get selected record ID
        recordId = getIntent().getIntExtra("recordId", -1);

        // Display months in Spinner
        String[] months = {
                "January", "February", "March",
                "April", "May", "June",
                "July", "August", "September",
                "October", "November", "December"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerMonthDetail.setAdapter(adapter);

        // Load selected record
        LoadRecord();

        // Update Button Logic
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                UpdateRecord();
            }
        });

        // Delete Button Logic
        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ConfirmDelete();
            }
        });

        // Back Button Logic
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    // Load selected record from Database
    public void LoadRecord() {

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        cursor = db.rawQuery(
                "SELECT * FROM bill_records WHERE id = " + recordId,
                null
        );

        if (cursor.moveToFirst()) {

            String month = cursor.getString(1);
            int unit = cursor.getInt(2);

            rebate = cursor.getDouble(3);
            totalCharges = cursor.getDouble(4);
            finalCost = cursor.getDouble(5);

            spinnerMonthDetail.setSelection(
                    ((ArrayAdapter<String>) spinnerMonthDetail.getAdapter())
                            .getPosition(month)
            );

            edtUnitDetail.setText(String.valueOf(unit));

            // Select saved rebate percentage
            if (rebate == 0) {
                radioGroupRebateDetail.check(R.id.radio0Detail);
            } else if (rebate == 1) {
                radioGroupRebateDetail.check(R.id.radio1Detail);
            } else if (rebate == 2) {
                radioGroupRebateDetail.check(R.id.radio2Detail);
            } else if (rebate == 3) {
                radioGroupRebateDetail.check(R.id.radio3Detail);
            } else if (rebate == 4) {
                radioGroupRebateDetail.check(R.id.radio4Detail);
            } else if (rebate == 5) {
                radioGroupRebateDetail.check(R.id.radio5Detail);
            }

            DisplayResults();
        }

        cursor.close();
    }

    // Calculate Electricity Charges
    public void CalculateCharges(int unit) {

        if (unit <= 200) {

            totalCharges = unit * 0.218;

        } else if (unit <= 300) {

            totalCharges = (200 * 0.218)
                    + ((unit - 200) * 0.334);

        } else if (unit <= 600) {

            totalCharges = (200 * 0.218)
                    + (100 * 0.334)
                    + ((unit - 300) * 0.516);

        } else {

            totalCharges = (200 * 0.218)
                    + (100 * 0.334)
                    + (300 * 0.516)
                    + ((unit - 600) * 0.546);
        }

        // Get selected rebate percentage
        int selectedId = radioGroupRebateDetail.getCheckedRadioButtonId();

        if (selectedId == R.id.radio0Detail) {
            rebate = 0;
        } else if (selectedId == R.id.radio1Detail) {
            rebate = 1;
        } else if (selectedId == R.id.radio2Detail) {
            rebate = 2;
        } else if (selectedId == R.id.radio3Detail) {
            rebate = 3;
        } else if (selectedId == R.id.radio4Detail) {
            rebate = 4;
        } else if (selectedId == R.id.radio5Detail) {
            rebate = 5;
        }

        // Calculate final cost
        finalCost = totalCharges - (totalCharges * rebate / 100);
    }

    // Display calculation results
    public void DisplayResults() {

        txtTotalChargesDetail.setText(
                "RM " + String.format(java.util.Locale.US, "%.2f", totalCharges)
        );

        txtFinalCostDetail.setText(
                "RM " + String.format(java.util.Locale.US, "%.2f", finalCost)
        );
    }

    // Update selected record
    public void UpdateRecord() {

        String unitText = edtUnitDetail.getText().toString().trim();

        // Check empty input
        if (unitText.isEmpty()) {
            edtUnitDetail.setError("Please enter electricity usage");
            return;
        }

        int unit;

        try {
            unit = Integer.parseInt(unitText);
        } catch (NumberFormatException e) {
            edtUnitDetail.setError("Please enter a valid number");
            return;
        }

        // Check unit range
        if (unit < 1 || unit > 1000) {
            edtUnitDetail.setError("Unit must be between 1 and 1000");
            return;
        }

        // Recalculate bill
        CalculateCharges(unit);

        String month = spinnerMonthDetail.getSelectedItem().toString();

        // Update data in SQLite Database
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        db.execSQL("UPDATE bill_records SET " +
                "month='" + month + "', " +
                "unit='" + unit + "', " +
                "rebate='" + rebate + "', " +
                "totalCharges='" + totalCharges + "', " +
                "finalCost='" + finalCost + "' " +
                "WHERE id='" + recordId + "'");

        // Display updated results
        DisplayResults();

        Toast.makeText(
                getApplicationContext(),
                "Data Successfully Updated",
                Toast.LENGTH_SHORT
        ).show();
    }

    // Confirm before deleting record
    public void ConfirmDelete() {

        AlertDialog.Builder builder = new AlertDialog.Builder(
                RecordDetailActivity.this
        );

        builder.setTitle("Delete Record");

        builder.setMessage("Are you sure you want to delete this record?");

        builder.setPositiveButton("Yes", (dialog, which) -> {

            // Delete selected record
            SQLiteDatabase db = dbHelper.getWritableDatabase();

            db.execSQL(
                    "DELETE FROM bill_records WHERE id='" + recordId + "'"
            );

            Toast.makeText(
                    getApplicationContext(),
                    "Data Successfully Removed",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
        });

        builder.setNegativeButton("No", null);

        builder.create().show();
    }
}
