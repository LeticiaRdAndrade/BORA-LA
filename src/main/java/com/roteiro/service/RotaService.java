package com.roteiro.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.roteiro.model.GeoJson;
import com.roteiro.model.Ponto;
import com.roteiro.model.Trecho;
import com.roteiro.transporte.APe;
import com.roteiro.transporte.Carro;
import com.roteiro.transporte.MeioTransporte;

// Tempo entre os pontos do roteiro (OpenRouteService)
@Service
public class RotaService {

    @Value("${chaves.ors}")
    private String chave;

    private final RestClient http = RestClient.create();

    // POLIMORFISMO: lista do tipo do pai com objetos dos filhos
    private final List<MeioTransporte> meios = List.of(new APe(), new Carro());

    // SOBRECARGA: sem os meios, calcula todos
    public List<Trecho> trechos(List<Ponto> pontos) {
        return trechos(pontos, meios);
    }

    // SOBRECARGA: mesmo nome, recebendo quais meios calcular
    public List<Trecho> trechos(List<Ponto> pontos, List<MeioTransporte> escolhidos) {
        List<Trecho> resultado = new ArrayList<>();

        for (int i = 0; i < pontos.size() - 1; i++) {
            Ponto de = pontos.get(i);
            Ponto para = pontos.get(i + 1);
            List<Trecho.Opcao> opcoes = new ArrayList<>();

            // POLIMORFISMO: cada filho responde getNome() e getPerfil() do seu jeito
            for (MeioTransporte m : escolhidos) {
                opcoes.add(new Trecho.Opcao(m.getNome(), calcularMinutos(de, para, m)));
            }
            resultado.add(new Trecho(de.nome(), para.nome(), opcoes));
        }
        return resultado;
    }

    // radiuses -1 = procura a rua mais próxima no maior raio aceito (350 m); sem rua perto, devolve -1
    private int calcularMinutos(Ponto origem, Ponto destino, MeioTransporte meio) {
        try {
            Map<String, Object> pedido = Map.of(
                    "coordinates", List.of(List.of(origem.lng(), origem.lat()), List.of(destino.lng(), destino.lat())),
                    "radiuses", List.of(-1, -1));
            GeoJson r = http.post()
                    .uri("https://api.heigit.org/openrouteservice/v2/directions/{perfil}/geojson", meio.getPerfil())
                    .header("Authorization", chave)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(pedido)
                    .retrieve().body(GeoJson.class);

            double segundos = r.features().get(0).properties().summary().duration();
            return (int) Math.round(segundos / 60.0);
        } catch (Exception e) {
            return -1;
        }
    }
}
