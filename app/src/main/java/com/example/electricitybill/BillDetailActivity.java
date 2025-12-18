package com.example.electricitybill;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

public class BillDetailActivity extends AppCompatActivity {

    private TextView textDetailMonth, textDetailUnits, textDetailRebate,
            textDetailTotalCharges, textDetailFinalCost;
    private Button buttonBackFromDetail;
    private DatabaseHelper dbHelper;
    private int billId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_detail);

        // Set title
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Bill Details");
        }

        // Get bill ID from intent
        billId = getIntent().getIntExtra("BILL_ID", -1);

        if (billId == -1) {
            Toast.makeText(this, "Bill not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Initialize database helper
        dbHelper = new DatabaseHelper(this);

        // Initialize views
        initViews();

        // Load bill details
        loadBillDetails();

        // Setup button listener
        buttonBackFromDetail.setOnClickListener(v -> finish());
    }

    private void initViews() {
        textDetailMonth = findViewById(R.id.textDetailMonth);
        textDetailUnits = findViewById(R.id.textDetailUnits);
        textDetailRebate = findViewById(R.id.textDetailRebate);
        textDetailTotalCharges = findViewById(R.id.textDetailTotalCharges);
        textDetailFinalCost = findViewById(R.id.textDetailFinalCost);
        buttonBackFromDetail = findViewById(R.id.buttonBackFromDetail);
    }

    private void loadBillDetails() {
        Bill bill = dbHelper.getBill(billId);
        if (bill != null) {
            displayBillDetails(bill);
        } else {
            Toast.makeText(this, "Bill details not found", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void displayBillDetails(Bill bill) {
        textDetailMonth.setText("Month: " + bill.getMonth());
        textDetailUnits.setText(String.format("Units Used: %.2f kWh", bill.getUnitsUsed()));
        textDetailRebate.setText(String.format("Rebate: %.2f%%", bill.getRebatePercentage()));
        textDetailTotalCharges.setText(String.format("Total Charges: RM %.2f",
                bill.getTotalCharges()));
        textDetailFinalCost.setText(String.format("Final Cost: RM %.2f",
                bill.getFinalCost()));
    }
}
