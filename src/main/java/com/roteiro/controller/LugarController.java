package com.roteiro.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.roteiro.model.Lugar;
import com.roteiro.service.LugarService;

@RestController
@RequestMapping("/api/lugares")
public class LugarController {

    @Autowired
    LugarService service;

    @GetMapping("/explorar")
    public List<Lugar> explorar(@RequestParam String cidade, @RequestParam(defaultValue = "populares") String tipo) {
        return service.explorar(cidade, tipo);
    }

    @GetMapping("/cidades")
    public List<String> cidades(@RequestParam String texto) {
        return service.cidades(texto);
    }

    @GetMapping("/buscar")
    public List<Lugar> buscar(@RequestParam String texto, @RequestParam String cidade) {
        return service.buscar(texto, cidade);
    }
}
