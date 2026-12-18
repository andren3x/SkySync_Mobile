package com.example.skyskync_mobile.listeners;

import com.example.skyskync_mobile.modelo.Bilhete;

import java.util.ArrayList;

public interface BilheteListener {

    // chamado quando a API responde com a lista dos bilhetes do passageiro
    // o fragment que implementa este listener (BilheteFragment) configura as RecyclerViews
    void onRefreshListaBilhetes(ArrayList<Bilhete> bilhetes);
}