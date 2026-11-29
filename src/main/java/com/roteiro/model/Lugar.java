package com.roteiro.model;

// lugar encontrado nas buscas (ainda fora do roteiro)
public record Lugar(String nome, double lat, double lng, String endereco, String foto) {}
