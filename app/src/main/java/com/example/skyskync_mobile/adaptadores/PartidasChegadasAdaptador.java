package com.example.skyskync_mobile.adaptadores;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.skyskync_mobile.databinding.ItemPartidasChegadasBinding;
import com.example.skyskync_mobile.modelo.Voo;

import java.util.ArrayList;

public class PartidasChegadasAdaptador extends RecyclerView.Adapter<PartidasChegadasAdaptador.PartidasChegadasViewHolder> {

    //Dados que o Adaptador vai receber
    private ArrayList<Voo> voos; //Lista de voos
    private boolean modoPartidas; //Seleção de partidas = true e chegadas = false

    // Interface: quem quiser saber do clique num voo implementa isto
    // O adaptador só avisa; quem decide a ação é o Fragment.
    public interface OnVooClickListener {
        void onVooClick(Voo voo);
    }

    //Guarda o objeto que quer ser avisado do clique
    private OnVooClickListener listener;

    //Construtor recebe a lista de voos + o modo + o listener
    public PartidasChegadasAdaptador(ArrayList<Voo> voos, boolean modoPartidas, OnVooClickListener listener) {
        //Lista de voos
        this.voos = voos;
        //Modo de Partidas
        this.modoPartidas = modoPartidas;
        //Quem é avisado do clique
        this.listener = listener;   // NOVO
    }

    //Criar uma linha vazia (template)
    @NonNull
    @Override
    public PartidasChegadasViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPartidasChegadasBinding binding = ItemPartidasChegadasBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new PartidasChegadasViewHolder(binding);
    }

    //Vai buscar o voo e chama o bind para preencher a linha
    @Override
    public void onBindViewHolder(@NonNull PartidasChegadasViewHolder holder, int position) {
        Voo voo = voos.get(position);
        holder.bind(voo, modoPartidas, listener);   // ALTERADO
    }

    //Obtém a contagem da lista dos voos
    @Override
    public int getItemCount() {
        return voos.size();
    }

    //Troca a lista e/ou o modo, e avisa a RecyclerView para atualizar
    //(igual ao atualizarLista da ficha 8)
    public void setDados(ArrayList<Voo> novosVoos, boolean modoPartidas) {
        this.voos = novosVoos;
        this.modoPartidas = modoPartidas;
        //guarda o modo escolhido e avisa caso mude
        notifyDataSetChanged();
    }

    //ViewHolder
    public static class PartidasChegadasViewHolder extends RecyclerView.ViewHolder {

        //View definida para os cartões
        private final ItemPartidasChegadasBinding binding;

        public PartidasChegadasViewHolder(@NonNull ItemPartidasChegadasBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }


        public void bind(Voo voo, boolean modoPartidas, OnVooClickListener listener) {
            //As substring são para uma questão de apresentação
            //a API só envia as horas previstas -> são essas que se mostram
            if (modoPartidas) {
                binding.tvHora.setText(voo.getHora_partida_prevista().substring(11, 16));
                binding.tvCidade.setText(voo.getDestino());
            } else {
                binding.tvHora.setText(voo.getHora_chegada_prevista().substring(11, 16));
                binding.tvCidade.setText(voo.getOrigem());
            }
            binding.tvNumeroVoo.setText(voo.getNumero());
            binding.tvPorta.setText(voo.getPorta_embarque());

            //Primeira letra maiúscula: "agendado" → "Agendado"
            String estado = voo.getEstado();
            binding.tvEstado.setText(estado.substring(0, 1).toUpperCase() + estado.substring(1));

            // NOVO - 4º - Clique: avisa quem estiver a ouvir
            binding.getRoot().setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    listener.onVooClick(voo);
                }
            });
        }
    }
}