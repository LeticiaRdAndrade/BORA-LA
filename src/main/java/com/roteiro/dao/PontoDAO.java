package com.roteiro.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.roteiro.model.EdicaoPonto;
import com.roteiro.model.Lugar;
import com.roteiro.model.Ponto;

import jakarta.annotation.PostConstruct;

// O DAO é a única classe que conversa com o banco da tabela "ponto"
@Repository
public class PontoDAO {

    @Autowired
    DataSource dataSource;

    JdbcTemplate jdbc;

    @PostConstruct
    private void initialize() {
        jdbc = new JdbcTemplate(dataSource);
    }

    // Transforma uma linha do banco (ResultSet) em um objeto Ponto, lendo coluna por coluna
    private static Ponto mapear(ResultSet rs, int linha) throws SQLException {
        return new Ponto(rs.getInt("id"), rs.getInt("viagem_id"), rs.getString("nome"),
                rs.getDouble("lat"), rs.getDouble("lng"), rs.getInt("ordem"), rs.getBoolean("visitado"), rs.getString("anotacao"), rs.getString("endereco"));
    }

    // SELECT: os pontos da viagem na ordem do roteiro. O jdbc.query roda o SQL e chama o mapear
    // para cada linha que voltar, então recebo uma lista de objetos Ponto
    public List<Ponto> listar(int viagemId) {
        String sql = "SELECT * FROM ponto WHERE viagem_id = ? ORDER BY ordem";
        return jdbc.query(sql, PontoDAO::mapear, viagemId);
    }

    // O novo ponto entra no fim da lista: ordem = maior ordem atual + 1
    public void inserir(int viagemId, Lugar l) {
        String sql = "INSERT INTO ponto(viagem_id, nome, lat, lng, endereco, ordem) VALUES(?, ?, ?, ?, ?, "
                + "(SELECT COALESCE(MAX(ordem), 0) + 1 FROM ponto WHERE viagem_id = ?))";
        String endereco = l.endereco() == null ? "" : l.endereco(); // a coluna não aceita nulo
        jdbc.update(sql, viagemId, l.nome(), l.lat(), l.lng(), endereco, viagemId);
    }

    // UPDATE do formulário de edição: troca o nome e a anotação do ponto
    public void editar(int id, EdicaoPonto e) {
        String sql = "UPDATE ponto SET nome = ?, anotacao = ? WHERE id = ?";
        String anotacao = e.anotacao() == null ? "" : e.anotacao(); // a coluna não aceita nulo
        jdbc.update(sql, e.nome(), anotacao, id);
    }

    public void remover(int id) {
        String sql = "DELETE FROM ponto WHERE id = ?";
        jdbc.update(sql, id);
    }

    // NOT visitado inverte o valor: se era falso vira verdadeiro e vice-versa
    public void alternarVisitado(int id) {
        String sql = "UPDATE ponto SET visitado = NOT visitado WHERE id = ?";
        jdbc.update(sql, id);
    }

    // Recebe os ids na nova ordem e grava a posição de cada um (1, 2, 3...)
    public void salvarOrdem(List<Integer> ids) {
        String sql = "UPDATE ponto SET ordem = ? WHERE id = ?";
        for (int i = 0; i < ids.size(); i++) {
            jdbc.update(sql, i + 1, ids.get(i));
        }
    }
}
