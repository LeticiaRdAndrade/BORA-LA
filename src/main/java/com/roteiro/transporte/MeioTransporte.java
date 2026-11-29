package com.roteiro.transporte;

// ABSTRAÇÃO: classe abstrata, cada filho implementa os métodos
public abstract class MeioTransporte {

    public abstract String getNome();

    // perfil que o OpenRouteService entende (ex.: foot-walking)
    public abstract String getPerfil();
}
