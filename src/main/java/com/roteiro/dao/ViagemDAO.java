package com.roteiro.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.roteiro.model.NovaViagem;
import com.roteiro.model.Viagem;

import jakarta.annotation.PostConstruct;

// SQL da tabela viagem (JdbcTemplate, sem JPA)
@Repository
public class ViagemDAO {

    @Autowired
    DataSource dataSource;

    JdbcTemplate jdbc;

    @PostConstruct
    private void initialize() {
        jdbc = new JdbcTemplate(dataSource);
    }

    // Create: RETURNING id devolve o id gerado pelo banco
    public int inserir(NovaViagem v) {
        String sql = "INSERT INTO viagem(nome, cidade) VALUES(?, ?) RETURNING id";
        return jdbc.queryForObject(sql, Integer.class, v.nome(), v.cidade());
    }

    // Update (formulário de edição)
    public void editar(int id, NovaViagem v) {
        String sql = "UPDATE viagem SET nome = ?, cidade = ? WHERE id = ?";
        jdbc.update(sql, v.nome(), v.cidade(), id);
    }

    // linha do banco -> Viagem
    private static Viagem mapear(ResultSet rs, int linha) throws SQLException {
        return new Viagem(rs.getInt("id"), rs.getString("nome"), rs.getString("cidade"));
    }

    // Read: null se não existir (queryForMap daria erro)
    public Viagem buscar(int id) {
        String sql = "SELECT * FROM viagem WHERE id = ?";
        List<Viagem> lista = jdbc.query(sql, ViagemDAO::mapear, id);
        return lista.isEmpty() ? null : lista.get(0);
    }
}
