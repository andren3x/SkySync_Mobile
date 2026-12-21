package com.example.skyskync_mobile;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.skyskync_mobile.databinding.ActivityDetalheBilheteBinding;
import com.example.skyskync_mobile.listeners.CancelarBilheteListener;
import com.example.skyskync_mobile.listeners.CheckinListener;
import com.example.skyskync_mobile.modelo.Bagagem;
import com.example.skyskync_mobile.modelo.Bilhete;
import com.example.skyskync_mobile.modelo.SingletonGestorSkySync;

public class DetalheBilheteActivity extends AppCompatActivity implements CancelarBilheteListener, CheckinListener {

    // chave do extra que o BilheteFragment envia no Intent
    public static final String DETALHEBILHETE = "DETALHEBILHETE";

    private ActivityDetalheBilheteBinding binding;
    private Bilhete bilhete;     // atributo: o botão de cancelar precisa dele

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

        // vai buscar o bilhete à lista que o singleton já tem
        // SEM "Bilhete" à frente: assim guarda no atributo e não numa variável nova
        bilhete = SingletonGestorSkySync.getInstance(this).getBilhete(id);
        preencherBilhete(bilhete);

        // botão "Cancelar bilhete": pede confirmação antes (igual ao remover livro da ficha 8)
        binding.btnCancelarBilhete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AlertDialog.Builder builder = new AlertDialog.Builder(DetalheBilheteActivity.this);
                builder.setTitle("Cancelar bilhete");
                builder.setMessage("Tem a certeza que pretende cancelar este bilhete?");
                builder.setPositiveButton(android.R.string.yes, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // pedido à API; a resposta chega no onBilheteCancelado
                        SingletonGestorSkySync.getInstance(DetalheBilheteActivity.this)
                                .cancelarBilheteAPI(bilhete, DetalheBilheteActivity.this, DetalheBilheteActivity.this);
                    }
                });
                builder.setNegativeButton(android.R.string.no, null);   // não faz nada
                builder.show();
            }
        });

        // botão "Fazer check-in"
        binding.btnVerCheckin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // pedido à API; a resposta chega no onCheckinFeito
                SingletonGestorSkySync.getInstance(DetalheBilheteActivity.this)
                        .checkinBilheteAPI(bilhete, DetalheBilheteActivity.this, DetalheBilheteActivity.this);
            }
        });
    }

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

        // etiqueta do estado + botões
        if (bilhete.getEstado().equals("cancelado")) {
            binding.tvEstadoCheckin.setText("Cancelado");
            binding.btnCancelarBilhete.setEnabled(false);   // já cancelado
            binding.btnVerCheckin.setEnabled(false);        // não pode fazer check-in
        } else if (bilhete.isCheck_in()) {
            binding.tvEstadoCheckin.setText("Check-in feito");
            binding.btnVerCheckin.setEnabled(false);        // check-in já feito
        } else {
            binding.tvEstadoCheckin.setText("Sem check-in");
        }

        // bagagens: uma linha por mala
        String textoBagagens = "";
        for (Bagagem bagagem : bilhete.getBagagens()) {
            textoBagagens += bagagem.getTipo() + " · " + bagagem.getPeso() + " kg · " + bagagem.getPreco() + " €\n";
        }
        if (textoBagagens.isEmpty())
            textoBagagens = "Sem bagagem";
        binding.tvMala.setText(textoBagagens.trim());
    }

    // a API cancelou o bilhete (chamado pelo singleton)
    @Override
    public void onBilheteCancelado() {
        Toast.makeText(this, "Bilhete cancelado", Toast.LENGTH_SHORT).show();
        finish();   // volta à lista "Os meus bilhetes"
    }

    // a API fez o check-in (chamado pelo singleton)
    @Override
    public void onCheckinFeito() {
        Toast.makeText(this, "Check-in feito", Toast.LENGTH_SHORT).show();
        // volta a preencher o ecrã: a etiqueta passa a "Check-in feito" e o botão fica desativado
        preencherBilhete(bilhete);
    }
}