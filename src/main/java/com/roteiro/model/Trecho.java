package com.roteiro.model;

import java.util.List;

public record Trecho(String de, String para, List<Opcao> opcoes) {

    // minutos = -1 quando não deu para calcular
    public record Opcao(String meio, int minutos) {}
}
