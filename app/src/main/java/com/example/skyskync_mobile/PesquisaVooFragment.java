package com.example.skyskync_mobile;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.DatePicker;
import android.widget.Toast;


import com.example.skyskync_mobile.adaptadores.ListaVoosRecyclerAdaptador;
import com.example.skyskync_mobile.databinding.FragmentPesquisaVooBinding;
import com.example.skyskync_mobile.listeners.AeroportoListener;
import com.example.skyskync_mobile.listeners.VooListener;
import com.example.skyskync_mobile.modelo.Aeroporto;
import com.example.skyskync_mobile.modelo.SingletonGestorSkySync;
import com.example.skyskync_mobile.modelo.Voo;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;


public class PesquisaVooFragment extends Fragment implements VooListener, AeroportoListener {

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

        // vai buscar os aeroportos à API para colocar nas dropdowns
        SingletonGestorSkySync.getInstance(requireContext()).getAeroportosAPI(requireContext(), this);

        pesquisarVoos(); // pede os voos


        // click no campo da data
        binding.etData.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                abrirCalendario();
            }
        });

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


    // lê os filtros e faz o pedido à API através do singleton
    private void pesquisarVoos() {
        String data = binding.etData.getText().toString().trim();

        // id do aeroporto escolhido em cada dropdown, 0 - "Qualquer"
        int origemId = 0;
        if (binding.spOrigem.getSelectedItem() != null)
            origemId = ((Aeroporto) binding.spOrigem.getSelectedItem()).getId();

        int destinoId = 0;
        if (binding.spDestino.getSelectedItem() != null)
            destinoId = ((Aeroporto) binding.spDestino.getSelectedItem()).getId();

        SingletonGestorSkySync.getInstance(requireContext())
                .pesquisarVoosAPI(origemId, destinoId, data, requireContext(), this);
    }


    // abre o calendário e escreve a data escolhida no campo, formato da API: AAAA-MM-DD
    private void abrirCalendario() {

        //ir buscar o calendario no dia de hoje
        Calendar hoje = Calendar.getInstance();
        int ano = hoje.get(Calendar.YEAR);
        int mes = hoje.get(Calendar.MONTH);
        int dia = hoje.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog calendario = new DatePickerDialog(requireContext(), new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker view, int anoEscolhido, int mesEscolhido, int diaEscolhido) {

                // janeiro comeca em 0
                String data = String.format(Locale.getDefault(), "%04d-%02d-%02d",
                        anoEscolhido, mesEscolhido + 1, diaEscolhido);
                binding.etData.setText(data);
            }
        }, ano, mes, dia);

        // não deixa escolher dias que já passaram
        calendario.getDatePicker().setMinDate(hoje.getTimeInMillis());

        calendario.show();
    }


    @Override
    public void onRefreshListaVoos(ArrayList<Voo> voos) {

        adaptador.atualizarLista(voos);
        binding.tvResultados.setText(voos.size() + " voos encontrados · preço por passageiro");
    }

    @Override
    public void onRefreshListaAeroportos(ArrayList<Aeroporto> origens, ArrayList<Aeroporto> destinos) {

        // 1ª opção de cada dropdown: "Qualquer", id 0 => sem filtro
        origens.add(0, new Aeroporto(0, "Qualquer", ""));
        destinos.add(0, new Aeroporto(0, "Qualquer", ""));

        // o ArrayAdapter liga a lista ao Spinner, usa o toString() de cada Aeroporto
        // cada Spinner recebe agora a SUA lista
        ArrayAdapter<Aeroporto> adaptadorOrigem = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item, origens);

        ArrayAdapter<Aeroporto> adaptadorDestino = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item, destinos);

        binding.spOrigem.setAdapter(adaptadorOrigem);
        binding.spDestino.setAdapter(adaptadorDestino);
    }
}