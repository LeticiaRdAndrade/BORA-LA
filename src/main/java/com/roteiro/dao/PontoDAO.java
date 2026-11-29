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

// SQL da tabela ponto (JdbcTemplate, sem JPA)
@Repository
public class PontoDAO {

    @Autowired
    DataSource dataSource;

    JdbcTemplate jdbc;

    @PostConstruct
    private void initialize() {
        jdbc = new JdbcTemplate(dataSource);
    }

    // linha do banco -> Ponto
    private static Ponto mapear(ResultSet rs, int linha) throws SQLException {
        return new Ponto(rs.getInt("id"), rs.getInt("viagem_id"), rs.getString("nome"),
                rs.getDouble("lat"), rs.getDouble("lng"), rs.getInt("ordem"), rs.getBoolean("visitado"), rs.getString("anotacao"), rs.getString("endereco"));
    }

    // Read
    public List<Ponto> listar(int viagemId) {
        String sql = "SELECT * FROM ponto WHERE viagem_id = ? ORDER BY ordem";
        return jdbc.query(sql, PontoDAO::mapear, viagemId);
    }

    // Create: entra no fim da lista (maior ordem + 1)
    public void inserir(int viagemId, Lugar l) {
        String sql = "INSERT INTO ponto(viagem_id, nome, lat, lng, endereco, ordem) VALUES(?, ?, ?, ?, ?, "
                + "(SELECT COALESCE(MAX(ordem), 0) + 1 FROM ponto WHERE viagem_id = ?))";
        String endereco = l.endereco() == null ? "" : l.endereco(); // coluna NOT NULL
        jdbc.update(sql, viagemId, l.nome(), l.lat(), l.lng(), endereco, viagemId);
    }

    // Update (formulário de edição)
    public void editar(int id, EdicaoPonto e) {
        String sql = "UPDATE ponto SET nome = ?, anotacao = ? WHERE id = ?";
        String anotacao = e.anotacao() == null ? "" : e.anotacao(); // coluna NOT NULL
        jdbc.update(sql, e.nome(), anotacao, id);
    }

    // Delete
    public void remover(int id) {
        String sql = "DELETE FROM ponto WHERE id = ?";
        jdbc.update(sql, id);
    }

    // Update
    public void alternarVisitado(int id) {
        String sql = "UPDATE ponto SET visitado = NOT visitado WHERE id = ?";
        jdbc.update(sql, id);
    }

    // Update
    public void salvarOrdem(List<Integer> ids) {
        String sql = "UPDATE ponto SET ordem = ? WHERE id = ?";
        for (int i = 0; i < ids.size(); i++) {
            jdbc.update(sql, i + 1, ids.get(i));
        }
    }
}
