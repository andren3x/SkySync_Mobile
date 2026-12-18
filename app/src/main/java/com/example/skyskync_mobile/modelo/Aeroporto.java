package com.example.skyskync_mobile.modelo;

public class Aeroporto {

    // atributos (faltavam estes)
    private int id;
    private String nome, codigo;  // codigo -> codigo iata

    public Aeroporto(int id, String nome, String codigo) {
        this.id = id;
        this.nome = nome;
        this.codigo = codigo;
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getCodigo() {
        return codigo;
    }

    // o Spinner usa o toString() para saber que texto mostrar em cada opção, ex: "Lisboa (LIS)"
    @Override
    public String toString() {

        // a opção "Qualquer" não tem código => mostra só o nome
        if (codigo.isEmpty())
            return nome;
        return nome + " (" + codigo + ")";
    }
}