package com.vejate.vejate_backend.dto.response;

import java.math.BigDecimal;

import com.vejate.vejate_backend.entity.Role;
import lombok.Data;

@Data
public class UsuarioResponseDTO {

    // ID sempre String (API/Frontend padrão)
    private String id;

    private String nome;
    private String email;

    private String numero;

    private Role role;

    private BigDecimal saldo;

    // opcional (se frontend precisar redundância)
    private String usuarioId;
}