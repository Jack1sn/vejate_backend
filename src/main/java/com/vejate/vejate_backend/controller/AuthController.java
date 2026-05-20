package com.vejate.vejate_backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import com.vejate.vejate_backend.dto.request.LoginRequest;
import com.vejate.vejate_backend.dto.response.AuthResponse;
import com.vejate.vejate_backend.entity.Usuario;
import com.vejate.vejate_backend.repository.UsuarioRepository;
import com.vejate.vejate_backend.services.JwtService;

import com.vejate.vejate_backend.mapper.UsuarioMapper;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UsuarioRepository repo;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UsuarioMapper mapper;

    public AuthController(
            UsuarioRepository repo,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            UsuarioMapper mapper
    ) {
        this.repo = repo;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.mapper = mapper;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {

        Usuario user = repo.findByEmail(req.getEmail()).orElse(null);

        System.out.println("EMAIL: [" + req.getEmail() + "]");
        System.out.println("SENHA RECEBIDA: [" + req.getSenha() + "]");
         System.out.println("SENHA BD: [" + (user != null ? user.getSenha() : "null") + "]");

        if (user == null) {
            return ResponseEntity.status(401).body("Credenciais inválidas");
        }

        if (!passwordEncoder.matches(req.getSenha(), user.getSenha())) {
            return ResponseEntity.status(401).body("Credenciais inválidas");
        }

        // 🔥 CRIA USERDETAILS PARA JWT
        var userDetails = org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getSenha())
                .authorities("ROLE_" + user.getRole().name())
                .build();

        // 🔐 GERA TOKEN
        String token = jwtService.generateToken(userDetails);

         user.setCurrentToken(token);
        repo.save(user);

        // 📦 RETORNA TOKEN + USUÁRIO
        return ResponseEntity.ok(
                new AuthResponse(token, mapper.toDTO(user))
        );
    }
}