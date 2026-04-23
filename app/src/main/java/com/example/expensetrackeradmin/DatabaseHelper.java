package com.example.expensetrackeradmin;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "Tracker.db";
    private static final int DATABASE_VERSION = 5;


    public static final String TABLE_PROJECTS = "projects";
    public static final String COL_ID = "id";
    public static final String COL_NAME = "name";
    public static final String COL_DESC = "description";
    public static final String COL_START = "start_date";
    public static final String COL_END = "end_date";
    public static final String COL_MANAGER = "manager";
    public static final String COL_STATUS = "status";
    public static final String COL_BUDGET = "budget";
    public static final String COL_SPECIAL = "special_req";
    public static final String COL_PRIORITY = "priority";

    // === CẤU TRÚC BẢNG EXPENSES ===
    public static final String TABLE_EXPENSES = "expenses";
    public static final String COL_EXP_ID = "exp_id";
    public static final String COL_EXP_TYPE = "type";
    public static final String COL_EXP_AMOUNT = "amount";
    public static final String COL_EXP_DATE = "date";
    public static final String COL_EXP_METHOD = "payment_method";
    public static final String COL_EXP_CLAIMANT = "claimant";
    public static final String COL_EXP_STATUS = "payment_status";
    public static final String COL_EXP_PROJECT_ID = "project_id";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Tạo bảng Project
        db.execSQL("CREATE TABLE " + TABLE_PROJECTS + " (" +
                COL_ID + " TEXT PRIMARY KEY, " +
                COL_NAME + " TEXT, " +
                COL_DESC + " TEXT, " +
                COL_START + " TEXT, " +
                COL_END + " TEXT, " +
                COL_MANAGER + " TEXT, " +
                COL_STATUS + " TEXT, " +
                COL_BUDGET + " TEXT, " +
                COL_SPECIAL + " TEXT, " +
                COL_PRIORITY + " TEXT)");


        db.execSQL("CREATE TABLE " + TABLE_EXPENSES + " (" +
                COL_EXP_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_EXP_TYPE + " TEXT, " +
                COL_EXP_AMOUNT + " REAL, " +
                COL_EXP_DATE + " TEXT, " +
                COL_EXP_METHOD + " TEXT, " +
                COL_EXP_CLAIMANT + " TEXT, " +
                COL_EXP_STATUS + " TEXT, " +
                COL_EXP_PROJECT_ID + " TEXT, " +
                "FOREIGN KEY(" + COL_EXP_PROJECT_ID + ") REFERENCES " + TABLE_PROJECTS + "(" + COL_ID + "))");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EXPENSES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PROJECTS);
        onCreate(db);
    }


    public long insertProject(String id, String name, String desc, String start, String end, String manager, String status, String budget, String special, String priority) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COL_ID, id); v.put(COL_NAME, name); v.put(COL_DESC, desc);
        v.put(COL_START, start); v.put(COL_END, end); v.put(COL_MANAGER, manager);
        v.put(COL_STATUS, status); v.put(COL_BUDGET, budget); v.put(COL_SPECIAL, special); v.put(COL_PRIORITY, priority);
        return db.insert(TABLE_PROJECTS, null, v);
    }

    public int updateProject(String id, String name, String desc, String start, String end, String manager, String status, String budget, String special, String priority) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COL_NAME, name); v.put(COL_DESC, desc); v.put(COL_START, start);
        v.put(COL_END, end); v.put(COL_MANAGER, manager); v.put(COL_STATUS, status);
        v.put(COL_BUDGET, budget); v.put(COL_SPECIAL, special); v.put(COL_PRIORITY, priority);
        return db.update(TABLE_PROJECTS, v, COL_ID + " = ?", new String[]{id});
    }

    public void deleteProject(String id) {
        SQLiteDatabase db = this.getWritableDatabase();

        db.delete(TABLE_EXPENSES, COL_EXP_PROJECT_ID + " = ?", new String[]{id});

        db.delete(TABLE_PROJECTS, COL_ID + " = ?", new String[]{id});
    }

    public Cursor getAllProjects() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_PROJECTS, null);
    }

    public Cursor searchProjects(String name) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_PROJECTS + " WHERE " + COL_NAME + " LIKE ?", new String[]{"%" + name + "%"});
    }


    public long insertExpense(String type, double amount, String date, String method, String claimant, String status, String pId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COL_EXP_TYPE, type); v.put(COL_EXP_AMOUNT, amount); v.put(COL_EXP_DATE, date);
        v.put(COL_EXP_METHOD, method); v.put(COL_EXP_CLAIMANT, claimant); v.put(COL_EXP_STATUS, status);
        v.put(COL_EXP_PROJECT_ID, pId);
        return db.insert(TABLE_EXPENSES, null, v);
    }

    public int updateExpense(int id, String type, double amount, String date, String method, String claimant, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COL_EXP_TYPE, type); v.put(COL_EXP_AMOUNT, amount); v.put(COL_EXP_DATE, date);
        v.put(COL_EXP_METHOD, method); v.put(COL_EXP_CLAIMANT, claimant); v.put(COL_EXP_STATUS, status);
        return db.update(TABLE_EXPENSES, v, COL_EXP_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public void deleteExpense(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_EXPENSES, COL_EXP_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public Cursor getExpensesByProject(String pId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_EXPENSES + " WHERE " + COL_EXP_PROJECT_ID + " = ?", new String[]{pId});
    }

    // 🟠 PHẦN 3: HÀM TỔNG HỢP CHO MỤC F (ADDITIONAL FEATURE)
    public double getTotalSpentByProject(String pId) {
        double total = 0;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(" + COL_EXP_AMOUNT + ") FROM " + TABLE_EXPENSES + " WHERE " + COL_EXP_PROJECT_ID + " = ?", new String[]{pId});
        if (cursor != null && cursor.moveToFirst()) {
            total = cursor.getDouble(0);
            cursor.close();
        }
        return total;
    }
}