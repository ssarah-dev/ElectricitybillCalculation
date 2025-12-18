package com.example.electricitybill;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;

import com.google.android.material.textfield.TextInputLayout;

public class MainActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private AutoCompleteTextView spinnerMonth;
    private EditText editTextUnits;
    private TextInputLayout inputLayoutUnits;
    private RadioGroup radioGroupRebate;
    private RadioButton radioRebate0, radioRebate1, radioRebate2,
            radioRebate3, radioRebate4, radioRebate5;
    private TextView textViewTotalCharges, textViewRebateApplied, textViewFinalCost;
    private Button buttonCalculate, buttonSave, buttonViewHistory, buttonAbout;
    private CardView cardResults;
    private DatabaseHelper dbHelper;

    private double totalCharges = 0;
    private double finalCost = 0;
    private double rebatePercentage = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Setup Toolbar
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("⚡ PowerBill Calculator");
        }

        // Initialize database helper
        dbHelper = new DatabaseHelper(this);

        // Initialize views
        initViews();

        // Setup month dropdown PROPERLY
        setupMonthDropdown();

        // Setup radio group listener
        setupRadioGroupListener();

        // Setup button click listeners
        setupButtonListeners();
    }

    private void initViews() {
        spinnerMonth = findViewById(R.id.spinnerMonth);
        editTextUnits = findViewById(R.id.editTextUnits);
        inputLayoutUnits = findViewById(R.id.inputLayoutUnits);

        // Radio buttons
        radioGroupRebate = findViewById(R.id.radioGroupRebate);
        radioRebate0 = findViewById(R.id.radioRebate0);
        radioRebate1 = findViewById(R.id.radioRebate1);
        radioRebate2 = findViewById(R.id.radioRebate2);
        radioRebate3 = findViewById(R.id.radioRebate3);
        radioRebate4 = findViewById(R.id.radioRebate4);
        radioRebate5 = findViewById(R.id.radioRebate5);

        // Text views
        textViewTotalCharges = findViewById(R.id.textViewTotalCharges);
        textViewRebateApplied = findViewById(R.id.textViewRebateApplied);
        textViewFinalCost = findViewById(R.id.textViewFinalCost);

        // Buttons
        buttonCalculate = findViewById(R.id.buttonCalculate);
        buttonSave = findViewById(R.id.buttonSave);
        buttonViewHistory = findViewById(R.id.buttonViewHistory);
        buttonAbout = findViewById(R.id.buttonAbout);

        // Card view
        cardResults = findViewById(R.id.cardResults);
    }

    // FIXED: PROPER Month Dropdown Setup
    private void setupMonthDropdown() {
        // Create adapter with months array
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.months_array,
                android.R.layout.simple_dropdown_item_1line // Use built-in layout
        );

        // Set adapter to AutoCompleteTextView
        spinnerMonth.setAdapter(adapter);

        // Set click listener to show dropdown when clicked
        spinnerMonth.setOnClickListener(v -> {
            spinnerMonth.showDropDown();
        });

        // Set item click listener
        spinnerMonth.setOnItemClickListener((parent, view, position, id) -> {
            String selectedMonth = (String) parent.getItemAtPosition(position);
            // Optional: Show selection toast
            // Toast.makeText(this, "Selected: " + selectedMonth, Toast.LENGTH_SHORT).show();
        });

        // Set default selection (optional)
        spinnerMonth.setText("January", false);
    }

    // FIXED: PROPER RadioGroup Listener
    private void setupRadioGroupListener() {
        // Set default selection
        radioRebate0.setChecked(true);
        rebatePercentage = 0;

        // Add listener for radio button changes
        radioGroupRebate.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.radioRebate0) {
                rebatePercentage = 0;
            } else if (checkedId == R.id.radioRebate1) {
                rebatePercentage = 1;
            } else if (checkedId == R.id.radioRebate2) {
                rebatePercentage = 2;
            } else if (checkedId == R.id.radioRebate3) {
                rebatePercentage = 3;
            } else if (checkedId == R.id.radioRebate4) {
                rebatePercentage = 4;
            } else if (checkedId == R.id.radioRebate5) {
                rebatePercentage = 5;
            }
        });
    }

    private void setupButtonListeners() {
        buttonCalculate.setOnClickListener(v -> calculateBill());

        buttonSave.setOnClickListener(v -> saveBill());

        buttonViewHistory.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, BillHistoryActivity.class);
            startActivity(intent);
        });

        buttonAbout.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AboutActivity.class);
            startActivity(intent);
        });
    }

    private void calculateBill() {
        // Reset errors
        inputLayoutUnits.setError(null);

        // Get input values
        String month = spinnerMonth.getText().toString().trim();
        String unitsStr = editTextUnits.getText().toString().trim();

        // Validate month
        if (TextUtils.isEmpty(month)) {
            Toast.makeText(this, "Please select a month", Toast.LENGTH_SHORT).show();
            spinnerMonth.requestFocus();
            spinnerMonth.showDropDown(); // Show dropdown if empty
            return;
        }

        // Validate units
        if (TextUtils.isEmpty(unitsStr)) {
            inputLayoutUnits.setError("Please enter units used");
            editTextUnits.requestFocus();
            return;
        }

        try {
            double units = Double.parseDouble(unitsStr);

            // Validate units range
            if (units < 0) {
                inputLayoutUnits.setError("Units cannot be negative");
                editTextUnits.requestFocus();
                return;
            }

            if (units > 10000) {
                inputLayoutUnits.setError("Units cannot exceed 10000 kWh");
                editTextUnits.requestFocus();
                return;
            }

            // Calculate total charges
            totalCharges = calculateTotalCharges(units);

            // Calculate rebate amount
            double rebateAmount = totalCharges * (rebatePercentage / 100);
            finalCost = totalCharges - rebateAmount;

            // Display results
            displayResults(rebateAmount);

        } catch (NumberFormatException e) {
            inputLayoutUnits.setError("Please enter a valid number");
            editTextUnits.requestFocus();
        }
    }

    private void displayResults(double rebateAmount) {
        textViewTotalCharges.setText(String.format("RM %.2f", totalCharges));
        textViewRebateApplied.setText(String.format("RM %.2f (%.0f%%)",
                rebateAmount, rebatePercentage));
        textViewFinalCost.setText(String.format("RM %.2f", finalCost));

        // Show results card with animation
        cardResults.setVisibility(View.VISIBLE);
        cardResults.setAlpha(0f);
        cardResults.animate().alpha(1f).setDuration(300).start();

        // Enable save button
        buttonSave.setEnabled(true);
    }

    private double calculateTotalCharges(double units) {
        double charges = 0;

        if (units <= 0) {
            return 0;
        }

        // Block 1: First 200 kWh (21.8 sen/kWh = RM 0.218/kWh)
        if (units > 200) {
            charges += 200 * 0.218;
            units -= 200;

            // Block 2: Next 100 kWh (33.4 sen/kWh = RM 0.334/kWh)
            if (units > 100) {
                charges += 100 * 0.334;
                units -= 100;

                // Block 3: Next 300 kWh (51.6 sen/kWh = RM 0.516/kWh)
                if (units > 300) {
                    charges += 300 * 0.516;
                    units -= 300;

                    // Block 4: Above 600 kWh (54.6 sen/kWh = RM 0.546/kWh)
                    charges += units * 0.546;
                } else {
                    // Between 201-600 kWh
                    charges += units * 0.516;
                }
            } else {
                // Between 201-300 kWh
                charges += units * 0.334;
            }
        } else {
            // 0-200 kWh
            charges = units * 0.218;
        }

        // Round to 2 decimal places
        return Math.round(charges * 100.0) / 100.0;
    }

    private void saveBill() {
        if (totalCharges == 0) {
            Toast.makeText(this, "Please calculate bill first", Toast.LENGTH_SHORT).show();
            return;
        }

        String month = spinnerMonth.getText().toString().trim();
        String unitsStr = editTextUnits.getText().toString().trim();

        if (TextUtils.isEmpty(month) || TextUtils.isEmpty(unitsStr)) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double units = Double.parseDouble(unitsStr);
            double rebateAmount = totalCharges * (rebatePercentage / 100);

            // Create bill object
            Bill bill = new Bill();
            bill.setMonth(month);
            bill.setUnitsUsed(units);
            bill.setRebatePercentage(rebatePercentage);
            bill.setTotalCharges(totalCharges);
            bill.setFinalCost(finalCost);

            // Save to database
            long result = dbHelper.addBill(bill);

            if (result != -1) {
                Toast.makeText(this, "✅ Bill saved successfully!", Toast.LENGTH_SHORT).show();
                resetForm();
            } else {
                Toast.makeText(this, "❌ Failed to save bill", Toast.LENGTH_SHORT).show();
            }

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid input values", Toast.LENGTH_SHORT).show();
        }
    }

    private void resetForm() {
        editTextUnits.setText("");
        // Reset month selection (optional)
        // spinnerMonth.setText("");

        // Reset radio buttons
        radioRebate0.setChecked(true);
        rebatePercentage = 0;

        // Hide results card
        cardResults.setVisibility(View.GONE);

        // Disable save button
        buttonSave.setEnabled(false);
    }
}