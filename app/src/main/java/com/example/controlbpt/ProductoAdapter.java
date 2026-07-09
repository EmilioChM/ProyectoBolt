package com.example.controlbpt;

import android.graphics.Color;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class ProductoAdapter extends RecyclerView.Adapter<ProductoAdapter.ProductoViewHolder> {

    private ArrayList<Producto> listaProductos;

    public ProductoAdapter(ArrayList<Producto> listaProductos) {
        this.listaProductos = listaProductos;
    }

    @NonNull
    @Override
    public ProductoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_producto, parent, false);
        return new ProductoViewHolder(vista);
    }
    //se crea el adaptador para mostrar los productos en la lista
    @Override
    public void onBindViewHolder(@NonNull ProductoViewHolder holder, int position) {
        Producto producto = listaProductos.get(position);
        holder.tvNombre.setText(producto.getNombre_producto());
        holder.tvNombre.setTextColor(Color.WHITE);
        holder.tvNombre.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        holder.tvCodigo.setText("Código: " + producto.getCodigo());
        holder.tvCodigo.setTextColor(Color.WHITE);
        holder.tvCodigo.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        holder.tvCantidad.setText("Cantidad en stock: " + producto.getCantidad());
        holder.tvCantidad.setTextColor(Color.WHITE);
        holder.tvCantidad.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        holder.tvValor.setText("Valor unitario: $" + producto.getValor());
        holder.tvValor.setTextColor(Color.WHITE);
        holder.tvValor.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
    }
    //se crea el adaptador para mostrar los productos en la lista con sus datos
    @Override
    public int getItemCount() {
        return listaProductos.size();
    }

    public static class ProductoViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvCodigo, tvCantidad, tvValor;

        public ProductoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombre);
            tvCodigo = itemView.findViewById(R.id.tvCodigo);
            tvCantidad = itemView.findViewById(R.id.tvCantidad);
            tvValor = itemView.findViewById(R.id.tvValor);
        }
    }
}





