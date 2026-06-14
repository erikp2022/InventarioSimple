package com.uth.inventariosimple.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import com.uth.inventariosimple.model.Movement;
import com.uth.inventariosimple.model.Product;

public class MovementDao {
    private DatabaseHelper dbHelper;
    private Context context;

    public MovementDao(Context context) {
        this.context = context;
        this.dbHelper = new DatabaseHelper(context);
    }

    public long insert(Movement movement) {
        ProductDao productDao = new ProductDao(context);
        Product product = productDao.getById(movement.getProductId());

        if (product == null) return -1;

        // Validar stock si es salida
        if ("EXIT".equals(movement.getType()) && movement.getQty() > product.getStock()) {
            return -2; // Código especial para stock insuficiente
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_MOVEMENT_PRODUCT_ID, movement.getProductId());
        values.put(DatabaseHelper.COLUMN_MOVEMENT_QTY, movement.getQty());
        values.put(DatabaseHelper.COLUMN_MOVEMENT_TYPE, movement.getType());
        values.put(DatabaseHelper.COLUMN_MOVEMENT_DATE, movement.getDate());

        long result = db.insert(DatabaseHelper.TABLE_MOVEMENTS, null, values);

        if (result != -1) {
            if ("ENTRY".equals(movement.getType())) {
                product.setStock(product.getStock() + movement.getQty());
            } else if ("EXIT".equals(movement.getType())) {
                product.setStock(product.getStock() - movement.getQty());
            }
            productDao.update(product);
        }
        return result;
    }
}
