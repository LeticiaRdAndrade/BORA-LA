package com.roteiro.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.roteiro.model.Gasto;
import com.roteiro.model.NovoGasto;

import jakarta.annotation.PostConstruct;

// SQL da tabela gasto (JdbcTemplate, sem JPA)
@Repository
public class GastoDAO {

    @Autowired
    DataSource dataSource;

    JdbcTemplate jdbc;

    @PostConstruct
    private void initialize() {
        jdbc = new JdbcTemplate(dataSource);
    }

    // linha do banco -> Gasto
    private static Gasto mapear(ResultSet rs, int linha) throws SQLException {
        return new Gasto(rs.getInt("id"), rs.getInt("viagem_id"), rs.getString("descricao"), rs.getDouble("valor"));
    }

    // Read
    public List<Gasto> listar(int viagemId) {
        String sql = "SELECT * FROM gasto WHERE viagem_id = ? ORDER BY id";
        return jdbc.query(sql, GastoDAO::mapear, viagemId);
    }

    // Create
    public void inserir(int viagemId, NovoGasto g) {
        String sql = "INSERT INTO gasto(viagem_id, descricao, valor) VALUES(?, ?, ?)";
        jdbc.update(sql, viagemId, g.descricao(), g.valor());
    }

    // Update (formulário de edição)
    public void editar(int id, NovoGasto g) {
        String sql = "UPDATE gasto SET descricao = ?, valor = ? WHERE id = ?";
        jdbc.update(sql, g.descricao(), g.valor(), id);
    }

    // Delete
    public void remover(int id) {
        String sql = "DELETE FROM gasto WHERE id = ?";
        jdbc.update(sql, id);
    }
}
