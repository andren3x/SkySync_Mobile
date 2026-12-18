package com.example.skyskync_mobile;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.skyskync_mobile.databinding.ActivityDetalheBilheteBinding;
import com.example.skyskync_mobile.modelo.Bagagem;
import com.example.skyskync_mobile.modelo.Bilhete;
import com.example.skyskync_mobile.modelo.SingletonGestorSkySync;

public class DetalheBilheteActivity extends AppCompatActivity {

    // chave do extra que o BilheteFragment envia no Intent
    public static final String DETALHEBILHETE = "DETALHEBILHETE";

    private ActivityDetalheBilheteBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDetalheBilheteBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // não deixar o conteúdo ficar por baixo das barras do sistema
        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // id do bilhete clicado (enviado pelo BilheteFragment)
        int id = getIntent().getIntExtra(DETALHEBILHETE, 0);

        // vai buscar o bilhete à lista que o singleton já tem (igual à ficha 8)
        Bilhete bilhete = SingletonGestorSkySync.getInstance(this).getBilhete(id);
        preencherBilhete(bilhete);
    }

    // preenche o ecrã com os dados do bilhete
    // preenche o ecrã com os dados do bilhete
    // preenche o ecrã com os dados do bilhete
    private void preencherBilhete(Bilhete bilhete) {
        if (bilhete == null)
            return;

        // data_partida vem assim: "2026-12-21 18:13:00"
        String data = bilhete.getData_partida().substring(0, 10);   // "2026-12-21"
        String hora = bilhete.getData_partida().substring(11, 16);  // "18:13"

        binding.tvRota.setText(bilhete.getAeroportoOrigem() + " → " + bilhete.getAeroportoDestino());
        binding.tvInfoVoo.setText(bilhete.getNumero_voo() + " · " + data + " · " + bilhete.getNumero_bilhete());


        // Porta (pode vir a null)
        if (bilhete.getPorta_embarque() != null)
            binding.tvPorta.setText(bilhete.getPorta_embarque());
        else
            binding.tvPorta.setText("—");

        // Embarque: hora de partida prevista
        binding.tvEmbarque.setText(hora);
        // Partida: aeroporto de onde o voo parte
        binding.tvPartida.setText(bilhete.getAeroportoOrigem());
        // Total
        binding.tvTotal.setText(String.format("%.2f €", bilhete.getPreco()));

        // etiqueta do estado
        if (bilhete.getEstado().equals("cancelado"))
            binding.tvEstadoCheckin.setText("Cancelado");
        else if (bilhete.isCheck_in())
            binding.tvEstadoCheckin.setText("Check-in feito");
        else
            binding.tvEstadoCheckin.setText("Sem check-in");

        // bagagens: uma linha por mala
        String textoBagagens = "";
        for (Bagagem bagagem : bilhete.getBagagens()) {
            textoBagagens += bagagem.getTipo() + " · " + bagagem.getPeso() + " kg · " + bagagem.getPreco() + " €\n";
        }
        if (textoBagagens.isEmpty())
            textoBagagens = "Sem bagagem";
        binding.tvMala.setText(textoBagagens.trim());
    }
}