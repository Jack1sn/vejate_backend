package com.vejate.vejate_backend.services;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.vejate.vejate_backend.dto.request.LoginRequest;
import com.vejate.vejate_backend.dto.request.UsuarioRequestDTO;
import com.vejate.vejate_backend.dto.response.UsuarioResponseDTO;
import com.vejate.vejate_backend.entity.Role;
import com.vejate.vejate_backend.entity.Usuario;
import com.vejate.vejate_backend.mapper.UsuarioMapper;
import com.vejate.vejate_backend.repository.UsuarioRepository;

@Service
public class UsuarioService {

    private final UsuarioRepository repository;
    private final UsuarioMapper mapper;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository repository,
            UsuarioMapper mapper,
            PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.mapper = mapper;
        this.passwordEncoder = passwordEncoder;
    }

    // =========================
    // 👤 CADASTRO
    // =========================
    public UsuarioResponseDTO cadastrar(UsuarioRequestDTO dto) {

        repository.findByEmail(dto.getEmail())
                .ifPresent(u -> {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Email já cadastrado"
                    );
                });

        Usuario user = mapper.toEntity(dto);

        user.setSenha(passwordEncoder.encode(dto.getSenha()));
        user.setRole(Role.CLIENTE);
        user.setSaldo(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));

        return mapper.toDTO(repository.save(user));
    }

    // =========================
    // 🔐 LOGIN
    // =========================
    public UsuarioResponseDTO login(LoginRequest request) {

        Usuario usuario = repository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuário não encontrado"
                ));

        if (!passwordEncoder.matches(request.getSenha(), usuario.getSenha())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Senha inválida"
            );
        }

        return mapper.toDTO(usuario);
    }

    // =========================
    // 📊 LISTAR
    // =========================
    public List<UsuarioResponseDTO> listar() {
        return repository.findAll()
                .stream()
                .map(mapper::toDTO)
                .toList();
    }

    // =========================
    // 👤 BUSCAR POR ID
    // =========================
    public UsuarioResponseDTO buscarPorId(String id) {

        UUID usuarioId = parseUUID(id);

        Usuario usuario = repository.findById(usuarioId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuário não encontrado"
                ));

        return mapper.toDTO(usuario);
    }

    // =========================
    // 👤 BUSCAR POR EMAIL
    // =========================
    public UsuarioResponseDTO buscarPorEmail(String email) {

        Usuario usuario = repository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuário não encontrado"
                ));

        return mapper.toDTO(usuario);
    }

    // =========================
    // 🔥 /ME
    // =========================
    public UsuarioResponseDTO me() {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated()
                || auth.getName() == null
                || auth.getName().equals("anonymousUser")) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Usuário não autenticado"
            );
        }

        Usuario usuario = repository.findByEmail(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuário não encontrado"
                ));

        return mapper.toDTO(usuario);
    }

    // =========================
    // 💰 ADICIONAR SALDO (SEGURO COM LOCK)
    // =========================
    @Transactional
    public UsuarioResponseDTO adicionarSaldo(String email, BigDecimal valor) {

        validarValor(valor);

        Usuario usuario = repository.lockByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuário não encontrado"
                ));

        valor = valor.setScale(2, RoundingMode.HALF_UP);

        usuario.setSaldo(usuario.getSaldo().add(valor));

        return mapper.toDTO(repository.save(usuario));
    }

    // =========================
    // 💸 REMOVER SALDO (DÉBITO SEGURO)
    // =========================
    @Transactional
    public UsuarioResponseDTO debitarSaldo(String email, BigDecimal valor) {

        validarValor(valor);

        Usuario usuario = repository.lockByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuário não encontrado"
                ));

        valor = valor.setScale(2, RoundingMode.HALF_UP);

        if (usuario.getSaldo().compareTo(valor) < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Saldo insuficiente"
            );
        }

        usuario.setSaldo(usuario.getSaldo().subtract(valor));

        return mapper.toDTO(repository.save(usuario));
    }

    // =========================
    // 🔧 VALIDAR VALOR
    // =========================
    private void validarValor(BigDecimal valor) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Valor inválido"
            );
        }
    }

    // =========================
    // 🔧 UUID PARSER
    // =========================
    private UUID parseUUID(String id) {
        try {
            return UUID.fromString(id);
        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "ID inválido"
            );
        }
    }
}