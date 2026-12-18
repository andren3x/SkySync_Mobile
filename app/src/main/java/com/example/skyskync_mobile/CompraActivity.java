package com.example.skyskync_mobile;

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
import com.example.skyskync_mobile.listeners.CompraListener;
import com.example.skyskync_mobile.listeners.TiposBagagemListener;
import com.example.skyskync_mobile.modelo.Bilhete;
import com.example.skyskync_mobile.modelo.SingletonGestorSkySync;
import com.example.skyskync_mobile.modelo.TipoBagagem;
import com.example.skyskync_mobile.modelo.Voo;

import java.util.ArrayList;

public class CompraActivity extends AppCompatActivity implements TiposBagagemListener, CompraListener {

    private ActivityCompraBinding binding;
    private Voo voo;
    private ArrayList<TipoBagagem> tiposBagagem;
    private TipoBagagem tipoEscolhido;                        // bagagem escolhida na lista (fica null até a API responder)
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

        // recebemos no intent o id do voo (enviado no Comprar da DetalheVooActivity)
        int id = getIntent().getIntExtra(DetalheVooActivity.DETALHEVOO, 0);

        // com base nesse id vou buscar o voo ao singleton
        voo = SingletonGestorSkySync.getInstance(this).getVoo(id);

        if(voo != null){
            apresentarVoo();
            // o total NÃO é calculado aqui: ainda não há tipo escolhido (tipoEscolhido = null)
            // só é calculado no onRefreshTiposBagagem, quando a API responder

            // pedido à API para obter os tipos de bagagem (GET .../api/tipo-bagagems)
            // é enviada a activity como listener => this
            // como a resposta não é imediata (pedido assíncrono), a RecyclerView
            // só é configurada no onRefreshTiposBagagem
            SingletonGestorSkySync.getInstance(this).getTiposBagagemAPI(this, this);

            // Pagar: envia a compra à API (POST .../api/bilhetes/comprar)
            binding.btnPagar.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    comprarBilhete();
                }
            });
        }
    }

    // mostra as informações do voo recebido
    private void apresentarVoo() {
        setTitle("Comprar bilhete");

        // "2026-10-29 08:00:00" -> "29/10"
        String data = voo.getHora_partida_prevista();
        String dia = data.substring(8, 10) + "/" + data.substring(5, 7);

        // IB3101 · LIS → FCO · 29/10
        binding.tvResumoVoo.setText(voo.getNumero() + " · " + voo.getOrigem() + " → " + voo.getDestino() + " · " + dia);

        // dados do passageiro: mais tarde vêm do perfil (API)
        // binding.tvDadosPassageiro.setText(nome + " · " + documento);

        binding.tvValorPrecoBase.setText(voo.getPreco_base() + " €");
    }

    // a API respondeu: recebe os tipos já convertidos em objetos java
    // (igual ao onRefreshListaLivros da ficha 8)
    @Override
    public void onRefreshTiposBagagem(ArrayList<TipoBagagem> tipos) {
        if (tipos != null && !tipos.isEmpty()) {
            tiposBagagem = tipos;

            // a escolhida por defeito é a primeira da API: a mala de mão
            tipoEscolhido = tiposBagagem.get(0);

            configurarRecyclerView();

            // marca o RadioButton da mala de mão e calcula o total
            adaptador.setIdSelecionado(tipoEscolhido.getId());
            atualizarTotal();
        }
    }

    private void configurarRecyclerView() {

        // definir a ação do listener da activity
        listener = new TipoBagagemRecyclerAdaptador.OnTipoBagagemClickListener() {
            @Override
            public void onTipoBagagemClick(TipoBagagem tipo) {
                tipoEscolhido = tipo;
                adaptador.setIdSelecionado(tipo.getId());   // marca o RadioButton do escolhido
                atualizarTotal();
            }
        };

        // inicializar o adaptador com a lista (que veio da API) e o listener
        adaptador = new TipoBagagemRecyclerAdaptador(tiposBagagem, listener);

        // definir a forma como os tipos são apresentados -> lista
        binding.rvTiposBagagem.setLayoutManager(new LinearLayoutManager(this));

        // associar o adaptador à RecyclerView
        binding.rvTiposBagagem.setAdapter(adaptador);
    }

    // total = preço base do voo + preço da bagagem escolhida
    // (só para mostrar: o total que conta é o que a API calcular)
    private void atualizarTotal() {

        double precoBagagem = tipoEscolhido.getPreco();
        double total = voo.getPreco_base() + precoBagagem;

        binding.tvValorBagagem.setText(precoBagagem + " €");   // só a mala
        binding.tvTotal.setText(total + " €");                  // preço base + mala
        binding.btnPagar.setText("Pagar " + total + " €");      // botão
    }

    // envia a compra à API (POST): só o voo e o tipo de bagagem escolhido
    // o passageiro vem do token; número, total, estado e data são a API que define
    // a API guarda o bilhete (e a bagagem) na base de dados
    // é enviada a activity como listener => this
    private void comprarBilhete() {
        // se a lista ainda não chegou da API, ainda não há bagagem escolhida
        if (tipoEscolhido == null) {
            Toast.makeText(this, "A carregar os tipos de bagagem...", Toast.LENGTH_SHORT).show();
            return;
        }
        SingletonGestorSkySync.getInstance(this).comprarBilheteAPI(voo.getId(), tipoEscolhido.getId(), this, this);
    }

    // a API confirmou a compra e devolveu o bilhete criado na base de dados
    @Override
    public void onCompraConcluida(Bilhete bilhete) {
        Toast.makeText(this, "Bilhete " + bilhete.getNumero_bilhete() + " comprado", Toast.LENGTH_SHORT).show();

        // define-se Result OK e termina-se a Activity (volta ao detalhe do voo)
        setResult(RESULT_OK);
        finish();
    }
}