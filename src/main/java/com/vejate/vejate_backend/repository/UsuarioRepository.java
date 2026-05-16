package com.vejate.vejate_backend.repository;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import com.vejate.vejate_backend.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.LockModeType;

public interface UsuarioRepository extends JpaRepository<Usuario, UUID> {

    // =========================
    // 🔎 BUSCA NORMAL
    // =========================
    Optional<Usuario> findByEmail(String email);

    // =========================
    // 🔒 LOCK POR ID (BÁSICO)
    // =========================
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT u FROM Usuario u WHERE u.id = :id")
    Optional<Usuario> lockById(@Param("id") UUID id);

    // =========================
    // 🔒 LOCK POR EMAIL (RECOMENDADO PRA SEU CASO)
    // =========================
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT u FROM Usuario u WHERE u.email = :email")
    Optional<Usuario> lockByEmail(@Param("email") String email);

    // =========================
    // 💰 DÉBITO ATÔMICO (OPCIONAL - NÃO USAR JUNTO COM LOCK)
    // =========================
    @Modifying
    @Transactional
    @Query("""
        UPDATE Usuario u
           SET u.saldo = u.saldo - :valor
         WHERE u.id = :id
           AND u.saldo >= :valor
    """)
    int debitarSaldo(@Param("id") UUID id,
                     @Param("valor") BigDecimal valor);

    // =========================
    // 💵 CRÉDITO ATÔMICO (OPCIONAL)
    // =========================
    @Modifying
    @Transactional
    @Query("""
        UPDATE Usuario u
           SET u.saldo = u.saldo + :valor
         WHERE u.id = :id
    """)
    int creditarSaldo(@Param("id") UUID id,
                      @Param("valor") BigDecimal valor);
}