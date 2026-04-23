package com.example.courseworkexpensetracker;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class ExpenseDatabaseHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "project_tracker.db";
    private static final int DB_VERSION = 5; // Unified Version
    public static final String TABLE_EXPENSES = "expenses";

    public static final String COL_ID = "_id";
    public static final String COL_EXPENSE_ID = "expense_id";
    public static final String COL_PROJECT_ID = "project_id";
    public static final String COL_DATE = "expense_date";
    public static final String COL_AMOUNT = "amount";
    public static final String COL_CURRENCY = "currency";
    public static final String COL_TYPE = "expense_type";
    public static final String COL_PAYMENT = "payment_method";
    public static final String COL_CLAIMANT = "claimant";
    public static final String COL_STATUS = "payment_status";
    public static final String COL_DESC = "description";
    public static final String COL_LOCATION = "location";
    public static final String COL_IMAGE_PATH = "image_path";

    private static final String CREATE_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_EXPENSES + " (" +
            COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COL_EXPENSE_ID + " TEXT NOT NULL, " +
            COL_PROJECT_ID + " TEXT NOT NULL, " +
            COL_DATE + " TEXT NOT NULL, " +
            COL_AMOUNT + " REAL NOT NULL, " +
            COL_CURRENCY + " TEXT NOT NULL, " +
            COL_TYPE + " TEXT NOT NULL, " +
            COL_PAYMENT + " TEXT NOT NULL, " +
            COL_CLAIMANT + " TEXT NOT NULL, " +
            COL_STATUS + " TEXT NOT NULL, " +
            COL_DESC + " TEXT, " +
            COL_LOCATION + " TEXT, " +
            COL_IMAGE_PATH + " TEXT, " +
            "UNIQUE(" + COL_EXPENSE_ID + ", " + COL_PROJECT_ID + ") ON CONFLICT REPLACE)";

    public ExpenseDatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override public void onCreate(SQLiteDatabase db) { 
        db.execSQL(CREATE_TABLE); 
    }

    @Override public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        // Safe upgrade: ensure table exists without dropping it
        db.execSQL(CREATE_TABLE);
    }

    @Override public void onDowngrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Prevent data loss on accidental downgrades
    }

    private void ensureTableExists() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL(CREATE_TABLE);
    }

    public long insertExpense(Expense e) {
        ensureTableExists();
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COL_EXPENSE_ID, e.getExpenseId()); v.put(COL_PROJECT_ID, e.getProjectId());
        v.put(COL_DATE, e.getDate()); v.put(COL_AMOUNT, e.getAmount());
        v.put(COL_CURRENCY, e.getCurrency()); v.put(COL_TYPE, e.getExpenseType());
        v.put(COL_PAYMENT, e.getPaymentMethod()); v.put(COL_CLAIMANT, e.getClaimant());
        v.put(COL_STATUS, e.getPaymentStatus()); v.put(COL_DESC, e.getDescription());
        v.put(COL_LOCATION, e.getLocation());
        v.put(COL_IMAGE_PATH, e.getImagePath());
        return db.insertWithOnConflict(TABLE_EXPENSES, null, v, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public List<Expense> getExpensesByProject(String projectId) {
        ensureTableExists();
        List<Expense> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.query(TABLE_EXPENSES, null, COL_PROJECT_ID + "=?", new String[]{projectId}, null, null, COL_DATE + " DESC");
        if (c != null && c.moveToFirst()) {
            do {
                Expense e = new Expense();
                e.setExpenseId(c.getString(c.getColumnIndexOrThrow(COL_EXPENSE_ID)));
                e.setProjectId(c.getString(c.getColumnIndexOrThrow(COL_PROJECT_ID)));
                e.setDate(c.getString(c.getColumnIndexOrThrow(COL_DATE)));
                e.setAmount(c.getDouble(c.getColumnIndexOrThrow(COL_AMOUNT)));
                e.setCurrency(c.getString(c.getColumnIndexOrThrow(COL_CURRENCY)));
                e.setExpenseType(c.getString(c.getColumnIndexOrThrow(COL_TYPE)));
                e.setPaymentMethod(c.getString(c.getColumnIndexOrThrow(COL_PAYMENT)));
                e.setClaimant(c.getString(c.getColumnIndexOrThrow(COL_CLAIMANT)));
                e.setPaymentStatus(c.getString(c.getColumnIndexOrThrow(COL_STATUS)));
                e.setDescription(c.getString(c.getColumnIndexOrThrow(COL_DESC)));
                e.setLocation(c.getString(c.getColumnIndexOrThrow(COL_LOCATION)));
                e.setImagePath(c.getString(c.getColumnIndexOrThrow(COL_IMAGE_PATH)));
                list.add(e);
            } while (c.moveToNext());
            c.close();
        }
        return list;
    }

    public int updateExpense(Expense e) {
        ensureTableExists();
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COL_DATE, e.getDate()); v.put(COL_AMOUNT, e.getAmount());
        v.put(COL_CURRENCY, e.getCurrency()); v.put(COL_TYPE, e.getExpenseType());
        v.put(COL_PAYMENT, e.getPaymentMethod()); v.put(COL_CLAIMANT, e.getClaimant());
        v.put(COL_STATUS, e.getPaymentStatus()); v.put(COL_DESC, e.getDescription());
        v.put(COL_LOCATION, e.getLocation());
        v.put(COL_IMAGE_PATH, e.getImagePath());
        return db.update(TABLE_EXPENSES, v, COL_EXPENSE_ID + "=? AND " + COL_PROJECT_ID + "=?", 
                         new String[]{e.getExpenseId(), e.getProjectId()});
    }

    public void deleteExpense(String expenseId, String projectId) {
        ensureTableExists();
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_EXPENSES, COL_EXPENSE_ID + "=? AND " + COL_PROJECT_ID + "=?", new String[]{expenseId, projectId});
    }
}