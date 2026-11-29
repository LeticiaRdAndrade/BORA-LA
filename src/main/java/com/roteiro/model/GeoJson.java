package com.roteiro.model;

import java.util.List;

// Formato GeoJSON das respostas da Geoapify, da OpenTripMap e do OpenRouteService
public record GeoJson(List<Feature> features) {

    public record Feature(Geometria geometry, Propriedades properties) {}

    // coordinates é [lon, lat] num ponto, mas listas dentro de listas no contorno da cidade, por isso Object
    public record Geometria(String type, Object coordinates) {
        public double lon() { return numero(0); }
        public double lat() { return numero(1); }

        private double numero(int posicao) {
            return ((Number) ((List<?>) coordinates).get(posicao)).doubleValue();
        }

        // distância aproximada em metros (1 grau ≈ 111 km)
        public double metrosAte(Geometria outra) {
            double dLat = outra.lat() - lat();
            double dLon = (outra.lon() - lon()) * Math.cos(Math.toRadians(lat()));
            return Math.hypot(dLat, dLon) * 111_000;
        }
    }

    // cada API manda só alguns desses campos; o resto fica null (por isso Integer e Double)
    public record Propriedades(String name, Integer rate, String kinds, String wikidata, Double dist,
            String formatted, String address_line2, String place_id, Datasource datasource, Resumo summary) {

        public boolean tipo(String t) {
            return kinds != null && kinds.contains(t);
        }

        // patrimônio histórico vem com nota 5, 6 ou 7; tiro 4 para ficar de 1 a 3 como os outros
        public int popularidade() {
            int nota = rate == null ? 0 : rate;
            return nota > 3 ? nota - 4 : nota;
        }

        public boolean homenagem() {
            return (tipo("monuments_and_memorials") || tipo("sculptures") || tipo("burial_places")) && !tipo("fountains");
        }

        // código no Wikidata (ex.: Coliseu = Q10285). Estátua não usa, porque o código é o da pessoa homenageada
        public String codigo() {
            if (homenagem()) return null;
            if (wikidata != null) return wikidata;
            return datasource == null || datasource.raw() == null ? null : datasource.raw().wikidata();
        }

        // quanto menor o número, mais famoso (foi cadastrado antes)
        public long numeroWikidata() {
            String c = codigo();
            return c != null && c.matches("Q\\d+") ? Long.parseLong(c.substring(1)) : Long.MAX_VALUE;
        }

        public double distancia() {
            return dist == null ? 0 : dist;
        }

        // address_line2 é o endereço sem o nome do lugar
        public String endereco() {
            return name != null && address_line2 != null ? address_line2 : formatted;
        }
    }

    public record Datasource(Raw raw) {}

    public record Raw(String wikidata) {}

    public record Resumo(Double duration) {}
}
