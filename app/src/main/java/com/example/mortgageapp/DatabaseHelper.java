package com.example.mortgageapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "mortgage_app.db";
    private static final int DATABASE_VERSION = 1;

    // Users Table
    public static final String TABLE_USERS = "users";
    public static final String COLUMN_USER_ID = "_id";
    public static final String COLUMN_USERNAME = "username";
    public static final String COLUMN_PASSWORD = "password";

    // Mortgage Options Table
    public static final String TABLE_MORTGAGE_OPTIONS = "mortgage_options";
    public static final String COLUMN_MORTGAGE_ID = "_id";
    public static final String COLUMN_MORTGAGE_USER_ID = "user_id";
    public static final String COLUMN_BORROW_AMOUNT = "borrow_amount";
    public static final String COLUMN_DEPOSIT_AMOUNT = "deposit_amount";
    public static final String COLUMN_MORTGAGE_YEARS = "mortgage_years";
    public static final String COLUMN_MONTHLY_PAYMENT = "monthly_payment";
    public static final String COLUMN_TOTAL_PAID = "total_paid";
    public static final String COLUMN_INTEREST_RATE_USED = "interest_rate_used";

    // Financial Profile Table
    public static final String TABLE_FINANCIAL_PROFILE = "financial_profile";
    public static final String COLUMN_FINANCIAL_ID = "_id";
    public static final String COLUMN_FINANCIAL_USER_ID = "user_id";
    public static final String COLUMN_MONTHLY_WAGE = "monthly_wage";
    public static final String COLUMN_FIXED_OUTGOINGS = "fixed_outgoings";
    public static final String COLUMN_RENTAL_COST = "rental_cost";
    public static final String COLUMN_WAGE_LEFT = "wage_left";
    public static final String COLUMN_DEFAULT_BORROW_AMOUNT = "default_borrow_amount";
    public static final String COLUMN_DEFAULT_DEPOSIT_AMOUNT = "default_deposit_amount";

    private static final String CREATE_TABLE_USERS = "CREATE TABLE " + TABLE_USERS + "("
            + COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_USERNAME + " TEXT UNIQUE,"
            + COLUMN_PASSWORD + " TEXT" + ")";

    private static final String CREATE_TABLE_MORTGAGE_OPTIONS = "CREATE TABLE " + TABLE_MORTGAGE_OPTIONS + "("
            + COLUMN_MORTGAGE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_MORTGAGE_USER_ID + " INTEGER,"
            + COLUMN_BORROW_AMOUNT + " REAL,"
            + COLUMN_DEPOSIT_AMOUNT + " REAL,"
            + COLUMN_MORTGAGE_YEARS + " INTEGER,"
            + COLUMN_MONTHLY_PAYMENT + " REAL,"
            + COLUMN_TOTAL_PAID + " REAL,"
            + COLUMN_INTEREST_RATE_USED + " REAL,"
            + "FOREIGN KEY(" + COLUMN_MORTGAGE_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_ID + ")" + ")";

    private static final String CREATE_TABLE_FINANCIAL_PROFILE = "CREATE TABLE " + TABLE_FINANCIAL_PROFILE + "("
            + COLUMN_FINANCIAL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_FINANCIAL_USER_ID + " INTEGER UNIQUE," // UNIQUE for one profile per user
            + COLUMN_MONTHLY_WAGE + " REAL,"
            + COLUMN_FIXED_OUTGOINGS + " REAL,"
            + COLUMN_RENTAL_COST + " REAL,"
            + COLUMN_WAGE_LEFT + " REAL,"
            + COLUMN_DEFAULT_BORROW_AMOUNT + " REAL,"
            + COLUMN_DEFAULT_DEPOSIT_AMOUNT + " REAL,"
            + "FOREIGN KEY(" + COLUMN_FINANCIAL_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_ID + ")" + ")";


    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_USERS);
        db.execSQL(CREATE_TABLE_MORTGAGE_OPTIONS);
        db.execSQL(CREATE_TABLE_FINANCIAL_PROFILE);

        // Pre-populate users
        insertUser(db, "customer1", "p455w0rd");
        insertUser(db, "customer2", "p455w0rd");
        insertUser(db, "customer3", "p455w0rd");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_FINANCIAL_PROFILE);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MORTGAGE_OPTIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    private long insertUser(SQLiteDatabase db, String username, String password) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_USERNAME, username);
        values.put(COLUMN_PASSWORD, password);
        return db.insert(TABLE_USERS, null, values);
    }

    public long registerUser(String username, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USERNAME, username);
        values.put(COLUMN_PASSWORD, password);
        long id = db.insert(TABLE_USERS, null, values);
        db.close();
        return id;
    }

    public long getUserId(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_USER_ID},
                COLUMN_USERNAME + "=?", new String[]{username}, null, null, null);
        long userId = -1;
        if (cursor.moveToFirst()) {
            userId = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_USER_ID));
        }
        cursor.close();
        db.close();
        return userId;
    }

    public boolean checkUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_USER_ID},
                COLUMN_USERNAME + "=? AND " + COLUMN_PASSWORD + "=?",
                new String[]{username, password}, null, null, null);
        int cursorCount = cursor.getCount();
        cursor.close();
        db.close();
        return cursorCount > 0;
    }

    public long addMortgageOption(long userId, double borrowAmount, double depositAmount,
                                  int mortgageYears, double monthlyPayment, double totalPaid,
                                  double interestRateUsed) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_MORTGAGE_USER_ID, userId);
        values.put(COLUMN_BORROW_AMOUNT, borrowAmount);
        values.put(COLUMN_DEPOSIT_AMOUNT, depositAmount);
        values.put(COLUMN_MORTGAGE_YEARS, mortgageYears);
        values.put(COLUMN_MONTHLY_PAYMENT, monthlyPayment);
        values.put(COLUMN_TOTAL_PAID, totalPaid);
        values.put(COLUMN_INTEREST_RATE_USED, interestRateUsed);
        long id = db.insert(TABLE_MORTGAGE_OPTIONS, null, values);
        db.close();
        return id;
    }

    public Cursor getMortgageOptionsForUser(long userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_MORTGAGE_OPTIONS, null,
                COLUMN_MORTGAGE_USER_ID + "=?", new String[]{String.valueOf(userId)},
                null, null, null);
    }

    public int deleteMortgageOption(long mortgageId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rowsAffected = db.delete(TABLE_MORTGAGE_OPTIONS, COLUMN_MORTGAGE_ID + " = ?",
                new String[]{String.valueOf(mortgageId)});
        db.close();
        return rowsAffected;
    }

    public long addOrUpdateFinancialProfile(long userId, double monthlyWage, double fixedOutgoings,
                                            double rentalCost, double wageLeft,
                                            double defaultBorrowAmount, double defaultDepositAmount) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_FINANCIAL_USER_ID, userId);
        values.put(COLUMN_MONTHLY_WAGE, monthlyWage);
        values.put(COLUMN_FIXED_OUTGOINGS, fixedOutgoings);
        values.put(COLUMN_RENTAL_COST, rentalCost);
        values.put(COLUMN_WAGE_LEFT, wageLeft);
        values.put(COLUMN_DEFAULT_BORROW_AMOUNT, defaultBorrowAmount);
        values.put(COLUMN_DEFAULT_DEPOSIT_AMOUNT, defaultDepositAmount);

        Cursor cursor = db.query(TABLE_FINANCIAL_PROFILE, new String[]{COLUMN_FINANCIAL_ID},
                COLUMN_FINANCIAL_USER_ID + "=?", new String[]{String.valueOf(userId)},
                null, null, null);

        long id;
        if (cursor.moveToFirst()) {
            id = db.update(TABLE_FINANCIAL_PROFILE, values, COLUMN_FINANCIAL_USER_ID + " = ?",
                    new String[]{String.valueOf(userId)});
        } else {
            id = db.insert(TABLE_FINANCIAL_PROFILE, null, values);
        }
        cursor.close();
        db.close();
        return id;
    }

    public Cursor getFinancialProfileForUser(long userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_FINANCIAL_PROFILE, null,
                COLUMN_FINANCIAL_USER_ID + "=?", new String[]{String.valueOf(userId)},
                null, null, null);
    }
}