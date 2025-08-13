package com.example.mortgageapp;

import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class FinancialDataActivity extends AppCompatActivity {

    private EditText etMonthlyWage, etFixedOutgoings, etRentalCost, etWageLeft,
            etDefaultBorrowAmount, etDefaultDepositAmount;
    private Button btnSaveFinancialData;

    private DatabaseHelper dbHelper;
    private SharedPreferences sharedPreferences;
    private long currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_financial_data);

        dbHelper = new DatabaseHelper(this);
        sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        currentUserId = sharedPreferences.getLong(LoginActivity.PREF_USER_ID, -1);

        if (currentUserId == -1) {
            Toast.makeText(this, "User not logged in.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        loadFinancialData(); // Load existing data if any
    }

    private void initViews() {
        etMonthlyWage = findViewById(R.id.et_monthly_wage);
        etFixedOutgoings = findViewById(R.id.et_fixed_outgoings);
        etRentalCost = findViewById(R.id.et_rental_cost);
        etWageLeft = findViewById(R.id.et_wage_left);
        etDefaultBorrowAmount = findViewById(R.id.et_default_borrow_amount);
        etDefaultDepositAmount = findViewById(R.id.et_default_deposit_amount);
        btnSaveFinancialData = findViewById(R.id.btn_save_financial_data);

        btnSaveFinancialData.setOnClickListener(v -> saveFinancialData());
    }

    private void loadFinancialData() {
        Cursor cursor = dbHelper.getFinancialProfileForUser(currentUserId);
        if (cursor != null && cursor.moveToFirst()) {
            etMonthlyWage.setText(String.valueOf(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_MONTHLY_WAGE))));
            etFixedOutgoings.setText(String.valueOf(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_FIXED_OUTGOINGS))));
            etRentalCost.setText(String.valueOf(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_RENTAL_COST))));
            etWageLeft.setText(String.valueOf(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_WAGE_LEFT))));
            etDefaultBorrowAmount.setText(String.valueOf(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DEFAULT_BORROW_AMOUNT))));
            etDefaultDepositAmount.setText(String.valueOf(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DEFAULT_DEPOSIT_AMOUNT))));
            cursor.close();
        }
    }

    private void saveFinancialData() {
        try {
            double monthlyWage = Double.parseDouble(etMonthlyWage.getText().toString());
            double fixedOutgoings = Double.parseDouble(etFixedOutgoings.getText().toString());
            double rentalCost = Double.parseDouble(etRentalCost.getText().toString());
            double wageLeft = Double.parseDouble(etWageLeft.getText().toString());
            double defaultBorrow = Double.parseDouble(etDefaultBorrowAmount.getText().toString());
            double defaultDeposit = Double.parseDouble(etDefaultDepositAmount.getText().toString());

            if (defaultBorrow < 50000 || defaultBorrow > 800000) {
                Toast.makeText(this, "Default borrow amount must be between £50,000 and £800,000.", Toast.LENGTH_LONG).show();
                return;
            }
            if (defaultDeposit < 5000 || defaultDeposit > 300000) {
                Toast.makeText(this, "Default deposit amount must be between £5,000 and £300,000.", Toast.LENGTH_LONG).show();
                return;
            }


            long id = dbHelper.addOrUpdateFinancialProfile(currentUserId, monthlyWage, fixedOutgoings,
                    rentalCost, wageLeft, defaultBorrow, defaultDeposit);

            if (id != -1) {
                Toast.makeText(this, "Financial data saved successfully!", Toast.LENGTH_SHORT).show();
                finish(); // Go back to HomeActivity
            } else {
                Toast.makeText(this, "Failed to save financial data.", Toast.LENGTH_SHORT).show();
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numbers for all fields.", Toast.LENGTH_SHORT).show();
        }
    }
}