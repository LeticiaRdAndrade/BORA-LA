package com.roteiro.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.roteiro.model.NovaViagem;
import com.roteiro.model.Viagem;
import com.roteiro.service.ViagemService;

@RestController
@RequestMapping("/api/viagens")
public class ViagemController {

    @Autowired
    ViagemService service;

    // Create
    @PostMapping
    public Viagem criar(@RequestBody NovaViagem nova) {
        return service.criar(nova);
    }

    // Update (formulário de edição)
    @PutMapping("/{id}")
    public Viagem editar(@PathVariable int id, @RequestBody NovaViagem dados) {
        return service.editar(id, dados);
    }

    // Read: o id vem do link (ex.: /#7)
    @GetMapping("/{id}")
    public ResponseEntity<Viagem> buscar(@PathVariable int id) {
        Viagem viagem = service.buscar(id);
        return viagem == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(viagem);
    }
}
