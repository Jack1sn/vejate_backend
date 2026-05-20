package com.vejate.vejate_backend.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "recargas")
public class Recarga {

    // =========================
    // ID (INT AUTO_INCREMENT)
    // =========================
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // =========================
    // USUÁRIO (UUID FK)
    // =========================
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false, referencedColumnName = "id")
    private Usuario usuario;

    // snapshot (histórico)
    private String email;
    private String nome;

    // =========================
    // DADOS DA RECARGA
    // =========================
    @Column(length = 20)
    private String numero;

    @Column(nullable = false)
    private BigDecimal valor;

    private String moeda;

    @Enumerated(EnumType.STRING)
    private StatusRecarga status;

    private String comprovante;

    @Enumerated(EnumType.STRING)
    private TipoRecarga tipo;

    private String origem;

    private String ip;
    private String userAgent;

    private LocalDateTime data;
    private LocalDateTime dataProcessamento;

    private String observacao;

    // =========================
    // GETTERS / SETTERS
    // =========================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public String getMoeda() {
        return moeda;
    }

    public void setMoeda(String moeda) {
        this.moeda = moeda;
    }
     @Enumerated(EnumType.STRING)
    public StatusRecarga getStatus() {
        return status;
    }

    public void setStatus(StatusRecarga status) {
        this.status = status;
    }

    public String getComprovante() {
        return comprovante;
    }

    public void setComprovante(String comprovante) {
        this.comprovante = comprovante;
    }

    public TipoRecarga getTipo() {
        return tipo;
    }

    public void setTipo(TipoRecarga tipo) {
        this.tipo = tipo;
    }

    public String getOrigem() {
        return origem;
    }

    public void setOrigem(String origem) {
        this.origem = origem;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    public LocalDateTime getData() {
        return data;
    }

    public void setData(LocalDateTime data) {
        this.data = data;
    }

    public LocalDateTime getDataProcessamento() {
        return dataProcessamento;
    }

    public void setDataProcessamento(LocalDateTime dataProcessamento) {
        this.dataProcessamento = dataProcessamento;
    }

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }
     @Column(nullable = false)
    private boolean chequeo = false;
    public boolean isChequeo() {
    return chequeo;
}

public void setChequeo(boolean chequeo) {
    this.chequeo = chequeo;
}
   
}