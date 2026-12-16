package com.example.skyskync_mobile.modelo;

import java.util.ArrayList;


// O Singleton retem toda a informação
public class SingletonGestorSkySync {

    // 1. Atributos
    // Lista de voos
    private ArrayList<Voo> voos;
    private ArrayList<Bilhete> bilhetes;
    private ArrayList<TipoBagagem> tipos;
    private ArrayList<Bagagem> bagagens;


    // static: não deixa ser instânciado e é uma instância partilhada por toda a app
    private static SingletonGestorSkySync instance;


    //2.CONTRUTORES
    // Este é o construtor da classe
    // SingletonGestorLivros classe responsavel por gerir os dados dos livros (adiciona, remove, lista)
    // Construtor, ao ser private impede que se faça new SingletonGestorLivros();
    private SingletonGestorSkySync(){
        voos = new ArrayList<>(); // Cria um lista vazia de voos
        gerarVoos(); // eche-a com os voos do metodo

        bilhetes = new ArrayList<>();
        //gerarBilhetes();

        // CORREÇÃO: a lista de tipos nunca era criada nem preenchida
        // -> getTiposBagagem() fazia new ArrayList<>(null) e a app crashava na CompraActivity
        tipos = new ArrayList<>();
        gerarTiposBagagem();

        bagagens = new ArrayList<>();
    }



    //3. Porta de acesso única
    // synchronized garante que, se duas partes da app chamarem ao mesmo tempo, não se criam dois gestores por acidente
    // Garante uma unica instância (synchronized é thread-safe)
    // devolve sempre a mesma instância unica e nunca cria uma nova
    public static synchronized SingletonGestorSkySync getInstance(){
        if(instance == null)
            instance = new SingletonGestorSkySync();
        return instance;
    }



    // 3.COPIAS

    //Devolve uma cópia, assim fora da classe não altera diretamente a lista;
    public ArrayList<Voo> getVoos() {

        return new ArrayList<>(voos);
    }


    //procura um voo pelo id
    public Voo getVoo(int id) {
        for (Voo voo : voos) {          // percorre os voos, um a um
            if (voo.getId() == id) {
                return voo;
            }
        }
        return null;
    }


    // Próximas viagens: bilhetes ainda por usar (pago ou reservado)
    public ArrayList<Bilhete> getProximasViagens() {
        ArrayList<Bilhete> lista = new ArrayList<>();       // cria uma lista vazia
        for (Bilhete bilhete : bilhetes) {            // percorre todos os bilhetes
            if (!bilhete.getEstado().equals("utilizado") && !bilhete.getEstado().equals("cancelado")) {
                lista.add(bilhete);           // se nao está utilizado ou cancelado adiciona à lista das proximas viagens
            }
        }
        return lista;
    }


    // Histórico de bilhetes, o contrario das proximas viagens
    public ArrayList<Bilhete> getHistorico() {
        ArrayList<Bilhete> lista = new ArrayList<>();
        for (Bilhete bilhete : bilhetes) {
            if (bilhete.getEstado().equals("utilizado") || bilhete.getEstado().equals("cancelado")) {
                lista.add(bilhete);
            }
        }
        return lista;
    }




    // Dados de exemplo (mais tarde vêm da API)
    // Dados de exemplo (mais tarde vêm da API)
    private void gerarVoos() {

        voos.add(new Voo(1, 1, 5, 4, "TP1940",
                "2026-10-29 08:00:00", "2026-10-29 09:00:00",
                "2026-10-29 08:00:00", "2026-10-29 09:00:00",
                "a embarcar", "A12", 49.99, "LIS", "OPO"));

        voos.add(new Voo(2, 1, 4, 2, "AF1025",
                "2026-10-29 08:45:00", "2026-10-29 12:15:00",
                "2026-10-29 09:30:00", "2026-10-29 13:00:00",
                "atrasado", "B08", 119.99, "LIS", "CDG"));

        voos.add(new Voo(3, 1, 4, 2, "IB3101",
                "2026-10-29 09:20:00", "2026-10-29 11:45:00",
                "2026-10-29 09:20:00", "2026-10-29 11:45:00",
                "agendado", "B12", 79.99, "LIS", "MAD"));

        voos.add(new Voo(4, 1, 5, 4, "BA501",
                "2026-10-29 10:05:00", "2026-10-29 12:40:00",
                "2026-10-29 10:05:00", "2026-10-29 12:40:00",
                "agendado", "C21", 99.99, "LIS", "LHR"));

        voos.add(new Voo(5, 1, 4, 2, "TP1689",
                "2026-10-29 10:30:00", "2026-10-29 12:15:00",
                "2026-10-29 10:30:00", "2026-10-29 12:15:00",
                "cancelado", "A11", 69.99, "LIS", "FNC"));

        voos.add(new Voo(6, 1, 5, 4, "TP842",
                "2026-10-29 11:15:00", "2026-10-29 15:05:00",
                "2026-10-29 11:15:00", "2026-10-29 15:05:00",
                "agendado", "B03", 109.99, "LIS", "FCO"));

        voos.add(new Voo(7, 1, 4, 2, "S4121",
                "2026-10-29 12:20:00", "2026-10-29 14:40:00",
                "2026-10-29 12:20:00", "2026-10-29 14:40:00",
                "agendado", null, 89.99, "LIS", "PDL"));

        voos.add(new Voo(8, 1, 5, 4, "TP1952",
                "2026-10-29 13:50:00", "2026-10-29 14:45:00",
                "2026-10-29 14:20:00", "2026-10-29 15:15:00",
                "atrasado", "A07", 54.99, "LIS", "OPO"));

        voos.add(new Voo(9, 1, 5, 4, "TP1941",
                "2026-10-29 07:10:00", "2026-10-29 08:05:00",
                "2026-10-29 07:10:00", "2026-10-29 08:05:00",
                "aterrou", "A04", 49.99, "OPO", "LIS"));

        voos.add(new Voo(10, 1, 4, 2, "BA500",
                "2026-10-29 06:30:00", "2026-10-29 09:10:00",
                "2026-10-29 06:30:00", "2026-10-29 09:10:00",
                "aterrou", "C18", 99.99, "LHR", "LIS"));

        voos.add(new Voo(11, 1, 5, 4, "IB3100",
                "2026-10-29 08:00:00", "2026-10-29 08:30:00",
                "2026-10-29 08:40:00", "2026-10-29 09:10:00",
                "atrasado", "B05", 79.99, "MAD", "LIS"));

        voos.add(new Voo(12, 1, 4, 2, "TP1690",
                "2026-10-29 09:00:00", "2026-10-29 10:45:00",
                "2026-10-29 09:00:00", "2026-10-29 10:45:00",
                "agendado", "A09", 69.99, "FNC", "LIS"));

        voos.add(new Voo(13, 1, 5, 4, "AF1024",
                "2026-10-29 09:40:00", "2026-10-29 11:15:00",
                "2026-10-29 09:40:00", "2026-10-29 11:15:00",
                "cancelado", null, 119.99, "CDG", "LIS"));

        voos.add(new Voo(14, 1, 4, 2, "S4120",
                "2026-10-29 10:20:00", "2026-10-29 12:35:00",
                "2026-10-29 10:20:00", "2026-10-29 12:35:00",
                "agendado", "A02", 89.99, "PDL", "LIS"));
    }

    /*
    private void gerarBilhetes() {

        bilhetes.add(new Bilhete(1, 1, 2, "SKY-7Q4M2", "pago", "2026-10-20 10:00:00",
                "2026-10-28 08:00:00", true, 133.50));
        bilhetes.add(new Bilhete(2, 2, 2, "SKY-8K2L1", "pago", "2026-10-20 10:00:00",
                null, false, 98.50));
        bilhetes.add(new Bilhete(3, 1, 1, "SKY-1A2B3", "utilizado", "2026-08-10 12:00:00",
                "2026-09-01 18:00:00", true, 49.99));
        bilhetes.add(new Bilhete(4, 1, 1, "SKY-9Z8Y7", "cancelado", "2026-07-01 09:00:00",
                null, false, 49.99));
    }
*/

    public ArrayList<TipoBagagem> getTiposBagagem() {
        return new ArrayList<>(tipos);
    }

    // Dados de exemplo (mais tarde vêm da API)
    private void gerarTiposBagagem() {
        tipos.add(new TipoBagagem(1, "Cabine 10 kg", 10, 15.00));
        tipos.add(new TipoBagagem(2, "Porão 23 kg", 23, 35.00));
        tipos.add(new TipoBagagem(3, "Porão 32 kg", 32, 55.00));
    }



    // region Bilhetes (em memória; mais tarde BD local / API, como na ficha 8)

    // procura um bilhete pelo id (igual ao getLivro da ficha 8)
    public Bilhete getBilhete(int id) {
        for (Bilhete bilhete : bilhetes) {
            if (bilhete.getId() == id) {
                return bilhete;
            }
        }
        return null;
    }

    // faz de AUTOINCREMENT: o próximo id é o tamanho da lista + 1
    public int getNovoIdBilhete() {
        return bilhetes.size() + 1;
    }

    // adiciona o bilhete comprado à lista (como o criarLivroBD da ficha 8)
    public void adicionarBilhete(Bilhete bilhete) {
        bilhetes.add(bilhete);
    }

    // cancelar não apaga o bilhete: só muda o estado -> passa para o histórico
    public void cancelarBilhete(int id) {
        Bilhete bilhete = getBilhete(id);
        if (bilhete != null) {
            bilhete.setEstado("cancelado");
        }
    }

    //endregion


    // region Bagagens

    public void adicionarBagagem(Bagagem bagagem) {
        bagagens.add(bagagem);
    }

    // devolve a bagagem de um bilhete (ou null se o bilhete não tiver mala)
    public Bagagem getBagagemBilhete(int bilheteId) {
        for (Bagagem bagagem : bagagens) {
            if (bagagem.getBilhete_id() == bilheteId) {
                return bagagem;
            }
        }
        return null;
    }

    // procura um tipo de bagagem pelo id (para mostrar o nome no detalhe do bilhete)
    public TipoBagagem getTipoBagagem(int id) {
        for (TipoBagagem tipo : tipos) {
            if (tipo.getId() == id) {
                return tipo;
            }
        }
        return null;
    }

    //endregion
}