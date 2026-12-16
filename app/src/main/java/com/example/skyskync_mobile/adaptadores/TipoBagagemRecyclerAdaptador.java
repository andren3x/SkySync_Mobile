package com.example.skyskync_mobile.adaptadores;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.skyskync_mobile.databinding.ItemTipoBagagemBinding;
import com.example.skyskync_mobile.modelo.TipoBagagem;

import java.util.ArrayList;


public class TipoBagagemRecyclerAdaptador extends RecyclerView.Adapter<TipoBagagemRecyclerAdaptador.ItemViewHolder> {

    private ArrayList<TipoBagagem> tipos;
    private OnTipoBagagemClickListener listener;   // guarda quem quer ser avisado do clique, que vai ser a activity
    private int idSelecionado = 0;                 // id do tipo escolhido; 0 = "Sem bagagem"


    // quem quiser saber que clicaram num tipo de bagagem tem de ter este método
    // o adaptador só avisa, quem decide o que fazer é a activity
    public interface OnTipoBagagemClickListener {
        void onTipoBagagemClick(TipoBagagem tipo);
    }


    // construtor: a Activity cria o adaptador e passa-lhe a lista de tipos + quem trata dos cliques (listener)
    public TipoBagagemRecyclerAdaptador(ArrayList<TipoBagagem> tipos, OnTipoBagagemClickListener listener) {
        this.tipos = tipos;         // guarda a lista recebida
        this.listener = listener;   // guarda o listener recebido
    }


    // a Activity chama isto depois do clique para marcar o tipo escolhido
    // notifyDataSetChanged volta a chamar o onBindViewHolder e os RadioButtons são redesenhados
    public void setIdSelecionado(int id) {
        this.idSelecionado = id;
        notifyDataSetChanged();
    }


    // agora os 3 métodos sempre obrigatórios da recyclerview
    // 1 - saber quantos tipos de bagagem vai mostrar
    @Override
    public int getItemCount() {
        return tipos.size();
    }


    // 2 - cria um cartão novo, a partir do item_tipo_bagagem.xml
    // só é chamado quando é preciso um cartão novo; depois os cartões são reaproveitados
    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // transforma o item_tipo_bagagem.xml num objeto (ViewBinding)
        ItemTipoBagagemBinding binding = ItemTipoBagagemBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);

        return new ItemViewHolder(binding);
    }


    // 3 - preenche um cartão com os dados de um tipo de bagagem
    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        TipoBagagem tipo = tipos.get(position);                       // vai buscar o tipo dessa linha
        holder.bind(tipo, tipo.getId() == idSelecionado, listener);   // manda o cartão preenchê-lo
    }


    // viewHolder: representa um cartão (item_tipo_bagagem.xml) e é reutilizado quando se faz scroll
    public static class ItemViewHolder extends RecyclerView.ViewHolder {

        // dá acesso aos elementos do cartão: tvNomeBagagem, tvPrecoBagagem, rbSelecionado
        private final ItemTipoBagagemBinding binding;

        // construtor: recebe o cartão criado no onCreateViewHolder e guarda-o
        public ItemViewHolder(ItemTipoBagagemBinding binding) {
            super(binding.getRoot());   // o cartão inteiro
            this.binding = binding;
        }


        // coloca os dados do tipo no item_tipo_bagagem.xml
        public void bind(TipoBagagem tipo, boolean selecionado, OnTipoBagagemClickListener listener) {

            binding.tvNomeBagagem.setText(tipo.getNome());

            // "Sem bagagem" (preço 0) não mostra preço
            if (tipo.getPreco() == 0) {
                binding.tvPrecoBagagem.setText("");
            } else {
                binding.tvPrecoBagagem.setText("+" + tipo.getPreco() + " €");
            }

            // marca o RadioButton se este for o tipo escolhido
            binding.rbSelecionado.setChecked(selecionado);

            // clique no cartão: avisa quem estiver a ouvir, que é a activity
            binding.getRoot().setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    listener.onTipoBagagemClick(tipo);
                }
            });
        }
    }
}