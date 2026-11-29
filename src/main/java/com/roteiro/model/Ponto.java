package com.roteiro.model;

// ponto salvo no roteiro
public record Ponto(int id, int viagemId, String nome, double lat, double lng, int ordem, boolean visitado, String anotacao, String endereco) {

    // distância em linha reta (em graus), só para comparar qual está mais perto
    public double distanciaAte(Ponto outro) {
        double dLat = outro.lat - lat;
        double dLng = (outro.lng - lng) * Math.cos(Math.toRadians(lat));
        return Math.hypot(dLat, dLng);
    }
}
