package com.example.skyskync_mobile;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.skyskync_mobile.databinding.ActivityLoginBinding;

public class LoginActivity extends AppCompatActivity {

    private static final  int CRIAR_LIVRO = 1;
    private ActivityLoginBinding binding;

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
    }



    public void onClickEntrar(View view) {

        String email = binding.etUsername.getText().toString();
        String password = binding.etPassword.getText().toString();


        if(!isPasswordValida(password)){
            binding.etPassword.setError("Password Incorreta");
            return;
        }

        Intent intent = new Intent(this, MenuMainActivity.class);
        intent.putExtra(MenuMainActivity.USERNAME, email);
        startActivity(intent);
        finish();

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
}