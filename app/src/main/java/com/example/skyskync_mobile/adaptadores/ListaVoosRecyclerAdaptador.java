package com.example.skyskync_mobile.adaptadores;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.skyskync_mobile.databinding.ItemListaVooBinding;
import com.example.skyskync_mobile.modelo.Voo;

import java.util.ArrayList;
import java.util.Locale;


// O Adaptador enche a lista, linha a linha
public class ListaVoosRecyclerAdaptador extends RecyclerView.Adapter<ListaVoosRecyclerAdaptador.ItemViewHolder> {

    private ArrayList<Voo> voos;



    // 1º - Interface: quem quiser saber do clique num voo implementa este metodo.
    // O adaptador só avisa; quem decide a ação é a Activity.
    public interface OnVooClickListener {
        void onVooClick(Voo v);
    }

    // 2º - Guarda o objeto que quer ser avisado do clique
    private OnVooClickListener listener;

    // 3º - Construtor recebe a lista de voos + o listener
    public ListaVoosRecyclerAdaptador(ArrayList<Voo> voos, OnVooClickListener listener) {
        this.voos = voos;
        this.listener = listener;
    }

    // I
    // Devolve o nº de elementos da lista
    @Override
    public int getItemCount() {
        return voos.size();
    }


    //II
    // Cria visualmente uma nova linha, quando é necessária
    // Cada linha é o (item_lista_voo.xml -> ItemVooBinding)

    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemListaVooBinding binding = ItemListaVooBinding.inflate(LayoutInflater
                .from(parent.getContext()), parent, false);
        return new ItemViewHolder(binding);
    }

    // III
    // Carrega os dados de cada voo, com base na posição
    // Depois a função é chamada sempre que fazemos scroll para a reaproveitar
    // assim não é preciso rechamar sempre o onCreatViewHolder dai a definição da reciclagem
    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        Voo voo = voos.get(position); // o voo desta posição
        holder.bind(voo, listener); // aqui
    }



    // atualizar a lista, chamado pelo fragmento quando chegam voos novos da API
    public void atualizarLista(ArrayList<Voo> novosVoos) {
        // troca a lista antiga pela nova
        this.voos = novosVoos;
        // avisa a RecyclerView que os dados mudaram, volta a desenhar as linhas
        notifyDataSetChanged(); // Depois daqui, o ReciclerView salta outra vez para getItemCount();
    }



    // Preenche o cartão
    public static class ItemViewHolder extends RecyclerView.ViewHolder {

        private final ItemListaVooBinding binding;

        // O contrutor ItemViewHolder, cria um cartão e em chamado no onCreateViewHolder() é chamado uma vez por cartão
        public ItemViewHolder(ItemListaVooBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        // Preeche um cartão com os dados do voo no item_lista_voo.xml,
        // e é chamado no onBindiViewHolder()
        public void bind(Voo voo, OnVooClickListener listener) {
            binding.tvNumero.setText(voo.getNumero());
            binding.tvEstado.setText(voo.getEstado());
            binding.tvPartida.setText(voo.getHora_partida_prevista().substring(11, 16));   // "08:00"
            binding.tvChegada.setText(voo.getHora_chegada_prevista().substring(11, 16));   // "09:00"
            binding.tvRota.setText(voo.getOrigem() + " → " + voo.getDestino());
            binding.tvPreco.setText(String.format(new Locale("pt", "PT"), "%.2f €", voo.getPreco_base()));

            // Quantas vezes um voo
            binding.getRoot().setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    listener.onVooClick(voo);
                }
            });
        }
    }
}