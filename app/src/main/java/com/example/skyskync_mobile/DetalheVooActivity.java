package com.example.skyskync_mobile;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.skyskync_mobile.databinding.ActivityDetalheVooBinding;
import com.example.skyskync_mobile.modelo.SingletonGestorSkySync;
import com.example.skyskync_mobile.modelo.Voo;

public class DetalheVooActivity extends AppCompatActivity {


    //String para enviar o ID à compra Activity no PutExtra do Intent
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

        voo = SingletonGestorSkySync.getInstance().getVoo(id);

        if(voo != null){
            apresentarVoo();
        }
    }

    private void apresentarVoo() {
        setTitle("Detalhes do Voo: " + voo.getNumero());

        // Primeiro Cartão
        binding.tvOrigem.setText(voo.getOrigem());
        binding.tvDestino.setText(voo.getDestino());
        binding.tvPartida.setText(voo.getHora_partida());
        binding.tvEscalas.setText("Voo tem 1 escala");
        binding.tvChegada.setText(voo.getHora_chegada());

        // Segundo Cartão
        binding.tvEstado.setText(voo.getEstado());
        binding.tvPorta.setText(voo.getPorta_embarque());
        binding.tvPreco.setText(voo.getPreco_base() + "");
        binding.tvAviao.setText(voo.getAviao_id() + "");

        //Terceiro Cartão
        binding.tvPercursoOrigem.setText(voo.getOrigem());
        binding.tvPercursoOrigemHora.setText(voo.getHora_partida());
        // Escala de exemplo (mais tarde vem da API)
        binding.tvPercursoEscala.setText("1º Escala + Madrid ");
        binding.tvPercursoEscalaHora.setText("Chegada 13:05 · Partida 14:20");
        binding.tvPercursoDestino.setText(voo.getDestino());
        binding.tvPercursoDestinoHora.setText("Chegada " + voo.getHora_chegada() +"");

        //Barra de baixo
        binding.tvNumPassageiros.setText("1 passageiro");
        binding.tvTotal.setText(voo.getPreco_base() + "");


    }

    public void onClickComprar(View view) {
        Intent intent = new Intent(this, CompraActivity.class);
        intent.putExtra(DETALHEVOO, voo.getId());
        startActivity(intent);
    }
}