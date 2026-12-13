package com.example.skyskync_mobile.modelo;

import android.content.Context;
import android.content.SharedPreferences;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.skyskync_mobile.listeners.LoginListener;
import com.example.skyskync_mobile.utils.SkySyncJsonParse;

import org.json.JSONException;
import org.json.JSONObject;

public class SingletonGestorSkySync {

    // static não deixa ser instanciado
    private static SingletonGestorSkySync instance;

    private static RequestQueue volleyQueue = null;

    // torna num Singleton
    // garante uma única instância
    // synchronized é thread-safe
    public static synchronized SingletonGestorSkySync getInstance(Context context) {
        if (instance == null)
            instance = new SingletonGestorSkySync(context);
        volleyQueue = Volley.newRequestQueue(context);
        return instance;
    }

    // construtor, ao ser private impede que se faça new SingletonGestorSkySync();
    private SingletonGestorSkySync(Context context) {
        // aqui vão ficar as listas e o BDHelper (ex: bilhetes) quando forem criados
    }


    //region Endereço da API e Token (SharedPreferences)

    // monta o endereço da API com o IP guardado no ecrã de configuração (ApiActivity)
    private String getEnderecoAPI(Context context) {
        SharedPreferences shared = context.getSharedPreferences("DADOS_USER", Context.MODE_PRIVATE);
        String ip = shared.getString("IP_SERVIDOR", "10.0.2.2");
        return "http://" + ip + "/skysync/backend/web/api/";
    }

    // token guardado pela MenuMainActivity depois do login
    private String getToken(Context context) {
        SharedPreferences shared = context.getSharedPreferences("DADOS_USER", Context.MODE_PRIVATE);
        return shared.getString("TOKEN", "");
    }

    //endregion


    //region Acesso API

    // POST .../api/users/login   body: { "username": "...", "password": "..." }
    public void loginAPI(final String username, final String password, final Context context, final LoginListener listener) {
        // primeiro ver se temos internet
        if (!SkySyncJsonParse.isConnectionInternet(context)) {
            Toast.makeText(context, "Sem ligação", Toast.LENGTH_SHORT).show();
        } else {
            // construir um objeto do tipo Json para colocar os dados do login
            JSONObject body = new JSONObject();
            try {
                body.put("username", username);
                body.put("password", password);

                // 2º efetuar o pedido http
                JsonObjectRequest req = new JsonObjectRequest(Request.Method.POST, getEnderecoAPI(context) + "users/login", body, new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject jsonObject) {
                        String token = SkySyncJsonParse.parserJsonLogin(jsonObject.toString());
                        // informar a LoginActivity
                        if (listener != null)
                            listener.onValidateLogin(token);
                    }

                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError volleyError) {
                        Toast.makeText(context, "Erro no login", Toast.LENGTH_SHORT).show();
                    }

                });

                volleyQueue.add(req);

            } catch (JSONException e) {
                throw new RuntimeException(e);
            }
        }
    }

    //endregion
}