package com.example.skyskync_mobile;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.skyskync_mobile.databinding.ActivityDetalheVooBinding;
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

        setContentView(R.layout.activity_detalhe_voo);
        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        int id = getIntent().getByteExtra(DETALHEVOO, 0);

        voo = SingletonGestorSkySync.getInstance().getVoos(id);

        if(voo != null){
            apresentarVoo();
        }
    }

    private void apresentarVoo() {
        setTitle("Detalhes do Voo: " + voo.getNumero());
        binding.tvOrigem.setText(voo.getOrigem());
        binding.tvChegada.setText(voo.getDestino());
        binding.tvPartida.setText(voo.getHora_partida());
        binding.tvEscalas.setText("Voo tem 1 escala");
        binding.tvChegada.setText(voo.getHora_chegada());

        binding.tvEstado.setText(voo.getEstado());



    }
}