package com.minitextil.gestor.natureza.repository;

import com.minitextil.gestor.natureza.model.Natureza;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NaturezaRepository extends JpaRepository<Natureza, Long> {
    Optional<Natureza> findByIdAndEmpresaId(Long id, Long codEmpresa);
    List<Natureza> findByEmpresaIdOrderById(Long codEmpresa);
}
