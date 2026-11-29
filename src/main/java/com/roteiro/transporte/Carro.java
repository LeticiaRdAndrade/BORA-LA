package com.roteiro.transporte;

// HERANÇA
public class Carro extends MeioTransporte {

    // SOBRESCRITA
    @Override
    public String getNome() {
        return "Carro";
    }

    @Override
    public String getPerfil() {
        return "driving-car";
    }
}
