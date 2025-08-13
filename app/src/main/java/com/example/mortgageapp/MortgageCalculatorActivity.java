package com.example.mortgageapp;

import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.NumberFormat;
import java.util.Locale;

public class MortgageCalculatorActivity extends AppCompatActivity {

    private SeekBar sbBorrowAmount, sbDepositAmount, sbMortgageYears;
    private TextView tvBorrowLabel, tvDepositLabel, tvYearsLabel,
            tvCurrentInterestRate, tvMonthlyPayment, tvTotalPaid, tvMonthlyPaymentCapExplanation;
    private Button btnAddMortgageOptionToDb;

    private DatabaseHelper dbHelper;
    private SharedPreferences sharedPreferences;
    private long currentUserId;

    private double currentBorrowAmount = 50000;
    private double currentDepositAmount = 5000;
    private int currentMortgageYears = 5;
    private double currentInterestRate = 3.0;
    private double monthlyPaymentCap = -1; // -1 indicates no cap

    private NumberFormat currencyFormat;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mortgage_calculator);

        dbHelper = new DatabaseHelper(this);
        sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        currentUserId = sharedPreferences.getLong(LoginActivity.PREF_USER_ID, -1);

        currencyFormat = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("en-IN"));
        currencyFormat.setMaximumFractionDigits(0);

        initViews();
        setupSeekBars();
        loadFinancialProfileDefaults();
        calculateMortgage();
    }

    private void initViews() {
        sbBorrowAmount = findViewById(R.id.sb_borrow_amount);
        sbDepositAmount = findViewById(R.id.sb_deposit_amount);
        sbMortgageYears = findViewById(R.id.sb_mortgage_years);

        tvBorrowLabel = findViewById(R.id.tv_borrow_label);
        tvDepositLabel = findViewById(R.id.tv_deposit_label);
        tvYearsLabel = findViewById(R.id.tv_years_label);
        tvCurrentInterestRate = findViewById(R.id.tv_current_interest_rate);
        tvMonthlyPayment = findViewById(R.id.tv_monthly_payment);
        tvTotalPaid = findViewById(R.id.tv_total_paid);
        tvMonthlyPaymentCapExplanation = findViewById(R.id.tv_monthly_payment_cap_explanation);

        btnAddMortgageOptionToDb = findViewById(R.id.btn_add_mortgage_option_to_db);

        btnAddMortgageOptionToDb.setOnClickListener(v -> saveMortgageOption());
    }

    private void setupSeekBars() {

        sbBorrowAmount.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                currentBorrowAmount = (progress * 1000) + 50000;
                tvBorrowLabel.setText(String.format("Amount to Borrow: %s", currencyFormat.format(currentBorrowAmount)));
                calculateMortgage();
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });


        sbDepositAmount.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                currentDepositAmount = (progress * 1000) + 5000;
                tvDepositLabel.setText(String.format("Deposit Amount: %s", currencyFormat.format(currentDepositAmount)));
                calculateMortgage();
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });


        sbMortgageYears.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                currentMortgageYears = progress + 5; // Start at 5
                tvYearsLabel.setText(String.format("Mortgage Duration (Years): %d", currentMortgageYears));
                calculateMortgage();
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });


        sbBorrowAmount.setProgress((int) (currentBorrowAmount - 50000) / 1000);
        sbDepositAmount.setProgress((int) (currentDepositAmount - 5000) / 1000);
        sbMortgageYears.setProgress(currentMortgageYears - 5);
    }

    private void loadFinancialProfileDefaults() {
        Cursor cursor = dbHelper.getFinancialProfileForUser(currentUserId);
        if (cursor != null && cursor.moveToFirst()) {
            double defaultBorrow = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DEFAULT_BORROW_AMOUNT));
            double defaultDeposit = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DEFAULT_DEPOSIT_AMOUNT));
            double monthlyWage = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_MONTHLY_WAGE));
            double fixedOutgoings = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_FIXED_OUTGOINGS));
            double rentalCost = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_RENTAL_COST));
            double wageLeft = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_WAGE_LEFT));

            currentBorrowAmount = defaultBorrow;
            currentDepositAmount = defaultDeposit;

            sbBorrowAmount.setProgress((int) (currentBorrowAmount - 50000) / 1000);
            sbDepositAmount.setProgress((int) (currentDepositAmount - 5000) / 1000);

            // Calculate monthly payment cap
            // Formula: (Monthly Wage - Fixed Outgoings - Current Rental Cost) + Wage Left
            monthlyPaymentCap = (monthlyWage - fixedOutgoings - rentalCost) + wageLeft;
            tvMonthlyPaymentCapExplanation.setVisibility(View.VISIBLE);
            tvMonthlyPaymentCapExplanation.setText(String.format(
                    "Monthly payment cap based on your financial data: You can afford up to %s/month. " +
                            "(Calculated as (Monthly Wage - Fixed Outgoings - Current Rent) + Wage Left)",
                    currencyFormat.format(monthlyPaymentCap)));

            cursor.close();
        } else {
            tvMonthlyPaymentCapExplanation.setVisibility(View.GONE);
            monthlyPaymentCap = -1; // No cap if no financial data
        }
    }


    private void calculateMortgage() {
        if (currentBorrowAmount == 0 || currentMortgageYears == 0) {
            tvMonthlyPayment.setText("Monthly Payment: £0.00");
            tvTotalPaid.setText("Total Amount Paid: £0.00");
            return;
        }

        double principal = currentBorrowAmount;
        double depositPercentage = (currentDepositAmount / (principal + currentDepositAmount)) * 100;

        // Dynamic Interest Rates
        if (depositPercentage < 5) {
            // under 5% deposits are not permitted. - Handle this as an invalid state or block saving
            currentInterestRate = 0; // Effectively no calculation, or show error
            Toast.makeText(this, "Deposit under 5% is not permitted.", Toast.LENGTH_SHORT).show();
            tvMonthlyPayment.setText("Monthly Payment: N/A (Deposit too low)");
            tvTotalPaid.setText("Total Amount Paid: N/A (Deposit too low)");
            tvCurrentInterestRate.setText("Applicable Interest Rate: N/A (Deposit < 5%)");
            return;
        } else if (depositPercentage >= 5 && depositPercentage <= 9) {
            currentInterestRate = 6.0;
        } else if (depositPercentage > 9 && depositPercentage <= 20) {
            currentInterestRate = 4.0;
        } else if (depositPercentage > 20 && depositPercentage <= 30) {
            currentInterestRate = 3.0;
        } else { // 31%+
            currentInterestRate = 2.3;
        }

        tvCurrentInterestRate.setText(String.format("Applicable Interest Rate: %.2f%%", currentInterestRate));

        double monthlyInterestRate = (currentInterestRate / 100) / 12;
        int numberOfPayments = currentMortgageYears * 12;

        double monthlyPayment;
        double totalPaid;

        if (monthlyInterestRate == 0) {
            monthlyPayment = principal / numberOfPayments;
            totalPaid = principal;
        } else {

            monthlyPayment = principal * (monthlyInterestRate * Math.pow(1 + monthlyInterestRate, numberOfPayments))
                    / (Math.pow(1 + monthlyInterestRate, numberOfPayments) - 1);
            totalPaid = monthlyPayment * numberOfPayments;
        }


        if (monthlyPaymentCap != -1 && monthlyPayment > monthlyPaymentCap) {
            tvMonthlyPayment.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
            tvMonthlyPayment.setText(String.format("Monthly Payment: %s (Exceeds Cap of %s)",
                    currencyFormat.format(monthlyPayment), currencyFormat.format(monthlyPaymentCap)));
        } else {
            tvMonthlyPayment.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
            tvMonthlyPayment.setText(String.format("Monthly Payment: %s", currencyFormat.format(monthlyPayment)));
        }

        tvTotalPaid.setText(String.format("Total Amount Paid: %s", currencyFormat.format(totalPaid)));
    }

    private void saveMortgageOption() {
        double depositPercentage = (currentDepositAmount / (currentBorrowAmount + currentDepositAmount)) * 100;

        if (depositPercentage < 5) {
            Toast.makeText(this, "Cannot save: Deposit under 5% is not permitted.", Toast.LENGTH_LONG).show();
            return;
        }
        if (monthlyPaymentCap != -1 && calculateMonthlyPaymentWithoutCap() > monthlyPaymentCap) {
            Toast.makeText(this, "Cannot save: Monthly payment exceeds your affordable cap. Please adjust values.", Toast.LENGTH_LONG).show();
            return;
        }


        calculateMortgage();

        double monthlyPayment = calculateMonthlyPaymentWithoutCap();

        long id = dbHelper.addMortgageOption(currentUserId, currentBorrowAmount, currentDepositAmount,
                currentMortgageYears, monthlyPayment, monthlyPayment * (currentMortgageYears * 12),
                currentInterestRate);

        if (id != -1) {
            Toast.makeText(this, "Mortgage option saved successfully!", Toast.LENGTH_SHORT).show();
            finish(); // Go back to HomeActivity
        } else {
            Toast.makeText(this, "Failed to save mortgage option.", Toast.LENGTH_SHORT).show();
        }
    }

    private double calculateMonthlyPaymentWithoutCap() {
        double principal = currentBorrowAmount;
        double monthlyInterestRate = (currentInterestRate / 100) / 12;
        int numberOfPayments = currentMortgageYears * 12;

        if (monthlyInterestRate == 0) {
            return principal / numberOfPayments;
        } else {
            return principal * (monthlyInterestRate * Math.pow(1 + monthlyInterestRate, numberOfPayments))
                    / (Math.pow(1 + monthlyInterestRate, numberOfPayments) - 1);
        }
    }
}