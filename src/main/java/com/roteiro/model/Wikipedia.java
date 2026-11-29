package com.roteiro.model;

import java.util.Map;

// resposta da Wikipédia com a foto principal de cada artigo
public record Wikipedia(Consulta query) {

    public record Consulta(Map<String, Pagina> pages) {}

    public record Pagina(String title, Miniatura thumbnail) {}

    public record Miniatura(String source) {}
}
