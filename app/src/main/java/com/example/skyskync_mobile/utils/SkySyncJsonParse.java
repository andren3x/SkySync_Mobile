package com.example.skyskync_mobile.utils;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;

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
}
