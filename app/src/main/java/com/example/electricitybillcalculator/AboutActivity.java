package com.example.electricitybillcalculator;

import android.os.Bundle;
import android.text.method.LinkMovementMethod;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    // Declare variables
    Button btnAboutBack;
    TextView txtWebsite;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        // Initialize XML components
        btnAboutBack = findViewById(R.id.btnAboutBack);
        txtWebsite = findViewById(R.id.txtWebsite);

        // Enable clickable project URL
        txtWebsite.setMovementMethod(LinkMovementMethod.getInstance());

        // Back Button Logic
        btnAboutBack.setOnClickListener(view -> finish());
    }
}
