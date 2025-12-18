package com.example.electricitybill;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.content.Intent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class BillHistoryActivity extends AppCompatActivity {

    private ListView listViewBills;
    private Button buttonBack;
    private DatabaseHelper dbHelper;
    private List<Bill> billList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_history);

        // Set title
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Bill History");
        }

        // Initialize database helper
        dbHelper = new DatabaseHelper(this);

        // Initialize views
        initViews();

        // Load bills
        loadBills();

        // Setup button listener
        buttonBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Setup list item click listener
        listViewBills.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (billList != null && position < billList.size()) {
                    Bill selectedBill = billList.get(position);
                    Intent intent = new Intent(BillHistoryActivity.this, BillDetailActivity.class);
                    intent.putExtra("BILL_ID", selectedBill.getId());
                    startActivity(intent);
                }
            }
        });
    }

    private void initViews() {
        listViewBills = findViewById(R.id.listViewBills);
        buttonBack = findViewById(R.id.buttonBack);
    }

    private void loadBills() {
        billList = dbHelper.getAllBills();
        updateListView();
    }

    private void updateListView() {
        ArrayList<HashMap<String, String>> data = new ArrayList<>();

        for (Bill bill : billList) {
            HashMap<String, String> map = new HashMap<>();
            map.put("month", bill.getMonth());
            map.put("finalCost", String.format("RM %.2f", bill.getFinalCost()));
            data.add(map);
        }

        // If no bills, show a message
        if (data.isEmpty()) {
            HashMap<String, String> map = new HashMap<>();
            map.put("month", "No bills found");
            map.put("finalCost", "Add bills in calculator");
            data.add(map);
        }

        String[] from = {"month", "finalCost"};
        int[] to = {R.id.textItemMonth, R.id.textItemFinalCost};

        SimpleAdapter adapter = new SimpleAdapter(
                this, data, R.layout.list_item_bill, from, to);

        listViewBills.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBills(); // Refresh list when returning from detail view
    }
}