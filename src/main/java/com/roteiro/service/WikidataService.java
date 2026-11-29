package com.roteiro.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import com.roteiro.model.Wikidata;
import com.roteiro.model.Wikipedia;

// Nome em português e foto dos lugares (Wikidata e Wikipédia, não precisam de chave)
@Service
public class WikidataService {

    private final RestClient http = RestClient.create();

    // a Wikimedia pede nome e contato do programa
    private static final String PROGRAMA = "BoraLa/1.0 (https://github.com/LeticiaRdAndrade/BORA-LA)";

    public record Traducao(String nome, String foto) {}

    // cache por código do lugar
    private final Map<String, Traducao> cache = new ConcurrentHashMap<>();

    // foto: 1º do artigo da Wikipédia em português, 2º em inglês, 3º a foto oficial do Wikidata
    public Map<String, Traducao> nomesEFotos(List<String> codigos) {
        List<String> faltam = codigos.stream().filter(c -> c != null && !cache.containsKey(c)).distinct().limit(50).toList();
        if (!faltam.isEmpty()) {
            Wikidata r = pedir(Wikidata.class, "https://www.wikidata.org/w/api.php?action=wbgetentities&format=json&ids={ids}"
                    + "&props=labels|sitelinks&languages=pt&sitefilter=ptwiki|enwiki", String.join("|", faltam));

            Map<String, String> fotosPt = fotos("pt", faltam.stream().map(c -> artigo(r, c, "ptwiki")).toList());
            Map<String, String> fotosEn = fotos("en", faltam.stream()
                    .filter(c -> !fotosPt.containsKey(artigo(r, c, "ptwiki"))).map(c -> artigo(r, c, "enwiki")).toList());

            Map<String, String> fotos = new HashMap<>();
            for (String c : faltam) {
                String foto = fotosPt.getOrDefault(artigo(r, c, "ptwiki"), fotosEn.get(artigo(r, c, "enwiki")));
                if (foto != null) fotos.put(c, foto);
            }
            fotos.putAll(fotosOficiais(faltam.stream().filter(c -> !fotos.containsKey(c)).toList()));

            for (String c : faltam) {
                Wikidata.Entidade e = r.entities().get(c);
                cache.put(c, new Traducao(e == null ? null : e.nomePt(), fotos.get(c)));
            }
        }
        Map<String, Traducao> resultado = new HashMap<>();
        for (String c : codigos) if (c != null && cache.containsKey(c)) resultado.put(c, cache.get(c));
        return resultado;
    }

    // P18 = foto oficial no Wikidata
    private Map<String, String> fotosOficiais(List<String> codigos) {
        Map<String, String> fotos = new HashMap<>();
        if (codigos.isEmpty()) return fotos;
        Wikidata r = pedir(Wikidata.class, "https://www.wikidata.org/w/api.php?action=wbgetentities&format=json&ids={ids}&props=claims",
                String.join("|", codigos));
        for (String c : codigos) {
            Wikidata.Entidade e = r.entities().get(c);
            if (e != null && e.fotoOficial() != null) fotos.put(c, e.fotoOficial());
        }
        return fotos;
    }

    // a Wikimedia responde 429 depois de uns 6 pedidos seguidos: espero 5 s e tento de novo (até 3 vezes)
    private <T> T pedir(Class<T> tipo, String endereco, Object... valores) {
        for (int tentativa = 1; ; tentativa++) {
            try {
                return http.get().uri(endereco, valores).header("User-Agent", PROGRAMA).retrieve().body(tipo);
            } catch (HttpClientErrorException.TooManyRequests e) {
                if (tentativa == 3) throw e;
                try {
                    Thread.sleep(5000);
                } catch (InterruptedException i) {
                    throw e;
                }
            }
        }
    }

    private String artigo(Wikidata r, String codigo, String wikipedia) {
        Wikidata.Entidade e = r.entities().get(codigo);
        return e == null ? null : e.artigo(wikipedia);
    }

    // título do artigo -> foto
    private Map<String, String> fotos(String lingua, List<String> titulos) {
        Map<String, String> fotos = new HashMap<>();
        List<String> validos = titulos.stream().filter(t -> t != null).distinct().toList();
        if (validos.isEmpty()) return fotos;
        Wikipedia r = pedir(Wikipedia.class, "https://{lingua}.wikipedia.org/w/api.php?action=query&format=json&prop=pageimages"
                + "&piprop=thumbnail&pithumbsize=400&titles={titulos}", lingua, String.join("|", validos));
        if (r.query() == null) return fotos;
        for (Wikipedia.Pagina p : r.query().pages().values()) {
            if (p.thumbnail() != null) fotos.put(p.title(), p.thumbnail().source());
        }
        return fotos;
    }
}
