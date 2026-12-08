package com.example.skyskync_mobile;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.skyskync_mobile.adaptadores.TipoBagagemRecyclerAdaptador;
import com.example.skyskync_mobile.databinding.ActivityCompraBinding;
import com.example.skyskync_mobile.modelo.SingletonGestorSkySync;
import com.example.skyskync_mobile.modelo.TipoBagagem;
import com.example.skyskync_mobile.modelo.Voo;

import java.util.ArrayList;
import java.util.Locale;

public class CompraActivity extends AppCompatActivity {


    public final static String COMPRAVOO = "COMPRAVOO";
    private ActivityCompraBinding binding;
    private Voo voo;
    private ArrayList<TipoBagagem> tiposBagagem;
    private TipoBagagem tipoEscolhido;                        // bagagem escolhida na lista
    private TipoBagagemRecyclerAdaptador adaptador;
    private TipoBagagemRecyclerAdaptador.OnTipoBagagemClickListener listener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityCompraBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());


        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        int id = getIntent().getIntExtra(COMPRAVOO, 0);

        voo = SingletonGestorSkySync.getInstance().getVoo(id);

        if(voo != null){
            apresentarVoo();
            configurarRecyclerView();
            atualizarTotal();

            // Pagar: por agora só simula, mais tarde faz o pedido de compra à API
            binding.btnPagar.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(CompraActivity.this, "Compra: " + tipoEscolhido.getNome(), Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void apresentarVoo() {
        setTitle("Comprar bilhete");

        // "2026-10-29 08:00:00" -> "29/10"
        String data = voo.getHora_partida_prevista();
        String dia = data.substring(8, 10) + "/" + data.substring(5, 7);

        // IB3101 · LIS → FCO · 29/10
        binding.tvResumoVoo.setText(voo.getNumero() + " · " + voo.getOrigem() + " → " + voo.getDestino() + " · " + dia);

        // dados do passageiro: mais tarde vêm do perfil (API)
        // binding.tvDadosPassageiro.setText(nome + " · " + documento);

        binding.tvValorPrecoBase.setText(String.format(new Locale("pt", "PT"), "%.2f €", voo.getPreco_base()));
    }

    private void configurarRecyclerView() {

        // obter os tipos de bagagem do singleton
        tiposBagagem = SingletonGestorSkySync.getInstance().getTiposBagagem();

        // opção "Sem bagagem" no início da lista (id 0, preço 0) -> não existe na BD, é só do ecrã
        tiposBagagem.add(0, new TipoBagagem(0, "Sem bagagem", 0, 0));
        tipoEscolhido = tiposBagagem.get(0);

        // definir a ação do listener da activity
        listener = new TipoBagagemRecyclerAdaptador.OnTipoBagagemClickListener() {
            @Override
            public void onTipoBagagemClick(TipoBagagem tipo) {
                tipoEscolhido = tipo;
                adaptador.setIdSelecionado(tipo.getId());   // marca o RadioButton do escolhido
                atualizarTotal();
            }
        };

        // inicializar o adaptador com a lista e o listener
        adaptador = new TipoBagagemRecyclerAdaptador(tiposBagagem, listener);

        // definir a forma como os tipos são apresentados -> lista
        binding.rvTiposBagagem.setLayoutManager(new LinearLayoutManager(this));

        // associar o adaptador à RecyclerView
        binding.rvTiposBagagem.setAdapter(adaptador);
    }

    // total = preço base do voo + preço da bagagem escolhida
    // (só para mostrar: o total que conta é o que a API calcular)
    @SuppressLint("SetTextI18n")
    private void atualizarTotal() {

        double precoBagagem = tipoEscolhido.getPreco();
        double totalNumber = voo.getPreco_base() + precoBagagem;
        String total = totalNumber + "";

        binding.tvValorBagagem.setText("Pagar %.2f €" + total);
        binding.tvTotal.setText("Pagar %.2f €" + total);
        binding.btnPagar.setText("Pagar %.2f €" + total);
    }
}