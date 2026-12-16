package com.example.skyskync_mobile.listeners;

import com.example.skyskync_mobile.modelo.Bilhete;

public interface CompraListener {

    // chamado quando a API confirma a compra e devolve o bilhete criado na BD
    // a activity que implementa este listener (CompraActivity) mostra o Toast e fecha
    void onCompraConcluida(Bilhete bilhete);
}