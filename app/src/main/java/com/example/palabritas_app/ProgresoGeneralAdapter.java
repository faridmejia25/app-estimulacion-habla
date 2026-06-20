package com.example.palabritas_app;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ProgresoGeneralAdapter extends RecyclerView.Adapter<ProgresoGeneralAdapter.ProgresoViewHolder> {

    Context context;
    List<Perfil> listaPerfiles;

    public ProgresoGeneralAdapter(Context context, List<Perfil> listaPerfiles) {
        this.context = context;
        this.listaPerfiles = listaPerfiles;
    }

    @NonNull
    @Override
    public ProgresoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(context).inflate(R.layout.item_progreso_perfil, parent, false);
        return new ProgresoViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull ProgresoViewHolder holder, int position) {
        Perfil perfil = listaPerfiles.get(position);

        holder.txtNombre.setText(perfil.getNombreHijo());
        holder.txtNivel.setText("Nivel actual: " + perfil.getNivelActual());
        holder.txtEstrellas.setText("⭐ Estrellas: " + perfil.getEstrellas());
        holder.imgAvatar.setImageResource(obtenerImagenAvatar(perfil.getAvatar()));

        holder.txtEstado.setText(obtenerEstado(perfil.getNivelActual()));
    }

    @Override
    public int getItemCount() {
        return listaPerfiles.size();
    }

    public static class ProgresoViewHolder extends RecyclerView.ViewHolder {

        ImageView imgAvatar;
        TextView txtNombre, txtNivel, txtEstrellas, txtEstado;

        public ProgresoViewHolder(@NonNull View itemView) {
            super(itemView);

            imgAvatar = itemView.findViewById(R.id.img_avatar_progreso_item);
            txtNombre = itemView.findViewById(R.id.txt_nombre_progreso_item);
            txtNivel = itemView.findViewById(R.id.txt_nivel_progreso_item);
            txtEstrellas = itemView.findViewById(R.id.txt_estrellas_progreso_item);
            txtEstado = itemView.findViewById(R.id.txt_estado_progreso_item);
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

    private String obtenerEstado(int nivelActual) {
        if (nivelActual >= 3) {
            return "Nivel 3 desbloqueado";
        } else if (nivelActual == 2) {
            return "Nivel 2 desbloqueado";
        } else {
            return "Nivel 1 disponible";
        }
    }
}