package com.example.skyskync_mobile;

import android.content.Intent;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;


import com.example.skyskync_mobile.adaptadores.ListaVoosRecyclerAdaptador;
import com.example.skyskync_mobile.databinding.FragmentPesquisaVooBinding;
import com.example.skyskync_mobile.listeners.VooListener;
import com.example.skyskync_mobile.modelo.SingletonGestorSkySync;
import com.example.skyskync_mobile.modelo.Voo;

import java.util.ArrayList;



public class PesquisaVooFragment extends Fragment implements VooListener {

    private FragmentPesquisaVooBinding binding;

    private ArrayList<Voo> voos;
    private ListaVoosRecyclerAdaptador adaptador;
    private ListaVoosRecyclerAdaptador.OnVooClickListener listener;

    public PesquisaVooFragment() {
        // Required empty public constructor

    }

    // O Fragmento prepara a Lista ainda (Vazia!)
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        //  Pega em fragment_pesquisa_voos.xml e transforma-o numa View
        binding = FragmentPesquisaVooBinding.inflate(inflater, container,  false);

        configurarRecyclerView();

        // o botão fica pronto
        binding.btnPesquisar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pesquisarVoos();
            }
        });

        pesquisarVoos(); // pede os voos

        return binding.getRoot(); // o ecrã aparece
    }

    private void configurarRecyclerView() {

        // a lista começa vazia, os voos vêm da API quando se carrega em Pesquisar
        voos = new ArrayList<>();

        // o que fazer no click de um voo
        listener = new ListaVoosRecyclerAdaptador.OnVooClickListener() {
            @Override
            public void onVooClick(Voo voo) {

                Intent intent = new Intent(requireContext(), DetalheVooActivity.class);
                intent.putExtra(DetalheVooActivity.DETALHEVOO, voo.getId());
                startActivity(intent);
            }
        };
        //  adaptador com a lista e o listener
        adaptador = new ListaVoosRecyclerAdaptador(voos, listener);
        // definir a forma como os livros são apresentados, em lista vertical
        binding.rvVoos.setLayoutManager(new LinearLayoutManager(requireContext()));
        // liga o adaptador à RecyclerView
        binding.rvVoos.setAdapter(adaptador);

        // salta outra vez para o onCreateView();
    }


    // lê a data e faz o pedido à API através do singleton
    private void pesquisarVoos() {
        String data = binding.etData.getText().toString().trim();   // formato AAAA-MM-DD

        SingletonGestorSkySync.getInstance(requireContext())
                .pesquisarVoosAPI(data, requireContext(), this);
    }


    @Override
    public void onRefreshListaVoos(ArrayList<Voo> voos) {

        adaptador.atualizarLista(voos);
        binding.tvResultados.setText(voos.size() + " voos encontrados · preço por passageiro");
    }

}