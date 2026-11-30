package com.roteiro.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.roteiro.model.Gasto;
import com.roteiro.model.NovoGasto;
import com.roteiro.service.GastoService;

@RestController
@RequestMapping("/api")
public class GastoController {

    @Autowired
    GastoService service;

    // Read
    @GetMapping("/viagens/{id}/gastos")
    public List<Gasto> listar(@PathVariable int id) {
        return service.listar(id);
    }

    // Create
    @PostMapping("/viagens/{id}/gastos")
    public void adicionar(@PathVariable int id, @RequestBody NovoGasto gasto) {
        service.adicionar(id, gasto);
    }

    // Update (formulário de edição)
    @PutMapping("/gastos/{id}")
    public void editar(@PathVariable int id, @RequestBody NovoGasto gasto) {
        service.editar(id, gasto);
    }

    // Delete
    @DeleteMapping("/gastos/{id}")
    public void remover(@PathVariable int id) {
        service.remover(id);
    }
}
