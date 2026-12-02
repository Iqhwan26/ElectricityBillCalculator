package com.example.electricitybillcalculator;

import android.content.Intent;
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

public class MainActivity extends AppCompatActivity {

    // Declare variables
    DataHelper dbHelper;

    Spinner spinnerMonth;
    EditText edtUnit;
    RadioGroup radioGroupRebate;

    Button btnCalculate, btnRecords, btnAbout;

    TextView txtTotalCharges, txtFinalCost;

    double totalCharges, finalCost, rebate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Connect Database
        dbHelper = new DataHelper(this);

        // Initialize XML components
        spinnerMonth = findViewById(R.id.spinnerMonth);
        edtUnit = findViewById(R.id.edtUnit);
        radioGroupRebate = findViewById(R.id.radioGroupRebate);

        btnCalculate = findViewById(R.id.btnCalculate);
        btnRecords = findViewById(R.id.btnRecords);
        btnAbout = findViewById(R.id.btnAbout);

        txtTotalCharges = findViewById(R.id.txtTotalCharges);
        txtFinalCost = findViewById(R.id.txtFinalCost);

        // Display available months
        String[] months = {
                "January", "February", "March",
                "April", "May", "June",
                "July", "August", "September",
                "October", "November", "December"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                MainActivity.this,
                android.R.layout.simple_spinner_item,
                months
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerMonth.setAdapter(adapter);

        // Set default rebate
        radioGroupRebate.check(R.id.radio0);

        // Calculate Button Logic
        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                calculateBill();

            }
        });

        // Records Button Logic
        btnRecords.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent intent = new Intent(
                        MainActivity.this,
                        RecordsActivity.class
                );

                startActivity(intent);
            }
        });

        // About Button Logic
        btnAbout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent intent = new Intent(
                        MainActivity.this,
                        AboutActivity.class
                );

                startActivity(intent);
            }
        });
    }

    // Calculate Electricity Bill
    public void calculateBill() {

        String unitText = edtUnit.getText().toString().trim();

        // Check empty input
        if (unitText.isEmpty()) {

            edtUnit.setError("Please enter electricity usage");

            Toast.makeText(
                    MainActivity.this,
                    "Please enter electricity usage",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        int unit;

        try {

            unit = Integer.parseInt(unitText);

        } catch (NumberFormatException e) {

            edtUnit.setError("Please enter a valid number");

            return;
        }

        // Check minimum and maximum unit
        if (unit < 1 || unit > 1000) {

            edtUnit.setError("Unit must be between 1 and 1000");

            Toast.makeText(
                    MainActivity.this,
                    "Invalid unit! Please enter between 1 and 1000.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // Calculate charges based on electricity usage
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
        int selectedId = radioGroupRebate.getCheckedRadioButtonId();

        if (selectedId == R.id.radio0) {

            rebate = 0;

        } else if (selectedId == R.id.radio1) {

            rebate = 1;

        } else if (selectedId == R.id.radio2) {

            rebate = 2;

        } else if (selectedId == R.id.radio3) {

            rebate = 3;

        } else if (selectedId == R.id.radio4) {

            rebate = 4;

        } else if (selectedId == R.id.radio5) {

            rebate = 5;

        } else {

            Toast.makeText(
                    MainActivity.this,
                    "Please select rebate percentage",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // Calculate final cost after rebate
        finalCost = totalCharges - (totalCharges * rebate / 100);

        // Display calculation results
        txtTotalCharges.setText(
                "RM " + String.format(
                        java.util.Locale.US,
                        "%.2f",
                        totalCharges
                )
        );

        txtFinalCost.setText(
                "RM " + String.format(
                        java.util.Locale.US,
                        "%.2f",
                        finalCost
                )
        );

        // Save data into SQLite Database after validation
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        String month = spinnerMonth.getSelectedItem().toString();

        db.execSQL("INSERT INTO bill_records(month, unit, rebate, totalCharges, finalCost) VALUES('" +
                month + "', '" +
                unit + "', '" +
                rebate + "', '" +
                totalCharges + "', '" +
                finalCost + "')");

        // Display success message
        Toast.makeText(
                MainActivity.this,
                "Data Successfully Added",
                Toast.LENGTH_SHORT
        ).show();
    }
}
