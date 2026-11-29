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

// O DAO é a única classe que conversa com o banco da tabela "viagem"
@Repository
public class ViagemDAO {

    @Autowired
    DataSource dataSource;

    JdbcTemplate jdbc;

    @PostConstruct
    private void initialize() {
        jdbc = new JdbcTemplate(dataSource);
    }

    // Insere a viagem e já devolve o id que o banco gerou (RETURNING id)
    public int inserir(NovaViagem v) {
        String sql = "INSERT INTO viagem(nome, cidade) VALUES(?, ?) RETURNING id";
        return jdbc.queryForObject(sql, Integer.class, v.nome(), v.cidade());
    }

    public void editar(int id, NovaViagem v) {
        String sql = "UPDATE viagem SET nome = ?, cidade = ? WHERE id = ?";
        jdbc.update(sql, v.nome(), v.cidade(), id);
    }

    // Transforma uma linha do banco (ResultSet) em um objeto Viagem, lendo coluna por coluna
    private static Viagem mapear(ResultSet rs, int linha) throws SQLException {
        return new Viagem(rs.getInt("id"), rs.getString("nome"), rs.getString("cidade"));
    }

    // SELECT de uma viagem pelo id. Uso query (que devolve uma lista) em vez de queryForMap porque,
    // se a viagem não existir, a lista vem vazia e eu devolvo null (o controller responde 404)
    public Viagem buscar(int id) {
        String sql = "SELECT * FROM viagem WHERE id = ?";
        List<Viagem> lista = jdbc.query(sql, ViagemDAO::mapear, id);
        return lista.isEmpty() ? null : lista.get(0);
    }
}
