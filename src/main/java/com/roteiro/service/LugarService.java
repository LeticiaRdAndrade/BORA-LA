package com.roteiro.service;

import java.awt.geom.Path2D;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.roteiro.model.GeoJson;
import com.roteiro.model.Lugar;

// Junta os resultados das APIs (Geoapify, OpenTripMap e Wikidata) e aplica as regras de filtro e ordem
@Service
public class LugarService {

    @Autowired
    GeoapifyService geoapify;

    @Autowired
    OpenTripMapService openTripMap;

    @Autowired
    WikidataService wikidata;

    // cache por cidade + tipo
    private final Map<String, List<Lugar>> cache = new ConcurrentHashMap<>();

    // palavras que não entram nos filtros por tipo
    private static final List<String> FORA = List.of("universidade", "quiosque", "buffet");

    public List<Lugar> explorar(String nomeCidade, String tipo) {
        String chave = nomeCidade + "|" + tipo;
        if (cache.containsKey(chave)) return cache.get(chave);
        try {
            GeoJson.Feature cidade = geoapify.cidade(nomeCidade);
            Path2D contorno = geoapify.contorno(cidade);
            List<Lugar> lugares = tipo.equals("populares")
                    ? maisVisitados(cidade, contorno, nomeCidade) : porTipo(cidade, contorno, tipo, nomeCidade);
            // lista sem nenhuma foto pode ter sido erro da API, então não guardo
            if (lugares.stream().anyMatch(l -> l.foto() != null)) cache.put(chave, lugares);
            return lugares;
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    public List<String> cidades(String texto) {
        try {
            return geoapify.sugestoes(texto);
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    // Primeiro só os de nota 3 em 15 km (em Roma, pedindo tudo, a API cortava o Coliseu).
    // Se vierem menos de 10 (cidade pequena), pego todas as notas em 50 km.
    private List<Lugar> maisVisitados(GeoJson.Feature cidade, Path2D contorno, String nomeCidade) {
        List<GeoJson.Feature> achados = dentro(contorno, openTripMap.emVolta(cidade, 15000, 3));
        if (achados.size() < 10) achados = dentro(contorno, openTripMap.emVolta(cidade, 50000, 1));

        // maior nota, depois menor número no Wikidata (mais famoso), depois mais perto
        achados.sort(Comparator.comparingInt((GeoJson.Feature f) -> f.properties().popularidade()).reversed()
                .thenComparingLong(f -> f.properties().numeroWikidata())
                .thenComparingDouble(f -> f.properties().distancia()));

        List<GeoJson.Feature> escolhidos = new ArrayList<>();
        Set<String> vistos = new HashSet<>();
        for (GeoJson.Feature f : achados) {
            GeoJson.Propriedades p = f.properties();
            if (p.name() == null || p.name().isBlank() || !vistos.add(p.name())) continue;
            if (p.codigo() != null && !vistos.add(p.codigo())) continue;
            if (repetido(escolhidos, f)) continue;
            if (p.tipo("cemeteries") || p.tipo("restaurants") || p.tipo("squares") || p.tipo("other_buildings_and_structures")) continue;
            if (p.tipo("religion") && !p.tipo("cathedrals")) continue;
            escolhidos.add(f);
            if (escolhidos.size() == 10) break;
        }
        return emPortugues(escolhidos, nomeCidade);
    }

    // famosos (com Wikidata) primeiro, praças por último, no máximo 12
    private List<Lugar> porTipo(GeoJson.Feature cidade, Path2D contorno, String tipo, String nomeCidade) {
        List<GeoJson.Feature> achados = dentro(contorno, geoapify.porTipo(tipo, cidade));
        achados.sort(Comparator.comparing((GeoJson.Feature f) -> f.properties().codigo() == null)
                .thenComparing(f -> praca(f.properties().name())));

        List<GeoJson.Feature> escolhidos = new ArrayList<>();
        Set<String> vistos = new HashSet<>();
        int pracas = 0;
        for (GeoJson.Feature f : achados) {
            String nome = f.properties().name();
            if (nome == null || nome.isBlank() || !vistos.add(nome)) continue;
            if (FORA.stream().anyMatch(semAcento(nome)::contains)) continue;
            if (f.properties().codigo() == null && !nome.matches(".*\\p{IsLatin}.*")) continue; // ex.: nome em russo
            if (repetido(escolhidos, f)) continue;
            if (praca(nome) && ++pracas > 5) continue;
            escolhidos.add(f);
            if (escolhidos.size() == 12) break;
        }
        return emPortugues(escolhidos, nomeCidade);
    }

    // a menos de 50 m de um já escolhido é o mesmo lugar (ex.: Museu do Café e Bolsa do Café)
    private boolean repetido(List<GeoJson.Feature> escolhidos, GeoJson.Feature f) {
        return escolhidos.stream().anyMatch(e -> e.geometry().metrosAte(f.geometry()) < 50);
    }

    private boolean praca(String nome) {
        return nome != null && (semAcento(nome).startsWith("praca") || semAcento(nome).startsWith("largo"));
    }

    // procuro nas duas APIs até 60 km (Bonito é um município enorme), só dentro da cidade
    public List<Lugar> buscar(String texto, String nomeCidade) {
        try {
            GeoJson.Feature cidade = geoapify.cidade(nomeCidade);
            Path2D contorno = geoapify.contorno(cidade);
            List<GeoJson.Feature> achados = dentro(contorno, geoapify.buscar(texto, cidade));
            achados.addAll(dentro(contorno, openTripMap.buscar(texto, cidade)));

            List<GeoJson.Feature> escolhidos = new ArrayList<>();
            Set<String> vistos = new HashSet<>();
            for (GeoJson.Feature f : achados) {
                String nome = f.properties().name();
                if (nome == null || nome.isBlank() || !vistos.add(nome) || repetido(escolhidos, f)) continue;
                escolhidos.add(f);
                if (escolhidos.size() == 6) break;
            }
            List<Lugar> lugares = emPortugues(escolhidos, nomeCidade);
            // quem tem o texto digitado no nome vem primeiro
            lugares.sort(Comparator.comparing((Lugar l) -> !semAcento(l.nome()).contains(semAcento(texto))));
            return lugares;
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    // tira o que está fora do contorno da cidade (ex.: Guarujá aparecia em Santos)
    private List<GeoJson.Feature> dentro(Path2D contorno, List<GeoJson.Feature> lugares) {
        List<GeoJson.Feature> resultado = new ArrayList<>(lugares);
        if (contorno != null) resultado.removeIf(f -> !contorno.contains(f.geometry().lon(), f.geometry().lat()));
        return resultado;
    }

    // monta os Lugar com o nome em português e a foto do Wikidata (se tiver)
    private List<Lugar> emPortugues(List<GeoJson.Feature> achados, String nomeCidade) {
        Map<String, WikidataService.Traducao> traducoes;
        try {
            traducoes = wikidata.nomesEFotos(achados.stream().map(f -> f.properties().codigo()).toList());
        } catch (Exception e) {
            traducoes = new HashMap<>(); // fica o nome original, sem foto
        }

        List<Lugar> lugares = new ArrayList<>();
        for (GeoJson.Feature f : achados) {
            GeoJson.Propriedades p = f.properties();
            WikidataService.Traducao t = traducoes.getOrDefault(p.codigo(), new WikidataService.Traducao(null, null));
            String nome = t.nome() != null ? t.nome() : p.name();
            String endereco = p.endereco() != null ? p.endereco() : nomeCidade; // a OpenTripMap não manda endereço
            lugares.add(new Lugar(nome, f.geometry().lat(), f.geometry().lon(), endereco, t.foto()));
        }
        return lugares;
    }

    // "Café" e "cafe" ficam iguais
    private String semAcento(String texto) {
        return Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase();
    }
}
