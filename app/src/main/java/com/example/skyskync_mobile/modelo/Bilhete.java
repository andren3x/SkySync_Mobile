package com.example.skyskync_mobile.modelo;

import java.util.ArrayList;

public class Bilhete {

    private int id;
    private double preco_total;
    private boolean check_in;
    private String aeroportoOrigem, aeroportoDestino, numero_voo, numero_bilhete, data_partida, porta_embarque, estado;

    private ArrayList<Escala> escalas;
    private ArrayList<Bagagem> bagagens;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public double getPreco() {
        return preco;
    }

    public void setPreco(double preco) {
        this.preco = preco;
    }

    public boolean isCheck_in() {
        return check_in;
    }

    public void setCheck_in(boolean check_in) {
        this.check_in = check_in;
    }

    public String getOrigem_voo() {
        return origem_voo;
    }

    public void setOrigem_voo(String origem_voo) {
        this.origem_voo = origem_voo;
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
}

