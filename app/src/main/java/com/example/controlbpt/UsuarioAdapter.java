package com.example.controlbpt;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class UsuarioAdapter extends RecyclerView.Adapter<UsuarioAdapter.ViewHolder> {

    private List<Usuario> lista;

    public UsuarioAdapter(List<Usuario> lista) {
        this.lista = lista;
    }

    @NonNull
    @Override
    public UsuarioAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_usuario, parent, false);
        return new ViewHolder(view);
    }
    //se crea el adaptador para mostrar los usuarios en la lista
    @Override
    public void onBindViewHolder(@NonNull UsuarioAdapter.ViewHolder holder, int position) {
        Usuario user = lista.get(position);
        holder.tvUsername.setText(user.getUsername());
        if (user.isActivo()) {
            holder.ivEstado.setImageResource(R.drawable.ic_punto_verde);
        } else {
            holder.ivEstado.setImageResource(R.drawable.ic_punto_gris);
        }
    }
    //se crea el adaptador para mostrar los usuarios en la lista
    @Override
    public int getItemCount() {
        return lista.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvUsername;
        ImageView ivEstado;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvUsername = itemView.findViewById(R.id.tvUsername);
            ivEstado = itemView.findViewById(R.id.ivEstado);
        }
    }
}
