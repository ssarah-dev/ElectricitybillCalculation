package com.example.electricitybill;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "ElectricityBillDB";
    private static final int DATABASE_VERSION = 1;

    // Table name
    public static final String TABLE_BILLS = "bills";

    // Column names
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_MONTH = "month";
    public static final String COLUMN_UNITS = "units";
    public static final String COLUMN_REBATE = "rebate";
    public static final String COLUMN_TOTAL_CHARGES = "total_charges";
    public static final String COLUMN_FINAL_COST = "final_cost";
    public static final String COLUMN_CREATED_DATE = "created_date";

    // Create table SQL
    private static final String CREATE_TABLE_BILLS =
            "CREATE TABLE " + TABLE_BILLS + "("
                    + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + COLUMN_MONTH + " TEXT,"
                    + COLUMN_UNITS + " REAL,"
                    + COLUMN_REBATE + " REAL,"
                    + COLUMN_TOTAL_CHARGES + " REAL,"
                    + COLUMN_FINAL_COST + " REAL,"
                    + COLUMN_CREATED_DATE + " TEXT"
                    + ")";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_BILLS);
        Log.d("DatabaseHelper", "Table created: " + TABLE_BILLS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BILLS);
        onCreate(db);
    }

    // Add a new bill
    public long addBill(Bill bill) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_MONTH, bill.getMonth());
        values.put(COLUMN_UNITS, bill.getUnitsUsed());
        values.put(COLUMN_REBATE, bill.getRebatePercentage());
        values.put(COLUMN_TOTAL_CHARGES, bill.getTotalCharges());
        values.put(COLUMN_FINAL_COST, bill.getFinalCost());

        // Set current date and time
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        String currentDateTime = dateFormat.format(new Date());
        values.put(COLUMN_CREATED_DATE, currentDateTime);

        long id = db.insert(TABLE_BILLS, null, values);
        db.close();

        Log.d("DatabaseHelper", "Bill added with ID: " + id);
        return id;
    }

    // Get all bills
    public List<Bill> getAllBills() {
        List<Bill> billList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_BILLS + " ORDER BY " + COLUMN_CREATED_DATE + " DESC";

        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = null;

        try {
            cursor = db.rawQuery(selectQuery, null);

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    Bill bill = new Bill();
                    bill.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                    bill.setMonth(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MONTH)));
                    bill.setUnitsUsed(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_UNITS)));
                    bill.setRebatePercentage(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_REBATE)));
                    bill.setTotalCharges(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_TOTAL_CHARGES)));
                    bill.setFinalCost(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_FINAL_COST)));
                    bill.setCreatedDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CREATED_DATE)));

                    billList.add(bill);
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error getting bills: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.close();
        }

        return billList;
    }

    // Get bill by ID
    public Bill getBill(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Bill bill = null;
        Cursor cursor = null;

        try {
            cursor = db.query(TABLE_BILLS,
                    new String[]{COLUMN_ID, COLUMN_MONTH, COLUMN_UNITS, COLUMN_REBATE, COLUMN_TOTAL_CHARGES, COLUMN_FINAL_COST, COLUMN_CREATED_DATE},
                    COLUMN_ID + "=?",
                    new String[]{String.valueOf(id)},
                    null, null, null, null);

            if (cursor != null && cursor.moveToFirst()) {
                bill = new Bill();
                bill.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                bill.setMonth(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MONTH)));
                bill.setUnitsUsed(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_UNITS)));
                bill.setRebatePercentage(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_REBATE)));
                bill.setTotalCharges(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_TOTAL_CHARGES)));
                bill.setFinalCost(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_FINAL_COST)));
                bill.setCreatedDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CREATED_DATE)));
            }
        } catch (Exception e) {
            Log.e("DatabaseHelper", "Error getting bill: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            db.close();
        }

        return bill;
    }

    // Delete all bills
    public void deleteAllBills() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_BILLS, null, null);
        db.close();
        Log.d("DatabaseHelper", "All bills deleted");
    }

    // Get bills count
    public int getBillsCount() {
        String countQuery = "SELECT * FROM " + TABLE_BILLS;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(countQuery, null);
        int count = cursor.getCount();
        cursor.close();
        db.close();
        return count;
    }
}
