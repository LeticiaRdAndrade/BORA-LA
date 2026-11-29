package com.roteiro.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.roteiro.model.GeoJson;

// Chamadas à OpenTripMap (tem nota de popularidade dos lugares)
@Service
public class OpenTripMapService {

    @Value("${chaves.opentripmap}")
    private String chave;

    private final RestClient http = RestClient.create();

    // só categorias de turismo, senão vinham UBS, ONGs etc.
    public List<GeoJson.Feature> emVolta(GeoJson.Feature cidade, int raio, int nota) {
        return http.get()
                .uri("https://api.opentripmap.com/0.1/en/places/radius?radius={raio}&lon={lon}&lat={lat}"
                        + "&kinds=cultural,historic,architecture,natural,amusements&rate={nota}&limit=500&apikey={chave}",
                        raio, cidade.geometry().lon(), cidade.geometry().lat(), nota, chave)
                .retrieve().body(GeoJson.class).features();
    }

    public List<GeoJson.Feature> buscar(String texto, GeoJson.Feature cidade) {
        return http.get()
                .uri("https://api.opentripmap.com/0.1/en/places/autosuggest?name={texto}&radius=60000"
                        + "&lon={lon}&lat={lat}&limit=5&apikey={chave}",
                        texto, cidade.geometry().lon(), cidade.geometry().lat(), chave)
                .retrieve().body(GeoJson.class).features();
    }
}
