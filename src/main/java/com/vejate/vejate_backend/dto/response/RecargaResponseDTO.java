package com.vejate.vejate_backend.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.vejate.vejate_backend.entity.StatusRecarga;

import lombok.Data;

@Data
public class RecargaResponseDTO {

    // =========================
    // IDENTIFICAÇÃO
    // =========================
    private Long id;

    // =========================
    // USUÁRIO (snapshot)
    // =========================
    //private String usuarioId;
    private String email;
    private String nome;

    // =========================
    // DADOS DA RECARGA
    // =========================
    private BigDecimal valor;
    private String numero;
    private String moeda;

    private StatusRecarga status;
    private String tipo;

    private String origem;

   

    // ⚠️ opcional (geralmente redundante, mas pode manter se usar no front)
    private BigDecimal saldo;

    // =========================
    // TIMESTAMP
    // =========================
    private LocalDateTime data;
    @JsonFormat(pattern = "dd/MM/yyyy HH:mm")

    private LocalDateTime dataProcessamento;

    // =========================
    // EXTRA (opcional auditoria)
    // =========================
    private String comprovante;

    private Boolean chequeo;
}