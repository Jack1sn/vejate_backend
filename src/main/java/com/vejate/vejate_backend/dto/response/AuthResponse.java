package com.vejate.vejate_backend.dto.response;

public class AuthResponse {
      private String token;
    private UsuarioResponseDTO usuario;

    public AuthResponse(String token, UsuarioResponseDTO usuario) {
        this.token = token;
        this.usuario = usuario;
    }

    public String getToken() { return token; }
    public UsuarioResponseDTO getUsuario() { return usuario; }

}
