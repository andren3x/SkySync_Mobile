package com.example.skyskync_mobile.adaptadores;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.skyskync_mobile.databinding.ItemTipoBagagemBinding;
import com.example.skyskync_mobile.modelo.TipoBagagem;

import java.util.ArrayList;
import java.util.Locale;


// O Adaptador enche a lista dos tipos de bagagem, linha a linha
public class TipoBagagemRecyclerAdaptador extends RecyclerView.Adapter<TipoBagagemRecyclerAdaptador.ItemViewHolder> {

    private ArrayList<TipoBagagem> tipos;
    private int idSelecionado = 0;   // id do tipo escolhido; 0 = "Sem bagagem"



    // 1º - Interface: quem quiser saber do clique num tipo implementa este metodo.
    // O adaptador só avisa; quem decide a ação é a Activity.
    public interface OnTipoBagagemClickListener {
        void onTipoBagagemClick(TipoBagagem tipo);
    }

    // 2º - Guarda o objeto que quer ser avisado do clique
    private OnTipoBagagemClickListener listener;

    // 3º - Construtor recebe a lista de tipos + o listener
    public TipoBagagemRecyclerAdaptador(ArrayList<TipoBagagem> tipos, OnTipoBagagemClickListener listener) {
        this.tipos = tipos;
        this.listener = listener;
    }

    // a Activity chama isto depois do clique para marcar o tipo escolhido
    // notifyDataSetChanged volta a chamar o onBindViewHolder e os RadioButtons são redesenhados
    public void setIdSelecionado(int id) {
        this.idSelecionado = id;
        notifyDataSetChanged();
    }

    //II
    // Cria visualmente uma nova linha, quando é necessária
    // Cada linha é o (item_tipo_bagagem.xml → ItemTipoBagagemBinding)
    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemTipoBagagemBinding binding = ItemTipoBagagemBinding.inflate(LayoutInflater
                .from(parent.getContext()), parent, false);
        return new ItemViewHolder(binding);
    }

    // III
    // Carrega os dados de cada tipo, com base na posição
    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        TipoBagagem tipo = tipos.get(position);
        holder.bind(tipo, tipo.getId() == idSelecionado, listener);
    }

    // I
    // Devolve o nº de elementos da lista
    @Override
    public int getItemCount() {
        return tipos.size();
    }

    // ViewHolder: representa e reutiliza um cartão
    public static class ItemViewHolder extends RecyclerView.ViewHolder {

        private final ItemTipoBagagemBinding binding;

        public ItemViewHolder(ItemTipoBagagemBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        // Coloca os dados do tipo no item_tipo_bagagem.xml
        public void bind(TipoBagagem tipo, boolean selecionado, OnTipoBagagemClickListener listener) {
            binding.tvNomeBagagem.setText(tipo.getNome());

            // "Sem bagagem" (preço 0) não mostra preço
            if (tipo.getPreco() == 0) {
                binding.tvPrecoBagagem.setText("");
            } else {
                binding.tvPrecoBagagem.setText(String.format(new Locale("pt", "PT"), "+%.2f €", tipo.getPreco()));
            }

            binding.rbSelecionado.setChecked(selecionado);

            // 4º - Clique: avisa quem estiver a ouvir
            binding.getRoot().setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    listener.onTipoBagagemClick(tipo);
                }
            });
        }
    }
}