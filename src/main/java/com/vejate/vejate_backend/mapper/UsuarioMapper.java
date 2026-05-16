package com.vejate.vejate_backend.mapper;

import java.math.BigDecimal;

import org.springframework.stereotype.Component;

import com.vejate.vejate_backend.dto.request.UsuarioRequestDTO;
import com.vejate.vejate_backend.dto.response.UsuarioResponseDTO;
import com.vejate.vejate_backend.entity.Usuario;
import com.vejate.vejate_backend.entity.Role;

@Component
public class UsuarioMapper {

    // =========================
    // DTO → ENTITY
    // =========================
    public Usuario toEntity(UsuarioRequestDTO dto) {

        Usuario u = new Usuario();

        u.setNome(dto.getNome());
        u.setEmail(dto.getEmail());
        u.setSenha(dto.getSenha());

        u.setCep(dto.getCep());
        u.setLogradouro(dto.getLogradouro());
        u.setBairro(dto.getBairro());
        u.setCidade(dto.getCidade());
        u.setEstado(dto.getEstado());

        // defaults seguros
        u.setRole(Role.CLIENTE);
        u.setSaldo(BigDecimal.ZERO);

        return u;
    }

    // =========================
    // ENTITY → DTO
    // =========================
    public UsuarioResponseDTO toDTO(Usuario u) {

        UsuarioResponseDTO dto = new UsuarioResponseDTO();

        // =========================
        // UUID → String (IMPORTANTE)
        // =========================
        String id = (u.getId() != null) ? u.getId().toString() : null;

        dto.setId(id);
        dto.setUsuarioId(id);

        // =========================
        // CAMPOS BÁSICOS
        // =========================
        dto.setNome(u.getNome());
        dto.setEmail(u.getEmail());

        // =========================
        // SALDO (evita null)
        // =========================
        dto.setSaldo(
            u.getSaldo() != null ? u.getSaldo() : BigDecimal.ZERO
        );

        // =========================
        // ROLE (default seguro)
        // =========================
        dto.setRole(
            u.getRole() != null ? u.getRole() : Role.CLIENTE
        );

        return dto;
    }
}