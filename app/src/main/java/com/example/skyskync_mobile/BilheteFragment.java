package com.example.skyskync_mobile;

import android.content.Intent;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.skyskync_mobile.adaptadores.ListaBilhetesRecyclerAdaptador;
import com.example.skyskync_mobile.adaptadores.ListaVoosRecyclerAdaptador;
import com.example.skyskync_mobile.databinding.FragmentBilheteBinding;
import com.example.skyskync_mobile.listeners.BilheteListener;
import com.example.skyskync_mobile.modelo.Bilhete;
import com.example.skyskync_mobile.modelo.SingletonGestorSkySync;

import java.util.ArrayList;

public class BilheteFragment extends Fragment implements BilheteListener {

    private FragmentBilheteBinding binding;
    private ArrayList<Bilhete> proximosVoos;
    private ArrayList<Bilhete> historico;
    private ArrayList<Bilhete> bilhetes;
    private ListaVoosRecyclerAdaptador adaptadorMeusBilhetes;
    private ListaBilhetesRecyclerAdaptador adaptadorProximas;
    private ListaBilhetesRecyclerAdaptador adaptadorHistorico;
    private ListaBilhetesRecyclerAdaptador.OnBilheteClickListener listener; // o mesmo listener serve para as duas listas



    public BilheteFragment() {
        // Required empty public constructor
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        // Pega em fragment_bilhete.xml e transforma-o numa View
        binding = FragmentBilheteBinding.inflate(inflater, container, false);

        // pedido à API para obter os bilhetes do passageiro (GET .../api/bilhetes/meus)
        // é enviado o fragment como listener => this
        // como a resposta não é imediata (pedido assíncrono), as RecyclerViews
        // só são configuradas no onRefreshListaBilhetes
        SingletonGestorSkySync.getInstance(requireContext()).getBilhetesAPI(requireContext(), this);

        return binding.getRoot();
    }

    // a API respondeu: os bilhetes já estão guardados no singleton
    // (igual ao onRefreshListaLivros da ficha 8)
    @Override
    public void onRefreshListaBilhetes(ArrayList<Bilhete> bilhetes) {
        if (bilhetes != null) {
            configurarRecyclerView();
        }
    }

    private void configurarRecyclerView() {

        // obter os bilhetes, já divididos pelo singleton
        proximosVoos = SingletonGestorSkySync.getInstance(requireContext()).getProximasViagens();
        historico = SingletonGestorSkySync.getInstance(requireContext()).getHistorico();

        bilhetes = new ArrayList<>();

        // definir a ação do listener do fragmento: abre o detalhe do bilhete clicado
        listener = new ListaBilhetesRecyclerAdaptador.OnBilheteClickListener() {
            @Override
            public void onBilheteClick(Bilhete bilhete) {
                Intent intent = new Intent(requireContext(), DetalheBilheteActivity.class);
                intent.putExtra(DetalheBilheteActivity.DETALHEBILHETE, bilhete.getId());
                startActivity(intent);
            }

            adaptadorMeusBilhetes = new ListaBilhetesRecyclerAdaptador(voos, listener);
            // definir a forma como os livros são apresentados, em lista vertical
             binding.rvVoos.setLayoutManager(new LinearLayoutManager(requireContext()));
            // liga o adaptador à RecyclerView
        binding.rvVoos.setAdapter(adaptador);
        };



        // inicializar os adaptadores com a lista e o listener
        // o listener porque o adaptador precisa de saber a quem avisar, que é o fragment
        adaptadorProximas = new ListaBilhetesRecyclerAdaptador(proximosVoos, listener);
        adaptadorHistorico = new ListaBilhetesRecyclerAdaptador(historico, listener);

        // definir a forma como os bilhetes são apresentados -> lista
        binding.rvProximas.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvHistorico.setLayoutManager(new LinearLayoutManager(requireContext()));

        // associar cada adaptador à sua RecyclerView
        binding.rvProximas.setAdapter(adaptadorProximas);
        binding.rvHistorico.setAdapter(adaptadorHistorico);
    }
}