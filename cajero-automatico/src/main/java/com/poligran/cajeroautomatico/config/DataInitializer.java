package com.poligran.cajeroautomatico.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.poligran.cajeroautomatico.model.Cliente;
import com.poligran.cajeroautomatico.repository.ClienteRepository;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private ClienteRepository clienteRepository;

    @Override
    public void run(String... args) throws Exception {
        if (clienteRepository.count() == 0) {
            clienteRepository.save(new Cliente("123456789", "Juan Pérez", 1000000.0, "1234"));
            clienteRepository.save(new Cliente("987654321", "María García", 500000.0, "5678"));
            clienteRepository.save(new Cliente("456789123", "Carlos López", 2000000.0, "9012"));
        }
    }
}