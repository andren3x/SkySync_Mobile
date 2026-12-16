package com.example.skyskync_mobile.utils;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;

import com.example.skyskync_mobile.modelo.Passageiro;

import org.json.JSONException;
import org.json.JSONObject;

public class SkySyncJsonParse {
    // no login pretendo obter o token
    public static String parserJsonLogin(String response) {

        String token = null;
        try {
            JSONObject loginJson = new JSONObject(response);
            if (loginJson.getBoolean("success")) {
                token = loginJson.getString("token");
            }
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }

        return token;
    }

    public static boolean isConnectionInternet(Context context) {
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo ni = cm.getActiveNetworkInfo();
        return ni != null && ni.isConnected();
    }

    // GET users/perfil → objeto Passageiro
    public static Passageiro parserJsonPerfil(String response) {
        Passageiro passageiro = null;
        try {
            JSONObject perfilJson = new JSONObject(response);
            // o passageiro vem dentro do perfil: "passageiro": { ... }
            JSONObject passageiroJson = perfilJson.getJSONObject("passageiro");

            int id = passageiroJson.getInt("id");
            int user_id = passageiroJson.getInt("user_id");
            String nome = passageiroJson.getString("nome");
            String numero_documento = passageiroJson.getString("numero_documento");
            String nacionalidade = passageiroJson.getString("nacionalidade");
            String contacto = passageiroJson.getString("contacto");
            String tipo_documento = passageiroJson.getString("tipo_documento");
            String email = perfilJson.getString("email");     // o email vem fora do passageiro

            // a ordem tem de ser a do construtor do Passageiro
            passageiro = new Passageiro(id, user_id, nome, numero_documento, nacionalidade, contacto, tipo_documento, email);

        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
        return passageiro;
    }
}
