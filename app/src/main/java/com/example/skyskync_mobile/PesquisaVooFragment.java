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
import com.example.skyskync_mobile.modelo.SingletonGestorSkySync;
import com.example.skyskync_mobile.modelo.Voo;

import java.util.ArrayList;



public class PesquisaVooFragment extends Fragment {

    private FragmentPesquisaVooBinding binding;

    private ArrayList<Voo> voos;
    private ListaVoosRecyclerAdaptador adaptador;
    private ListaVoosRecyclerAdaptador.OnVooClickListener listener;

    public PesquisaVooFragment() {
        // Required empty public constructor

    }



    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        //  Pega em fragment_pesquisa_voos.xml e transforma-o numa View
        binding = FragmentPesquisaVooBinding.inflate(inflater, container,  false);


        configurarRecyclerView();
        return binding.getRoot();
    }

    private void configurarRecyclerView() {

        // obter os voos
        voos = SingletonGestorSkySync.getInstance().getVoos();

        // definir a ação do listener do fragmento
        listener = new ListaVoosRecyclerAdaptador.OnVooClickListener() {
            @Override
            public void onVooClick(Voo voo) {

                Intent intent = new Intent(requireContext(), DetalheBilheteActivity.class);
                intent.putExtra(DetalheVooActivity.DETALHEVOO, voo.getId());
                startActivity(intent);

                Toast.makeText(requireContext(), voo.getId(), Toast.LENGTH_SHORT).show();
            }
        };

        // inicializar o adaptador com a lista e o listener
        adaptador = new ListaVoosRecyclerAdaptador(voos, listener);
        // definir a forma como os livros são apresentados => lista
        binding.rvVoos.setLayoutManager(new LinearLayoutManager(requireContext()));
        // associar o adaptador à RecyclerView => rvLivros
        binding.rvVoos.setAdapter(adaptador);

    }


}