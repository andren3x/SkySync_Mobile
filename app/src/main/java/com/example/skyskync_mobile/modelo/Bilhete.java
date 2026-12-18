package com.example.skyskync_mobile.modelo;

import java.util.ArrayList;

public class Bilhete {

    private int id;
    private double preco_total;
    private boolean check_in;
    private String aeroportoOrigem, aeroportoDestino, numero_voo, numero_bilhete, data_partida, porta_embarque, estado, passageiro_nome;
    private ArrayList<Escala> escalas;
    private ArrayList<Bagagem> bagagens;

    public Bilhete(int id, double preco_total, boolean check_in, String aeroportoOrigem, String aeroportoDestino, String numero_voo, String numero_bilhete, String data_partida, String porta_embarque, String estado) {
        this.id = id;
        this.preco_total = preco_total;
        this.check_in = check_in;
        this.aeroportoOrigem = aeroportoOrigem;
        this.aeroportoDestino = aeroportoDestino;
        this.numero_voo = numero_voo;
        this.numero_bilhete = numero_bilhete;
        this.data_partida = data_partida;
        this.porta_embarque = porta_embarque;
        this.estado = estado;

        // as listas começam vazias (não vêm no construtor)
        this.escalas = new ArrayList<>();
        this.bagagens = new ArrayList<>();
    }


    public Bilhete(int id, String estado, String numero_voo, boolean check_in,String data_partida, String aeroportoOrigem, String aeroportoDestino, String porta_embarque, String passageiro) {
        this.id = id;
        this.estado = estado;
        this.numero_voo = numero_voo;
        this.check_in = check_in;
        this.data_partida = data_partida;
        this.aeroportoOrigem = aeroportoOrigem;
        this.aeroportoDestino = aeroportoDestino;
        this.porta_embarque = porta_embarque;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public double getPreco() {
        return preco_total;
    }

    public void setPreco(double preco) {
        this.preco_total = preco;
    }

    public boolean isCheck_in() {
        return check_in;
    }

    public void setCheck_in(boolean check_in) {
        this.check_in = check_in;
    }

    public String getAeroportoOrigem() {
        return aeroportoOrigem;
    }

    public void setAeroportoOrigem(String aeroportoOrigem) {
        this.aeroportoOrigem = aeroportoOrigem;
    }

    public String getAeroportoDestino() {
        return aeroportoDestino;
    }

    public void setAeroportoDestino(String aeroportoDestino) {
        this.aeroportoDestino = aeroportoDestino;
    }

    public String getNumero_voo() {
        return numero_voo;
    }

    public void setNumero_voo(String numero_voo) {
        this.numero_voo = numero_voo;
    }

    public String getNumero_bilhete() {
        return numero_bilhete;
    }

    public void setNumero_bilhete(String numero_bilhete) {
        this.numero_bilhete = numero_bilhete;
    }

    public String getData_partida() {
        return data_partida;
    }

    public void setData_partida(String data_partida) {
        this.data_partida = data_partida;
    }

    public String getPorta_embarque() {
        return porta_embarque;
    }

    public void setPorta_embarque(String porta_embarque) {
        this.porta_embarque = porta_embarque;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public ArrayList<Escala> getEscalas() {
        return escalas;
    }

    public void setEscalas(ArrayList<Escala> escalas) {
        this.escalas = escalas;
    }

    public ArrayList<Bagagem> getBagagens() {
        return bagagens;
    }

    public void setBagagens(ArrayList<Bagagem> bagagens) {
        this.bagagens = bagagens;
    }

    public String getPassageiro_nome() {
        return passageiro_nome;
    }

    public void setPassageiro_nome(String passageiro_nome) {
        this.passageiro_nome = passageiro_nome;
    }
}