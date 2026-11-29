package com.roteiro.model;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

// resposta do Wikidata: código do lugar -> dados
public record Wikidata(Map<String, Entidade> entities) {

    // labels = nome em cada língua, sitelinks = artigos na Wikipédia, claims = informações (P18 = foto)
    public record Entidade(Map<String, Texto> labels, Map<String, Artigo> sitelinks, Map<String, List<Declaracao>> claims) {

        public String nomePt() {
            return labels == null || !labels.containsKey("pt") ? null : labels.get("pt").value();
        }

        public String artigo(String wikipedia) {
            return sitelinks == null || !sitelinks.containsKey(wikipedia) ? null : sitelinks.get(wikipedia).title();
        }

        public String fotoOficial() {
            if (claims == null || !claims.containsKey("P18")) return null;
            Valor v = claims.get("P18").get(0).mainsnak().datavalue();
            if (v == null) return null;
            String arquivo = URLEncoder.encode(v.value().toString().replace(' ', '_'), StandardCharsets.UTF_8);
            return "https://commons.wikimedia.org/wiki/Special:FilePath/" + arquivo + "?width=400";
        }
    }

    public record Texto(String value) {}

    public record Artigo(String title) {}

    // o valor fica em mainsnak -> datavalue -> value (Object porque cada informação tem um tipo)
    public record Declaracao(Snak mainsnak) {}

    public record Snak(Valor datavalue) {}

    public record Valor(Object value) {}
}
