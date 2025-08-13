package com.example.mortgageapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.Toolbar;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class HomeActivity extends AppCompatActivity implements MortgageOptionAdapter.OnItemDeleteListener {

    private TextView tvWelcomeMessage;
    private Button btnAddMortgageOption, btnFinancialData;
    private RecyclerView rvMortgageOptions;
    private MortgageOptionAdapter mortgageOptionAdapter;
    private List<MortgageOption> mortgageOptionsList;
    private DatabaseHelper dbHelper;
    private SharedPreferences sharedPreferences;
    private long currentUserId;
    private String currentUsername;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        dbHelper = new DatabaseHelper(this);
        sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        currentUserId = sharedPreferences.getLong(LoginActivity.PREF_USER_ID, -1);
        currentUsername = sharedPreferences.getString(LoginActivity.PREF_USERNAME, "Guest");


        if (currentUserId == -1) {
            Toast.makeText(this, "User not logged in.", Toast.LENGTH_SHORT).show();
            finish(); // Go back to login
            return;
        }

        tvWelcomeMessage = findViewById(R.id.tv_welcome_message);
        btnAddMortgageOption = findViewById(R.id.btn_add_mortgage_option);
        btnFinancialData = findViewById(R.id.btn_financial_data);
        rvMortgageOptions = findViewById(R.id.rv_mortgage_options);

        tvWelcomeMessage.setText(String.format("Welcome, %s!", currentUsername));

        mortgageOptionsList = new ArrayList<>();
        mortgageOptionAdapter = new MortgageOptionAdapter(mortgageOptionsList, this);
        rvMortgageOptions.setLayoutManager(new LinearLayoutManager(this));
        rvMortgageOptions.setAdapter(mortgageOptionAdapter);

        btnAddMortgageOption.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, MortgageCalculatorActivity.class);
            startActivity(intent);
        });

        btnFinancialData.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, FinancialDataActivity.class);
            startActivity(intent);
        });

        loadMortgageOptions();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadMortgageOptions();
    }

    private void loadMortgageOptions() {
        mortgageOptionsList.clear();
        Cursor cursor = dbHelper.getMortgageOptionsForUser(currentUserId);
        if (cursor != null && cursor.moveToFirst()) {
            do {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_MORTGAGE_ID));
                long userId = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_MORTGAGE_USER_ID));
                double borrowAmount = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_BORROW_AMOUNT));
                double depositAmount = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DEPOSIT_AMOUNT));
                int mortgageYears = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_MORTGAGE_YEARS));
                double monthlyPayment = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_MONTHLY_PAYMENT));
                double totalPaid = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TOTAL_PAID));
                double interestRateUsed = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_INTEREST_RATE_USED));

                mortgageOptionsList.add(new MortgageOption(id, userId, borrowAmount, depositAmount,
                        mortgageYears, monthlyPayment, totalPaid, interestRateUsed));
            } while (cursor.moveToNext());
            cursor.close();
        }
        mortgageOptionAdapter.setMortgageOptions(mortgageOptionsList); // Update adapter with new data
        if (mortgageOptionsList.isEmpty()) {
            Toast.makeText(this, "No mortgage options added yet. Click 'Add New Mortgage Option'!", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onDeleteClick(long mortgageId, int position) {
        int rowsAffected = dbHelper.deleteMortgageOption(mortgageId);
        if (rowsAffected > 0) {
            mortgageOptionsList.remove(position);
            mortgageOptionAdapter.notifyItemRemoved(position);
            Toast.makeText(this, "Mortgage option deleted.", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Failed to delete mortgage option.", Toast.LENGTH_SHORT).show();
        }
    }
}