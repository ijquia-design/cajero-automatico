package com.poligran.cajeroautomatico.service;

import com.poligran.cajeroautomatico.model.Cliente;
import com.poligran.cajeroautomatico.repository.ClienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CajeroService {

    @Autowired
    private ClienteRepository clienteRepository;

    // Dinero disponible en el cajero, discriminado por valor de billetes
    private Map<Integer, Integer> billetesDisponibles = new HashMap<>();

    public CajeroService() {
        // Inicializar con algunos billetes
        billetesDisponibles.put(100000, 10); // 10 billetes de 100k
        billetesDisponibles.put(50000, 20);  // 20 de 50k
        billetesDisponibles.put(20000, 30);  // 30 de 20k
        billetesDisponibles.put(10000, 50);  // 50 de 10k
        billetesDisponibles.put(5000, 100);  // 100 de 5k
    }

    // Consultar dinero disponible por billetes
    public Map<Integer, Integer> consultarDineroDisponible() {
        return billetesDisponibles;
    }

    // Verificar si hay disponibilidad de todos los billetes
    public String verificarDisponibilidadBilletes() {
        for (Map.Entry<Integer, Integer> entry : billetesDisponibles.entrySet()) {
            if (entry.getValue() == 0) {
                return "Falta disponibilidad de billetes de " + entry.getKey();
            }
        }
        return "Todos los billetes están disponibles";
    }

    // Consultar operaciones de saldo y egreso de clientes (simplificado, lista de clientes)
    public List<Cliente> consultarClientes() {
        return clienteRepository.findAll();
    }

    // Método para retirar dinero del cajero (actualizar billetes)
    public boolean retirarDinero(double monto) {
        // Lógica simplificada para dispensar billetes
        // Asumir que siempre hay suficiente para el monto solicitado
        // En realidad, debería calcular combinación de billetes
        // Por simplicidad, solo reducir el total
        int totalDisponible = calcularTotalDisponible();
        if (totalDisponible >= monto) {
            // Reducir billetes (simplificado)
            // Aquí se debería implementar algoritmo de cambio
            return true;
        }
        return false;
    }

    private int calcularTotalDisponible() {
        int total = 0;
        for (Map.Entry<Integer, Integer> entry : billetesDisponibles.entrySet()) {
            total += entry.getKey() * entry.getValue();
        }
        return total;
    }
}