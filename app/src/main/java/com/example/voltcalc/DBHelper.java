package com.example.voltcalc;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "voltcalc.db";
    private static final int DATABASE_VERSION = 1;
    private static final String TABLE_BILLS = "bills";

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE " + TABLE_BILLS + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "month TEXT, "
                + "units INTEGER, "
                + "total REAL, "
                + "rebate REAL, "
                + "final_cost REAL)";
        db.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BILLS);
        onCreate(db);
    }

    private ContentValues getContentValues(Bill bill) {
        ContentValues values = new ContentValues();
        values.put("month", bill.month);
        values.put("units", bill.units);
        values.put("total", bill.total);
        values.put("rebate", bill.rebate);
        values.put("final_cost", bill.finalCost);
        return values;
    }

    public void insert(Bill bill) {
        SQLiteDatabase db = getWritableDatabase();
        db.insert(TABLE_BILLS, null, getContentValues(bill));
    }

    public int update(Bill bill) {
        SQLiteDatabase db = getWritableDatabase();
        String[] whereArgs = new String[]{String.valueOf(bill.id)};
        return db.update(TABLE_BILLS, getContentValues(bill), "id=?", whereArgs);
    }

    public void delete(int id) {
        SQLiteDatabase db = getWritableDatabase();
        String[] whereArgs = new String[]{String.valueOf(id)};
        db.delete(TABLE_BILLS, "id=?", whereArgs);
    }

    private Bill readBill(Cursor cursor) {
        Bill bill = new Bill();
        bill.id = cursor.getInt(0);
        bill.month = cursor.getString(1);
        bill.units = cursor.getInt(2);
        bill.total = cursor.getDouble(3);
        bill.rebate = cursor.getDouble(4);
        bill.finalCost = cursor.getDouble(5);
        return bill;
    }

    public List<Bill> getAll() {
        List<Bill> list = new ArrayList<Bill>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_BILLS + " ORDER BY id DESC", null);

        while (cursor.moveToNext()) {
            list.add(readBill(cursor));
        }

        cursor.close();
        return list;
    }

    public Bill get(int id) {
        SQLiteDatabase db = getReadableDatabase();
        String[] selectionArgs = new String[]{String.valueOf(id)};
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_BILLS + " WHERE id=?", selectionArgs);

        Bill bill = null;
        if (cursor.moveToFirst()) {
            bill = readBill(cursor);
        }

        cursor.close();
        return bill;
    }
}