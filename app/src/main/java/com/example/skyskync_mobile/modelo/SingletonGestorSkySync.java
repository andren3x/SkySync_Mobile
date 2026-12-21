package com.example.skyskync_mobile.modelo;

import android.content.Context;
import android.content.SharedPreferences;
import android.widget.Toast;


import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.skyskync_mobile.MenuMainActivity;
import com.example.skyskync_mobile.listeners.AeroportoListener;
import com.example.skyskync_mobile.listeners.CancelarBilheteListener;
import com.example.skyskync_mobile.listeners.CheckinListener;
import com.example.skyskync_mobile.listeners.CompraListener;
import com.example.skyskync_mobile.listeners.EliminarHistoricoListener;
import com.example.skyskync_mobile.listeners.LoginListener;
import com.example.skyskync_mobile.listeners.PerfilListener;
import com.example.skyskync_mobile.listeners.RegistoListener;
import com.example.skyskync_mobile.listeners.BilheteListener;
import com.example.skyskync_mobile.listeners.TiposBagagemListener;
import com.example.skyskync_mobile.utils.SkySyncJsonParse;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

import com.example.skyskync_mobile.listeners.VooListener;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class SingletonGestorSkySync {

    private ArrayList<Voo> voos;
    private ArrayList<Bilhete> bilhetes;

    private ArrayList<TipoBagagem> tipos;

    private BilheteDBHelper bilhetesBD;     // BD local (offline)

    // static não deixa ser instanciado
    private static SingletonGestorSkySync instance;

    private static RequestQueue volleyQueue = null;

    // torna num Singleton
    // garante uma única instância
    // synchronized é thread-safe
    public static synchronized SingletonGestorSkySync getInstance(Context context) {
        if (instance == null){
            instance = new SingletonGestorSkySync(context);
            volleyQueue = Volley.newRequestQueue(context);
        }

        return instance;
    }

    // construtor, ao ser private impede que se faça new SingletonGestorSkySync();
    private SingletonGestorSkySync(Context context) {
        // aqui vão ficar as listas e o BDHelper (ex: bilhetes) quando forem criados
        voos = new ArrayList<>();   // cria uma lista vazia de voos

        bilhetes = new ArrayList<>();

        tipos = new ArrayList<>();      // NOVO: começa vazia, é preenchida pelo getTiposBagagemAPI

        bilhetesBD = new BilheteDBHelper(context);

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



    //region Dados em memória (voos e bilhetes)

    // devolve uma cópia, assim fora da classe não se altera diretamente a lista
    public ArrayList<Voo> getVoos() {
        return new ArrayList<>(voos);
    }

    // procura um voo pelo id
    public Voo getVoo(int id) {
        for (Voo voo : voos) {
            if (voo.getId() == id) {
                return voo;
            }
        }
        return null;
    }
    // procura um bilhete pelo id (igual ao getVoo / getLivro da ficha 8)
    public Bilhete getBilhete(int id) {
        for (Bilhete bilhete : bilhetes) {
            if (bilhete.getId() == id) {
                return bilhete;
            }
        }
        return null;
    }

    // Próximas viagens: bilhetes ativos (não cancelados nem utilizados) cujo voo ainda não partiu
    public ArrayList<Bilhete> getProximasViagens() {
        // data de agora no mesmo formato que vem da API: "2026-12-18 16:20:00"
        String agora = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());

        ArrayList<Bilhete> lista = new ArrayList<>();
        for (Bilhete bilhete : bilhetes) {
            boolean ativo = !bilhete.getEstado().equals("utilizado") && !bilhete.getEstado().equals("cancelado");
            // as datas neste formato podem comparar-se como texto: maior = mais tarde
            boolean futuro = bilhete.getData_partida() != null
                    && bilhete.getData_partida().compareTo(agora) > 0;

            if (ativo && futuro) {
                lista.add(bilhete);
            }
        }
        return lista;
    }

    //endregion

    // region Acesso BD Local

    // para atualizar a BD local vou apagar todos os bilhetes
    // depois guardar todos os que vieram da API
    public void adicionarTodosBilhetesBD(ArrayList<Bilhete> listaBilhetes) {
        bilhetesBD.removerTodosBilhetesBD();
        for (Bilhete b : listaBilhetes)
            bilhetesBD.adicionarBilheteBD(b);
    }

    // Faz o update da tabela Offline
    public void editarBilheteBD(Bilhete b) {
        bilhetesBD.editarBilheteBD(b);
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
                        String erro = "Erro no login";
                        if (volleyError.networkResponse != null) {
                            // a API respondeu, mas com um código de erro (404, 500...)
                            erro += " (" + volleyError.networkResponse.statusCode + ")";
                        } else {
                            // o pedido nem chegou à API
                            erro += ": " + volleyError.toString();
                        }
                        Toast.makeText(context, erro, Toast.LENGTH_LONG).show();
                    }
                });


                volleyQueue.add(req);


            } catch (JSONException e) {
                throw new RuntimeException(e);
            }
        }
    }

    // POST .../api/users/registo   (sem token)
    public void registoAPI(final Passageiro p, final String username, final String password,
                           final Context context, final RegistoListener listener) {
        // primeiro ver se temos internet
        if (!SkySyncJsonParse.isConnectionInternet(context)) {
            Toast.makeText(context, "Sem ligação", Toast.LENGTH_SHORT).show();
        } else {
            // construir um objeto do tipo Json para colocar os dados do passageiro
            JSONObject body = new JSONObject();
            try {
                // dados da conta (user)
                body.put("username", username);
                body.put("password", password);
                // dados do passageiro (vêm do objeto)
                body.put("email", p.getEmail());
                body.put("nome", p.getNome());
                body.put("tipo_documento", p.getTipo_documento());
                body.put("numero_documento", p.getNumero_documento());
                body.put("nacionalidade", p.getNacionalidade());
                body.put("contacto", p.getContacto());
                //2º efetuar o pedido http

                JsonObjectRequest req = new JsonObjectRequest(Request.Method.POST, getEnderecoAPI(context) + "users/registo", body, new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject jsonObject) {
                        // conta criada: informar a RegistoActivity
                        if (listener != null)
                            listener.onRegisto();
                    }

                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError volleyError) {
                        // 422: username/email já registado ou dados em falta
                        Toast.makeText(context, "Não foi possível criar a conta. Verifique os dados.", Toast.LENGTH_SHORT).show();
                    }

                });

                // Onde o pedido é enviado. Até aqui o pedido é apenas montado

                volleyQueue.add(req);

            } catch (JSONException e) {
                throw new RuntimeException(e);
            }
        }
    }


    // GET .../api/users/perfil?access-token=...
    public void getPerfilAPI(final Context context, final PerfilListener listener) {
        // primeiro ver se temos internet
        if (!SkySyncJsonParse.isConnectionInternet(context)) {
            Toast.makeText(context, "Sem ligação", Toast.LENGTH_SHORT).show();
        } else {
            JsonObjectRequest req = new JsonObjectRequest(Request.Method.GET,
                    getEnderecoAPI(context) + "users/perfil?access-token=" + getToken(context),
                    null, new Response.Listener<JSONObject>() {
                @Override
                public void onResponse(JSONObject jsonObject) {
                    Passageiro passageiro = SkySyncJsonParse.parserJsonPerfil(jsonObject.toString());
                    String username = jsonObject.optString("username");

                    // o fragmento que se registou como listener preenche os campos
                    if (listener != null)
                        listener.onRefreshPerfil(passageiro, username);
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError volleyError) {
                    Toast.makeText(context, "Erro ao carregar o perfil", Toast.LENGTH_SHORT).show();
                }
            });
            volleyQueue.add(req);
        }
    }

    // PUT .../api/users/perfil?access-token=...
    public void editarPerfilAPI(final Passageiro p, final Context context, final PerfilListener listener) {
        // primeiro ver se temos internet
        if (!SkySyncJsonParse.isConnectionInternet(context)) {
            Toast.makeText(context, "Sem ligação", Toast.LENGTH_SHORT).show();
        } else {
            // construir um objeto do tipo Json para colocar os dados do passageiro
            JSONObject body = new JSONObject();
            try {
                body.put("nome", p.getNome());
                body.put("email", p.getEmail());
                body.put("tipo_documento", p.getTipo_documento());
                body.put("numero_documento", p.getNumero_documento());
                body.put("nacionalidade", p.getNacionalidade());
                body.put("contacto", p.getContacto());
                //2º efetuar o pedido http

                JsonObjectRequest req = new JsonObjectRequest(Request.Method.PUT,
                        getEnderecoAPI(context) + "users/perfil?access-token=" + getToken(context),
                        body, new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject jsonObject) {
                        // a API devolve o perfil já atualizado
                        Passageiro passageiro = SkySyncJsonParse.parserJsonPerfil(jsonObject.toString());
                        String username = jsonObject.optString("username");
                        Toast.makeText(context, "Perfil atualizado", Toast.LENGTH_SHORT).show();

                        // informar o fragmento para atualizar o ecrã
                        if (listener != null)
                            listener.onRefreshPerfil(passageiro, username);
                    }

                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError volleyError) {
                        String erro = "Não foi possível guardar";
                        if (volleyError.networkResponse != null && volleyError.networkResponse.data != null) {
                            // ex.: {"email":["Este email já está registado."]}
                            erro += ": " + new String(volleyError.networkResponse.data);
                        }
                        Toast.makeText(context, erro, Toast.LENGTH_LONG).show();
                    }

                });

                volleyQueue.add(req);

            } catch (JSONException e) {
                throw new RuntimeException(e);
            }
        }
    }

    // DELETE .../api/users/apagar?access-token=...
    public void apagarPerfilAPI(final Context context, final PerfilListener listener)  {

        //Verifica a conexão antes de realizar o pedido
        if (!SkySyncJsonParse.isConnectionInternet(context)) {
            Toast.makeText(context, "Sem ligação", Toast.LENGTH_SHORT).show();
        } else {

            //Constrói o pedido HTTP: met. DELETE + url com o token
            StringRequest req = new StringRequest(Request.Method.DELETE,
                    getEnderecoAPI(context) + "users/apagar?access-token=" + getToken(context),
                    new Response.Listener<String>() {
                        @Override
                        public void onResponse(String s) {

                            // primeiro a conta é desativada na API:
                            //remove o token guardado no telemóvel, porque deixou de ser válido

                            SharedPreferences shared = context.getSharedPreferences("DADOS_USER", Context.MODE_PRIVATE);
                            SharedPreferences.Editor editor = shared.edit();
                            editor.remove(MenuMainActivity.TOKEN);
                            editor.apply();

                            Toast.makeText(context, "Conta apagada", Toast.LENGTH_SHORT).show();

                            // informar o fragmento, que depois volta a abrir o login
                            if (listener != null)
                                listener.onApagarPerfil();
                        }
                    }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError volleyError) {
                    Toast.makeText(context, "Erro ao apagar a conta", Toast.LENGTH_SHORT).show();
                }
            });

            //Só aqui é enviado
            volleyQueue.add(req);
        }
    }



    // GET .../api/voos/pesquisar?dataPartida=2026-12-20
    public void pesquisarVoosAPI(final int origemId, final int destinoId, final String dataPartida,
                                 final Context context, final VooListener listener) {

        // ver se temos internet
        if (!SkySyncJsonParse.isConnectionInternet(context)) {
            Toast.makeText(context, "Sem ligação", Toast.LENGTH_SHORT).show();
        } else {
            // montar o endereço só com os filtros escolhidos, id 0 ou data vazia -> sem filtro
            String url = getEnderecoAPI(context) + "voos/pesquisar?";

            if (origemId > 0)
                url += "origem=" + origemId + "&";
            if (destinoId > 0)
                url += "destino=" + destinoId + "&";
            if (!dataPartida.isEmpty())
                url += "dataPartida=" + dataPartida;


            // efetuar o pedido http, a resposta é uma lista, GET
            JsonArrayRequest req = new JsonArrayRequest(Request.Method.GET, url, null, new Response.Listener<JSONArray>() {
                @Override
                public void onResponse(JSONArray jsonArray) {
                    // converter o JSON em voos e guardar no singleton, o DetalheVooActivity vai buscá-los com o getVoo(id)
                    voos = SkySyncJsonParse.parserJsonVoos(jsonArray);
                    // 4º informar o fragmento
                    if (listener != null)
                        listener.onRefreshListaVoos(voos);
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError volleyError) {
                    Toast.makeText(context, "Erro ao pesquisar voos", Toast.LENGTH_SHORT).show();
                }
            });

            // colocar o pedido na fila do Volley (é aqui que é enviado)
            volleyQueue.add(req);
        }
    }

    //endregion

    //region tipos-bagagem

    // GET .../api/tipo-bagagems   (público, sem token)
    public void getTiposBagagemAPI(final Context context, final TiposBagagemListener listener) {
        // primeiro ver se temos internet
        if (!SkySyncJsonParse.isConnectionInternet(context)) {
            Toast.makeText(context, "Sem ligação", Toast.LENGTH_SHORT).show();
        } else {
            JsonArrayRequest req = new JsonArrayRequest(Request.Method.GET,
                    getEnderecoAPI(context) + "tipo-bagagems",
                    null, new Response.Listener<JSONArray>() {
                @Override
                public void onResponse(JSONArray jsonArray) {
                    // converte o JsonArray em objetos java e guarda no singleton
                    tipos = SkySyncJsonParse.parserJsonTiposBagagem(jsonArray);

                    // a activity que se registou como listener configura a lista
                    // envia uma cópia, para a "Sem bagagem" que a activity junta não entrar aqui
                    if (listener != null)
                        listener.onRefreshTiposBagagem(new ArrayList<>(tipos));
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError volleyError) {
                    String erro = "Erro ao carregar os tipos de bagagem";
                    if (volleyError.networkResponse != null) {
                        // a API respondeu, mas com um código de erro (404, 500...)
                        erro += " (" + volleyError.networkResponse.statusCode + ")";
                    }
                    Toast.makeText(context, erro, Toast.LENGTH_SHORT).show();
                }
            });
            volleyQueue.add(req);
        }
    }

    //endregion

    //region Bilhete-Compra

    // POST .../api/bilhetes/comprar?access-token=...   body: { "voo_id": 3, "tipo_bagagem_id": 2 }

    public void comprarBilheteAPI(final int vooId, final int tipoBagagemId,
                                  final Context context, final CompraListener listener) {
        // primeiro ver se temos internet
        if (!SkySyncJsonParse.isConnectionInternet(context)) {
            Toast.makeText(context, "Sem ligação", Toast.LENGTH_SHORT).show();
        } else {
            // construir um objeto do tipo Json com os dados da compra
            JSONObject body = new JSONObject();
            try {
                body.put("voo_id", vooId);
                // envia sempre o tipo escolhido (a de mão é a escolhida por defeito)
                body.put("tipo_bagagem_id", tipoBagagemId);

                // 2º efetuar o pedido http
                JsonObjectRequest req = new JsonObjectRequest(Request.Method.POST,
                        getEnderecoAPI(context) + "bilhetes/comprar?access-token=" + getToken(context),
                        body, new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject jsonObject) {
                        // a API devolve o bilhete criado na BD (com id, número e total calculados por ela)
                        // NÃO se junta à lista "bilhetes": vem sem os dados do voo (data a null)
                        // a lista é carregada completa da API quando se abre "Os meus bilhetes" (onResume)
                        Bilhete bilhete = SkySyncJsonParse.parserJsonBilhete(jsonObject.toString());


                        // informar a CompraActivity
                        if (listener != null)
                            listener.onCompraConcluida(bilhete);
                    }

                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError volleyError) {
                        Toast.makeText(context, "Erro na compra!", Toast.LENGTH_SHORT).show();
                    }
                });

                volleyQueue.add(req);

            } catch (JSONException e) {
                throw new RuntimeException(e);
            }
        }
    }
    //endregion

    //region Bilhetes
    // GET .../api/bilhetes/meus?access-token=...
    // igual ao getAllLivrosAPI da ficha 8: sem internet lê da BD local
    public void getBilhetesAPI(final Context context, final BilheteListener listener) {
        if (!SkySyncJsonParse.isConnectionInternet(context)) {

            // sem internet: os bilhetes vêm da BD local
            // guardados na lista "bilhetes" para o detalhe (getBilhete) também funcionar
            bilhetes = bilhetesBD.getTodosBilhetesBD();
            if (listener != null)
                listener.onRefreshListaBilhetes(new ArrayList<>(bilhetes));
        } else {
            JsonArrayRequest req = new JsonArrayRequest(Request.Method.GET,
                    getEnderecoAPI(context) + "bilhetes/meus?access-token=" + getToken(context),
                    null, new Response.Listener<JSONArray>() {
                @Override
                public void onResponse(JSONArray jsonArray) {
                    bilhetes = SkySyncJsonParse.parserJsonMeusBilhetes(jsonArray);
                    // guardar uma cópia na BD local (para quando não houver internet)
                    adicionarTodosBilhetesBD(bilhetes);

                    // listener pode ser null (quando é chamado logo a seguir ao login, só para guardar)
                    if (listener != null)
                        listener.onRefreshListaBilhetes(new ArrayList<>(bilhetes));
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError volleyError) {
                    Toast.makeText(context, "Erro ao carregar bilhetes", Toast.LENGTH_SHORT).show();
                }
            });
            volleyQueue.add(req);
        }
    }

    // PUT .../api/bilhetes/{id}/cancelar?access-token=...   (sem body)
    public void cancelarBilheteAPI(final Bilhete bilhete, final Context context, final CancelarBilheteListener listener) {
        // primeiro ver se temos internet
        if (!SkySyncJsonParse.isConnectionInternet(context)) {
            Toast.makeText(context, "Sem ligação", Toast.LENGTH_SHORT).show();
        } else {
            JsonObjectRequest req = new JsonObjectRequest(Request.Method.PUT,
                    getEnderecoAPI(context) + "bilhetes/" + bilhete.getId() + "/cancelar?access-token=" + getToken(context),
                    null, new Response.Listener<JSONObject>() {
                @Override
                public void onResponse(JSONObject jsonObject) {
                    // a API cancelou: atualizar também o bilhete que está na lista do singleton
                    bilhete.setEstado("cancelado");
                    editarBilheteBD(bilhete);

                    // informar a activity
                    if (listener != null)
                        listener.onBilheteCancelado();
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError volleyError) {
                    // a API explica porquê (ex.: "O voo já partiu", "Este bilhete já se encontra cancelado")
                    String erro = "Não foi possível cancelar o bilhete";
                    if (volleyError.networkResponse != null && volleyError.networkResponse.data != null) {
                        try {
                            JSONObject erroJson = new JSONObject(new String(volleyError.networkResponse.data));
                            erro = erroJson.optString("message", erro);
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                    Toast.makeText(context, erro, Toast.LENGTH_LONG).show();
                }
            });
            volleyQueue.add(req);
        }
    }

    // PUT .../api/bilhetes/{id}/checkin?access-token=...   (sem body)
    public void checkinBilheteAPI(final Bilhete bilhete, final Context context, final CheckinListener listener) {
        // primeiro ver se temos internet
        if (!SkySyncJsonParse.isConnectionInternet(context)) {
            Toast.makeText(context, "Sem ligação", Toast.LENGTH_SHORT).show();
        } else {
            JsonObjectRequest req = new JsonObjectRequest(Request.Method.PUT,
                    getEnderecoAPI(context) + "bilhetes/" + bilhete.getId() + "/checkin?access-token=" + getToken(context),
                    null, new Response.Listener<JSONObject>() {
                @Override
                public void onResponse(JSONObject jsonObject) {
                    // a API fez o check-in: atualizar também o bilhete que está na lista do singleton
                    bilhete.setCheck_in(true);
                    editarBilheteBD(bilhete);

                    // informar a activity
                    if (listener != null)
                        listener.onCheckinFeito();
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError volleyError) {
                    // a API explica porquê (ex.: "O check-in não está disponível")
                    String erro = "Não foi possível fazer o check-in";
                    if (volleyError.networkResponse != null && volleyError.networkResponse.data != null) {
                        try {
                            JSONObject erroJson = new JSONObject(new String(volleyError.networkResponse.data));
                            erro = erroJson.optString("message", erro);
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                    Toast.makeText(context, erro, Toast.LENGTH_LONG).show();
                }
            });
            volleyQueue.add(req);
        }
    }

    // DELETE .../api/bilhetes/eliminar?access-token=...
    // igual ao removerLivroAPI da ficha 8 (StringRequest com DELETE)
    public void eliminarHistoricoAPI(final Context context, final EliminarHistoricoListener listener) {
        // primeiro ver se temos internet
        if (!SkySyncJsonParse.isConnectionInternet(context)) {
            Toast.makeText(context, "Sem ligação", Toast.LENGTH_SHORT).show();
        } else {
            StringRequest req = new StringRequest(Request.Method.DELETE,
                    getEnderecoAPI(context) + "bilhetes/eliminar?access-token=" + getToken(context),
                    new Response.Listener<String>() {
                        @Override
                        public void onResponse(String resposta) {
                            // a API apagou: informar o fragmento
                            if (listener != null)
                                listener.onHistoricoEliminado();
                        }
                    }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError volleyError) {
                    Toast.makeText(context, "Erro ao apagar o histórico", Toast.LENGTH_SHORT).show();
                }
            });
            volleyQueue.add(req);
        }
    }

    //endregion


    //region AEROPORTO

    // GET .../api/aeroportos   (sem token), dropdowns Origem e Destino da Pesquisa
    public void getAeroportosAPI(final Context context, final AeroportoListener listener) {

        // verificar se temos internet
        if (!SkySyncJsonParse.isConnectionInternet(context)) {
            Toast.makeText(context, "Sem ligação", Toast.LENGTH_SHORT).show();
        } else {
            // a resposta é um objeto
            JsonObjectRequest req = new JsonObjectRequest(Request.Method.GET,
                    getEnderecoAPI(context) + "aeroportos", null, new Response.Listener<JSONObject>() {
                @Override
                public void onResponse(JSONObject jsonObject) {
                    try {
                        // tirar as duas listas do objeto e converter cada uma em aeroportos
                        ArrayList<Aeroporto> origens = SkySyncJsonParse.parserJsonAeroportos(jsonObject.getJSONArray("origens"));
                        ArrayList<Aeroporto> destinos = SkySyncJsonParse.parserJsonAeroportos(jsonObject.getJSONArray("destinos"));

                        // avisar o fragmento
                        if (listener != null) {
                            listener.onRefreshListaAeroportos(origens, destinos);
                        }
                    } catch (JSONException e) {
                        throw new RuntimeException(e);
                    }
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError volleyError) {
                Toast.makeText(context, "Erro ao carregar aeroportos", Toast.LENGTH_SHORT).show();
            }
        });

            // colocar o pedido na fila do Volley, é aqui que é enviado
            volleyQueue.add(req);
        }
    }

    // POST .../api/users/logout?access-token=...   (sem body)
    // a API gera um token novo => o token antigo deixa de funcionar
    public void logoutAPI(final Context context) {
        // sem internet não dá para avisar a API: o logout é feito só no telemóvel
        if (!SkySyncJsonParse.isConnectionInternet(context))
            return;

        JsonObjectRequest req = new JsonObjectRequest(Request.Method.POST,
                getEnderecoAPI(context) + "users/logout?access-token=" + getToken(context),
                null, new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject jsonObject) {
                // nada a fazer: a app já voltou ao login
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError volleyError) {
                // se falhar, a sessão já foi terminada no telemóvel na mesma
            }
        });
        volleyQueue.add(req);
    }
    //endregion
}