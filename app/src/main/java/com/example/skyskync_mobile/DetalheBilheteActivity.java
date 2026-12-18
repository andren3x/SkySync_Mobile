package com.example.skyskync_mobile;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.skyskync_mobile.databinding.ActivityDetalheBilheteBinding;
import com.example.skyskync_mobile.listeners.DetalheBilheteListener;
import com.example.skyskync_mobile.modelo.Bagagem;
import com.example.skyskync_mobile.modelo.Bilhete;
import com.example.skyskync_mobile.modelo.SingletonGestorSkySync;

public class DetalheBilheteActivity extends AppCompatActivity implements DetalheBilheteListener {

    public final static String DETALHEBILHETE = "DETALHEBILHETE";
    private ActivityDetalheBilheteBinding binding;
    private Bilhete bilhete;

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

        // pedido à API para obter o bilhete (GET .../api/bilhetes/meu-bilhete?id=...)
        // é enviada a activity como listener => this
        // como a resposta não é imediata (pedido assíncrono), o ecrã
        // só é preenchido no onRefreshDetalheBilhete
        SingletonGestorSkySync.getInstance(this).getDetalheBilheteAPI(id, this, this);
    }

    // a API respondeu: recebe o bilhete já convertido em objeto java
    @Override
    public void onRefreshDetalheBilhete(Bilhete bilhete) {
        if (bilhete != null) {
            this.bilhete = bilhete;
            apresentarBilhete();
            apresentarBagagens();
        }
    }

    // mostra as informações do bilhete recebido
    private void apresentarBilhete() {
        setTitle("Bilhete " + bilhete.getNumero_bilhete());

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

        // os dados do voo já vêm dentro do bilhete
        binding.tvRota.setText(bilhete.getAeroportoOrigem() + " → " + bilhete.getAeroportoDestino());

        String data = bilhete.getData_partida();               // "2026-12-28 17:37:00"
        String dia = data.substring(8, 10) + "/" + data.substring(5, 7);   // "28/12"
        String hora = data.substring(11, 16);                  // "17:37"

        binding.tvInfoVoo.setText(bilhete.getNumero_voo() + " · " + dia);
        binding.tvPartida.setText(hora);
        binding.tvTotal.setText(bilhete.getPreco() + " €");

        // a porta só aparece se o voo já tiver uma
        if (bilhete.getPorta_embarque() != null) {
            binding.tvPorta.setText(bilhete.getPorta_embarque());
        } else {
            binding.tvPorta.setText("-");
        }

        // a API ainda não envia estes dados
        binding.tvPassageiro.setText("-");
        binding.tvLugar.setText("-");
        binding.tvEmbarque.setText("-");
    }

    // mostra as bagagens deste bilhete, uma por linha (só consulta, sem editar)
    private void apresentarBagagens() {
        if (bilhete.getBagagens().isEmpty()) {
            binding.tvMala.setText("Sem bagagem");
        } else {
            String texto = "";
            for (Bagagem bagagem : bilhete.getBagagens()) {
                // a partir da segunda bagagem, muda de linha
                if (!texto.isEmpty()) {
                    texto += "\n";
                }
                texto += "Bagagem · " + bagagem.getPeso() + " kg · " + bagagem.getPreco() + " €";
            }
            binding.tvMala.setText(texto);
        }
    }
}