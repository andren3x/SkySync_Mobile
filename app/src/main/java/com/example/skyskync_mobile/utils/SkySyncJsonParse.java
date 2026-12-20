package com.example.skyskync_mobile.utils;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;

import com.example.skyskync_mobile.modelo.Aeroporto;
import com.example.skyskync_mobile.modelo.Bagagem;
import com.example.skyskync_mobile.modelo.Bilhete;
import com.example.skyskync_mobile.modelo.Escala;
import com.example.skyskync_mobile.modelo.Passageiro;
import com.example.skyskync_mobile.modelo.TipoBagagem;
import com.example.skyskync_mobile.modelo.Voo;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class SkySyncJsonParse {
    // Recebe a resposta do Login e retira o token
    // no login pretendo obter o token
    public static String parserJsonLogin(String response) {

        String token = null;
        try {
            JSONObject loginJson = new JSONObject(response);
            // Aqui em baixo lê o campo "sucesso", que a API pos na resposta no ('sucess => true ) no actionLogin
            if (loginJson.getBoolean("success")) {
                // Lê o campo "token", que é o auth_key mandado na resposta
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

    // POST bilhetes/comprar -> a API devolve o bilhete criado num JsonObject (resposta do actionComprar)
    // esta resposta só tem os dados do bilhete, não os do voo -> ficam a null
    // (a lista é sempre recarregada da API quando se abre o ecrã dos bilhetes)
    public static Bilhete parserJsonBilhete(String response) {
        Bilhete bilhete = null;
        try {
            JSONObject bilheteJson = new JSONObject(response);
            int id = bilheteJson.getInt("id");
            String numero_bilhete = bilheteJson.getString("numero");
            double preco_total = bilheteJson.getDouble("preco_total");
            // acabado de comprar vem null -> optInt devolve 0 -> false
            boolean check_in = bilheteJson.optInt("check_in") == 1;
            String estado = bilheteJson.getString("estado");

            bilhete = new Bilhete(id, preco_total, check_in, null, null, null, numero_bilhete, null, null, estado);

        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
        return bilhete;
    }

    // GET bilhetes/meu-bilhete?id=... -> a API devolve um só bilhete num JsonObject (resposta do actionMeuBilhete)
    // GET bilhetes/meu-bilhete?id=... -> a API devolve um só bilhete num JsonObject (resposta do actionMeuBilhete)
    public static Bilhete parserJsonDetalheBilhete(String response) {
        Bilhete bilhete = null;
        try {
            JSONObject bilheteJson = new JSONObject(response);
            int id = bilheteJson.getInt("id");
            String numero_bilhete = bilheteJson.getString("numero_bilhete");
            String estado = bilheteJson.getString("estado");
            String numero_voo = bilheteJson.getString("numero_voo"); //Contém letras
            double preco_total = bilheteJson.getDouble("preco_total");
            String data_partida = bilheteJson.getString("hora_partida_prevista");

            // na BD o check_in é 0 ou 1 -> passa a true/false
            boolean check_in = bilheteJson.optInt("check_in") == 1;
            String aeroportoOrigem = bilheteJson.getString("aeroportoOrigem");
            String aeroportoDestino = bilheteJson.getString("aeroportoDestino");

            // a porta pode vir a null (voo ainda sem porta atribuída)
            String porta_embarque = null;
            if (!bilheteJson.isNull("porta_embarque"))
                porta_embarque = bilheteJson.getString("porta_embarque");

            bilhete = new Bilhete( id, preco_total,  check_in,  aeroportoOrigem,  aeroportoDestino,  numero_voo,  numero_bilhete,  data_partida,  porta_embarque,  estado);

            // bagagens do bilhete: vêm num JsonArray, cada elemento é um JsonObject com uma bagagem
            JSONArray bagagensJson = bilheteJson.getJSONArray("bagagens");
            for (int i = 0; i < bagagensJson.length(); i++) {
                JSONObject bagagemJson = (JSONObject) bagagensJson.get(i);
                int idBagagem = bagagemJson.getInt("id");
                int tipo_bagagem_id = bagagemJson.getInt("tipo_bagagem_id");
                double peso = bagagemJson.getDouble("peso");
                double preco = bagagemJson.getDouble("preco");

                // a ordem tem de ser a do construtor da Bagagem
                Bagagem bagagem = new Bagagem(idBagagem, id, tipo_bagagem_id, "Bagagem", peso, preco);
                bilhete.getBagagens().add(bagagem);
            }

        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
        return bilhete;
    }

    // GET bilhetes/meus -> cada bilhete tem o voo dentro ("voo": {...}) e as malas ("bagagens": [...])
    // GET bilhetes/meus -> cada bilhete tem o voo dentro ("voo": {...}) e as malas ("bagagens": [...])
    public static ArrayList<Bilhete> parserJsonMeusBilhetes(JSONArray response) {
        ArrayList<Bilhete> bilhetes = new ArrayList<>();
        try {
            for (int i = 0; i < response.length(); i++) {
                JSONObject bilheteJson = (JSONObject) response.get(i);
                JSONObject vooJson = bilheteJson.getJSONObject("voo");      // os dados do voo vêm dentro do bilhete

                // dados do bilhete
                int id = bilheteJson.getInt("id");
                String numero_bilhete = bilheteJson.getString("numero");
                String estado = bilheteJson.getString("estado");
                boolean check_in = bilheteJson.optInt("check_in") == 1;     // na BD é 0 ou 1
                double preco_total = bilheteJson.getDouble("preco_total");

                // dados do voo
                String numero_voo = vooJson.getString("numero_voo");
                String data = vooJson.getString("data_partida");
                String origem = vooJson.getString("origem");
                String destino = vooJson.getString("destino");

                // a porta pode vir a null (voo ainda sem porta atribuída)
                String porta = null;
                if (!vooJson.isNull("porta"))
                    porta = vooJson.getString("porta");

                // construtor de 10 (é o que cria a lista de bagagens vazia)
                Bilhete bilhete = new Bilhete(id, preco_total, check_in, origem, destino,
                        numero_voo, numero_bilhete, data, porta, estado);

                // malas do bilhete: cada elemento é um JsonObject com uma mala
                JSONArray bagagensJson = bilheteJson.getJSONArray("bagagens");
                for (int j = 0; j < bagagensJson.length(); j++) {
                    JSONObject bagagemJson = (JSONObject) bagagensJson.get(j);

                    int idBagagem = bagagemJson.getInt("id");
                    int tipo_bagagem_id = bagagemJson.getInt("tipo_bagagem_id");
                    // a mala de mão pode vir sem peso/preço (null) -> optDouble devolve 0
                    double peso = bagagemJson.optDouble("peso", 0);
                    double preco = bagagemJson.optDouble("preco", 0);
                    String tipo = bagagemJson.optString("tipo");

                    // a ordem tem de ser a do construtor da Bagagem
                    Bagagem bagagem = new Bagagem(idBagagem, id, tipo_bagagem_id, tipo, peso, preco);
                    bagagem.setTipo(bagagemJson.optString("tipo", "Bagagem"));
                    bilhete.getBagagens().add(bagagem);
                }

                bilhetes.add(bilhete);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return bilhetes;
    }

    // recebe a lista de voos da API e transforma em ArrayList<Voo>
    public static ArrayList<Voo> parserJsonVoos(JSONArray listaVoos) {

        // lista vazia onde vamos pondo os voos
        ArrayList<Voo> voos = new ArrayList<>();

        try {
            // percorrer a lista, cada posição é um voo
            for (int i = 0; i < listaVoos.length(); i++) {

                // ir buscar o voo da posição i
                JSONObject vooJson = listaVoos.getJSONObject(i);

                // tirar cada campo pelo nome (o nome tem de ser igual ao da API)
                int id = vooJson.getInt("id");
                String numero = vooJson.getString("numero");
                String origem = vooJson.getString("origem");
                String destino = vooJson.getString("destino");
                String partida = vooJson.getString("hora_partida_prevista");
                String chegada = vooJson.getString("hora_chegada_prevista");
                String estado = vooJson.getString("estado");
                double preco = vooJson.getDouble("preco_base");

                // a porta pode vir a null (voo ainda sem porta atribuída)
                String porta = null;
                if (!vooJson.isNull("porta"))
                    porta = vooJson.getString("porta");

                // criar o objeto Voo com os dados
                // a API não envia os ids do avião e dos aeroportos => 0
                // a pesquisa só tem horas previstas => usamos as mesmas nos dois sítios
                Voo voo = new Voo(id, 0, 0, 0, numero, null, null, partida, chegada,
                        estado, porta, preco, origem, destino);

                // escalas do voo: vêm num JsonArray dentro do voo ("escalas": [ ... ])
                // um voo direto tem a lista vazia
                JSONArray escalasJson = vooJson.getJSONArray("escalas");
                for (int j = 0; j < escalasJson.length(); j++) {
                    JSONObject escalaJson = escalasJson.getJSONObject(j);
                    int idEscala = escalaJson.getInt("id");
                    int ordem = escalaJson.getInt("ordem");
                    String aeroporto = escalaJson.getString("aeroporto");
                    String horaChegada = escalaJson.getString("hora_chegada");
                    String horaPartida = escalaJson.getString("hora_partida");

                    // a API não envia o aeroporto_id => 0; o voo_id é o id deste voo
                    Escala escala = new Escala(idEscala, horaChegada, horaPartida, ordem, 0, id, aeroporto);
                    voo.getEscalas().add(escala);
                }

                // juntar à lista
                voos.add(voo);
            }
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }

        return voos;
    }


    // recebe a lista de aeroportos da API e transforma em ArrayList<Aeroporto>
    public static ArrayList<Aeroporto> parserJsonAeroportos(JSONArray listaAeroportos) {

        ArrayList<Aeroporto> aeroportos = new ArrayList<>();

        try {
            for (int i = 0; i < listaAeroportos.length(); i++) {

                JSONObject aeroportoJson = listaAeroportos.getJSONObject(i);

                int id = aeroportoJson.getInt("id");
                String nome = aeroportoJson.getString("nome");
                String codigo = aeroportoJson.getString("codigo_iata");

                aeroportos.add(new Aeroporto(id, nome, codigo));
            }
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }

        return aeroportos;
    }


    // GET bilhetes/meus -> a API devolve um JsonArray; cada elemento é um bilhete com o voo dentro ("voo": { ... })
    public static ArrayList<Bilhete> parserJsonBilhetes(JSONArray response) {
        ArrayList<Bilhete> bilhetes = new ArrayList<>();
        // vou iterar o JsonArray, cada elemento do JsonArray é um JsonObject
        for (int i = 0; i < response.length(); i++) {
            try {
                JSONObject bilheteJson = (JSONObject) response.get(i);
                JSONObject vooJson = bilheteJson.getJSONObject("voo");   // os dados do voo vêm dentro do bilhete

                // dados do bilhete
                int id = bilheteJson.getInt("id");
                String numero_bilhete = bilheteJson.getString("numero");
                double preco_total = bilheteJson.getDouble("preco_total");
                // na BD o check_in é 0 ou 1 -> passa a true/false
                boolean check_in = bilheteJson.optInt("check_in") == 1;
                String estado = bilheteJson.getString("estado");

                // dados do voo
                String numero_voo = vooJson.getString("numero");
                String aeroportoOrigem = vooJson.getString("origem");
                String aeroportoDestino = vooJson.getString("destino");
                String data_partida = vooJson.getString("hora_partida");

                // a porta pode vir a null (voo ainda sem porta atribuída)
                String porta_embarque = null;
                if (!vooJson.isNull("porta"))
                    porta_embarque = vooJson.getString("porta");

                Bilhete bilhete = new Bilhete(id, preco_total, check_in, aeroportoOrigem, aeroportoDestino,
                        numero_voo, numero_bilhete, data_partida, porta_embarque, estado);
                bilhetes.add(bilhete);

            } catch (JSONException e) {
                throw new RuntimeException(e);
            }
        }
        return bilhetes;
    }
}