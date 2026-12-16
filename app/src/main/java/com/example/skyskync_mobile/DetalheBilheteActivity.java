package com.example.skyskync_mobile;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.skyskync_mobile.databinding.ActivityDetalheBilheteBinding;
import com.example.skyskync_mobile.modelo.Bagagem;
import com.example.skyskync_mobile.modelo.Bilhete;
import com.example.skyskync_mobile.modelo.SingletonGestorSkySync;
import com.example.skyskync_mobile.modelo.TipoBagagem;
import com.example.skyskync_mobile.modelo.Voo;

public class DetalheBilheteActivity extends AppCompatActivity {

    public final static String IDBILHETE = "IDBILHETE";
    private ActivityDetalheBilheteBinding binding;
    private Bilhete bilhete;
    private Voo voo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        // ViewBinding em vez do setContentView(R.layout...) (igual à ficha 8)
        binding = ActivityDetalheBilheteBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // recebemos no intent o id do bilhete
        int id = getIntent().getIntExtra(IDBILHETE, 0);

        // com base nesse id vou buscar o bilhete ao singleton
        bilhete = SingletonGestorSkySync.getInstance().getBilhete(id);

        if (bilhete != null) {
            // o bilhete só guarda o voo_id: o voo completo vem do singleton
            voo = SingletonGestorSkySync.getInstance().getVoo(bilhete.getVoo_id());
            apresentarBilhete();
            apresentarBagagem();

            binding.btnCancelarBilhete.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    cancelarBilhete();
                }
            });

            // check-in: ainda não implementado
            binding.btnVerCheckin.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(DetalheBilheteActivity.this, "Check-in ainda não disponível", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    // preenche o cartão do bilhete (igual ao apresentarLivro da ficha 8)
    private void apresentarBilhete() {
        setTitle("Bilhete " + bilhete.getNumero());

        binding.tvRota.setText(voo.getOrigem() + " → " + voo.getDestino());

        String data = voo.getHora_partida_prevista();                       // "2026-10-29 10:00:00"
        String dia = data.substring(8, 10) + "/" + data.substring(5, 7);    // "29/10"
        String hora = data.substring(11, 16);                               // "10:00"

        binding.tvInfoVoo.setText(voo.getNumero() + " · " + dia);
        binding.tvPartida.setText(hora);

        // a porta pode ser null (ainda não atribuída)
        if (voo.getPorta_embarque() != null) {
            binding.tvPorta.setText(voo.getPorta_embarque());
        } else {
            binding.tvPorta.setText("—");
        }

        // ainda não temos estes dados (mais tarde vêm da API)
        binding.tvPassageiro.setText("—");
        binding.tvLugar.setText("—");
        binding.tvEmbarque.setText("—");

        binding.tvTotal.setText(bilhete.getPreco_total() + " €");

        // estado do bilhete -> texto da etiqueta (mesma lógica do adaptador)
        if (bilhete.getEstado().equals("cancelado")) {
            binding.tvEstadoCheckin.setText("Cancelado");
        } else if (bilhete.getEstado().equals("utilizado")) {
            binding.tvEstadoCheckin.setText("Concluído");
        } else if (bilhete.isCheck_in()) {
            binding.tvEstadoCheckin.setText("Check-in feito");
        } else {
            binding.tvEstadoCheckin.setText("Ativo");
        }

        // bilhete cancelado ou utilizado já não pode ser cancelado -> esconde os botões
        if (bilhete.getEstado().equals("cancelado") || bilhete.getEstado().equals("utilizado")) {
            binding.btnCancelarBilhete.setVisibility(View.GONE);
            binding.btnVerCheckin.setVisibility(View.GONE);
        }
    }

    // mostra a mala do bilhete; se não tiver mala esconde o cartão
    private void apresentarBagagem() {
        Bagagem bagagem = SingletonGestorSkySync.getInstance().getBagagemBilhete(bilhete.getId());

        if (bagagem == null) {
            binding.layoutMala.setVisibility(View.GONE);
            return;
        }

        // o nome vem do tipo de bagagem ("Porão 23 kg")
        TipoBagagem tipo = SingletonGestorSkySync.getInstance().getTipoBagagem(bagagem.getTipo_bagagem_id());
        if (tipo != null) {
            binding.tvMala.setText(tipo.getNome());
        }
        binding.tvPrecoMala.setText(bagagem.getPreco() + " €");
    }

    // AlertDialog de confirmação (igual ao remover livro da ficha 8)
    private void cancelarBilhete() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Cancelar bilhete");
        builder.setMessage("Tem a certeza que pretende cancelar o bilhete " + bilhete.getNumero() + "?");
        builder.setPositiveButton(android.R.string.yes, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                // atualizar o modelo de dados no singleton
                SingletonGestorSkySync.getInstance().cancelarBilhete(bilhete.getId());
                // voltar ao fragmento e enviar RESULT_OK para ele atualizar as listas
                setResult(RESULT_OK);
                finish();
            }
        });
        builder.setNegativeButton(android.R.string.no, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                // não faz nada
            }
        });
        builder.show();
    }
}