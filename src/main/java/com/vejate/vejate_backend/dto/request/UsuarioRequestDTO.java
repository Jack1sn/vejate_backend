package com.vejate.vejate_backend.dto.request;

import lombok.Data;

@Data
public class UsuarioRequestDTO {

    private String nome;
    private String email;
    private String senha;

    // CEP e endereço
    private String cep;
    private String logradouro;
    private String bairro;
    private String cidade;
    private String estado;
}