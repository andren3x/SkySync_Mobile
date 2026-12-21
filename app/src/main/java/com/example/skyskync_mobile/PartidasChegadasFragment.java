package com.example.skyskync_mobile;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;

import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import com.example.skyskync_mobile.adaptadores.PartidasChegadasAdaptador;
import com.example.skyskync_mobile.databinding.FragmentPartidasChegadasBinding;
import com.example.skyskync_mobile.listeners.VooListener;
import com.example.skyskync_mobile.modelo.SingletonGestorSkySync;
import com.example.skyskync_mobile.modelo.Voo;

import java.util.ArrayList;

public class PartidasChegadasFragment extends Fragment implements VooListener {

    //Guardar o binding + adaptador + voos + listener
    private FragmentPartidasChegadasBinding binding;
    private ArrayList<Voo> voos;
    private PartidasChegadasAdaptador adaptador;
    private PartidasChegadasAdaptador.OnVooClickListener listener;
    private boolean modoPartidas = true;   // modo escolhido: true = partidas, false = chegadas

    public PartidasChegadasFragment() {
        // Required empty public constructor
    }

    //Constrói o ecrã do Fragment a partir do XML
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentPartidasChegadasBinding.inflate(inflater, container, false);

        // pedido à API para obter os voos (GET .../api/voos/pesquisar, sem data = todos)
        // é enviado o fragmento como listener => this
        // como não recebemos logo resposta (pedido assíncrono), não faz sentido configurar a recycler aqui
        // (igual ao getAllLivrosAPI da ficha 8)
        SingletonGestorSkySync.getInstance(requireContext()).pesquisarVoosAPI(0, 0,"", requireContext(), this);

        configurarBotoes();
        return binding.getRoot();
    }

    // verifica se já há um adaptador criado
    // se sim, atualiza a lista
    // caso contrário é necessário configurar a Recycler
    // (igual ao onRefreshListaLivros da ficha 8)
    @Override
    public void onRefreshListaVoos(ArrayList<Voo> voos) {
        if (voos != null) {
            this.voos = voos;
            if (adaptador == null) {
                configurarRecyclerView();
            } else {
                adaptador.setDados(filtrarVoos(modoPartidas), modoPartidas);
            }
        }
    }

    //Função/Method criado para preparar a lista
    private void configurarRecyclerView()
    {
        // definir a ação do listener do fragmento
        listener = new PartidasChegadasAdaptador.OnVooClickListener() {
            @Override
            public void onVooClick(Voo voo) {

                Intent intent = new Intent(requireContext(), DetalheVooActivity.class);
                intent.putExtra(DetalheVooActivity.DETALHEVOO, voo.getId());
                startActivity(intent);
            }
        };

        //Cria o adaptador e entrega a lista dos voos já filtrada (os voos vieram da API)
        //o booleano, indica a escolha se os voos são de partida ou chegada. O true equivale a partidas
        //o listener é quem o adaptador avisa quando se toca num voo
        adaptador = new PartidasChegadasAdaptador(filtrarVoos(modoPartidas), modoPartidas, listener);

        //Configurar os itens para lista vertical
        binding.rvPartidasChegadas.setLayoutManager(new LinearLayoutManager(requireContext()));

        //Só para parte estética
        binding.rvPartidasChegadas.addItemDecoration(
                new DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL));

        //Liga o adaptador à lista. O RV interage com o adaptador
        binding.rvPartidasChegadas.setAdapter(adaptador);
    }

    // Muda entre Partidas (true) e Chegadas (false)
    private void mudarModo(boolean partidas) {
        modoPartidas = partidas;   // guarda o modo escolhido

        pintarBotao(binding.btnPartidas, partidas);
        pintarBotao(binding.btnChegadas, !partidas);

        if (partidas) {
            binding.tvCabecalhoCidade.setText("Destino · Voo");
        } else {
            binding.tvCabecalhoCidade.setText("Origem · Voo");
        }

        //vai só buscar os voos com o filtro aplicado e mete-os na lista
        //Atualiza o ecrã
        //a função setDados vem do Adaptador que tem o notifyDataSetChanged()
        //só atualiza se o adaptador já existir (se a API já respondeu)
        if (adaptador != null) {
            adaptador.setDados(filtrarVoos(partidas), partidas);
        }
    }

    //Method só para mudar aparência do botão consoante a escolha
    private void pintarBotao(Button botao, boolean ativo) {
        if (ativo) {
            botao.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.azul_escuro));
            botao.setTextColor(Color.WHITE);
        } else {
            botao.setBackgroundColor(Color.WHITE);
            botao.setTextColor(ContextCompat.getColor(requireContext(), R.color.azul_escuro));
        }
    }

    //Diz aos botões o que fazer e põe o ecrã no estado inicial
    private void configurarBotoes() {
        binding.btnPartidas.setOnClickListener(botao -> mudarModo(true));
        binding.btnChegadas.setOnClickListener(botao -> mudarModo(false));

        //Estado inicial: Partidas ativo
        mudarModo(true);
    }

    //Separa partidas e chegadas a partir da lista do Singleton (já preenchida pela API)
    private ArrayList<Voo> filtrarVoos(boolean partidas) {
        ArrayList<Voo> todos = SingletonGestorSkySync.getInstance(requireContext()).getVoos();
        ArrayList<Voo> lista = new ArrayList<>();

        for (Voo voo : todos) {
            if (partidas && "LIS".equals(voo.getOrigem())) {
                lista.add(voo);
            }
            if (!partidas && "LIS".equals(voo.getDestino())) {
                lista.add(voo);
            }
        }

        return lista;
    }
}