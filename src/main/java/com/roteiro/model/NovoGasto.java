package com.roteiro.model;

// dados do formulário do gasto, sem id (quem gera é o banco)
public record NovoGasto(String descricao, double valor) {}
