package com.example.skyskync_mobile.modelo;

import java.util.ArrayList;


// O Singleton retem toda a informação
public class SingletonGestorSkySync {

    // 1. Atributos
    // Lista de voos
    private ArrayList<Voo> voos;


    // static: não deixa ser instânciado e é uma instância partilhada por toda a app
    private static SingletonGestorSkySync instance;


    //2.CONTRUTORES
    // Este é o construtor da classe
    // SingletonGestorLivros classe responsavel por gerir os dados dos livros (adiciona, remove, lista)
    // Construtor, ao ser private impede que se faça new SingletonGestorLivros();
    private SingletonGestorSkySync(){
        voos = new ArrayList<>(); // Cria um lista vazia de voos
        gerarVoos(); // eche-a com os voos do metodo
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



    // Dados de exemplo (mais tarde vêm da API)
    // Dados de exemplo (mais tarde vêm da API)
    private void gerarVoos() {
        voos.add(new Voo(1, 1, 5, 4, "TP1940",
                "2026-10-29 08:00:00", "2026-10-29 09:00:00",
                "2026-10-29 08:00:00", "2026-10-29 09:00:00",
                "agendado", "A12", 49.99, "LIS", "OPO"));

        voos.add(new Voo(2, 1, 4, 2, "TP1700",
                "2026-10-29 10:00:00", "2026-10-29 13:30:00",
                "2026-10-29 10:00:00", "2026-10-29 13:30:00",
                "agendado", null, 89.99, "OPO", "FCO"));
        voos.add(new Voo(2, 1, 4, 2, "TP1700",
                "2026-10-29 10:00:00", "2026-10-29 13:30:00",
                "2026-10-29 10:00:00", "2026-10-29 13:30:00",
                "agendado", null, 89.99, "OPO", "FCO"));
        voos.add(new Voo(2, 1, 4, 2, "TP1700",
                "2026-10-29 10:00:00", "2026-10-29 13:30:00",
                "2026-10-29 10:00:00", "2026-10-29 13:30:00",
                "agendado", null, 89.99, "OPO", "FCO"));
        voos.add(new Voo(2, 1, 4, 2, "TP1700",
                "2026-10-29 10:00:00", "2026-10-29 13:30:00",
                "2026-10-29 10:00:00", "2026-10-29 13:30:00",
                "agendado", null, 89.99, "OPO", "FCO"));
        voos.add(new Voo(2, 1, 4, 2, "TP1700",
                "2026-10-29 10:00:00", "2026-10-29 13:30:00",
                "2026-10-29 10:00:00", "2026-10-29 13:30:00",
                "agendado", null, 89.99, "OPO", "FCO"));
        voos.add(new Voo(2, 1, 4, 2, "TP1700",
                "2026-10-29 10:00:00", "2026-10-29 13:30:00",
                "2026-10-29 10:00:00", "2026-10-29 13:30:00",
                "agendado", null, 89.99, "OPO", "FCO"));
        voos.add(new Voo(2, 1, 4, 2, "TP1700",
                "2026-10-29 10:00:00", "2026-10-29 13:30:00",
                "2026-10-29 10:00:00", "2026-10-29 13:30:00",
                "agendado", null, 89.99, "OPO", "FCO"));
        voos.add(new Voo(2, 1, 4, 2, "TP1700",
                "2026-10-29 10:00:00", "2026-10-29 13:30:00",
                "2026-10-29 10:00:00", "2026-10-29 13:30:00",
                "agendado", null, 89.99, "OPO", "FCO"));
        voos.add(new Voo(2, 1, 4, 2, "TP1700",
                "2026-10-29 10:00:00", "2026-10-29 13:30:00",
                "2026-10-29 10:00:00", "2026-10-29 13:30:00",
                "agendado", null, 89.99, "OPO", "FCO"));
        voos.add(new Voo(2, 1, 4, 2, "TP1700",
                "2026-10-29 10:00:00", "2026-10-29 13:30:00",
                "2026-10-29 10:00:00", "2026-10-29 13:30:00",
                "agendado", null, 89.99, "OPO", "FCO"));
        voos.add(new Voo(2, 1, 4, 2, "TP1700",
                "2026-10-29 10:00:00", "2026-10-29 13:30:00",
                "2026-10-29 10:00:00", "2026-10-29 13:30:00",
                "agendado", null, 89.99, "OPO", "FCO"));
    }


}
