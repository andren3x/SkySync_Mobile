package com.example.skyskync_mobile;

import android.content.Intent;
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

    private Passageiro passageiro;

    public PerfilFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentPerfilBinding.inflate(inflater, container, false);

        // pedido à API: é enviado o fragmento como listener => this
        // (pedido assíncrono: os campos só são preenchidos no onRefreshPerfil)
        SingletonGestorSkySync.getInstance(requireContext()).getPerfilAPI(requireContext(), this);

        binding.btnGuardar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                guardarAlteracoes();
            }
        });

        binding.btnApagar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SingletonGestorSkySync.getInstance(requireContext()).apagarPerfilAPI(requireContext(), PerfilFragment.this);
            }
        });

        return binding.getRoot();
    }


    private void guardarAlteracoes() {
        // ainda não chegaram os dados da API
        if (passageiro == null) {
            return;
        }

        if (binding.etNome.getText().toString().isEmpty()) {
            binding.etNome.setError("Nome obrigatório");
            return;
        }

        // atualizar o objeto com o que está no ecrã (setters do modelo Passageiro)
        passageiro.setNome(binding.etNome.getText().toString());
        passageiro.setEmail(binding.etEmail.getText().toString());
        passageiro.setTipo_documento(binding.spTipoDocumento.getSelectedItem().toString());
        passageiro.setNumero_documento(binding.etNumDocumento.getText().toString());
        passageiro.setNacionalidade(binding.spNacionalidade.getSelectedItem().toString());
        passageiro.setContacto(binding.etContacto.getText().toString());

        // pedido à API: o fragmento é o listener => this
        SingletonGestorSkySync.getInstance(requireContext()).editarPerfilAPI(passageiro, requireContext(), this);
    }

    // chamado pelo Singleton quando chegam os dados do perfil
    @Override
    public void onRefreshPerfil(Passageiro passageiro, String username) {
        if (passageiro != null) {

            this.passageiro = passageiro;   //  guardamos o passageiro para mais tarde se quisermos atualizr no botão 'Guardar Alterações'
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
            selecionarSpinner(binding.spTipoDocumento, passageiro.getTipo_documento());
            selecionarSpinner(binding.spNacionalidade, passageiro.getNacionalidade());

        }
    }

    // NOVO: chamado pelo Singleton quando a conta é apagada
    @Override
    public void onApagarPerfil() {
        Intent intent = new Intent(requireContext(), LoginActivity.class);
        startActivity(intent);
        requireActivity().finish();
    }

    // percorre as opções do Spinner e seleciona a que tem o valor que veio da API
    private void selecionarSpinner(Spinner spinner, String valor) {
        for (int i = 0; i < spinner.getCount(); i++) {
            if (spinner.getItemAtPosition(i).toString().equals(valor)) {
                spinner.setSelection(i);
                break;
            }
        }
    }


}