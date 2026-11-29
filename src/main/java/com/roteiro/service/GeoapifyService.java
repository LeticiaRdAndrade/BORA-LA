package com.roteiro.service;

import java.awt.geom.Path2D;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.roteiro.model.GeoJson;

// Chamadas à Geoapify
@Service
public class GeoapifyService {

    @Value("${chaves.geoapify}")
    private String chave;

    private final RestClient http = RestClient.create();

    // filtro do site -> categoria da Geoapify
    private static final Map<String, String> TIPOS = Map.of(
            "parques", "leisure.park",
            "museus", "entertainment.museum",
            "cultura", "entertainment.culture",
            "mirantes", "tourism.attraction.viewpoint",
            "praias", "beach",
            "catedrais", "tourism.sights.place_of_worship.cathedral",
            "shoppings", "commercial.shopping_mall",
            "diversao", "entertainment.theme_park");

    public GeoJson.Feature cidade(String nome) {
        return http.get()
                .uri("https://api.geoapify.com/v1/geocode/search?text={nome}&limit=1&apiKey={chave}", nome, chave)
                .retrieve().body(GeoJson.class).features().get(0);
    }

    // cidades com estado e país (ex.: "Bonito, MS, Brasil"), para não confundir cidades de mesmo nome
    public List<String> sugestoes(String texto) {
        GeoJson r = http.get()
                .uri("https://api.geoapify.com/v1/geocode/autocomplete?text={texto}&type=city&lang=pt&limit=6&apiKey={chave}",
                        texto, chave)
                .retrieve().body(GeoJson.class);
        return r.features().stream().map(f -> f.properties().formatted()).toList();
    }

    // 200 resultados para os famosos longe do centro também virem
    public List<GeoJson.Feature> porTipo(String tipo, GeoJson.Feature cidade) {
        return http.get()
                .uri("https://api.geoapify.com/v2/places?categories={categorias}&filter=circle:{lon},{lat},15000"
                        + "&bias=proximity:{lon},{lat}&limit=200&apiKey={chave}",
                        Map.of("categorias", TIPOS.getOrDefault(tipo, "tourism.attraction"),
                                "lon", cidade.geometry().lon(), "lat", cidade.geometry().lat(), "chave", chave))
                .retrieve().body(GeoJson.class).features();
    }

    public List<GeoJson.Feature> buscar(String texto, GeoJson.Feature cidade) {
        return http.get()
                .uri("https://api.geoapify.com/v1/geocode/search?text={texto}&filter=circle:{lon},{lat},60000"
                        + "&bias=proximity:{lon},{lat}&lang=pt&limit=5&apiKey={chave}",
                        Map.of("texto", texto, "lon", cidade.geometry().lon(), "lat", cidade.geometry().lat(), "chave", chave))
                .retrieve().body(GeoJson.class).features();
    }

    // geocodificação reversa: endereço pela latitude e longitude
    public String endereco(double lat, double lon) {
        try {
            return http.get()
                    .uri("https://api.geoapify.com/v1/geocode/reverse?lat={lat}&lon={lon}&lang=pt&apiKey={chave}", lat, lon, chave)
                    .retrieve().body(GeoJson.class).features().get(0).properties().endereco();
        } catch (Exception e) {
            return null;
        }
    }

    // desenho do município num Path2D, que diz se um ponto está dentro (contains). Sem desenho, null
    public Path2D contorno(GeoJson.Feature cidade) {
        try {
            GeoJson.Geometria geo = http.get()
                    .uri("https://api.geoapify.com/v2/place-details?id={id}&features=details&apiKey={chave}",
                            cidade.properties().place_id(), chave)
                    .retrieve().body(GeoJson.class).features().get(0).geometry();
            if (geo.type().equals("Point")) return null;
            Path2D contorno = new Path2D.Double(Path2D.WIND_EVEN_ODD); // buracos do polígono ficam de fora
            desenhar(contorno, (List<?>) geo.coordinates());
            return contorno;
        } catch (Exception e) {
            return null;
        }
    }

    // as coordenadas vêm em listas dentro de listas: desço por recursão até a lista de pontos e desenho
    private void desenhar(Path2D contorno, List<?> lista) {
        if (((List<?>) lista.get(0)).get(0) instanceof Number) {
            for (int i = 0; i < lista.size(); i++) {
                List<?> p = (List<?>) lista.get(i);
                double lon = ((Number) p.get(0)).doubleValue(), lat = ((Number) p.get(1)).doubleValue();
                if (i == 0) contorno.moveTo(lon, lat);
                else contorno.lineTo(lon, lat);
            }
            contorno.closePath();
        } else {
            for (Object parte : lista) desenhar(contorno, (List<?>) parte);
        }
    }
}
