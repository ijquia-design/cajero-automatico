package com.poligran.cajeroautomatico.controller;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttributes;
import org.springframework.web.bind.support.SessionStatus;

import com.poligran.cajeroautomatico.model.Cliente;
import com.poligran.cajeroautomatico.repository.ClienteRepository;
import com.poligran.cajeroautomatico.service.AuthService;
import com.poligran.cajeroautomatico.service.CajeroService;

@Controller
@RequestMapping("/")
@SessionAttributes("cliente")
public class CajeroController {

    @Autowired
    private CajeroService cajeroService;

    @Autowired
    private AuthService authService;

    @Autowired
    private ClienteRepository clienteRepository;

    // Simulación de sesiones activas: documento -> timestamp de última actividad
    private Map<String, LocalDateTime> sesionesActivas = new HashMap<>();
    private static final int TIMEOUT_SEGUNDOS = 180;

    @GetMapping("/")
    public String mostrarDisponibilidad(Model model) {
        String mensaje = cajeroService.verificarDisponibilidadBilletes();
        model.addAttribute("mensaje", mensaje);
        return "disponibilidad";
    }

    @GetMapping("/cajero/disponibilidad")
    public ResponseEntity<String> verificarDisponibilidad() {
        String mensaje = cajeroService.verificarDisponibilidadBilletes();
        return ResponseEntity.ok(mensaje);
    }

    // Endpoint API para pruebas: /api/cajero/disponibilidad
    @GetMapping("/api/cajero/disponibilidad")
    public ResponseEntity<String> apiVerificarDisponibilidad() {
        String mensaje = cajeroService.verificarDisponibilidadBilletes();
        return ResponseEntity.ok(mensaje);
    }

    @GetMapping("/login")
    public String mostrarLogin(Model model) {
        // Agregar valores por defecto para testing
        model.addAttribute("documentoDefault", "123456789");
        model.addAttribute("pinDefault", "1234");
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String documento, @RequestParam String pin, Model model) {
        System.out.println("POST /login recibido - Documento: " + documento + ", PIN: " + pin);

        if (authService.isBloqueado(documento)) {
            System.out.println("Usuario bloqueado");
            model.addAttribute("error", "Usuario bloqueado. Intente más tarde.");
            return "login";
        }

        Cliente cliente = authService.login(documento, pin);
        if (cliente != null) {
            System.out.println("Login exitoso, redirigiendo a menu");
            sesionesActivas.put(documento, LocalDateTime.now());
            model.addAttribute("cliente", cliente);
            return "redirect:/menu";
        } else {
            System.out.println("Credenciales incorrectas");
            model.addAttribute("error", "Credenciales incorrectas.");
            return "login";
        }
    }

    // Endpoint API para pruebas: /api/login (POST) - devuelve texto simple
    @PostMapping("/api/login")
    public ResponseEntity<String> apiLogin(@RequestParam String documento, @RequestParam String pin) {
        if (authService.isBloqueado(documento)) {
            return ResponseEntity.badRequest().body("Usuario bloqueado. Intente más tarde.");
        }

        Cliente cliente = authService.login(documento, pin);
        if (cliente != null) {
            // Registrar sesión en memoria para que otros endpoints funcionen en pruebas
            sesionesActivas.put(documento, LocalDateTime.now());
            return ResponseEntity.ok("Login exitoso");
        } else {
            return ResponseEntity.badRequest().body("Credenciales incorrectas.");
        }
    }

    // El endpoint de depuración `/api/debug/clientes` está implementado en DebugController
    // para evitar mapeos duplicados se elimina la implementación aquí.

    @GetMapping("/menu")
    public String mostrarMenu(@ModelAttribute("cliente") Cliente cliente, Model model) {
        if (cliente == null || !verificarSesion(cliente.getDocumento())) {
            return "redirect:/login";
        }
        model.addAttribute("cliente", cliente);
        return "menu";
    }

    @PostMapping("/logout")
    public String logout(SessionStatus status) {
        status.setComplete();
        return "redirect:/";
    }

    @GetMapping("/saldo")
    public String consultarSaldo(@ModelAttribute("cliente") Cliente cliente, Model model) {
        if (cliente == null || !verificarSesion(cliente.getDocumento())) {
            return "redirect:/login";
        }
        model.addAttribute("saldo", cliente.consultarSaldo());
        return "saldo";
    }

    @GetMapping("/retirar")
    public String mostrarRetirar(@ModelAttribute("cliente") Cliente cliente, Model model) {
        if (cliente == null || !verificarSesion(cliente.getDocumento())) {
            return "redirect:/login";
        }
        model.addAttribute("cliente", cliente);
        return "retirar";
    }

    @PostMapping("/retirar")
    public String retirar(@ModelAttribute("cliente") Cliente cliente, @RequestParam double monto, Model model) {
        if (cliente == null || !verificarSesion(cliente.getDocumento())) {
            return "redirect:/login";
        }
        if (cliente.retirar(monto)) {
            clienteRepository.save(cliente);
            cajeroService.retirarDinero(monto);
            cerrarSesion(cliente.getDocumento());
            model.addAttribute("success", "Retiro exitoso. Saldo actual: $" + cliente.consultarSaldo());
        } else {
            model.addAttribute("error", "Saldo insuficiente.");
        }
        model.addAttribute("cliente", cliente);
        return "retirar";
    }

    @GetMapping("/transferir")
    public String mostrarTransferir(@ModelAttribute("cliente") Cliente cliente, Model model) {
        if (cliente == null || !verificarSesion(cliente.getDocumento())) {
            return "redirect:/login";
        }
        model.addAttribute("cliente", cliente);
        return "transferir";
    }

    @PostMapping("/transferir")
    public String transferir(@ModelAttribute("cliente") Cliente cliente, @RequestParam String documentoDestino, @RequestParam double monto, Model model) {
        if (cliente == null || !verificarSesion(cliente.getDocumento())) {
            return "redirect:/login";
        }
        Cliente destino = obtenerCliente(documentoDestino);
        if (destino != null && cliente.retirar(monto)) {
            destino.consignar(monto);
            clienteRepository.save(cliente);
            clienteRepository.save(destino);
            cerrarSesion(cliente.getDocumento());
            model.addAttribute("success", "Transferencia exitosa. Saldo actual: $" + cliente.consultarSaldo());
        } else {
            model.addAttribute("error", "Saldo insuficiente o cliente destino no encontrado.");
        }
        model.addAttribute("cliente", cliente);
        return "transferir";
    }

    @GetMapping("/cliente/saldo")
    public ResponseEntity<?> consultarSaldo(@RequestParam String documento) {
        if (!verificarSesion(documento)) {
            return ResponseEntity.badRequest().body("Sesión expirada o no iniciada.");
        }

        Cliente cliente = obtenerCliente(documento);
        if (cliente != null) {
            return ResponseEntity.ok("Saldo: " + cliente.consultarSaldo());
        } else {
            return ResponseEntity.badRequest().body("Cliente no encontrado.");
        }
    }

    @PostMapping("/cliente/retirar")
    public ResponseEntity<?> retirar(@RequestParam String documento, @RequestParam double monto) {
        if (!verificarSesion(documento)) {
            return ResponseEntity.badRequest().body("Sesión expirada o no iniciada.");
        }

        Cliente cliente = obtenerCliente(documento);
        if (cliente != null && cliente.retirar(monto)) {
            clienteRepository.save(cliente);
            cajeroService.retirarDinero(monto); // Actualizar cajero
            cerrarSesion(documento);
            return ResponseEntity.ok("Retiro exitoso. Saldo actual: " + cliente.consultarSaldo());
        } else {
            return ResponseEntity.badRequest().body("Saldo insuficiente o cliente no encontrado.");
        }
    }

    @PostMapping("/cliente/transferir")
    public ResponseEntity<?> transferir(@RequestParam String documentoOrigen, @RequestParam String documentoDestino, @RequestParam double monto) {
        if (!verificarSesion(documentoOrigen)) {
            return ResponseEntity.badRequest().body("Sesión expirada o no iniciada.");
        }

        Cliente origen = obtenerCliente(documentoOrigen);
        Cliente destino = obtenerCliente(documentoDestino);
        if (origen != null && destino != null && origen.retirar(monto)) {
            destino.consignar(monto);
            clienteRepository.save(origen);
            clienteRepository.save(destino);
            cerrarSesion(documentoOrigen);
            return ResponseEntity.ok("Transferencia exitosa. Saldo actual: " + origen.consultarSaldo());
        } else {
            return ResponseEntity.badRequest().body("Saldo insuficiente o cliente no encontrado.");
        }
    }

    private boolean verificarSesion(String documento) {
        LocalDateTime ultimaActividad = sesionesActivas.get(documento);
        if (ultimaActividad == null) {
            return false;
        }
        if (LocalDateTime.now().isAfter(ultimaActividad.plusSeconds(TIMEOUT_SEGUNDOS))) {
            sesionesActivas.remove(documento);
            return false;
        }
        sesionesActivas.put(documento, LocalDateTime.now()); // Actualizar actividad
        return true;
    }

    private void cerrarSesion(String documento) {
        sesionesActivas.remove(documento);
    }

    private Cliente obtenerCliente(String documento) {
        Optional<Cliente> clienteOpt = clienteRepository.findByDocumento(documento);
        return clienteOpt.orElse(null);
    }
}