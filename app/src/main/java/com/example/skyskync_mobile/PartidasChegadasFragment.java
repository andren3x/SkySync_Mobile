package com.example.skyskync_mobile;

import android.graphics.Color;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import com.example.skyskync_mobile.adaptadores.PartidasChegadasAdaptador;
import com.example.skyskync_mobile.databinding.FragmentPartidasChegadasBinding;
import com.example.skyskync_mobile.modelo.SingletonGestorSkySync;
import com.example.skyskync_mobile.modelo.Voo;

import java.util.ArrayList;

public class PartidasChegadasFragment extends Fragment {

    //Guardar o binding + adaptador
    private FragmentPartidasChegadasBinding binding;
    private PartidasChegadasAdaptador adaptador;

    public PartidasChegadasFragment() {
        // Required empty public constructor
    }

    //Cria um PartidasChegadasFragment
    public static PartidasChegadasFragment newInstance() {
        PartidasChegadasFragment fragment = new PartidasChegadasFragment();
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    //Constrói o ecrã do Fragment a partir do XML
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
       binding = FragmentPartidasChegadasBinding.inflate(inflater, container, false);
       configurarLista();
       configurarBotoes();
       return binding.getRoot();
    }

    //Função/Method criado para preparar a lista
    private void configurarLista()
    {
        //Configurar os itens para lista vertical
        binding.rvPartidasChegadas.setLayoutManager(new LinearLayoutManager(requireContext()));

        //Só para parte estética
        binding.rvPartidasChegadas.addItemDecoration(
                new DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL));

        //Obtém a lista dos voos através do Singleton
        ArrayList<Voo> voos = SingletonGestorSkySync.getInstance().getVoos();
        //Cria o adaptador e entrega a lista dos voos obtida anteriormente
        //o booleano, indica a escolha se os voos são de partida ou chegada. O true equivale a partidas
        adaptador = new PartidasChegadasAdaptador(voos, true);
        //Luga o adaptador à lista. O RV interage com o adaptador
        binding.rvPartidasChegadas.setAdapter(adaptador);
    }

    // Muda entre Partidas (true) e Chegadas (false)
    private void mudarModo(boolean partidas) {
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
        adaptador.setDados(filtrarVoos(partidas), partidas);
    }

    //Method só para mudar aparência do botão consoante a escolha
    private void pintarBotao(Button botao, boolean ativo) {
        if (ativo) {
            botao.setBackgroundColor(Color.parseColor("#333333"));
            botao.setTextColor(Color.WHITE);
        } else {
            botao.setBackgroundColor(Color.WHITE);
            botao.setTextColor(Color.parseColor("#333333"));
        }
    }

    //Diz aos botões o que fazer e põe o ecrã no estado inicial
    private void configurarBotoes() {
        binding.btnPartidas.setOnClickListener(botao -> mudarModo(true));
        binding.btnChegadas.setOnClickListener(botao -> mudarModo(false));

        //Estado inicial: Partidas ativo e lista já filtrada
        mudarModo(true);
    }

    // ===== Separa partidas e chegadas a partir da lista do Singleton =====
    private ArrayList<Voo> filtrarVoos(boolean partidas) {
        ArrayList<Voo> todos = SingletonGestorSkySync.getInstance().getVoos();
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

    // Limpar o binding
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}