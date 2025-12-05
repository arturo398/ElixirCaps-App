package com.art.elixircaps;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.art.database.DBHelper;

import java.util.ArrayList;

public class CarritoActivity extends AppCompatActivity {

    private RecyclerView recyclerCarrito;
    private TextView tvTotalCarrito;
    private Button btnFinalizarCompra, btnVolver;

    private DBHelper dbHelper;
    private CarritoAdapter carritoAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_carrito);

        dbHelper = new DBHelper(this);

        recyclerCarrito = findViewById(R.id.recyclerCarrito);
        tvTotalCarrito = findViewById(R.id.tvTotalCarrito);
        btnFinalizarCompra = findViewById(R.id.btnFinalizarCompra);
        btnVolver = findViewById(R.id.btnVolver);

        ArrayList<CarritoItem> listaCarrito = dbHelper.obtenerCarrito();

        carritoAdapter = new CarritoAdapter(this, listaCarrito, dbHelper, () -> actualizarTotal());
        recyclerCarrito.setLayoutManager(new LinearLayoutManager(this));
        recyclerCarrito.setAdapter(carritoAdapter);

        actualizarTotal();

        btnFinalizarCompra.setOnClickListener(v -> {
            if (carritoAdapter.getLista().isEmpty()) {
                Toast.makeText(this, "El carrito está vacío", Toast.LENGTH_SHORT).show();
                return;
            }
            dbHelper.vaciarCarrito();
            carritoAdapter.getLista().clear();
            carritoAdapter.notifyDataSetChanged();
            actualizarTotal();
            Toast.makeText(this, "Compra finalizada", Toast.LENGTH_LONG).show();
        });

        btnVolver.setOnClickListener(v -> {
            Intent i = new Intent(CarritoActivity.this, PrincipalActivity.class);
            startActivity(i);
            finish();
        });
    }

    private void actualizarTotal() {
        float total = 0f;
        for (CarritoItem item : carritoAdapter.getLista()) {
            try {
                String s = item.getPrecio().replace("$", "").replace(".", "").trim();
                float price = Float.parseFloat(s);
                total += price * item.getCantidad();
            } catch (Exception ignored) {}
        }
        tvTotalCarrito.setText("Total: $" + (int) total);
    }
}
