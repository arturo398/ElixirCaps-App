package com.art.elixircaps;

import android.content.Intent;
import android.os.Bundle;

import com.art.database.DBHelper;
import com.art.elixircaps.Product;
import com.google.android.material.tabs.TabLayout;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public class PrincipalActivity extends AppCompatActivity {

    private RecyclerView recyclerProducts;
    private TabLayout tabLayout;
    private ProductAdapter adapter;
    private List<Product> classicsList, authorList;
    TextView cartBadge;
    ImageView iconCart;
    DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_principal);
        EditText editSearch = findViewById(R.id.editSearch);
        recyclerProducts = findViewById(R.id.recyclerProducts);
        tabLayout = findViewById(R.id.tabLayout);

        iconCart = findViewById(R.id.action_cart);
        cartBadge = findViewById(R.id.cart_badge);

        dbHelper=new DBHelper(this);

        recyclerProducts.setLayoutManager(new LinearLayoutManager(this));

        // Lista de productos clásicos
        classicsList = dbHelper.obtenerClasicos();

        // Lista de productos de autor
        authorList = dbHelper.obtenerAutor();
        // Adapter inicial (Clásicos)
        adapter = new ProductAdapter(classicsList);
        recyclerProducts.setAdapter(adapter);

        iconCart.setOnClickListener(v -> {
            Intent intent = new Intent(PrincipalActivity.this, CarritoActivity.class);
            startActivity(intent);
        });

        updateBadge();


        editSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
               List<Product> base = tabLayout.getSelectedTabPosition() == 0 ? classicsList : authorList;
               List<Product> filtrada = new ArrayList<>();

               for (Product p : base) {
                   if (p.getName().toLowerCase().contains(s.toString().toLowerCase())){
                       filtrada.add(p);
                   }
               }
               adapter.updateList(filtrada);
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {}

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }
        });

        // Cambio de pestaña
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (tab.getPosition() == 0) {
                    adapter.updateList(classicsList);
                } else {
                    adapter.updateList(authorList);
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) { }

            @Override
            public void onTabReselected(TabLayout.Tab tab) { }
        });
    }
    //Metodo para mostrar o ocultar numero del carrito
    private void updateBadge(){
        int count = dbHelper.getCarritoCount();

        if (count == 0){
            cartBadge.setVisibility(View.GONE);
        }else{
            cartBadge.setVisibility(View.VISIBLE);
            cartBadge.setText(String.valueOf(count));
        }
    }

    @Override
    protected void onResume(){
        super.onResume();
        updateBadge();
    }

    private void filterProducts(String text) {
        List<Product> filteredList = new ArrayList<>();
        List<Product> currentList = (tabLayout.getSelectedTabPosition() == 0) ? classicsList : authorList;

        for (Product product : currentList) {
            if (product.name.toLowerCase().contains(text.toLowerCase())) {
                filteredList.add(product);
            }
        }

        adapter.updateList(filteredList);
    }


    // Adaptador simple
    class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {

        private List<Product> products;

        ProductAdapter(List<Product> products) {
            this.products = products;
        }

        void updateList(List<Product> newList) {
            this.products = newList;
            notifyDataSetChanged();
        }

        @Override
        public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_product, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(ViewHolder holder, int position) {
            Product product = products.get(position);
            holder.textName.setText(product.name);
            holder.textPrice.setText(product.price);
            holder.imageProduct.setImageResource(product.imageRes);
            holder.buttonBuy.setOnClickListener(v -> {
                DBHelper db = new DBHelper(v.getContext());
                db.agregarAlCarrito(product);

                Toast.makeText(v.getContext(), "Agregado al carrito", Toast.LENGTH_SHORT).show();
                updateBadge();
            });
        }

        @Override
        public int getItemCount() {
            return products.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            ImageView imageProduct;
            TextView textName, textPrice;
            Button buttonBuy;

            ViewHolder(View itemView) {
                super(itemView);
                imageProduct = itemView.findViewById(R.id.imageProduct);
                textName = itemView.findViewById(R.id.textName);
                textPrice = itemView.findViewById(R.id.textPrice);
                buttonBuy = itemView.findViewById(R.id.buttonBuy);
            }
        }
    }
}
