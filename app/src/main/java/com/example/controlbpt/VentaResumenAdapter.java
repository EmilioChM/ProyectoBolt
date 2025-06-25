package com.example.controlbpt;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class VentaResumenAdapter extends RecyclerView.Adapter<VentaResumenAdapter.VentaViewHolder> {
    private List<VentaResumen> ventas;
    private OnVentaClickListener listener;

    public interface OnVentaClickListener {
        void onVentaClick(VentaResumen venta);
    }

    public VentaResumenAdapter(List<VentaResumen> ventas, OnVentaClickListener listener) {
        this.ventas = ventas;
        this.listener = listener;
    }

    @Override
    public VentaViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_venta, parent, false);
        return new VentaViewHolder(v);
    }

    @Override
    public void onBindViewHolder(VentaViewHolder holder, int position) {
        VentaResumen venta = ventas.get(position);
        holder.tvFecha.setText(venta.getFecha());
        holder.tvTotal.setText("Total: $" + venta.getTotal());

        holder.itemView.setOnClickListener(v -> listener.onVentaClick(venta));
    }

    @Override
    public int getItemCount() {
        return ventas.size();
    }

    static class VentaViewHolder extends RecyclerView.ViewHolder {
        TextView tvFecha, tvTotal;
        VentaViewHolder(View itemView) {
            super(itemView);
            tvFecha = itemView.findViewById(R.id.tv_fecha_venta);
            tvTotal = itemView.findViewById(R.id.tv_total_venta);
        }
    }
}
