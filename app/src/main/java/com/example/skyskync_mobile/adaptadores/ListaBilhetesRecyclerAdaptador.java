package com.example.skyskync_mobile.adaptadores;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.skyskync_mobile.databinding.ItemListaBilheteBinding;
import com.example.skyskync_mobile.modelo.Bilhete;
import com.example.skyskync_mobile.modelo.SingletonGestorSkySync;
import com.example.skyskync_mobile.modelo.Voo;

import java.util.ArrayList;


public class ListaBilhetesRecyclerAdaptador extends RecyclerView.Adapter<ListaBilhetesRecyclerAdaptador.ItemViewHolder> {

    private ArrayList<Bilhete> bilhetes;
    private OnBilheteClickListener listener;    // guarda quem quer ser avisado do clique, que vai ser o fragment


    // quem quiser saber que clicaram num bilhete tem de ter este método
    // o adaptador só avisa, quem decide o que fazer é o fragment
    public interface OnBilheteClickListener {
        void onBilheteClick(Bilhete bilhete);
    }


    // construtor: o Fragment cria o adaptador e passa-lhe a lista de bilhetes + quem trata dos cliques (listener)
    // o listener fica à escuta para saber quando alguém clica num bilhete, neste caso será o fragment
    public ListaBilhetesRecyclerAdaptador(ArrayList<Bilhete> bilhetes, OnBilheteClickListener listener) {
        this.bilhetes = bilhetes;   // guarda a lista recebida
        this.listener = listener;   // guarda o listener recebido
    }


    // agora os 3 métodos sempre obrigatórios da recyclerview
    // 1 - saber quantos bilhetes vai mostrar
    @Override
    public int getItemCount() {
        return bilhetes.size();
    }



    // 2 - cria um cartão novo, a partir do item_lista_bilhete.xml
    // só é chamado quando é preciso um cartão novo, por exemplo ao abrir o ecrã; depois os cartões são reaproveitados
    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // transforma o item_lista_bilhete.xml num objeto (ViewBinding)
        ItemListaBilheteBinding binding = ItemListaBilheteBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);


        return new ItemViewHolder(binding);
    }



    // 3 - preenche um cartão com os dados de um bilhete
    // é chamado sempre que um cartão aparece no ecrã (também ao fazer scroll)
    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        Bilhete bilhete = bilhetes.get(position);   // vai buscar o bilhete dessa linha
        holder.bind(bilhete, listener);             // manda o cartão preenchê-lo
    }



    // viewHolder: representa um cartão (item_lista_bilhete.xml) e é reutilizado quando se faz scroll
    public static class ItemViewHolder extends RecyclerView.ViewHolder {

        // dá acesso aos elementos do cartão: tvRotaVoo, tvEstadoBilhete, tvDetalhesVoo
        private final ItemListaBilheteBinding binding;

        // construtor: recebe o cartão criado no onCreateViewHolder e guarda-o
        public ItemViewHolder(ItemListaBilheteBinding binding) {
            super(binding.getRoot());   // o cartão inteiro
            this.binding = binding;
        }



        // coloca os dados do bilhete no item_lista_bilhete.xml
        public void bind(Bilhete bilhete, OnBilheteClickListener listener) {

            // o bilhete só guarda o voo_id: o voo completo vem do singleton
            Voo voo = SingletonGestorSkySync.getInstance(binding.getRoot().getContext()).getVoo(bilhete.getVoo_id());

            // se o voo não veio da API, mostra só o número do bilhete (evita o crash)
            if (voo == null) {
                binding.tvRotaVoo.setText(bilhete.getNumero());
                binding.tvDetalhesVoo.setText("");
            } else {
                binding.tvRotaVoo.setText(voo.getOrigem() + " → " + voo.getDestino());

                String data = voo.getHora_partida_prevista();          // "2026-10-29 10:00:00"
                String dia = data.substring(8, 10) + "/" + data.substring(5, 7);   // "29/10"
                String hora = data.substring(11, 16);                  // "10:00"

                String detalhes = voo.getNumero() + " · " + dia + " · " + hora;

                // A porta só aparece se o voo já tiver uma
                if (voo.getPorta_embarque() != null) {
                    detalhes += " · porta " + voo.getPorta_embarque();
                }
                binding.tvDetalhesVoo.setText(detalhes);
            }


            // estado do bilhete -> texto da etiqueta
            if (bilhete.getEstado().equals("cancelado")) {
                binding.tvEstadoBilhete.setText("Cancelado");
            } else if (bilhete.getEstado().equals("utilizado")) {
                binding.tvEstadoBilhete.setText("Concluído");
            } else if (bilhete.isCheck_in()) {
                binding.tvEstadoBilhete.setText("Check-in feito");
            } else {
                binding.tvEstadoBilhete.setText("Ativo");
            }

            // clique no cartão: avisa quem estiver a ouvir que é o fragment
            binding.getRoot().setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    listener.onBilheteClick(bilhete);
                }
            });
        }
    }
}