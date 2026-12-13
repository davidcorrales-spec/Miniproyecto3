package com.univalle.memoria.model;

import java.io.Serializable;

public class Bloque implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String simbolo;
    private EstadoBloque estado;

    public Bloque(String simbolo) {
        this.simbolo = simbolo;
        this.estado = EstadoBloque.OCULTO;
    }

    public String getSimbolo() {
        return simbolo;
    }

    public EstadoBloque getEstado() {
        return estado;
    }

    public void setEstado(EstadoBloque estado) {
        this.estado = estado;
    }

    public boolean estaOculto() {
        return estado == EstadoBloque.OCULTO;
    }

    public boolean estaEmparejado() {
        return estado == EstadoBloque.EMPAREJADO;
    }
}