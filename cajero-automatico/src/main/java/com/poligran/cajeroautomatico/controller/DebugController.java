package com.poligran.cajeroautomatico.controller;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.poligran.cajeroautomatico.model.Cliente;
import com.poligran.cajeroautomatico.repository.ClienteRepository;

@RestController
@RequestMapping("/api/debug")
public class DebugController {

    @Autowired
    private ClienteRepository clienteRepository;

    @GetMapping("/clientes")
    public List<Map<String, String>> listarClientes() {
        return clienteRepository.findAll().stream()
                .map(c -> Map.of(
                        "documento", c.getDocumento(),
                        "nombre", c.getNombre(),
                        "pin", c.getPin()))
                .collect(Collectors.toList());
    }
}
