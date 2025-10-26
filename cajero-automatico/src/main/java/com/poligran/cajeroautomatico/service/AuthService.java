package com.poligran.cajeroautomatico.service;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.poligran.cajeroautomatico.model.Cliente;
import com.poligran.cajeroautomatico.repository.ClienteRepository;

@Service
public class AuthService {

    @Autowired
    private ClienteRepository clienteRepository;

    private static final int MAX_INTENTOS = 3;
    private static final int TIEMPO_BLOQUEO_MINUTOS = 10;

    public Cliente login(String documento, String pin) {
        System.out.println("Intentando login con documento: " + documento + ", PIN: " + pin);

        Optional<Cliente> clienteOpt = clienteRepository.findByDocumento(documento);
        if (clienteOpt.isEmpty()) {
            System.out.println("Cliente no encontrado con documento: " + documento);
            return null; // Cliente no encontrado
        }

        Cliente cliente = clienteOpt.get();
        System.out.println("Cliente encontrado: " + cliente.getNombre() + ", PIN almacenado: " + cliente.getPin());

        // Verificar si está bloqueado
        if (cliente.getBloqueadoHasta() != null && LocalDateTime.now().isBefore(cliente.getBloqueadoHasta())) {
            System.out.println("Cliente bloqueado hasta: " + cliente.getBloqueadoHasta());
            return null; // Bloqueado
        }

        // Verificar PIN (trim para eliminar espacios)
        String pinAlmacenado = cliente.getPin().trim();
        String pinIngresado = pin.trim();

        System.out.println("Comparando PIN - Almacenado: '" + pinAlmacenado + "', Ingresado: '" + pinIngresado + "'");

        if (pinAlmacenado.equals(pinIngresado)) {
            System.out.println("Login exitoso");
            // Login exitoso, resetear intentos
            cliente.setIntentos(0);
            cliente.setBloqueadoHasta(null);
            clienteRepository.save(cliente);
            return cliente;
        } else {
            System.out.println("PIN incorrecto");
            // Incrementar intentos
            cliente.setIntentos(cliente.getIntentos() + 1);
            if (cliente.getIntentos() >= MAX_INTENTOS) {
                cliente.setBloqueadoHasta(LocalDateTime.now().plusMinutes(TIEMPO_BLOQUEO_MINUTOS));
            }
            clienteRepository.save(cliente);
            return null; // Login fallido
        }
    }

    public boolean isBloqueado(String documento) {
        Optional<Cliente> clienteOpt = clienteRepository.findByDocumento(documento);
        if (clienteOpt.isPresent()) {
            Cliente cliente = clienteOpt.get();
            return cliente.getBloqueadoHasta() != null && LocalDateTime.now().isBefore(cliente.getBloqueadoHasta());
        }
        return false;
    }
}