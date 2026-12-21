package com.example.skyskync_mobile;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.example.skyskync_mobile.adaptadores.ListaBilhetesRecyclerAdaptador;
import com.example.skyskync_mobile.adaptadores.ListaVoosRecyclerAdaptador;
import com.example.skyskync_mobile.databinding.FragmentBilheteBinding;
import com.example.skyskync_mobile.listeners.BilheteListener;
import com.example.skyskync_mobile.listeners.EliminarHistoricoListener;
import com.example.skyskync_mobile.modelo.Bilhete;
import com.example.skyskync_mobile.modelo.SingletonGestorSkySync;
import com.example.skyskync_mobile.modelo.Voo;

import java.util.ArrayList;

public class BilheteFragment extends Fragment implements BilheteListener, EliminarHistoricoListener {

    private FragmentBilheteBinding binding;
    private ArrayList<Bilhete> proximosVoos;
    private ArrayList<Bilhete> meusBilhetes;
    private ListaBilhetesRecyclerAdaptador adaptadorMeusBilhetes;
    private ListaBilhetesRecyclerAdaptador adaptadorProximas;
    private ListaBilhetesRecyclerAdaptador.OnBilheteClickListener listener; // o mesmo listener serve para as duas listas



    public BilheteFragment() {
        // Required empty public constructor
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        // Pega em fragment_bilhete.xml e transforma-o numa View
        binding = FragmentBilheteBinding.inflate(inflater, container, false);

        // prepara as RecyclerViews (ainda vazias)
        configurarRecyclerView();
        // botão "Apagar histórico": pede confirmação antes (igual ao remover livro da ficha 8)
        binding.btnApagarHistorico.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
                builder.setTitle("Apagar histórico");
                builder.setMessage("Vai apagar os bilhetes cancelados, utilizados e de voos que já partiram. Continuar?");
                builder.setPositiveButton(android.R.string.yes, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        SingletonGestorSkySync.getInstance(requireContext())
                                .eliminarHistoricoAPI(requireContext(), BilheteFragment.this);
                    }
                });
                builder.setNegativeButton(android.R.string.no, null);
                builder.show();
            }
        });


        return binding.getRoot();
    }

    // a API apagou o histórico: voltar a pedir a lista
    @Override
    public void onHistoricoEliminado() {
        Toast.makeText(requireContext(), "Histórico apagado", Toast.LENGTH_SHORT).show();
        SingletonGestorSkySync.getInstance(requireContext()).getBilhetesAPI(requireContext(), this);
    }
    // chamado sempre que o ecrã aparece: ao abrir e ao voltar do detalhe
    // pedido à API para obter os bilhetes do passageiro (GET .../api/bilhetes/meus)
    // a resposta chega no onRefreshListaBilhetes
    @Override
    public void onResume() {
        super.onResume();
        SingletonGestorSkySync.getInstance(requireContext()).getBilhetesAPI(requireContext(), this);
    }


    private void configurarRecyclerView() {

        // obter os bilhetes, já divididos pelo singleton
        proximosVoos = SingletonGestorSkySync.getInstance(requireContext()).getProximasViagens();

        // lista vazia; é preenchida quando a API responder (onRefreshListaBilhetes)
        meusBilhetes = new ArrayList<>();

        // definir a ação do listener do fragmento: abre o detalhe do bilhete clicado
        listener = new ListaBilhetesRecyclerAdaptador.OnBilheteClickListener() {
            @Override
            public void onBilheteClick(Bilhete bilhete) {
                Intent intent = new Intent(requireContext(), DetalheBilheteActivity.class);
                intent.putExtra(DetalheBilheteActivity.DETALHEBILHETE, bilhete.getId());
                startActivity(intent);
            }
        };


        // liga o adaptador à RecyclerView


        // inicializar os adaptadores com a lista e o listener
        // o listener porque o adaptador precisa de saber a quem avisar, que é o fragment
        adaptadorProximas = new ListaBilhetesRecyclerAdaptador(proximosVoos, listener);
        adaptadorMeusBilhetes = new ListaBilhetesRecyclerAdaptador(meusBilhetes, listener);

        // definir a forma como os bilhetes são apresentados -> lista
        binding.rvProximas.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvHistorico.setLayoutManager(new LinearLayoutManager(requireContext()));

        // associar cada adaptador à sua RecyclerView
        binding.rvProximas.setAdapter(adaptadorProximas);
        binding.rvHistorico.setAdapter(adaptadorMeusBilhetes);
    }


    // a API respondeu: os bilhetes já estão guardados no singleton
    // (igual ao onRefreshListaLivros da ficha 8)

    @Override
    public void onRefreshListaBilhetes(ArrayList<Bilhete> bilhetes) {
        // próximas viagens: só os ativos que ainda não aconteceram (o singleton filtra)
        adaptadorProximas.atualizarLista(SingletonGestorSkySync.getInstance(requireContext()).getProximasViagens());
        // histórico: todos os bilhetes do passageiro
        adaptadorMeusBilhetes.atualizarLista(bilhetes);
    }
}