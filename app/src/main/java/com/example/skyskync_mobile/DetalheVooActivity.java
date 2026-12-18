package com.example.skyskync_mobile;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.skyskync_mobile.databinding.ActivityDetalheVooBinding;
import com.example.skyskync_mobile.modelo.Escala;
import com.example.skyskync_mobile.modelo.SingletonGestorSkySync;
import com.example.skyskync_mobile.modelo.Voo;

public class DetalheVooActivity extends AppCompatActivity {


    public final static String DETALHEVOO = "DETALHEVOO";
    private ActivityDetalheVooBinding binding;
    private Voo voo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityDetalheVooBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());


        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        int id = getIntent().getIntExtra(DETALHEVOO, 0);

        voo = SingletonGestorSkySync.getInstance(this).getVoo(id);

        if(voo != null){
            apresentarVoo();
        }
    }

    private void apresentarVoo() {
        setTitle("Detalhes do Voo: " + voo.getNumero());

        // Primeiro Cartão
        binding.tvOrigem.setText(voo.getOrigem());
        binding.tvDestino.setText(voo.getDestino());
        binding.tvPartida.setText(formatarData(voo.getHora_partida_prevista()));
        binding.tvChegada.setText(formatarData(voo.getHora_chegada_prevista()));

        // nº de escalas: 0 = voo direto
        int numEscalas = voo.getEscalas().size();
        if (numEscalas == 0) {
            binding.tvEscalas.setText("Voo direto");
        } else if (numEscalas == 1) {
            binding.tvEscalas.setText("1 escala");
        } else {
            binding.tvEscalas.setText(numEscalas + " escalas");
        }

        // Segundo Cartão
        binding.tvEstado.setText(voo.getEstado());
        binding.tvPorta.setText(voo.getPorta_embarque());
        binding.tvPreco.setText(voo.getPreco_base() + "");
        binding.tvAviao.setText(voo.getAviao_id() + "");

        //Terceiro Cartão
        binding.tvPercursoOrigem.setText(voo.getOrigem());
        binding.tvPercursoOrigemHora.setText("Partida " + formatarData(voo.getHora_partida_prevista()));

        // escalas: o nome e as horas de cada escala vão para o mesmo TextView
        if (numEscalas == 0) {
            binding.tvPercursoEscala.setText("Voo direto, sem escalas");
        } else {
            String escalasTexto = "";
            for (Escala escala : voo.getEscalas()) {
                // a partir da segunda escala, deixa uma linha em branco a separar
                if (!escalasTexto.isEmpty()) {
                    escalasTexto += "\n\n";
                }
                escalasTexto += escala.getOrdem() + "ª escala · " + escala.getAeroporto() + "\n"
                        + "Chegada " + formatarData(escala.getHora_chegada())
                        + " · Partida " + formatarData(escala.getHora_partida());
            }
            binding.tvPercursoEscala.setText(escalasTexto);
        }

        binding.tvPercursoDestino.setText(voo.getDestino());
        binding.tvPercursoDestinoHora.setText("Chegada " + formatarData(voo.getHora_chegada_prevista()));

        //Barra de baixo
        binding.tvNumPassageiros.setText("1 passageiro");
        binding.tvTotal.setText(voo.getPreco_base() + "");

    }

    // "2026-12-28 17:37:00" -> "28/12 17:37"
    private String formatarData(String data) {
        String dia = data.substring(8, 10) + "/" + data.substring(5, 7);
        String hora = data.substring(11, 16);
        return dia + " " + hora;
    }

    public void Comprar(View view) {
        // comprar precisa de conta: se não há token (convidado), manda para o login
        SharedPreferences shared = getSharedPreferences("DADOS_USER", Context.MODE_PRIVATE);
        String token = shared.getString(MenuMainActivity.TOKEN, "");

        if (token.isEmpty()) {
            Toast.makeText(this, "Inicie sessão para comprar um bilhete", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
            return;
        }

        Intent intent = new Intent(this, CompraActivity.class);
        intent.putExtra(DETALHEVOO, voo.getId());
        startActivity(intent);
    }
}