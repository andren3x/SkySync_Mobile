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

import com.example.skyskync_mobile.databinding.ActivityLoginBinding;
import com.example.skyskync_mobile.listeners.LoginListener;
import com.example.skyskync_mobile.modelo.SingletonGestorSkySync;
import com.example.skyskync_mobile.utils.SkySyncJsonParse;

public class LoginActivity extends AppCompatActivity implements LoginListener {   // (1)

    private ActivityLoginBinding binding;
    private String username;                                                      // (2)

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());


        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        // FAB → abre o ecrã de configuração do servidor da API
        binding.fabAPI.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivity.this, ApiActivity.class);
                startActivity(intent);
            }
        });


        // botão "Ver bilhetes offline"
        // sem internet → abre os bilhetes guardados no telemóvel
        // com internet → pede para fazer login (os bilhetes atualizados estão no menu)
        binding.btnBilhetesOffline.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (SkySyncJsonParse.isConnectionInternet(LoginActivity.this)) {
                    Toast.makeText(LoginActivity.this, "Já tem internet. Por favor, faça login", Toast.LENGTH_SHORT).show();
                    return;   // sai: não abre os bilhetes offline
                }

                Intent intent = new Intent(LoginActivity.this, MeusBilhetesOffline.class);
                startActivity(intent);
            }
        });
    }






    public void onClickEntrar(View view) {

        // Sem internet não dá para fazer login,
        // mostra o botão para ver os bilhetes guardados no telemóvel
        if (!SkySyncJsonParse.isConnectionInternet(this)) {
            Toast.makeText(this, "Sem ligação", Toast.LENGTH_SHORT).show();
            binding.btnBilhetesOffline.setVisibility(View.VISIBLE);
            return;   // sai: não tenta fazer o login
        }

        username = binding.etUsername.getText().toString();
        String password = binding.etPassword.getText().toString();

        if(!isPasswordValida(password)){
            binding.etPassword.setError("Password Incorreta");
            return;
        }
        // pedido à API: é enviada a activity como listener => this
        // (o menu só abre quando a API responder, no onValidateLogin)
        // o primeiro this é o Context, e o segundo é o LoginListener
        SingletonGestorSkySync.getInstance(getApplicationContext()).loginAPI(username, password, this, this);
    }

    // chamado pelo Singleton quando a API responde ao login                (4)
    @Override
    public void onValidateLogin(String token) {
        if (token != null) {
            Intent intent = new Intent(this, MenuMainActivity.class);
            intent.putExtra(MenuMainActivity.USERNAME, username);
            intent.putExtra(MenuMainActivity.TOKEN, token);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Username ou password errados", Toast.LENGTH_SHORT).show();
        }
    }

    // password com pelo menos 4 caracteres?
    private boolean isPasswordValida(String password) {
        if (password == null)
            return false;
        return password.length() >= 4;
    }


    public void onClickRegistar(View view) {

        Intent intent = new Intent(this, RegistoActivity.class);
        startActivity(intent);
    }

    public void onClickContinuarSemConta(View view) {
        SharedPreferences shared = getSharedPreferences("DADOS_USER", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = shared.edit();

        //Remove o token e o username da sessão anterior para o visitante não aceder a essa conta
        editor.remove(MenuMainActivity.TOKEN);
        editor.remove(MenuMainActivity.USERNAME);
        editor.apply();

        // abre o menu sem enviar username nem token no intent
        Intent intent = new Intent(this, MenuMainActivity.class);
        startActivity(intent);
        finish();
    }
}