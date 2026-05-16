package com.vejate.vejate_backend.dto.request;
import java.math.BigDecimal;

import com.vejate.vejate_backend.entity.TipoRecarga;

import lombok.Data;

@Data
public class RecargaRequestDTO {

    private BigDecimal valor;
    private String numero;

   // private String usuarioId;

    private String moeda;
    private String origem;
    private String comprovante;
     private String observacao;
    private TipoRecarga tipo;
}