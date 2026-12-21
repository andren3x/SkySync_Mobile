package com.example.skyskync_mobile;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import com.example.skyskync_mobile.databinding.ActivityMenuMainBinding;
import com.example.skyskync_mobile.databinding.NavHeaderMainBinding;
import com.example.skyskync_mobile.modelo.SingletonGestorSkySync;
import com.google.android.material.navigation.NavigationView;

public class MenuMainActivity extends AppCompatActivity {

    private ActivityMenuMainBinding binding;
    public final static String USERNAME = "USERNAME";


    public static final String TOKEN = "TOKEN";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityMenuMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());


        ViewCompat.setOnApplyWindowInsetsListener(binding.drawerLayout, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        carregarToolbar();
        carregarCabecalho();
        // acabou de fazer login (o username vem no Intent da LoginActivity):
        // descarrega os bilhetes e guarda-os na BD local, para estarem disponíveis sem internet
        if (getIntent().getStringExtra(USERNAME) != null) {
            SingletonGestorSkySync.getInstance(this).getBilhetesAPI(this, null);
        }

        configurarMenuConvidado();

        // Ao abrir a app, mostra logo a pesquisa de voos
        carregarFragmentoInicial();

        // Cick dos fragmentos
        binding.navigationView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(MenuItem menuItem) {
                return selecionarItemMenu(menuItem);
            }
        });
    }


    private void carregarToolbar() {
        setSupportActionBar(binding.toolbar);
        ActionBarDrawerToggle drawerToggle = new ActionBarDrawerToggle(this,
                binding.drawerLayout, binding.toolbar, R.string.menu_abrir,
                R.string.menu_fechar);
        binding.drawerLayout.addDrawerListener(drawerToggle);
        drawerToggle.syncState();
        drawerToggle.getDrawerArrowDrawable().setColor(ContextCompat.getColor(this
                , android.R.color.white));
    }

    private void carregarCabecalho() {
        // username e token recebidos no intent proveniente da LoginActivity
        String username = getIntent().getStringExtra(USERNAME);
        String token = getIntent().getStringExtra(TOKEN);

        // acedo à Shared (ficheiro DADOS_USER)
        SharedPreferences shared = getSharedPreferences("DADOS_USER", Context.MODE_PRIVATE);
        if (username != null) {
            // veio do login: abrir em modo de edição para gravar o username e o token
            SharedPreferences.Editor editor = shared.edit();
            editor.putString(USERNAME, username);
            editor.putString(TOKEN, token);
            editor.apply();
        } else {
            // não veio no intent: vai buscar o último que ficou guardado
            username = shared.getString(USERNAME, "Convidado");
        }

        View headerView;
        if (binding.navigationView.getHeaderCount() > 0) {
            // tenho de aceder ao navigationView para depois obter o header
            headerView = binding.navigationView.getHeaderView(0);
            // a classe binding gerada para o layout nav_header_main => NavHeaderMainBinding
            NavHeaderMainBinding headerBinding = NavHeaderMainBinding.bind(headerView);
            // a partir do headerBinding consigo aceder aos componentes que tenho nesse layout
            headerBinding.tvUsername.setText(username);
        }
    }

    // Para carregar o primeiro fragmento a aparecer
    private void carregarFragmentoInicial() {

        // Primeiro seleciona o item + alterar o titulo da tool bar + carregar fragmento (PesquisaVooFragment)
        carregarFragmento(new PesquisaVooFragment());
        binding.navigationView.setCheckedItem(R.id.navPesquisa);
        MenuItem item = binding.navigationView.getMenu().findItem(R.id.navPesquisa);
        getSupportActionBar().setTitle(item.getTitle());
    }



    // Click no fragmento e o seu carregamento

    private boolean selecionarItemMenu (MenuItem menuItem)
    {
        int id = menuItem.getItemId();

        if (id == R.id.navPerfil) {
            binding.toolbar.setTitle(menuItem.getTitle());
            carregarFragmento(new PerfilFragment());
            Toast.makeText(this, "Menu Perfil", Toast.LENGTH_SHORT).show();

        } else if (id == R.id.navPesquisa){
            binding.toolbar.setTitle(menuItem.getTitle());
            carregarFragmento(new PesquisaVooFragment());
            Toast.makeText(this, "Menu Pesquisa", Toast.LENGTH_SHORT).show();
            } else if (id == R.id.navPartidasChegadas){
            binding.toolbar.setTitle(menuItem.getTitle());
            carregarFragmento(new PartidasChegadasFragment());
            Toast.makeText(this, "Menu Partidas Chegadas", Toast.LENGTH_SHORT).show();
        } else if (id == R.id.navBilhetes){
            binding.toolbar.setTitle(menuItem.getTitle());
            carregarFragmento(new BilheteFragment());
            Toast.makeText(this, "Menu Bilhetes", Toast.LENGTH_SHORT).show();
        } else if (id == R.id.navLogout){
            terminarSessao();
            return true;   // não marca o item nem fecha a gaveta, porque a activity vai terminar
        }

            menuItem.setChecked(true); // fica marcado
            binding.drawerLayout.closeDrawer(GravityCompat.START); // fecha a gaveta
            return true;
        }



    // avisa a API, limpa a sessão e a BD local e volta ao login
    private void terminarSessao() {
        // 1º avisar a API (ANTES de apagar o token, porque o pedido usa-o)
        SingletonGestorSkySync.getInstance(this).logoutAPI(this);

        // 2º apagar os dados da sessão (o IP do servidor fica guardado)
        SharedPreferences shared = getSharedPreferences("DADOS_USER", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = shared.edit();
        editor.remove(TOKEN);
        editor.remove(USERNAME);
        editor.apply();

        Intent intent = new Intent(this, LoginActivity.class);
        startActivity(intent);
        finish();
    }
    // se não há token guardado, é um convidado:
    // esconde o Perfil e os Bilhetes (precisam de login) e o Logout passa a "Iniciar sessão"
    private void configurarMenuConvidado() {
        SharedPreferences shared = getSharedPreferences("DADOS_USER", Context.MODE_PRIVATE);
        String token = shared.getString(TOKEN, "");

        if (token.isEmpty()) {
            Menu menu = binding.navigationView.getMenu();
            menu.findItem(R.id.navPerfil).setVisible(false);
            menu.findItem(R.id.navBilhetes).setVisible(false);
            menu.findItem(R.id.navLogout).setTitle("Iniciar sessão");
        }
    }

    private void carregarFragmento(Fragment fragmento){
        getSupportFragmentManager()
                .beginTransaction()
                .setReorderingAllowed(true)
                .replace(R.id.fragmentContainer, fragmento)
                .commit();
    }

}