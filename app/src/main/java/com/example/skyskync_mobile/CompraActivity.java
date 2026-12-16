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
import com.example.skyskync_mobile.modelo.Bagagem;
import com.example.skyskync_mobile.modelo.Bilhete;
import com.example.skyskync_mobile.modelo.SingletonGestorSkySync;
import com.example.skyskync_mobile.modelo.TipoBagagem;
import com.example.skyskync_mobile.modelo.Voo;

import java.util.ArrayList;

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

            // Pagar: cria o bilhete e guarda-o no singleton
            binding.btnPagar.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    comprarBilhete();
                }
            });
        }
    }

    // cria o bilhete e guarda-o no singleton (igual ao guardarLivro da ficha 8)
    private void comprarBilhete() {

        // o singleton dá o id (faz de AUTOINCREMENT)
        int idBilhete = SingletonGestorSkySync.getInstance().getNovoIdBilhete();

        // nº do bilhete: SKY-1, SKY-2, ...
        String numero = "SKY-" + idBilhete;

        double total = voo.getPreco_base() + tipoEscolhido.getPreco();

        // passageiro_id = 0 -> mais tarde vem do perfil (API)
        // data_compra = null -> mais tarde é a API que a define
        // check_in = false e data_check_in = null porque acabou de ser comprado
        Bilhete bilhete = new Bilhete(idBilhete, numero, 0, voo.getId(), total,
                false, "pago", null, null);
        SingletonGestorSkySync.getInstance().adicionarBilhete(bilhete);

        // só cria a bagagem se escolheu uma mala (id 0 = "Sem bagagem")
        if (tipoEscolhido.getId() != 0) {
            Bagagem bagagem = new Bagagem(0, idBilhete, tipoEscolhido.getId(),
                    tipoEscolhido.getPeso_maximo(), tipoEscolhido.getPreco());
            SingletonGestorSkySync.getInstance().adicionarBagagem(bagagem);
        }

        Toast.makeText(this, "Bilhete " + numero + " comprado", Toast.LENGTH_SHORT).show();

        // define-se Result OK e termina-se a Activity (volta ao detalhe do voo)
        setResult(RESULT_OK);
        finish();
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

        binding.tvValorPrecoBase.setText(voo.getPreco_base() + " €");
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
    private void atualizarTotal() {

        double precoBagagem = tipoEscolhido.getPreco();
        double total = voo.getPreco_base() + precoBagagem;

        binding.tvValorBagagem.setText(precoBagagem + " €");   // só a mala
        binding.tvTotal.setText(total + " €");                  // preço base + mala
        binding.btnPagar.setText("Pagar " + total + " €");      // botão
    }
}