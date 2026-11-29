package com.roteiro.transporte;

// HERANÇA
public class APe extends MeioTransporte {

    // SOBRESCRITA
    @Override
    public String getNome() {
        return "A pé";
    }

    @Override
    public String getPerfil() {
        return "foot-walking";
    }
}
