package com.art.elixircaps;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.art.database.DBHelper;

import java.util.ArrayList;

public class CarritoAdapter extends RecyclerView.Adapter<CarritoAdapter.ViewHolder> {

    public interface OnCartChangeListener {
        void onCartChanged();
    }

    private Context context;
    private ArrayList<CarritoItem> lista;
    private DBHelper dbHelper;
    private OnCartChangeListener listener;

    public CarritoAdapter(Context context, ArrayList<CarritoItem> lista, DBHelper dbHelper, OnCartChangeListener listener) {
        this.context = context;
        this.lista = lista;
        this.dbHelper = dbHelper;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CarritoAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_carrito, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull CarritoAdapter.ViewHolder holder, int position) {
        CarritoItem item = lista.get(position);

        holder.img.setImageResource(item.getImagen());
        holder.txtNombre.setText(item.getNombre());
        holder.txtPrecio.setText(item.getPrecio());
        holder.txtCantidad.setText(String.valueOf(item.getCantidad()));

        holder.btnMas.setOnClickListener(v -> {
            int nueva = item.getCantidad() + 1;
            item.setCantidad(nueva);
            dbHelper.actualizarCantidad(item.getIdCarrito(), nueva);
            notifyItemChanged(position);
            if (listener != null) listener.onCartChanged();
        });

        holder.btnMenos.setOnClickListener(v -> {
            int nueva = item.getCantidad() - 1;
            if (nueva > 0) {
                item.setCantidad(nueva);
                dbHelper.actualizarCantidad(item.getIdCarrito(), nueva);
                notifyItemChanged(position);
            } else {
                // eliminar del carrito
                dbHelper.eliminarItem(item.getIdCarrito());
                lista.remove(position);
                notifyItemRemoved(position);
            }
            if (listener != null) listener.onCartChanged();
        });
    }

    @Override
    public int getItemCount() { return lista.size(); }

    public ArrayList<CarritoItem> getLista() { return lista; }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView img;
        TextView txtNombre, txtPrecio, txtCantidad;
        Button btnMas, btnMenos;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            img = itemView.findViewById(R.id.imgCarrito);
            txtNombre = itemView.findViewById(R.id.txtNombre);
            txtPrecio = itemView.findViewById(R.id.txtPrecio);
            txtCantidad = itemView.findViewById(R.id.txtCantidad);
            btnMas = itemView.findViewById(R.id.btnMas);
            btnMenos = itemView.findViewById(R.id.btnMenos);
        }
    }
}
