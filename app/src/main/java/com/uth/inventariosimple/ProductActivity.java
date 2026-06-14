package com.uth.inventariosimple;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.appbar.MaterialToolbar;
import com.uth.inventariosimple.dao.ProductDao;
import com.uth.inventariosimple.model.Product;
import java.util.List;
import java.util.Locale;

public class ProductActivity extends AppCompatActivity {

    private RecyclerView rvProducts;
    private ProductDao productDao;
    private ProductAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product);

        MaterialToolbar toolbar = findViewById(R.id.toolbarProduct);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        productDao = new ProductDao(this);
        rvProducts = findViewById(R.id.rvProducts);
        rvProducts.setLayoutManager(new LinearLayoutManager(this));

        findViewById(R.id.fabAddProduct).setOnClickListener(v -> {
            showProductDialog(null);
        });

        loadProducts();
    }

    private void showProductDialog(Product product) {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_product, null);
        builder.setView(view);

        com.google.android.material.textfield.TextInputLayout tilName = view.findViewById(R.id.tilProductName);
        com.google.android.material.textfield.TextInputLayout tilPrice = view.findViewById(R.id.tilProductPrice);
        com.google.android.material.textfield.TextInputLayout tilStock = view.findViewById(R.id.tilProductStock);
        com.google.android.material.textfield.TextInputLayout tilBarcode = view.findViewById(R.id.tilProductBarcode);

        com.google.android.material.textfield.TextInputEditText etName = view.findViewById(R.id.etProductName);
        com.google.android.material.textfield.TextInputEditText etPrice = view.findViewById(R.id.etProductPrice);
        com.google.android.material.textfield.TextInputEditText etStock = view.findViewById(R.id.etProductStock);
        com.google.android.material.textfield.TextInputEditText etBarcode = view.findViewById(R.id.etProductBarcode);
        com.google.android.material.textfield.TextInputEditText etMinStock = view.findViewById(R.id.etProductMinStock);

        if (product != null) {
            etName.setText(product.getName());
            etPrice.setText(String.valueOf(product.getPrice()));
            etStock.setText(String.valueOf(product.getStock()));
            etBarcode.setText(product.getBarcode());
            etMinStock.setText(String.valueOf(product.getMinStock()));
        }

        builder.setPositiveButton("Guardar", null); // Set null to handle click manually later
        builder.setNegativeButton("Cancelar", null);

        androidx.appcompat.app.AlertDialog dialog = builder.create();
        dialog.show();

        dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String priceStr = etPrice.getText().toString().trim();
            String stockStr = etStock.getText().toString().trim();
            String barcode = etBarcode.getText().toString().trim();
            String minStockStr = etMinStock.getText().toString().trim();

            boolean isValid = true;

            if (name.isEmpty()) {
                tilName.setError("El nombre es obligatorio");
                isValid = false;
            } else {
                tilName.setError(null);
            }

            if (priceStr.isEmpty()) {
                tilPrice.setError("El precio es obligatorio");
                isValid = false;
            } else {
                tilPrice.setError(null);
            }

            if (stockStr.isEmpty()) {
                tilStock.setError("El stock inicial es obligatorio");
                isValid = false;
            } else {
                tilStock.setError(null);
            }

            if (barcode.isEmpty()) {
                tilBarcode.setError("El código de barras es obligatorio");
                isValid = false;
            } else {
                tilBarcode.setError(null);
            }

            if (!isValid) return;

            try {
                double price = Double.parseDouble(priceStr);
                int stock = Integer.parseInt(stockStr);
                int minStock = minStockStr.isEmpty() ? 5 : Integer.parseInt(minStockStr);

                if (stock < 0) {
                    tilStock.setError("El stock no puede ser negativo");
                    return;
                }

                if (product == null) {
                    Product newProduct = new Product(name, price, stock, barcode, minStock);
                    productDao.insert(newProduct);
                } else {
                    product.setName(name);
                    product.setPrice(price);
                    product.setStock(stock);
                    product.setBarcode(barcode);
                    product.setMinStock(minStock);
                    productDao.update(product);
                }
                loadProducts();
                dialog.dismiss();
            } catch (NumberFormatException e) {
                android.widget.Toast.makeText(this, "Ingrese valores numéricos válidos", android.widget.Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadProducts() {
        List<Product> products = productDao.getAll();
        adapter = new ProductAdapter(products);
        rvProducts.setAdapter(adapter);
    }

    private class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {
        private List<Product> list;

        public ProductAdapter(List<Product> list) {
            this.list = list;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Product p = list.get(position);
            holder.tvName.setText(p.getName());
            holder.tvPrice.setText(String.format(Locale.getDefault(), "L. %.2f", p.getPrice()));
            holder.tvStock.setText("Stock: " + p.getStock());
            holder.tvBarcode.setText("Barcode: " + p.getBarcode());

            if (p.getStock() <= p.getMinStock()) {
                holder.tvWarning.setVisibility(View.VISIBLE);
            } else {
                holder.tvWarning.setVisibility(View.GONE);
            }

            holder.itemView.setOnClickListener(v -> showProductDialog(p));
            holder.itemView.setOnLongClickListener(v -> {
                new androidx.appcompat.app.AlertDialog.Builder(v.getContext())
                        .setTitle("Eliminar Producto")
                        .setMessage("¿Desea eliminar este producto?")
                        .setPositiveButton("Eliminar", (dialog, which) -> {
                            productDao.delete(p.getId());
                            loadProducts();
                        })
                        .setNegativeButton("Cancelar", null)
                        .show();
                return true;
            });
        }

        @Override
        public int getItemCount() {
            return list.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvName, tvPrice, tvStock, tvBarcode, tvWarning;

            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                tvName = itemView.findViewById(R.id.tvItemName);
                tvPrice = itemView.findViewById(R.id.tvItemPrice);
                tvStock = itemView.findViewById(R.id.tvItemStock);
                tvBarcode = itemView.findViewById(R.id.tvItemBarcode);
                tvWarning = itemView.findViewById(R.id.tvStockWarning);
            }
        }
    }
}
