package com.vejate.vejate_backend.mapper;

import org.springframework.stereotype.Component;

import com.vejate.vejate_backend.dto.request.RecargaRequestDTO;
import com.vejate.vejate_backend.dto.response.RecargaResponseDTO;
import com.vejate.vejate_backend.entity.Recarga;

@Component
public class RecargaMapper {

    // =========================
    // DTO -> ENTITY
    // =========================
    public Recarga toEntity(RecargaRequestDTO dto) {

        if (dto == null) return null;

        Recarga r = new Recarga();

        // =========================
        // CAMPOS BÁSICOS
        // =========================
        r.setValor(dto.getValor());
        r.setMoeda(dto.getMoeda());
        r.setOrigem(dto.getOrigem());
        r.setComprovante(dto.getComprovante());
        r.setNumero(dto.getNumero());
        r.setObservacao(dto.getObservacao());
        r.setTipo(dto.getTipo());

        // =========================
        // CHEQUEO (ADMIN) → sempre false na criação
        // =========================
        r.setChequeo(false);

        return r;
    }

    // =========================
    // ENTITY -> DTO
    // =========================
    public RecargaResponseDTO toDTO(Recarga r) {

        if (r == null) return null;

        RecargaResponseDTO dto = new RecargaResponseDTO();

        // =========================
        // IDENTIFICADORES
        // =========================
        dto.setId(r.getId());
        dto.setEmail(r.getEmail());
        dto.setNome(r.getNome());

        // =========================
        // SALDO DO USUÁRIO
        // =========================
        if (r.getUsuario() != null) {
            dto.setSaldo(r.getUsuario().getSaldo());
        }

        // =========================
        // DADOS DA RECARGA
        // =========================
        dto.setValor(r.getValor());
        dto.setNumero(r.getNumero());
        dto.setStatus(r.getStatus());
        dto.setTipo(r.getTipo() != null ? r.getTipo().name() : null);
        dto.setOrigem(r.getOrigem());
        dto.setData(r.getData());
        dto.setDataProcessamento(r.getDataProcessamento());

        // =========================
        // CHEQUEO
        // =========================
        dto.setChequeo(r.isChequeo());

        return dto;
    }
}