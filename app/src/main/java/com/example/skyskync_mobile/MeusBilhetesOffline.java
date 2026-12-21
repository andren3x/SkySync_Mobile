package com.example.skyskync_mobile;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.skyskync_mobile.databinding.ActivityMeusBilhetesOfflineBinding;

// ecrã aberto pelo botão "Os meus bilhetes" do login
// mostra só o BilheteFragment, sem o menu lateral
// (com internet os bilhetes vêm da API, sem internet vêm da BD local)
public class MeusBilhetesOffline extends AppCompatActivity {

    private ActivityMeusBilhetesOfflineBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMeusBilhetesOfflineBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // não deixar o conteúdo ficar por baixo das barras do sistema
        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // carregar o fragmento dos bilhetes (igual ao carregarFragmento da MenuMainActivity)
        // só na primeira vez (se o ecrã rodar, o fragmento já lá está)
        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .setReorderingAllowed(true)
                    .replace(R.id.fragmentContainer, new BilheteFragment())
                    .commit();
        }
    }

    // seta ← da barra de cima: volta ao login
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}