package com.example.skyskync_mobile;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Spinner;

import androidx.fragment.app.Fragment;

import com.example.skyskync_mobile.databinding.FragmentPerfilBinding;
import com.example.skyskync_mobile.listeners.PerfilListener;
import com.example.skyskync_mobile.modelo.Passageiro;
import com.example.skyskync_mobile.modelo.SingletonGestorSkySync;

public class PerfilFragment extends Fragment implements PerfilListener {

    private FragmentPerfilBinding binding;

    public PerfilFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentPerfilBinding.inflate(inflater, container, false);

        // pedido à API: é enviado o fragmento como listener => this
        // (pedido assíncrono: os campos só são preenchidos no onRefreshPerfil)
        SingletonGestorSkySync.getInstance(requireContext()).getPerfilAPI(requireContext(), this);

        return binding.getRoot();
    }

    // chamado pelo Singleton quando chegam os dados do perfil
    @Override
    public void onRefreshPerfil(Passageiro passageiro, String username) {
        if (passageiro != null) {
            // cabeçalho
            binding.tvNomeCabecalho.setText(passageiro.getNome());
            binding.tvEmailCabecalho.setText(passageiro.getEmail());
            binding.tvIniciais.setText(username.substring(0, 2).toUpperCase());

            // campos
            binding.etNome.setText(passageiro.getNome());
            binding.etEmail.setText(passageiro.getEmail());
            binding.etUsername.setText(username);
            binding.etNumDocumento.setText(passageiro.getNumero_documento());
            binding.etContacto.setText(passageiro.getContacto());

            // nos Spinners escolhe-se a opção com o mesmo texto
            selecionarNoSpinner(binding.spTipoDocumento, passageiro.getTipo_documento());
            selecionarNoSpinner(binding.spNacionalidade, passageiro.getNacionalidade());
        }
    }

    // percorre as opções do Spinner e seleciona a que tem o valor que veio da API
    private void selecionarNoSpinner(Spinner spinner, String valor) {
        for (int i = 0; i < spinner.getCount(); i++) {
            if (spinner.getItemAtPosition(i).toString().equals(valor)) {
                spinner.setSelection(i);
                break;
            }
        }
    }
}