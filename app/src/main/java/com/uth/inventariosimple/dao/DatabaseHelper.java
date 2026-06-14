package com.uth.inventariosimple.dao;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "inventory.db";
    private static final int DATABASE_VERSION = 1;

    // Table Products
    public static final String TABLE_PRODUCTS = "products";
    public static final String COLUMN_PRODUCT_ID = "id";
    public static final String COLUMN_PRODUCT_NAME = "name";
    public static final String COLUMN_PRODUCT_PRICE = "price";
    public static final String COLUMN_PRODUCT_STOCK = "stock";
    public static final String COLUMN_PRODUCT_BARCODE = "barcode";
    public static final String COLUMN_PRODUCT_MIN_STOCK = "min_stock";

    // Table Movements
    public static final String TABLE_MOVEMENTS = "movements";
    public static final String COLUMN_MOVEMENT_ID = "id";
    public static final String COLUMN_MOVEMENT_PRODUCT_ID = "product_id";
    public static final String COLUMN_MOVEMENT_QTY = "qty";
    public static final String COLUMN_MOVEMENT_TYPE = "type";
    public static final String COLUMN_MOVEMENT_DATE = "date";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createProductsTable = "CREATE TABLE " + TABLE_PRODUCTS + "("
                + COLUMN_PRODUCT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_PRODUCT_NAME + " TEXT,"
                + COLUMN_PRODUCT_PRICE + " REAL,"
                + COLUMN_PRODUCT_STOCK + " INTEGER,"
                + COLUMN_PRODUCT_BARCODE + " TEXT,"
                + COLUMN_PRODUCT_MIN_STOCK + " INTEGER" + ")";

        String createMovementsTable = "CREATE TABLE " + TABLE_MOVEMENTS + "("
                + COLUMN_MOVEMENT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_MOVEMENT_PRODUCT_ID + " INTEGER,"
                + COLUMN_MOVEMENT_QTY + " INTEGER,"
                + COLUMN_MOVEMENT_TYPE + " TEXT,"
                + COLUMN_MOVEMENT_DATE + " TEXT,"
                + "FOREIGN KEY(" + COLUMN_MOVEMENT_PRODUCT_ID + ") REFERENCES " + TABLE_PRODUCTS + "(" + COLUMN_PRODUCT_ID + "))";

        db.execSQL(createProductsTable);
        db.execSQL(createMovementsTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRODUCTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MOVEMENTS);
        onCreate(db);
    }
}
