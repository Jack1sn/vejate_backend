package com.vejate.vejate_backend.repository;

import java.util.List;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.vejate.vejate_backend.entity.Recarga;
import com.vejate.vejate_backend.entity.StatusRecarga;

@Repository
public interface RecargaRepository extends JpaRepository<Recarga, Long> {

    List<Recarga> findByEmail(String email);

    List<Recarga> findByStatus(StatusRecarga status);

    List<Recarga> findByEmailAndStatus(String email, StatusRecarga status);
}