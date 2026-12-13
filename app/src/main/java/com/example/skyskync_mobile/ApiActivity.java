package com.example.skyskync_mobile;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.skyskync_mobile.databinding.ActivityApiBinding;

public class ApiActivity extends AppCompatActivity {

    private ActivityApiBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityApiBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // mostrar o IP que já está guardado na Shared (ou o do emulador, se ainda não houver)
        SharedPreferences shared = getSharedPreferences("DADOS_USER", Context.MODE_PRIVATE);
        binding.etEnderecoAPI.setText(shared.getString("IP_SERVIDOR", "10.0.2.2"));
    }

    // botão Guardar (android:onClick="onClickGuardar" no XML)
    public void onClickGuardar(View view) {
        String ip = binding.etEnderecoAPI.getText().toString().trim();

        if (ip.isEmpty()) {
            binding.etEnderecoAPI.setError("Introduza o IP do servidor");
            return;
        }

        // abrir a Shared em modo de edição para gravar o IP
        SharedPreferences shared = getSharedPreferences("DADOS_USER", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = shared.edit();
        editor.putString("IP_SERVIDOR", ip);
        editor.apply();

        Toast.makeText(this, "Servidor guardado", Toast.LENGTH_SHORT).show();
        finish();   // volta ao Login
    }
}