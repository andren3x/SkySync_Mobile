package com.example.skyskync_mobile.listeners;

import com.example.skyskync_mobile.modelo.Passageiro;

public interface PerfilListener {


    void onRefreshPerfil(Passageiro passageiro, String username);
    void onApagarPerfil();

}
