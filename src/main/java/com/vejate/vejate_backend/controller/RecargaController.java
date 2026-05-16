package com.vejate.vejate_backend.controller;

import java.util.List;
//import java.util.UUID;

import org.springframework.web.bind.annotation.*;

import com.vejate.vejate_backend.dto.request.RecargaRequestDTO;
import com.vejate.vejate_backend.dto.request.StatusRecargaDTO;
import com.vejate.vejate_backend.dto.response.RecargaResponseDTO;
import com.vejate.vejate_backend.services.RecargaService;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/recarga")
public class RecargaController {

    private final RecargaService service;

    public RecargaController(RecargaService service) {
        this.service = service;
    }

    @PostMapping
    public RecargaResponseDTO criar(@RequestBody RecargaRequestDTO dto) {
        return service.criar(dto);
    }

    @GetMapping
    public List<RecargaResponseDTO> listar() {
        return service.listar();
    }

    // ALTERAR STATUS (ADMIN)
    // =========================
    @PutMapping("/{id}/status")
    public RecargaResponseDTO alterarStatus(
            @PathVariable Long id,
            @RequestBody StatusRecargaDTO dto
        
    ) {
        return service.alterarStatus(id, dto.getStatus());
    }
}