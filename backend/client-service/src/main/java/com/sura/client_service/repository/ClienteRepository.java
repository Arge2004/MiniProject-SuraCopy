package com.sura.client_service.repository;

import com.sura.client_service.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, UUID> {

    boolean existsByDocumento(String documento);

    boolean existsByEmail(String email);
}
