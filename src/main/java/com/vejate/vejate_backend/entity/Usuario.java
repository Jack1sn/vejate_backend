package com.vejate.vejate_backend.entity;

import java.math.BigDecimal;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "usuarios")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)

    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(length = 36, updatable = false, nullable = false)
    private UUID id;

    private String nome;

    @Column(unique = true, nullable = false)
    private String email;

    private String senha;

    @Enumerated(EnumType.STRING)
    private Role role;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal saldo = new BigDecimal("0.00");

    private String cep;
    private String logradouro;
    private String bairro;
    private String cidade;
    private String estado;

    @Version
    @Column(nullable = false)
    private Long version = 0L;
  
    @Column(length = 512)
    private String currentToken;
}