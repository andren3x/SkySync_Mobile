package com.example.skyskync_mobile.listeners;

import com.example.skyskync_mobile.modelo.TipoBagagem;

import java.util.ArrayList;

public interface TiposBagagemListener {

    // chamado quando a API responde com a lista dos tipos de bagagem
    // a activity que implementa este listener (CompraActivity) configura a RecyclerView
    void onRefreshTiposBagagem(ArrayList<TipoBagagem> tipos);
}