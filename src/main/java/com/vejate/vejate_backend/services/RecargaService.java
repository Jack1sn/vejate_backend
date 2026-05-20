package com.vejate.vejate_backend.services;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
//import java.util.UUID;
import java.util.stream.Collectors;

import jakarta.persistence.OptimisticLockException;
import jakarta.servlet.http.HttpServletRequest;

//import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.StaleObjectStateException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.vejate.vejate_backend.dto.request.RecargaRequestDTO;
import com.vejate.vejate_backend.dto.response.RecargaResponseDTO;
import com.vejate.vejate_backend.entity.*;
import com.vejate.vejate_backend.mapper.RecargaMapper;
import com.vejate.vejate_backend.repository.RecargaRepository;
import com.vejate.vejate_backend.repository.UsuarioRepository;

@Service
@Slf4j
public class RecargaService {

    private final RecargaRepository recargaRepository;
    private final UsuarioRepository usuarioRepository;
    private final RecargaMapper mapper;

    public RecargaService(
            RecargaRepository recargaRepository,
            UsuarioRepository usuarioRepository,
            RecargaMapper mapper
    ) {
        this.recargaRepository = recargaRepository;
        this.usuarioRepository = usuarioRepository;
        this.mapper = mapper;
    }

    // =========================
    // 💳 CRIAR RECARGA (CORRIGIDO)
    // =========================
    @Transactional
    public RecargaResponseDTO criar(RecargaRequestDTO dto) {

        int tentativas = 0;
        int max = 3;

        while (true) {
            try {
                return executarCriacao(dto);
            } catch (OptimisticLockException | StaleObjectStateException e) {

                tentativas++;

                if (tentativas >= max) {
                    throw new RuntimeException("Falha ao criar recarga após concorrência");
                }

                try {
                    Thread.sleep(50);
                } catch (InterruptedException ignored) {}
            }
        }
        
    }

    // =========================
    // 🔥 LÓGICA REAL DA CRIAÇÃO (CORRIGIDA)
    // =========================
    private RecargaResponseDTO executarCriacao(RecargaRequestDTO dto) {

    String email = SecurityContextHolder.getContext()
            .getAuthentication()
            .getName();

    // 🔒 lock no usuário
    Usuario usuario = usuarioRepository.lockByEmail(email)
            .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));



           // 🌐 PEGAR REQUEST (IP + UA)
    // =========================
    ServletRequestAttributes attr =
            (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();

    HttpServletRequest request = attr.getRequest();

    String ip = request.getHeader("X-Forwarded-For");

    if (ip == null || ip.isEmpty()) {
        ip = request.getRemoteAddr();
    }

    String userAgent = request.getHeader("User-Agent");

    BigDecimal valor = validarValor(dto.getValor());

    // =========================
    // 💰 VERIFICA SALDO
    // =========================
    boolean saldoSuficiente =
            usuario.getSaldo().compareTo(valor) >= 0;

    // =========================
    // 🧾 CRIA RECARGA
    // =========================
    Recarga recarga = new Recarga();

    //recarga.setId(UUID.randomUUID());

    recarga.setUsuario(usuario);

    recarga.setEmail(usuario.getEmail());
    recarga.setNome(usuario.getNome());

    recarga.setNumero(dto.getNumero());

    recarga.setValor(valor);

    recarga.setMoeda(dto.getMoeda());
    recarga.setOrigem(dto.getOrigem());

    recarga.setComprovante(dto.getComprovante());
    recarga.setObservacao(dto.getObservacao());

    recarga.setIp(ip);
    recarga.setUserAgent(userAgent);

    recarga.setData(LocalDateTime.now());

    // =========================
    // ✅ TEM SALDO
    // =========================
    if (saldoSuficiente) {

        // debita saldo
        usuario.setSaldo(
                usuario.getSaldo().subtract(valor)
        );

        usuarioRepository.save(usuario);

        recarga.setStatus(StatusRecarga.APROVADO);
        recarga.setDataProcessamento(LocalDateTime.now());

        log.info(
                "Recarga aprovada automaticamente: {} valor {}",
                usuario.getEmail(),
                valor
        );

        

    } else {

        // sem saldo
        recarga.setStatus(StatusRecarga.PENDENTE);

        log.warn(
                "Recarga pendente por saldo insuficiente: {}",
                usuario.getEmail()
        );
    }

    return mapper.toDTO(
            recargaRepository.save(recarga)
    );
}

    // =========================
    // 🔢 GERADOR DE NÚMERO (CORRIGIDO)
    // =========================
  

    // =========================
    // 📋 LISTAR
    // =========================
    public List<RecargaResponseDTO> listar() {
        return recargaRepository.findAll()
                .stream()
                .map(mapper::toDTO)
                .collect(Collectors.toList());
    }

    // =========================
    // ✅ APROVAR (CRÉDITO NO SALDO)
    // =========================
    @Transactional
    public RecargaResponseDTO aprovar(Long id) {

        Recarga recarga = recargaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Recarga não encontrada"));

        if (recarga.getStatus() != StatusRecarga.PENDENTE) {
            throw new RuntimeException("Recarga já processada");
        }

        Usuario usuario = usuarioRepository.lockByEmail(recarga.getEmail())
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        BigDecimal valor = recarga.getValor().setScale(2, RoundingMode.HALF_UP);

        // 💰 crédito seguro
        usuario.setSaldo(usuario.getSaldo().add(valor));

        usuarioRepository.save(usuario);

        recarga.setStatus(StatusRecarga.APROVADO);
        recarga.setDataProcessamento(LocalDateTime.now());

        log.info("Recarga aprovada: {} valor {}", usuario.getEmail(), valor);

        return mapper.toDTO(recargaRepository.save(recarga));
    }

    // =========================
    // ❌ REJEITAR
    // =========================
    @Transactional
    public RecargaResponseDTO rejeitar(Long id) {

        Recarga recarga = recargaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Recarga não encontrada"));

        if (recarga.getStatus() != StatusRecarga.PENDENTE) {
            throw new RuntimeException("Recarga já processada");
        }

        recarga.setStatus(StatusRecarga.REJEITADO);
        recarga.setDataProcessamento(LocalDateTime.now());

        return mapper.toDTO(recargaRepository.save(recarga));
    }

    // =========================
    // 🔧 VALIDAÇÃO
    // =========================
    private BigDecimal validarValor(BigDecimal valor) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Valor inválido");
        }
        return valor.setScale(2, RoundingMode.HALF_UP);
    }

    
    @Transactional
public RecargaResponseDTO alterarStatus(Long id, StatusRecarga novoStatus) {

    Recarga recarga = recargaRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Recarga não encontrada"));

    StatusRecarga antigoStatus = recarga.getStatus();

    // =========================
    // NÃO FAZ NADA SE IGUAL
    // =========================
    if (antigoStatus == novoStatus) {
        return mapper.toDTO(recarga);
    }

    Usuario usuario = usuarioRepository.lockByEmail(recarga.getEmail())
            .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

    BigDecimal valor = recarga.getValor().setScale(2, RoundingMode.HALF_UP);

    // =========================
    // 🔥 REGRA DE NEGÓCIO
    // =========================

    // 1. Se mudou PARA APROVADO
    if (novoStatus == StatusRecarga.APROVADO &&
        antigoStatus != StatusRecarga.APROVADO) {

        usuario.setSaldo(usuario.getSaldo().subtract(valor));
        usuarioRepository.save(usuario);

        log.info("RECARGA APROVADA via admin: {}", usuario.getEmail());
    }

    // 2. Se mudou DE APROVADO PARA OUTRO STATUS
    if (antigoStatus == StatusRecarga.APROVADO &&
        novoStatus != StatusRecarga.APROVADO) {

        usuario.setSaldo(usuario.getSaldo().add(valor));
        usuarioRepository.save(usuario);

        log.warn("SALDO REVERSO por mudança de status: {}", usuario.getEmail());
    }

    // =========================
    // ATUALIZA STATUS
    // =========================
    recarga.setStatus(novoStatus);
    recarga.setDataProcessamento(LocalDateTime.now());

    return mapper.toDTO(recargaRepository.save(recarga));


}
@Transactional
@PreAuthorize("hasRole('ADMIN')")
public RecargaResponseDTO atualizarChequeo(Long id, boolean chequeo) {

    Recarga recarga = recargaRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Recarga não encontrada"));

    // =========================
    // NADA MUDOU
    // =========================
    if (recarga.isChequeo() == chequeo) {
        return mapper.toDTO(recarga);
    }

    // =========================
    // ATUALIZAÇÃO PRINCIPAL
    // =========================
    recarga.setChequeo(chequeo);

    // =========================
    // AUDITORIA (IMPORTANTE)
    // =========================
    String adminEmail = SecurityContextHolder.getContext()
            .getAuthentication()
            .getName();

    if (chequeo) {
        log.info("✔ Recarga {} marcada como CHECADA por {}", recarga.getId(), adminEmail);
    } else {
        log.info("✖ Recarga {} desmarcada por {}", recarga.getId(), adminEmail);
    }

    // =========================
    // SALVA
    // =========================
    return mapper.toDTO(recargaRepository.save(recarga));
}


}