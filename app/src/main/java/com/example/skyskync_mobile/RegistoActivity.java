package com.example.skyskync_mobile;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.skyskync_mobile.databinding.ActivityRegistoBinding;
import com.example.skyskync_mobile.listeners.RegistoListener;
import com.example.skyskync_mobile.modelo.Passageiro;
import com.example.skyskync_mobile.modelo.SingletonGestorSkySync;

public class RegistoActivity extends AppCompatActivity implements RegistoListener {

    private ActivityRegistoBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityRegistoBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    public void onClickCriarConta(View view) {
        String username = binding.etUsername.getText().toString();
        String password = binding.etPassword.getText().toString();

        if (username.isEmpty()) {
            binding.etUsername.setError("Username obrigatório");
            return;
        }
        if (password.length() < 4) {
            binding.etPassword.setError("Password com pelo menos 4 caracteres");
            return;
        }

        // criar o objeto Passageiro com os dados do formulário
        // id e user_id a 0: ainda não existem, é a API que os cria
        Passageiro passageiro = new Passageiro(0, 0,
                binding.etNome.getText().toString(),
                binding.etNumDocumento.getText().toString(),
                binding.spNacionalidade.getSelectedItem().toString(),
                binding.etContato.getText().toString(),
                binding.spTipoDocumento.getSelectedItem().toString(),
                binding.etEmail.getText().toString());

        // pedido à API: é enviada a activity como listener => this
        SingletonGestorSkySync.getInstance(getApplicationContext())
                .registoAPI(passageiro, username, password, this, this);
    }

    // chamado pelo Singleton quando a conta foi criada
    @Override
    public void onRegisto() {
        Toast.makeText(this, "Conta criada. Já pode fazer login.", Toast.LENGTH_SHORT).show();
        finish();   // volta ao Login
    }
}