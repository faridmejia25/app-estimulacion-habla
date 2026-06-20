package com.example.palabritas_app;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class PerfilAdapter extends RecyclerView.Adapter<PerfilAdapter.PerfilViewHolder> {

    private Context context;
    private List<Perfil> listaPerfiles;
    private OnPerfilClickListener listener;
    private OnPerfilLongClickListener longClickListener;

    public interface OnPerfilClickListener {
        void onPerfilClick(Perfil perfil);
    }

    public interface OnPerfilLongClickListener {
        void onPerfilLongClick(Perfil perfil);
    }

    public PerfilAdapter(
            Context context,
            List<Perfil> listaPerfiles,
            OnPerfilClickListener listener,
            OnPerfilLongClickListener longClickListener
    ) {
        this.context = context;
        this.listaPerfiles = listaPerfiles;
        this.listener = listener;
        this.longClickListener = longClickListener;
    }

    @NonNull
    @Override
    public PerfilViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(context).inflate(R.layout.item_perfil, parent, false);
        return new PerfilViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull PerfilViewHolder holder, int position) {
        Perfil perfil = listaPerfiles.get(position);

        holder.txtNombrePerfil.setText(perfil.getNombreHijo());
        holder.txtNivelPerfil.setText("Nivel " + perfil.getNivelActual());
        holder.imgAvatarPerfil.setImageResource(obtenerImagenAvatar(perfil.getAvatar()));

        holder.cardPerfil.setOnClickListener(v -> {
            if (listener != null) {
                listener.onPerfilClick(perfil);
            }
        });

        holder.cardPerfil.setOnLongClickListener(v -> {
            if (longClickListener != null) {
                longClickListener.onPerfilLongClick(perfil);
            }
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return listaPerfiles.size();
    }

    public static class PerfilViewHolder extends RecyclerView.ViewHolder {

        CardView cardPerfil;
        ImageView imgAvatarPerfil;
        TextView txtNombrePerfil, txtNivelPerfil;

        public PerfilViewHolder(@NonNull View itemView) {
            super(itemView);

            cardPerfil = itemView.findViewById(R.id.cardPerfil);
            imgAvatarPerfil = itemView.findViewById(R.id.imgAvatarPerfil);
            txtNombrePerfil = itemView.findViewById(R.id.txtNombrePerfil);
            txtNivelPerfil = itemView.findViewById(R.id.txtNivelPerfil);
        }
    }

    private int obtenerImagenAvatar(String avatar) {
        if (avatar == null) {
            return R.drawable.perro;
        }

        switch (avatar) {
            case "perro":
                return R.drawable.perro;
            case "gato":
                return R.drawable.gato;
            case "pollo":
                return R.drawable.pollo;
            case "rana":
                return R.drawable.rana;
            case "conejo":
                return R.drawable.conejo;
            case "panda":
                return R.drawable.panda;
            default:
                return R.drawable.perro;
        }
    }
}