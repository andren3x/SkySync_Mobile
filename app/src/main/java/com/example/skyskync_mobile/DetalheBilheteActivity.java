package com.example.skyskync_mobile;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.skyskync_mobile.databinding.ActivityDetalheBilheteBinding;
import com.example.skyskync_mobile.modelo.Bilhete;
import com.example.skyskync_mobile.modelo.SingletonGestorSkySync;
import com.example.skyskync_mobile.modelo.Voo;

public class DetalheBilheteActivity extends AppCompatActivity {

    public final static String DETALHEBILHETE = "DETALHEBILHETE";
    private ActivityDetalheBilheteBinding binding;
    private Bilhete bilhete;
    private Voo voo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityDetalheBilheteBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // recebemos no intent o id do bilhete (enviado no clique do BilheteFragment)
        int id = getIntent().getIntExtra(DETALHEBILHETE, 0);

        // com base nesse id vou buscar o bilhete e o seu voo ao singleton
        bilhete = SingletonGestorSkySync.getInstance(this).getBilhete(id);

        if (bilhete != null) {
            voo = SingletonGestorSkySync.getInstance(this).getVoo(bilhete.getVoo_id());
            apresentarBilhete();
        }
    }

    // mostra as informações do bilhete recebido
    private void apresentarBilhete() {
        setTitle("Bilhete " + bilhete.getNumero());

        // estado do bilhete -> texto da etiqueta (igual ao adaptador)
        if (bilhete.getEstado().equals("cancelado")) {
            binding.tvEstadoCheckin.setText("Cancelado");
        } else if (bilhete.getEstado().equals("utilizado")) {
            binding.tvEstadoCheckin.setText("Concluído");
        } else if (bilhete.isCheck_in()) {
            binding.tvEstadoCheckin.setText("Check-in feito");
        } else {
            binding.tvEstadoCheckin.setText("Ativo");
        }

        binding.tvTotal.setText(bilhete.getPreco_total() + " €");

        // dados do voo (vêm dentro do bilhete na API)
        if (voo != null) {
            binding.tvRota.setText(voo.getOrigem() + " → " + voo.getDestino());

            String data = voo.getHora_partida_prevista();          // "2026-12-28 17:37:00"
            String dia = data.substring(8, 10) + "/" + data.substring(5, 7);   // "28/12"
            String hora = data.substring(11, 16);                  // "17:37"

            binding.tvInfoVoo.setText(voo.getNumero() + " · " + dia);
            binding.tvPartida.setText(hora);

            // a porta só aparece se o voo já tiver uma
            if (voo.getPorta_embarque() != null) {
                binding.tvPorta.setText(voo.getPorta_embarque());
            } else {
                binding.tvPorta.setText("-");
            }
        }

        // a API ainda não envia estes dados
        binding.tvPassageiro.setText("-");
        binding.tvLugar.setText("-");
        binding.tvEmbarque.setText("-");
    }
}