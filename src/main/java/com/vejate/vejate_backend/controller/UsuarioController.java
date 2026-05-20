package com.vejate.vejate_backend.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import com.vejate.vejate_backend.dto.request.LoginRequest;
import com.vejate.vejate_backend.dto.request.UsuarioRequestDTO;
import com.vejate.vejate_backend.dto.response.UsuarioResponseDTO;
import com.vejate.vejate_backend.services.UsuarioService;
import org.springframework.security.core.Authentication;


@RestController
@RequestMapping("/api/usuarios")
@CrossOrigin("*")
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    // 👤 CADASTRO
    @PostMapping 
    public UsuarioResponseDTO cadastrar(@RequestBody UsuarioRequestDTO dto) {
        return service.cadastrar(dto);
    }

    // 🔐 LOGIN
    @PostMapping("/login")
    public UsuarioResponseDTO login(@RequestBody LoginRequest request) {
        return service.login(request);
    }

    // 📊 LISTAR
    @GetMapping
    public List<UsuarioResponseDTO> listar() {
        return service.listar();
    }

    // 👤 BUSCAR POR ID
    @GetMapping("/{id}")
    public UsuarioResponseDTO buscarPorId(@PathVariable String id) {
        return service.buscarPorId(id);
    }

    // 💰 ADICIONAR SALDO
    @PutMapping("/{id}/saldo")
    public UsuarioResponseDTO adicionarSaldo(
            @PathVariable UUID id,
            @RequestBody BigDecimal valor) {

        return service.adicionarSaldo(id, valor);
    }

    @GetMapping("/me")
public UsuarioResponseDTO me() {

    Authentication auth = SecurityContextHolder.getContext().getAuthentication();

    if (auth == null || auth.getName() == null || auth.getName().equals("anonymousUser")) {
        throw new RuntimeException("Usuário não autenticado");
    }

    String email = auth.getName();

    return service.buscarPorId(email);
}

    
}