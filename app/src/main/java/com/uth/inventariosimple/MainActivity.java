package com.uth.inventariosimple;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.uth.inventariosimple.dao.ProductDao;
import com.uth.inventariosimple.model.Product;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextView tvTotalValue;
    private RecyclerView rvTopProducts;
    private ProductDao productDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        productDao = new ProductDao(this);
        tvTotalValue = findViewById(R.id.tvTotalValue);
        rvTopProducts = findViewById(R.id.rvTopProducts);

        rvTopProducts.setLayoutManager(new LinearLayoutManager(this));

        findViewById(R.id.btnProducts).setOnClickListener(v -> {
            startActivity(new Intent(this, ProductActivity.class));
        });

        findViewById(R.id.btnMovements).setOnClickListener(v -> {
            startActivity(new Intent(this, MovementActivity.class));
        });
        
        refreshDashboard();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshDashboard();
    }

    private void refreshDashboard() {
        double totalValue = productDao.getTotalInventoryValue();
        tvTotalValue.setText(String.format(Locale.getDefault(), "L. %.2f", totalValue));

        List<Product> topProducts = productDao.getTopProductsByValue(5);
        rvTopProducts.setAdapter(new TopProductsAdapter(topProducts));
    }

    private static class TopProductsAdapter extends RecyclerView.Adapter<TopProductsAdapter.ViewHolder> {
        private final List<Product> list;

        public TopProductsAdapter(List<Product> list) {
            this.list = list;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product_dashboard, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Product p = list.get(position);
            holder.tvName.setText(p.getName());
            double totalVal = p.getPrice() * p.getStock();
            holder.tvDetails.setText(String.format(Locale.getDefault(), "L. %.2f x %d unidades", p.getPrice(), p.getStock()));
            holder.tvTotalValueItem.setText(String.format(Locale.getDefault(), "L. %.2f", totalVal));
        }

        @Override
        public int getItemCount() {
            return list.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvName, tvDetails, tvTotalValueItem;
            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                tvName = itemView.findViewById(R.id.tvName);
                tvDetails = itemView.findViewById(R.id.tvDetails);
                tvTotalValueItem = itemView.findViewById(R.id.tvTotalValueItem);
            }
        }
    }
}
