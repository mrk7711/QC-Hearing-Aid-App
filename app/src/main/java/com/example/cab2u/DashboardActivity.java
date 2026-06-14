package com.example.cab2u;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class DashboardActivity extends AppCompatActivity {

    Button btnSales, btnProduction;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        btnSales = findViewById(R.id.btn_sales);
        btnProduction = findViewById(R.id.btn_production);

        btnSales.setOnClickListener(v -> {
            startActivity(new Intent(DashboardActivity.this, SearchActivity.class));
        });

        btnProduction.setOnClickListener(v -> {
            startActivity(new Intent(DashboardActivity.this, SwitchActivity.class));
        });
    }
}