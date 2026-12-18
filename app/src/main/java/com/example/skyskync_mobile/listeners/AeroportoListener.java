package com.example.skyskync_mobile.listeners;

import com.example.skyskync_mobile.modelo.Aeroporto;

import java.util.ArrayList;

// avisa o fragmento quando a API devolver a lista de aeroportos
public interface AeroportoListener {

    void onRefreshListaAeroportos(ArrayList<Aeroporto> origens, ArrayList<Aeroporto> destinos);
}
