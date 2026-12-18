package com.example.skyskync_mobile.listeners;

import com.example.skyskync_mobile.modelo.Bilhete;

public interface DetalheBilheteListener {

    // chamado quando a API responde com o detalhe de um bilhete
    // a activity que implementa este listener (DetalheBilheteActivity) preenche o ecrã
    void onRefreshDetalheBilhete(Bilhete bilhete);
}