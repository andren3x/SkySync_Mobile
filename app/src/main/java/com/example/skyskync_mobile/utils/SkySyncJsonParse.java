package com.example.skyskync_mobile.utils;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;

import com.example.skyskync_mobile.modelo.Bilhete;
import com.example.skyskync_mobile.modelo.Passageiro;
import com.example.skyskync_mobile.modelo.TipoBagagem;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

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

    //GET tipos de bagagem
    // a API devolve um JsonArray; cada elemento é um JsonObject com um tipo de bagagem
    public static ArrayList<TipoBagagem> parserJsonTiposBagagem(JSONArray response) {
        ArrayList<TipoBagagem> tipos = new ArrayList<>();
        // vou iterar o JsonArray, cada elemento do JsonArray é um JsonObject
        for (int i = 0; i < response.length(); i++) {
            try {
                JSONObject tipoJson = (JSONObject) response.get(i);
                int id = tipoJson.getInt("id");
                String nome = tipoJson.getString("nome");
                double peso_maximo = tipoJson.getDouble("peso_maximo");
                double preco = tipoJson.getDouble("preco");
                TipoBagagem tipo = new TipoBagagem(id, nome, peso_maximo, preco);
                tipos.add(tipo);

            } catch (JSONException e) {
                throw new RuntimeException(e);
            }
        }
        return tipos;
    }

    // a API devolve o bilhete criado num JsonObject (resposta do actionComprar)
    public static Bilhete parserJsonBilhete(String response) {
        Bilhete bilhete = null;
        try {
            JSONObject bilheteJson = new JSONObject(response);
            int id = bilheteJson.getInt("id");
            String numero = bilheteJson.getString("numero");
            int passageiro_id = bilheteJson.getInt("passageiro_id");
            int voo_id = bilheteJson.getInt("voo_id");
            double preco_total = bilheteJson.getDouble("preco_total");
            // na BD o check_in é 0 ou 1 -> passa a true/false
            // acabado de comprar vem null -> optInt devolve 0 -> false
            boolean check_in = bilheteJson.optInt("check_in") == 1;
            String estado = bilheteJson.getString("estado");
            String data_compra = bilheteJson.getString("data_compra");
            // acabado de comprar ainda não tem check-in -> vem null
            String data_check_in = null;
            if (!bilheteJson.isNull("data_check_in"))
                data_check_in = bilheteJson.getString("data_check_in");

            bilhete = new Bilhete(id, numero, passageiro_id, voo_id, preco_total,
                    check_in, estado, data_compra, data_check_in);

        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
        return bilhete;
    }
}
