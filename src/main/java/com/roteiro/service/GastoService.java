package com.roteiro.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.roteiro.dao.GastoDAO;
import com.roteiro.model.Gasto;
import com.roteiro.model.NovoGasto;

@Service
public class GastoService {

    @Autowired
    GastoDAO dao;

    public List<Gasto> listar(int viagemId) {
        return dao.listar(viagemId);
    }

    public void adicionar(int viagemId, NovoGasto gasto) {
        dao.inserir(viagemId, gasto);
    }

    public void editar(int id, NovoGasto gasto) {
        dao.editar(id, gasto);
    }

    public void remover(int id) {
        dao.remover(id);
    }
}
