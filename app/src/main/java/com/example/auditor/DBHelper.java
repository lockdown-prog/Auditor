package com.example.auditor;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

import com.google.android.material.button.MaterialButton;

public class DBHelper extends SQLiteOpenHelper {
    static final String dbName = "Auditor";
    static final int dbVersion = 1;
    public DBHelper(@Nullable Context context, @Nullable String name, @Nullable SQLiteDatabase.CursorFactory factory, int version) {
        super(context, dbName, factory, dbVersion);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        //Create Table for Stock Items
        String query = "CREATE TABLE stock_items(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "product_name TEXT," +
                "units_per_bale INTEGER," +
                "number_of_bales INTEGER," +
                "loose_units INTEGER," +
                "cost_per_unit REAL," +
                "unit_selling_price REAL," +
                "bale_selling_price REAL," +
                "wholesale_price REAL);";
        db.execSQL(query);

        //Create Table for Sold Items
        String createTable = "CREATE TABLE sold_stock(" +
                "product_name TEXT," +
                "quantity TEXT," +
                "date_sold TEXT," +
                "time TEXT);";

        db.execSQL(createTable);

        String query3 = "INSERT INTO sold_stock VALUES('Salad', '3b', '2026-03-15');";
    }

    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int i, int i1) {

    }

    public Cursor dataRetrival(SQLiteDatabase db){
        String query = "SELECT * FROM stock_items";
        return db.rawQuery(query, null);
    }

    public Cursor totalBales(SQLiteDatabase db){
        String query = "SELECT SUM(number_of_bales) AS total_bales FROM stock_items; ";
        return db.rawQuery(query, null);
    }

    public Cursor looseUnitsTotal(SQLiteDatabase db){
        String query = "SELECT SUM(loose_units) AS total_units FROM stock_items; ";
        return db.rawQuery(query, null);
    }

    public Cursor inventoryTotal(SQLiteDatabase db){
        String query = "SELECT SUM((number_of_bales * wholesale_price) + (loose_units * unit_selling_price)) AS inventory_total FROM stock_items; ";
        return db.rawQuery(query, null);
    }

    public int recordDelete(SQLiteDatabase db, String pName, int unitsPerBale){
        String whereClause = "product_name = ? AND units_per_bale = ?";
        String[] whereArgs = new String[]{pName, String.valueOf(unitsPerBale)};
        return db.delete("stock_items", whereClause, whereArgs);
    }

    public boolean addBales(String productName, int unitsPerBale, int balesToAdd) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("number_of_bales", balesToAdd);

        String whereClause = "product_name = ? AND units_per_bale = ?";
        String[] whereArgs = new String[]{productName, String.valueOf(unitsPerBale)};

        int rowsAffected = db.update("stock_items", values, whereClause, whereArgs);
        //db.close();
        return rowsAffected > 0;
    }

    public boolean sellBales(String productName, int unitsPerBale, int balesToSell) {
        SQLiteDatabase db = this.getWritableDatabase();

        // First get current bales
        Cursor cursor = db.rawQuery(
                "SELECT number_of_bales FROM stock_items WHERE product_name = ? AND units_per_bale = ?",
                new String[]{productName, String.valueOf(unitsPerBale)}
        );

        boolean success = false;
        if (cursor.moveToFirst()) {
            int currentBales = cursor.getInt(0);
            int newBales = currentBales - balesToSell;

            if (newBales >= 0) {
                ContentValues values = new ContentValues();
                values.put("number_of_bales", newBales);

                String whereClause = "product_name = ? AND units_per_bale = ?";
                String[] whereArgs = new String[]{productName, String.valueOf(unitsPerBale)};

                int rowsAffected = db.update("stock_items", values, whereClause, whereArgs);
                success = rowsAffected > 0;
            }
        }
        cursor.close();
        //db.close();
        return success;
    }

    public boolean sellUnits(String productName, int unitsPerBale, int unitsToSell) {
        SQLiteDatabase db = this.getWritableDatabase();

        // First get current loose units
        Cursor cursor = db.rawQuery(
                "SELECT loose_units FROM stock_items WHERE product_name = ? AND units_per_bale = ?",
                new String[]{productName, String.valueOf(unitsPerBale)}
        );

        boolean success = false;
        if (cursor.moveToFirst()) {
            int currentUnits = cursor.getInt(0);
            int newUnits = currentUnits - unitsToSell;

            if (newUnits >= 0) {
                ContentValues values = new ContentValues();
                values.put("loose_units", newUnits);

                String whereClause = "product_name = ? AND units_per_bale = ?";
                String[] whereArgs = new String[]{productName, String.valueOf(unitsPerBale)};

                int rowsAffected = db.update("stock_items", values, whereClause, whereArgs);
                success = rowsAffected > 0;
            }
        }
        cursor.close();
        //db.close();
        return success;
    }

    public Cursor soldStock(SQLiteDatabase db){
        String query = "SELECT * FROM sold_stock LIMIT 250";
        return db.rawQuery(query, null);
    }

    public int soldItemDelete(SQLiteDatabase db, String pName, String unitsPerBale, String time){
        String whereClause = "product_name = ? AND quantity = ? AND time = ?";
        String[] whereArgs = new String[]{pName, String.valueOf(unitsPerBale), time};
        return db.delete("sold_stock", whereClause, whereArgs);
    }
}
