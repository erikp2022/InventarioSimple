package com.uth.inventariosimple;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.RadioButton;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;
import com.uth.inventariosimple.dao.MovementDao;
import com.uth.inventariosimple.dao.ProductDao;
import com.uth.inventariosimple.model.Movement;
import com.uth.inventariosimple.model.Product;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MovementActivity extends AppCompatActivity {

    private AutoCompleteTextView spinnerProducts;
    private TextInputEditText etQty;
    private RadioButton rbEntry;
    private ProductDao productDao;
    private MovementDao movementDao;
    private List<Product> productList;
    private Product selectedProduct;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movement);

        MaterialToolbar toolbar = findViewById(R.id.toolbarMovement);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        productDao = new ProductDao(this);
        movementDao = new MovementDao(this);

        spinnerProducts = findViewById(R.id.spinnerProducts);
        etQty = findViewById(R.id.etQty);
        rbEntry = findViewById(R.id.rbEntry);

        loadProducts();

        findViewById(R.id.btnSaveMovement).setOnClickListener(v -> saveMovement());
    }

    private void loadProducts() {
        productList = productDao.getAll();
        String[] names = new String[productList.size()];
        for (int i = 0; i < productList.size(); i++) {
            names[i] = productList.get(i).getName();
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, names);
        spinnerProducts.setAdapter(adapter);

        spinnerProducts.setOnItemClickListener((parent, view, position, id) -> {
            selectedProduct = productList.get(position);
        });
    }

    private void saveMovement() {
        com.google.android.material.textfield.TextInputLayout tilProduct = findViewById(R.id.tilSelectProduct);
        com.google.android.material.textfield.TextInputLayout tilQty = findViewById(R.id.tilQty);

        if (selectedProduct == null) {
            tilProduct.setError("Seleccione un producto");
            return;
        } else {
            tilProduct.setError(null);
        }

        String qtyStr = etQty.getText().toString().trim();
        if (qtyStr.isEmpty()) {
            tilQty.setError("Ingrese una cantidad");
            return;
        } else {
            tilQty.setError(null);
        }

        int qty = Integer.parseInt(qtyStr);
        String type = rbEntry.isChecked() ? "ENTRY" : "EXIT";

        // Validar stock antes de permitir la salida
        if ("EXIT".equals(type) && qty > selectedProduct.getStock()) {
            tilQty.setError("Stock insuficiente (Max: " + selectedProduct.getStock() + ")");
            return;
        }

        String date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());

        Movement movement = new Movement(selectedProduct.getId(), qty, type, date);
        long id = movementDao.insert(movement);

        if (id > 0) {
            Toast.makeText(this, "Movimiento registrado con éxito", Toast.LENGTH_SHORT).show();
            finish();
        } else if (id == -2) {
            Toast.makeText(this, "Error: Stock insuficiente", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Error al registrar movimiento", Toast.LENGTH_SHORT).show();
        }
    }
}
