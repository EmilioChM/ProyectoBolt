package com.example.controlbpt;

import android.app.AlertDialog;
import android.content.Context;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class ProductoAdapterGestion extends RecyclerView.Adapter<ProductoAdapterGestion.ProductoViewHolder> {

    private ArrayList<Producto> listaProductos;
    private Context context;

    // Listener para comunicar edición a la actividad
    public interface OnProductoEditListener {
        void onProductoEditado(Producto producto, int posicion);
    }

    private OnProductoEditListener editListener;

    public void setOnProductoEditListener(OnProductoEditListener listener) {
        this.editListener = listener;
    }

    public ProductoAdapterGestion(ArrayList<Producto> listaProductos, Context context) {
        this.listaProductos = listaProductos;
        this.context = context;
    }

    @NonNull
    @Override
    public ProductoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_producto, parent, false);
        return new ProductoViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductoViewHolder holder, int position) {
        Producto producto = listaProductos.get(position);
        holder.tvNombre.setText(producto.getNombre_producto());
        holder.tvNombre.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        holder.tvCodigo.setText("Código: " + producto.getCodigo());
        holder.tvCantidad.setText("Cantidad en stock: " + producto.getCantidad());
        holder.tvValor.setText("Valor unitario: $" + producto.getValor());

        holder.itemView.setOnClickListener(v -> abrirDialogEditarProducto(producto, position));
    }

    @Override
    public int getItemCount() {
        return listaProductos.size();
    }

    private void abrirDialogEditarProducto(Producto producto, int position) {
        View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_editar_producto, null);

        EditText etNombre = dialogView.findViewById(R.id.etNombreProducto);
        EditText etCodigo = dialogView.findViewById(R.id.etCodigoProducto);
        EditText etCantidad = dialogView.findViewById(R.id.etCantidadProducto);
        EditText etValor = dialogView.findViewById(R.id.etValorProducto);
        Button btGuardar = dialogView.findViewById(R.id.btGuardar);
        Button btCancelar = dialogView.findViewById(R.id.btCancelar);

        // Cargar datos actuales
        etNombre.setText(producto.getNombre_producto());
        etCodigo.setText(producto.getCodigo());
        etCantidad.setText(String.valueOf(producto.getCantidad()));
        etValor.setText(String.valueOf(producto.getValor()));

        AlertDialog dialog = new AlertDialog.Builder(context)
                .setView(dialogView)
                .create();

        btGuardar.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Confirmar cambios")
                    .setMessage("¿Estás seguro de guardar los cambios?")
                    .setPositiveButton("Sí", (d, which) -> {
                        // Actualizar datos locales
                        producto.setNombre_producto(etNombre.getText().toString().trim());
                        producto.setCodigo(etCodigo.getText().toString().trim());
                        producto.setCantidad(Integer.parseInt(etCantidad.getText().toString().trim()));
                        producto.setValor(Integer.parseInt(etValor.getText().toString().trim()));

                        notifyItemChanged(position);
                        dialog.dismiss();
                        Toast.makeText(context, "Cambios guardados", Toast.LENGTH_SHORT).show();

                        // Avisar a la actividad para actualizar API
                        if (editListener != null) {
                            editListener.onProductoEditado(producto, position);
                        }
                    })
                    .setNegativeButton("No", null)
                    .show();
        });

        btCancelar.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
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

